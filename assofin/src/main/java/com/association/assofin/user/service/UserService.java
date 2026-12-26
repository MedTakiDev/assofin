package com.association.assofin.user.service;

import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.shared.logging.audit.AuditEvent;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import com.association.assofin.user.entity.User;
import com.association.assofin.user.mapper.UserMapper;
import com.association.assofin.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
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

    @Transactional
    public User saveUser(CreateUserRequestDTO request) {
        if (userRepository.existsByEmail(User.normalizeEmail(request.email()))) {
            // 409 is fine here: only an admin can create users, so it reveals nothing to an outsider.
            throw new ResourceAlreadyExistsException("A user with this email already exists");
        }
        var userRole = roleService.findById(request.roleId());
        User user = User.builder()
                .firstname(request.firstname())
                .lastname(request.lastname())
                .email(request.email()) // normalized by User
                .password(passwordEncoder.encode(request.password()))
                .role(userRole)
                .enabled(request.enabled())
                .build(); // createdDate is filled by JPA auditing
        User saved = userRepository.save(user);
        // The actor is the signed-in admin. Never the request: it holds the password.
        audit.success(AuditEvent.USER_CREATED)
                .target(saved.getId())
                .with("role", userRole.getName())
                .with("enabled", saved.isEnabled())
                .info();
        return saved;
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
