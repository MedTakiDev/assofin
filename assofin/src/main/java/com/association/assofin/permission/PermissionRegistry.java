package com.association.assofin.permission;

import com.association.assofin.permission.entity.PermissionDefinition;
import com.association.assofin.products.ProductPermissions;
import com.association.assofin.role.permissions.RolePermissions;
import com.association.assofin.user.permissions.UserPermissions;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.stereotype.Component;

@Component
public class PermissionRegistry {

    public List<PermissionDefinition> all() {
        return Stream.of(
                        RolePermissions.values(),
                        UserPermissions.values(),
                        ProductPermissions
                                .values() // only as prototype add only required domains permission we should persist
                        // into the database
                        )
                .flatMap(Arrays::stream)
                .map(permission -> (PermissionDefinition) permission)
                .toList();
    }
}
