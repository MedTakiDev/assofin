package com.association.assofin.permission;

import com.association.assofin.shared.security.permission.PermissionDefinition;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.media.StringSchema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Adds the {@code Permission} schema to the contract (FE-05): an enum of every value in
 * {@link PermissionRegistry}, sorted. Fields marked {@code @PermissionValues} refer to it
 * ({@link PermissionValuesModelConverter}), so the front end's {@code AppPermission} is generated and
 * a new permission reaches it through the contract.
 */
@Configuration
class PermissionOpenApi {

    static final String SCHEMA = "Permission";
    static final String REF = "#/components/schemas/" + SCHEMA;

    @Bean
    OpenApiCustomizer permissionCustomizer(PermissionRegistry registry) {
        return openApi -> {
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }
            StringSchema permission = new StringSchema();
            permission.setDescription("A permission, '<domain>:<action>' (ARC-01).");
            registry.all().stream().map(PermissionDefinition::value).sorted().forEach(permission::addEnumItem);
            openApi.getComponents().addSchemas(SCHEMA, permission);
        };
    }
}
