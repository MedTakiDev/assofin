package com.association.assofin.role.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.permission.entity.Permission;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * Entity rules without a database (PER-02). "Saved" entities are simulated by setting the id the way
 * Hibernate does, through the field.
 */
class RoleTest {

    private static Permission saved(Permission permission, long id) {
        ReflectionTestUtils.setField(permission, "id", id);
        return permission;
    }

    private static Role saved(Role role, long id) {
        ReflectionTestUtils.setField(role, "id", id);
        return role;
    }

    private static Set<String> grantedNames(Role role) {
        return role.getRolePermissions().stream()
                .map(rolePermission -> rolePermission.getPermission().getName())
                .collect(Collectors.toSet());
    }

    @Nested
    class Equality {

        @Test
        void permissionsAreEqualByNameBeforeAndAfterBeingSaved() {
            Permission unsaved = Permission.named("role::read");
            Permission loaded = saved(Permission.named("role::read"), 7L);

            assertThat(unsaved).isEqualTo(loaded).hasSameHashCodeAs(loaded);
            assertThat(unsaved).isNotEqualTo(Permission.named("role::create"));
        }

        @Test
        void aPermissionStaysInAHashSetAfterItIsSaved() {
            Permission permission = Permission.named("role::read");
            Set<Permission> set = new HashSet<>(Set.of(permission));

            saved(permission, 7L);

            assertThat(set).contains(permission); // the old id-based hashCode lost it here
        }

        @Test
        void aRoleStaysInAHashSetAfterItIsSaved() {
            Role role = Role.named("EDITOR");
            Set<Role> set = new HashSet<>(Set.of(role));

            saved(role, 3L);

            assertThat(set).contains(role);
        }

        @Test
        void rolesAreEqualOnlyWhenSavedWithTheSameId() {
            assertThat(Role.named("EDITOR")).as("two unsaved roles").isNotEqualTo(Role.named("EDITOR"));
            assertThat(saved(Role.named("EDITOR"), 3L)).isEqualTo(saved(Role.named("RENAMED"), 3L));
            assertThat(saved(Role.named("EDITOR"), 3L)).isNotEqualTo(saved(Role.named("EDITOR"), 4L));
        }

        @Test
        void aRoleIsEqualToItself() {
            Role role = Role.named("EDITOR");
            assertThat(role).isEqualTo(role);
        }
    }

    @Nested
    class Construction {

        @Test
        void aPermissionNeedsAName() {
            assertThatThrownBy(() -> Permission.named(null)).isInstanceOf(NullPointerException.class);
        }

        @Test
        void aRoleNeedsAName() {
            assertThatThrownBy(() -> Role.named(null)).isInstanceOf(NullPointerException.class);
        }

        @Test
        void grantsCannotBeChangedFromOutside() {
            Role role = Role.named("EDITOR");
            role.grantPermissions(List.of(Permission.named("role::read")));

            assertThatThrownBy(() -> role.getRolePermissions().clear())
                    .isInstanceOf(UnsupportedOperationException.class);
        }
    }

    @Nested
    class ReplacePermissions {

        @Test
        void grantsUnsavedPermissions() {
            Role role = Role.named("EDITOR");

            role.replacePermissions(Set.of(Permission.named("role::read"), Permission.named("role::update")));

            assertThat(grantedNames(role)).containsExactlyInAnyOrder("role::read", "role::update");
        }

        @Test
        void keepsUnchangedGrantsAndOnlyTouchesTheDifference() {
            Permission read = saved(Permission.named("role::read"), 1L);
            Permission update = saved(Permission.named("role::update"), 2L);
            Role role = saved(Role.named("EDITOR"), 3L);
            role.replacePermissions(Set.of(read, update));
            RolePermission keptGrant = role.getRolePermissions().stream()
                    .filter(rolePermission -> rolePermission.getPermission().equals(read))
                    .findFirst()
                    .orElseThrow();

            // Same names, other instances (as loaded by a later request)
            role.replacePermissions(
                    Set.of(saved(Permission.named("role::read"), 1L), saved(Permission.named("role::delete"), 4L)));

            assertThat(grantedNames(role)).containsExactlyInAnyOrder("role::read", "role::delete");
            assertThat(role.getRolePermissions())
                    .as("the existing grant is reused")
                    .anyMatch(rp -> rp == keptGrant);
        }

        @Test
        void anEmptyTargetRemovesEveryGrant() {
            Role role = Role.named("EDITOR");
            role.replacePermissions(Set.of(Permission.named("role::read")));

            role.replacePermissions(Set.of());

            assertThat(role.getRolePermissions()).isEmpty();
        }
    }

    @Nested
    class GrantPermissions {

        @Test
        void addsOnlyMissingPermissionsAndNeverRemovesOne() {
            Role role = Role.named("ADMIN");
            role.grantPermissions(List.of(Permission.named("role::read"), Permission.named("custom::grant")));

            int added = role.grantPermissions(
                    List.of(saved(Permission.named("role::read"), 1L), saved(Permission.named("user::create"), 2L)));

            assertThat(added).isEqualTo(1);
            assertThat(grantedNames(role)).containsExactlyInAnyOrder("role::read", "custom::grant", "user::create");
        }

        @Test
        void theSamePermissionTwiceInOneCallIsGrantedOnce() {
            Role role = Role.named("ADMIN");

            int added = role.grantPermissions(List.of(Permission.named("role::read"), Permission.named("role::read")));

            assertThat(added).isEqualTo(1);
        }
    }
}
