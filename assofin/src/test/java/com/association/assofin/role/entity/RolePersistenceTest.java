package com.association.assofin.role.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.role.repository.RoleRepository;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.ActiveProfiles;

/**
 * Database rules of the entity model (PER-02), on a real PostgreSQL (Testcontainers). The test is
 * not transactional on purpose: every repository call commits, and the entities it returns are
 * detached, like in two separate HTTP requests.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class RolePersistenceTest {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void aStaleCopyOfARoleCannotOverwriteANewerOne() {
        String name = "LOCK_TEST_" + UUID.randomUUID();
        Long id = roleRepository.save(Role.named(name)).getId();

        Role firstRequest = roleRepository.findById(id).orElseThrow();
        Role secondRequest = roleRepository.findById(id).orElseThrow();

        firstRequest.rename(name + "_A");
        roleRepository.save(firstRequest);

        secondRequest.rename(name + "_B"); // based on the version before the first save
        assertThatThrownBy(() -> roleRepository.save(secondRequest))
                .isInstanceOf(ObjectOptimisticLockingFailureException.class);
        assertThat(roleRepository.findById(id).orElseThrow().getName()).isEqualTo(name + "_A");
    }

    @Test
    void theDatabaseRejectsTheSameGrantTwice() {
        Long adminId = jdbc.queryForObject("select id from role where name = 'ADMIN'", Long.class);
        Long permissionId = jdbc.queryForObject(
                "select permission_id from role_permission where role_id = ? limit 1", Long.class, adminId);

        assertThatThrownBy(() -> jdbc.update(
                        "insert into role_permission (id, role_id, permission_id, created_date)"
                                + " values (nextval('role_permission_seq'), ?, ?, current_date)",
                        adminId,
                        permissionId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_role_permission_role_permission");
    }

    /** These names are fixed in the Flyway baseline (PER-01), so they must not change silently. */
    @Test
    void everyTableUsesItsOwnNamedSequence() {
        List<String> sequences =
                jdbc.queryForList("select sequence_name from information_schema.sequences", String.class);
        assertThat(sequences).contains("role_seq", "permission_seq", "role_permission_seq", "users_seq");

        List<String> identityColumns = jdbc.queryForList(
                "select table_name from information_schema.columns where is_identity = 'YES'"
                        + " and table_name in ('role', 'permission', 'role_permission', 'users')",
                String.class);
        assertThat(identityColumns).as("no IDENTITY column left").isEmpty();
    }
}
