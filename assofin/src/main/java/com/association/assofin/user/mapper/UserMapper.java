package com.association.assofin.user.mapper;

import com.association.assofin.role.entity.Role;
import com.association.assofin.user.dto.response.RoleSummaryDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
import com.association.assofin.user.dto.response.UserResponseDTO;
import com.association.assofin.user.entity.User;
import org.springframework.stereotype.Component;

/** The one place that turns a {@link User} into its API form (BUG-05). */
@Component
public class UserMapper {

    /**
     * Reads the role and its permissions, so it must run inside the transaction that loaded the user
     * (open-in-view is off), ideally with {@code UserRepository.findByEmail}, which fetches them in the
     * same query.
     */
    public UserProfileResponseDTO toProfile(User user) {
        return new UserProfileResponseDTO(
                user.getId(), user.getFirstname(), user.getLastname(), user.getEmail(), toSummary(user.getRole()));
    }

    /**
     * Reads the role's name, so it must run inside the transaction that loaded or saved the user. For a
     * new user, run it after {@code save}: JPA auditing fills {@code createdAt} when the entity is
     * persisted.
     */
    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstname(),
                user.getLastname(),
                user.getRole().getName(),
                user.isEnabled(),
                user.getCreatedAt());
    }

    private static RoleSummaryDTO toSummary(Role role) {
        return new RoleSummaryDTO(
                role.getName(),
                role.getRolePermissions().stream()
                        .map(grant -> grant.getPermission().getName())
                        .sorted()
                        .toList());
    }
}
