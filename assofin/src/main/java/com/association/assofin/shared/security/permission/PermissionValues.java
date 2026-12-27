package com.association.assofin.shared.security.permission;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a record component holding permission values (FE-05). The API contract then types its items
 * as the {@code Permission} enum, every permission of the registry, so the front end gets a typed
 * union instead of {@code string[]}. Explicit on purpose: nothing is guessed from a field's name.
 *
 * <pre>public record RoleResponseDTO(..., @PermissionValues Set&lt;String&gt; permissions) {}</pre>
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.RECORD_COMPONENT)
public @interface PermissionValues {}
