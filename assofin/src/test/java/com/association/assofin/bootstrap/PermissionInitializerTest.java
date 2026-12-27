package com.association.assofin.bootstrap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.association.assofin.permission.PermissionRegistry;
import com.association.assofin.permission.entity.Permission;
import com.association.assofin.permission.repository.PermissionRepository;
import com.association.assofin.role.permissions.RolePermissions;
import com.association.assofin.shared.security.permission.PermissionDefinition;
import com.association.assofin.user.permissions.UserPermissions;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.DefaultApplicationArguments;

/** The permission sync reads once and writes once, whatever the number of permissions. */
class PermissionInitializerTest {

    private final PermissionRepository repository = mock(PermissionRepository.class);
    private final PermissionRegistry registry = new PermissionRegistry(
            List.of(() -> List.of(RolePermissions.values()), () -> List.of(UserPermissions.values())));
    private final PermissionInitializer initializer = new PermissionInitializer(repository, registry);

    @Test
    void insertsOnlyTheMissingPermissionsInOneBatch() {
        List<String> declared = declaredNames();
        Set<String> existing = new HashSet<>(declared.subList(1, declared.size())); // the first one is missing
        when(repository.findAllNames()).thenReturn(existing);

        initializer.run(new DefaultApplicationArguments());

        assertThat(savedNames()).containsExactly(declared.getFirst());
    }

    @Test
    void savesNothingNewWhenEverythingExists() {
        when(repository.findAllNames()).thenReturn(new HashSet<>(declaredNames()));

        initializer.run(new DefaultApplicationArguments());

        assertThat(savedNames()).isEmpty();
    }

    @Test
    void onAnEmptyDatabaseEveryDeclaredPermissionIsSavedOnce() {
        when(repository.findAllNames()).thenReturn(Set.of());

        initializer.run(new DefaultApplicationArguments());

        assertThat(savedNames()).containsExactlyInAnyOrderElementsOf(Set.copyOf(declaredNames()));
    }

    /** ARC-01: a row no longer declared in code is kept (a grant may point to it), only logged. */
    @Test
    void aPermissionRemovedFromCodeIsKeptNotDeleted() {
        Set<String> existing = new HashSet<>(declaredNames());
        existing.add("product:read");
        when(repository.findAllNames()).thenReturn(existing);

        initializer.run(new DefaultApplicationArguments());

        assertThat(savedNames()).isEmpty(); // and verifyNoMoreInteractions: no delete was called
    }

    /** Captures the single saveAll call; fails if anything else (a per-row check or save) was called. */
    @SuppressWarnings("unchecked")
    private List<String> savedNames() {
        ArgumentCaptor<List<Permission>> captor = ArgumentCaptor.forClass(List.class);
        verify(repository).findAllNames();
        verify(repository).saveAll(captor.capture());
        verifyNoMoreInteractions(repository);
        return captor.getValue().stream().map(Permission::getName).collect(Collectors.toList());
    }

    private List<String> declaredNames() {
        return registry.all().stream().map(PermissionDefinition::value).toList();
    }
}
