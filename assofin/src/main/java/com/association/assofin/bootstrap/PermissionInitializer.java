package com.association.assofin.bootstrap;

import com.association.assofin.permission.PermissionRegistry;
import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.repository.PermissionRepository;
import com.association.assofin.shared.security.permission.PermissionDefinition;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Bootstrap step 1 of 3: copies every {@link PermissionDefinition} declared in code
 * ({@link PermissionRegistry}) into the {@code permission} table.
 * <p>
 * Idempotent: only missing rows are inserted, so restarting the application is safe. Two queries
 * whatever the number of permissions: one reads the existing names, one batch inserts the missing.
 * Runs before {@link RoleInitializer}, which needs these rows to grant them to ADMIN.
 * <p>
 * Rows whose permission is no longer declared in code are only logged, never deleted: a grant may
 * still point to them, and deleting a permission is a decision for a Flyway migration (ARC-01).
 */
@Slf4j
@Component
@Order(BootstrapOrder.PERMISSIONS)
@RequiredArgsConstructor
public class PermissionInitializer implements ApplicationRunner {

    private final PermissionRepository permissionRepository;
    private final PermissionRegistry permissionRegistry;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<PermissionDefinition> declared = permissionRegistry.all();
        Set<String> existing = permissionRepository.findAllNames();

        Set<String> declaredNames =
                declared.stream().map(PermissionDefinition::value).collect(Collectors.toSet());

        List<Permission> missing = declaredNames.stream()
                .filter(name -> !existing.contains(name))
                .sorted()
                .map(Permission::named)
                .toList();
        permissionRepository.saveAll(missing);

        log.info("Permission bootstrap: {} declared in code, {} created", declared.size(), missing.size());

        List<String> stale = existing.stream()
                .filter(name -> !declaredNames.contains(name))
                .sorted()
                .toList();
        if (!stale.isEmpty()) {
            log.warn(
                    "Permission bootstrap: {} permission(s) in the database are no longer declared in code"
                            + " and are kept (remove them with a migration if intended): {}",
                    stale.size(),
                    stale);
        }
    }
}
