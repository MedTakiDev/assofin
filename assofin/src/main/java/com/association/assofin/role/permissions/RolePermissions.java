package com.association.assofin.role.permissions;

import com.association.assofin.shared.security.permission.PermissionDefinition;

public enum RolePermissions implements PermissionDefinition {
    CREATE(Names.CREATE),
    READ(Names.READ),
    UPDATE(Names.UPDATE),
    DELETE(Names.DELETE);

    /**
     * The same values as compile-time constants, for annotations:
     * {@code @RequiresPermission(RolePermissions.Names.READ)}. An enum constant can't be used there.
     */
    public static final class Names {
        public static final String CREATE = "role:create";
        public static final String READ = "role:read";
        public static final String UPDATE = "role:update";
        public static final String DELETE = "role:delete";

        private Names() {}
    }

    private final String value;

    RolePermissions(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
