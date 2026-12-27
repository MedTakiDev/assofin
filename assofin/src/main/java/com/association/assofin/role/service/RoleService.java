package com.association.assofin.role.service;

import static com.association.assofin.shared.error.BusinessErrorCodes.PROTECTED_RESOURCE;
import static com.association.assofin.shared.error.BusinessErrorCodes.RESOURCE_IN_USE;

import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.service.PermissionService;
import com.association.assofin.role.SystemRole;
import com.association.assofin.role.dto.request.CreateRoleRequestDTO;
import com.association.assofin.role.dto.request.RolePageRequestDTO;
import com.association.assofin.role.dto.request.UpdateRoleRequestDTO;
import com.association.assofin.role.dto.response.RoleResponseDTO;
import com.association.assofin.role.entity.Role;
import com.association.assofin.role.entity.RolePermission;
import com.association.assofin.role.mapper.RoleMapper;
import com.association.assofin.role.repository.RoleRepository;
import com.association.assofin.shared.error.BusinessRuleException;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.shared.web.PageResponse;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionService permissionService;
    private final RoleMapper roleMapper;
    private final AuditLogger audit;

    @Transactional(readOnly = true)
    public Role findByName(String name) {
        return roleRepository
                .findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Role with name " + name + " not found"));
    }

    @Transactional(readOnly = true)
    public Role findById(long id) {
        return roleRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public PageResponse<RoleResponseDTO> findRolesPage(RolePageRequestDTO request) {
        Sort.Direction direction = Sort.Direction.fromString(request.direction());
        Sort sort = Sort.by(direction, request.sort());
        if (!"id".equals(request.sort())) {
            sort = sort.and(Sort.by("id")); // tie-breaker: a stable order, so no row moves between pages
        }
        Pageable pageable = PageRequest.of(request.page(), request.size(), sort);

        // PER-03: two queries whatever the page size (three when a total count is needed), instead of
        // one per role and one per grant. 1) the page of ids, in order; 2) those roles, fully loaded.
        Page<Long> ids = roleRepository.findPageOfIds(pageable);
        Map<Long, Role> loaded = ids.isEmpty() // a page past the end: no second query
                ? Map.of()
                : roleRepository.findAllWithPermissionsByIdIn(ids.getContent()).stream()
                        .collect(Collectors.toMap(Role::getId, Function.identity()));
        // `in (...)` returns rows in any order: put them back in the page's order.
        return PageResponse.from(ids.map(loaded::get), roleMapper::toDto);
    }

    @Transactional
    public RoleResponseDTO save(CreateRoleRequestDTO request) {

        // The name was validated (upper case, no spaces), so it is used as is: no trim, no NPE.
        if (roleRepository.existsByName(request.name())) {
            throw new ResourceAlreadyExistsException("Role with name " + request.name() + " already exists");
        }

        Role role = Role.named(request.name());
        role.replacePermissions(resolvePermissions(request.permissions()));

        RoleResponseDTO created = roleMapper.toDto(roleRepository.save(role));
        auditRole(AuditEvent.ROLE_CREATED, created);
        return created;
    }

    @Transactional
    public RoleResponseDTO updateRole(Long id, UpdateRoleRequestDTO request) {
        Role role = findWithPermissions(id);

        // PATCH: null means "unchanged". Sending the current value back is allowed, even for a system role.
        String newName = request.name();
        if (newName != null && !newName.equals(role.getName())) {
            if (role.isSystem()) {
                throw new BusinessRuleException(
                        PROTECTED_RESOURCE, "System role " + role.getName() + " cannot be renamed");
            }
            if (roleRepository.existsByNameAndIdNot(newName, id)) {
                throw new ResourceAlreadyExistsException("Role with name " + newName + " already exists");
            }
            role.rename(newName);
        }

        if (request.permissions() != null) {
            Set<Permission> target = resolvePermissions(request.permissions());
            if (isAdmin(role) && !target.equals(permissionsOf(role))) {
                // ADMIN holds every permission (RoleInitializer); removing one could lock everybody out.
                throw new BusinessRuleException(
                        PROTECTED_RESOURCE, "The permissions of the ADMIN role cannot be changed");
            }
            role.replacePermissions(target);
        }

        RoleResponseDTO updated = roleMapper.toDto(role); // managed entity, flushed at commit
        auditRole(AuditEvent.ROLE_UPDATED, updated);
        return updated;
    }

    /**
     * Deletes a role that no user holds. System roles can't be deleted. Its grants go with it
     * (orphan removal; {@code on delete cascade} in the schema too).
     */
    @Transactional
    public void deleteRole(Long id) {
        Role role = findWithPermissions(id);
        if (role.isSystem()) {
            throw new BusinessRuleException(PROTECTED_RESOURCE, "System role " + role.getName() + " cannot be deleted");
        }
        long holders = roleRepository.countUsersWithRole(id);
        if (holders > 0) {
            // Also enforced by fk_users_role, but this says why, instead of a generic DATA_CONFLICT.
            throw new BusinessRuleException(
                    RESOURCE_IN_USE,
                    "Role " + role.getName() + " is still assigned to " + holders + " user(s); reassign them first");
        }
        roleRepository.delete(role);
        audit.success(AuditEvent.ROLE_DELETED)
                .target(id)
                .with("name", role.getName())
                .info();
    }

    /** Written after the commit; the permissions as they are now, sorted so lines compare easily. */
    private void auditRole(AuditEvent event, RoleResponseDTO role) {
        audit.success(event)
                .target(role.id())
                .with("name", role.name())
                .with("permissions", String.join(",", new TreeSet<>(role.permissions())))
                .info();
    }

    private Role findWithPermissions(Long id) {
        return roleRepository
                .findByIdWithRolePermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role with id " + id + " not found"));
    }

    private static boolean isAdmin(Role role) {
        return role.isSystem() && SystemRole.ADMIN.name().equals(role.getName());
    }

    private static Set<Permission> permissionsOf(Role role) {
        return role.getRolePermissions().stream()
                .map(RolePermission::getPermission)
                .collect(Collectors.toSet());
    }

    private Set<Permission> resolvePermissions(Set<String> requestedNames) {
        if (requestedNames.isEmpty()) {
            return Set.of();
        }
        Set<Permission> validPermissions = permissionService.findByNameIn(requestedNames);
        if (validPermissions.size() != requestedNames.size()) {
            Set<String> missing = new HashSet<>(requestedNames);
            validPermissions.forEach(validPermission -> missing.remove(validPermission.getName()));
            throw new ResourceNotFoundException("The following permissions do not exist: " + missing);
        }
        return validPermissions;
    }
}
