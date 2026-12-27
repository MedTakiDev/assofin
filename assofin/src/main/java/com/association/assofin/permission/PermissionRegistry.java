package com.association.assofin.permission;

import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.shared.security.permission.PermissionProvider;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Every permission declared in code: the union of all {@link PermissionProvider} beans. Each feature
 * registers its own provider, so this class never imports a feature (ARC-01).
 *
 * <p>Checked once, at startup: a value outside the {@code domain:action} format, or declared twice,
 * stops the application instead of silently creating an odd row in the database.
 */
@Component
public class PermissionRegistry {

    private static final Pattern FORMAT = Pattern.compile(PermissionDefinition.FORMAT);

    private final List<PermissionDefinition> permissions;

    public PermissionRegistry(List<PermissionProvider> providers) {
        this.permissions = providers.stream()
                .flatMap(provider -> provider.permissions().stream())
                .map(PermissionDefinition.class::cast)
                .toList();
        validate(permissions);
    }

    public List<PermissionDefinition> all() {
        return permissions;
    }

    private static void validate(List<PermissionDefinition> permissions) {
        Set<String> seen = new HashSet<>();
        for (PermissionDefinition permission : permissions) {
            String value = permission.value();
            if (value == null || !FORMAT.matcher(value).matches()) {
                throw new IllegalStateException("Permission " + permission + " has the value '" + value
                        + "'; expected <domain>:<action> such as 'role:read'");
            }
            if (!seen.add(value)) {
                throw new IllegalStateException("Permission '" + value + "' is declared more than once");
            }
        }
    }
}
