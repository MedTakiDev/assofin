package com.association.assofin.permission;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.shared.security.permission.PermissionProvider;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** ARC-01: the registry is the union of the providers, and it checks what they declare. */
class PermissionRegistryTest {

    private static PermissionProvider provider(String... values) {
        return () -> Arrays.stream(values)
                .map(value -> (PermissionDefinition) () -> value)
                .toList();
    }

    @Test
    void collectsThePermissionsOfEveryProvider() {
        PermissionRegistry registry = new PermissionRegistry(
                List.of(() -> List.of(ExampleInvoicePermissions.values()), provider("role:read")));

        assertThat(registry.all())
                .extracting(PermissionDefinition::value)
                .containsExactly("invoice:read", "invoice:approve", "role:read");
    }

    @Test
    void noProviderMeansNoPermission() {
        assertThat(new PermissionRegistry(List.of()).all()).isEmpty();
    }

    @ParameterizedTest
    @ValueSource(strings = {"role::read", "Role:read", "role", "role:", ":read", "role:read:all", "role read"})
    void aValueOutsideTheDomainActionFormatStopsTheStartup(String value) {
        assertThatThrownBy(() -> new PermissionRegistry(List.of(provider(value))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("<domain>:<action>");
    }

    @Test
    void theSameValueDeclaredTwiceStopsTheStartup() {
        assertThatThrownBy(() -> new PermissionRegistry(List.of(provider("role:read"), provider("role:read"))))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("'role:read' is declared more than once");
    }

    @Test
    void hyphensAndDigitsAreAllowed() {
        assertThat(new PermissionRegistry(List.of(provider("bank-account:export2"))).all())
                .hasSize(1);
    }
}
