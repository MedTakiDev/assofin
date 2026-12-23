package com.association.assofin.shared.security.permission;

/**
 * One permission declared in code, implemented by each feature's permission enum (for example
 * {@code RolePermissions}). Its {@link #value()} is the authority checked by {@link RequiresPermission}
 * and the {@code permission.name} stored in the database.
 *
 * <p>Format: {@code <domain>:<action>}, lower case, e.g. {@code role:read}. The same strings are used
 * by the front end. A value is never renamed once released: rename it with a Flyway migration (see
 * {@code V2__permission_names_single_colon.sql}) so existing grants follow.
 */
public interface PermissionDefinition {

    /** {@code <domain>:<action>}: lower-case letters, digits and hyphens on each side. */
    String FORMAT = "[a-z][a-z0-9-]*:[a-z][a-z0-9-]*";

    String value();
}
