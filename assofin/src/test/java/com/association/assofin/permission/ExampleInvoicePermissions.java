package com.association.assofin.permission;

import com.association.assofin.shared.security.permission.PermissionDefinition;

/**
 * Test-only example of a feature's permissions (replaces the former {@code ProductPermissions},
 * which shipped in src/main and seeded real rows). A real feature adds this enum plus a
 * {@code PermissionProvider} bean, and nothing else.
 */
enum ExampleInvoicePermissions implements PermissionDefinition {
    READ(Names.READ),
    APPROVE(Names.APPROVE);

    static final class Names {
        static final String READ = "invoice:read";
        static final String APPROVE = "invoice:approve";

        private Names() {}
    }

    private final String value;

    ExampleInvoicePermissions(String value) {
        this.value = value;
    }

    @Override
    public String value() {
        return value;
    }
}
