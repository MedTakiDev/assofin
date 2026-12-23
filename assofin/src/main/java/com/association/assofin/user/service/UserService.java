package com.association.assofin.user.service;

import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import com.association.assofin.user.entity.User;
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
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User findById(long id) {
        return userRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + id + " not found"));
    }

    @Transactional(readOnly = true)
    public UserProfileResponseDTO getProfileByUsername(String email) {
        User user = userRepository
                .findByEmail(User.normalizeEmail(email))
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return UserProfileResponseDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .role(user.getRole())
                .build();
    }

    @Transactional(readOnly = true)
    public UserProfileResponseDTO getUserProfileById(Long userId) {
        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User with id " + userId + " not found"));
        return UserProfileResponseDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstname(user.getFirstname())
                .lastname(user.getLastname())
                .role(user.getRole())
                .build();
    }
}
