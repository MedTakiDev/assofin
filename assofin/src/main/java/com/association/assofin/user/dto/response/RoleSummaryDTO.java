package com.association.assofin.user.dto.response;

import com.association.assofin.shared.security.permission.PermissionValues;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * The caller's role as the profile shows it (BUG-05): its name and the permission names, sorted so the
 * JSON is stable. The front end checks {@code permissions} to show or hide actions; the back end still
 * enforces every permission itself.
 */
@Schema(name = "RoleSummary")
public record RoleSummaryDTO(String name, @PermissionValues List<String> permissions) {

    public RoleSummaryDTO {
        permissions = List.copyOf(permissions);
    }
}
