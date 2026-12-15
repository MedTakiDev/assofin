package com.association.assofin.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.TestcontainersConfiguration;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * The Flyway migrations on a fresh PostgreSQL. That the application starts at all already proves
 * that Hibernate accepts the schema ({@code ddl-auto: validate}); these tests check the rules that
 * live only in the SQL.
 */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class MigrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void everyMigrationIsAppliedSuccessfully() {
        List<Map<String, Object>> history =
                jdbc.queryForList("select version, success from flyway_schema_history where version is not null");

        assertThat(history)
                .isNotEmpty()
                .allSatisfy(row -> assertThat(row.get("success")).isEqualTo(true));
        assertThat(history).extracting(row -> row.get("version")).contains("1");
    }

    @Test
    void theDatabaseRefusesAnEmailThatIsNotNormalized() {
        Long roleId = jdbc.queryForObject("select id from role where name = 'USER'", Long.class);

        assertThatThrownBy(() -> jdbc.update(
                        "insert into users (id, email, password, enabled, account_locked, role_id, version,"
                                + " created_at) values (nextval('users_seq'), 'Mixed.Case@Example.org', 'x',"
                                + " true, false, ?, 0, now())",
                        roleId))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("ck_users_email_normalized");
    }

    @Test
    void aRoleStillAssignedToAUserCannotBeDeleted() {
        assertThatThrownBy(() -> jdbc.update("delete from role where name = 'ADMIN'"))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("fk_users_role");
    }

    @Test
    void deletingARoleDeletesItsGrants() {
        Long roleId = jdbc.queryForObject(
                "insert into role (id, name, version, created_at)"
                        + " values (nextval('role_seq'), 'MIGRATION_TEST', 0, now()) returning id",
                Long.class);
        jdbc.update(
                "insert into role_permission (id, role_id, permission_id, created_at)"
                        + " select nextval('role_permission_seq'), ?, id, now() from permission",
                roleId);

        jdbc.update("delete from role where id = ?", roleId);

        Integer grants =
                jdbc.queryForObject("select count(*) from role_permission where role_id = ?", Integer.class, roleId);
        assertThat(grants).isZero();
    }
}
