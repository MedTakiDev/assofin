package com.association.assofin.user.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.association.assofin.role.service.RoleService;
import com.association.assofin.shared.error.BusinessErrorCodes;
import com.association.assofin.shared.error.ResourceAlreadyExistsException;
import com.association.assofin.shared.error.ResourceNotFoundException;
import com.association.assofin.shared.logging.audit.AuditLogger;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import com.association.assofin.user.mapper.UserMapper;
import com.association.assofin.user.repository.UserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.security.crypto.password.PasswordEncoder;

/** UserService fails with business exceptions, which the API maps to 409 / 404 (BUG-11). */
class UserServiceTest {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final UserService userService = new UserService(
            mock(RoleService.class), mock(PasswordEncoder.class), userRepository, new UserMapper(), new AuditLogger());

    @Test
    void aDuplicateEmailIsAConflictAndNothingIsSaved() {
        when(userRepository.existsByEmail("jane@example.org")).thenReturn(true);
        var request = new CreateUserRequestDTO("Jane", "Doe", " Jane@Example.ORG", "a-long-enough-password", 1L, true);

        assertThatThrownBy(() -> userService.createUser(request))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .extracting("code")
                .isEqualTo(BusinessErrorCodes.ENTITY_ALREADY_EXISTS);
        verify(userRepository, never()).save(ArgumentMatchers.any());
    }

    @Test
    void anUnknownIdIsNotFound() {
        when(userRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.findById(42L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User with id 42 not found");
    }

    @Test
    void anUnknownProfileIsNotFoundWithoutEchoingTheEmail() {
        when(userRepository.findByEmail("ghost@example.org")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getProfileByUsername("ghost@example.org"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("User not found");
    }
}
