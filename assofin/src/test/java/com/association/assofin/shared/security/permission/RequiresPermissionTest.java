package com.association.assofin.shared.security.permission;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.permission.PermissionRegistry;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * ARC-01: every permission an endpoint requires is a registered one. A constant that exists in code
 * but whose enum is not returned by any PermissionProvider would otherwise lock everybody out,
 * ADMIN included, because ADMIN only receives registered permissions.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RequiresPermissionTest {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @Autowired
    private PermissionRegistry permissionRegistry;

    @Test
    void everyRequiredPermissionIsRegistered() {
        Set<String> required = handlerMapping.getHandlerMethods().values().stream()
                .map(RequiresPermissionTest::requiredPermission)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<String> registered = permissionRegistry.all().stream()
                .map(PermissionDefinition::value)
                .collect(Collectors.toSet());

        assertThat(required).isNotEmpty(); // the scan really finds the annotated endpoints
        assertThat(registered).containsAll(required);
    }

    private static String requiredPermission(HandlerMethod handler) {
        RequiresPermission onMethod =
                AnnotatedElementUtils.findMergedAnnotation(handler.getMethod(), RequiresPermission.class);
        RequiresPermission annotation = onMethod != null
                ? onMethod
                : AnnotatedElementUtils.findMergedAnnotation(handler.getBeanType(), RequiresPermission.class);
        return annotation == null ? null : annotation.value();
    }
}
