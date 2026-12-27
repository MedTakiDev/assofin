package com.association.assofin.shared.security.permission;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.security.access.prepost.PreAuthorize;

/**
 * Allows the method only to users holding the given permission:
 * {@code @RequiresPermission(RolePermissions.Names.READ)}.
 *
 * <p>A meta-annotation for {@code @PreAuthorize("hasAuthority('...')")}: Spring Security fills
 * {@code {value}} in, thanks to the {@code AnnotationTemplateExpressionDefaults} bean in
 * SecurityConfig. The value must be a compile-time constant, so a typo is a compile error, and no
 * method has to be written per permission (the former {@code PermissionExpressions} bean).
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@PreAuthorize("hasAuthority('{value}')")
public @interface RequiresPermission {

    /** A {@code Names} constant of a feature's permission enum, e.g. {@code RolePermissions.Names.READ}. */
    String value();
}
