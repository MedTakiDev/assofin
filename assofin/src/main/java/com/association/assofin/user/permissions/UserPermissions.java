package com.association.assofin.user.permissions;

import com.association.assofin.shared.security.permission.PermissionDefinition;

public enum UserPermissions implements PermissionDefinition {
    CREATE(Names.CREATE),
    READ(Names.READ),
    UPDATE(Names.UPDATE),
    DELETE(Names.DELETE);

    /**
     * The same values as compile-time constants, for annotations:
     * {@code @RequiresPermission(UserPermissions.Names.READ)}. An enum constant can't be used there.
     */
    public static final class Names {
        public static final String CREATE = "user:create";
        public static final String READ = "user:read";
        public static final String UPDATE = "user:update";
        public static final String DELETE = "user:delete";

        private Names() {}
    }

    private final String value;

    UserPermissions(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
