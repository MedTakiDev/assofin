package com.association.assofin.user.mapper;

import com.association.assofin.role.entity.Role;
import com.association.assofin.user.dto.response.RoleSummaryDTO;
import com.association.assofin.user.dto.response.UserProfileResponseDTO;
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

    private static RoleSummaryDTO toSummary(Role role) {
        return new RoleSummaryDTO(
                role.getName(),
                role.getRolePermissions().stream()
                        .map(grant -> grant.getPermission().getName())
                        .sorted()
                        .toList());
    }
}
