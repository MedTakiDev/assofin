package com.association.assofin.user.service;

import com.association.assofin.role.entity.Role;
import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import com.association.assofin.user.dto.response.UserResponseDTO;
import com.association.assofin.user.entity.User;
import com.association.assofin.user.mapper.UserMapper;
import com.association.assofin.user.repository.UserRepository;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final AuditLogger audit;

    /**
     * Creates an account for an administrator (step 1.6). There is no self-registration: this is the
     * only way, besides the bootstrap admin, that an account comes into being.
     *
     * <ul>
     *   <li>409 {@code ENTITY_ALREADY_EXISTS} when the email is taken, compared after normalization,
     *       so {@code John@X.org} and {@code john@x.org} are one account. Two requests racing past
     *       this check meet the unique key instead: 409 {@code DATA_CONFLICT}.
     *   <li>404 {@code ENTITY_NOT_FOUND} for an unknown role.
     *   <li>403 {@code ACCESS_DENIED} when the role grants a permission the caller doesn't hold, see
     *       {@link #requireCallerHoldsEveryPermissionOf}.
     * </ul>
     *
     * <p>Policy: an administrator may create another administrator (ADMIN holds every permission).
     */
    @Transactional
    public UserResponseDTO createUser(CreateUserRequestDTO request) {
        if (userRepository.existsByEmail(User.normalizeEmail(request.email()))) {
            // 409 is fine here: only an admin can create users, so it reveals nothing to an outsider.
            throw new ResourceAlreadyExistsException("A user with this email already exists");
        }
        Role role = roleService.findById(request.roleId());
        requireCallerHoldsEveryPermissionOf(role);
        User user = User.builder()
                .firstname(request.firstname())
                .lastname(request.lastname())
                .email(request.email()) // normalized by User
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .enabled(request.enabled())
                .build(); // createdAt is filled by JPA auditing
        User saved = userRepository.save(user);
        // The actor is the signed-in admin. Never the request: it holds the password.
        audit.success(AuditEvent.USER_CREATED)
                .target(saved.getId())
                .with("role", role.getName())
                .with("enabled", saved.isEnabled())
                .info();
        return userMapper.toResponse(saved);
    }

    /**
     * No escalation: {@code user:create} alone must not be a way to get more. Without this, someone
     * allowed only to create accounts could create an ADMIN account with a password they chose and
     * sign in with it. So the role may only grant permissions the caller holds. ADMIN holds them all;
     * USER has none, so anyone allowed to create accounts may create members. Without a signed-in
     * caller nothing is held, so only a role without permissions passes.
     */
    private static void requireCallerHoldsEveryPermissionOf(Role role) {
        Set<String> held = callerAuthorities();
        boolean everyPermissionHeld = role.getRolePermissions().stream()
                .map(grant -> grant.getPermission().getName())
                .allMatch(held::contains);
        if (!everyPermissionHeld) {
            throw new AccessDeniedException("The role grants permissions the caller doesn't hold");
        }
    }

    private static Set<String> callerAuthorities() {
        Authentication caller = SecurityContextHolder.getContext().getAuthentication();
        if (caller == null) {
            return Set.of();
        }
        return caller.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toUnmodifiableSet());
    }

    @Transactional(readOnly = true)
    public User findById(long id) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));
    }

    /** The caller's profile: user, role and permissions in one query, mapped inside the transaction. */
    @Transactional(readOnly = true)
    public UserProfileResponseDTO getProfileByUsername(String email) {
        return userRepository
                .findByEmail(User.normalizeEmail(email))
                .map(userMapper::toProfile)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
