package com.association.assofin.bootstrap;

import com.association.assofin.permission.PermissionRegistry;
import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.entity.PermissionDefinition;
import com.association.assofin.permission.repository.PermissionRepository;
import java.util.List;
import java.util.Set;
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

        List<Permission> missing = declared.stream()
                .map(PermissionDefinition::value)
                .distinct()
                .filter(name -> !existing.contains(name))
                .map(Permission::named)
                .toList();
        permissionRepository.saveAll(missing);

        log.info("Permission bootstrap: {} declared in code, {} created", declared.size(), missing.size());
    }
}
