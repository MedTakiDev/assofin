package com.association.assofin.role.permissions;

import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.shared.security.permission.PermissionProvider;
import java.util.List;
import org.springframework.stereotype.Component;

/** Registers the role feature's permissions (synced to the database, granted to ADMIN). */
@Component
class RolePermissionProvider implements PermissionProvider {

    @Override
    public List<? extends PermissionDefinition> permissions() {
        return List.of(RolePermissions.values());
    }
}
