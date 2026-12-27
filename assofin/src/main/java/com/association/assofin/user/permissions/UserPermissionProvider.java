package com.association.assofin.user.permissions;

import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.shared.security.permission.PermissionProvider;
import java.util.List;
import org.springframework.stereotype.Component;

/** Registers the user feature's permissions (synced to the database, granted to ADMIN). */
@Component
class UserPermissionProvider implements PermissionProvider {

    @Override
    public List<? extends PermissionDefinition> permissions() {
        return List.of(UserPermissions.values());
    }
}
