package com.association.assofin.shared.security.permission;

import java.util.List;

/**
 * How a feature contributes its permissions: declare one bean of this type in the feature, and the
 * permissions are synced to the database and granted to ADMIN at startup. Nothing outside the
 * feature has to change (ARC-01).
 *
 * <pre>{@code
 * @Component
 * class InvoicePermissionProvider implements PermissionProvider {
 *     public List<? extends PermissionDefinition> permissions() {
 *         return List.of(InvoicePermissions.values());
 *     }
 * }
 * }</pre>
 */
@FunctionalInterface
public interface PermissionProvider {

    List<? extends PermissionDefinition> permissions();
}
