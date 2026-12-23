package com.association.assofin.role.service;

import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.service.PermissionService;
import com.association.assofin.role.dto.request.CreateRoleRequestDTO;
import com.association.assofin.role.dto.request.RolePageRequestDTO;
import com.association.assofin.role.dto.request.UpdateRoleRequestDTO;
import com.association.assofin.role.dto.response.RoleResponseDTO;
import com.association.assofin.role.entity.Role;
import com.association.assofin.role.mapper.RoleMapper;
import com.association.assofin.role.repository.RoleRepository;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.shared.web.PageResponse;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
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
        return PageResponse.from(roleRepository.findAll(pageable), roleMapper::toDto); // mapper runs inside the tx
    }

    @Transactional
    public RoleResponseDTO save(CreateRoleRequestDTO request) {

        if (roleRepository.existsByName(request.name().trim())) {
            throw new ResourceAlreadyExistsException("Role with name " + request.name() + " already exists");
        }

        Role role = Role.named(request.name().trim());
        role.replacePermissions(resolvePermissions(request.permissions()));

        return roleMapper.toDto(roleRepository.save(role));
    }

    @Transactional
    public RoleResponseDTO updateRole(Long id, UpdateRoleRequestDTO request) {
        Role role = roleRepository
                .findByIdWithRolePermissions(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role with id " + id + " not found"));

        if (request.name() != null && !request.name().isBlank()) {
            String newName = request.name().trim();
            if (roleRepository.existsByNameAndIdNot(newName, id)) {
                throw new ResourceAlreadyExistsException("Role with name " + newName + " already exists");
            }
            role.rename(newName);
        }

        if (request.permissions() != null) {
            role.replacePermissions(resolvePermissions(request.permissions()));
        }

        return roleMapper.toDto(role); // managed entity, flushed at commit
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
