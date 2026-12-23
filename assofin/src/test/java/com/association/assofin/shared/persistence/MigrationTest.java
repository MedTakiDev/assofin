package com.association.assofin.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.association.assofin.TestcontainersConfiguration;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.configuration.FluentConfiguration;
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

    @Autowired
    private DataSource dataSource;

    /**
     * ARC-01: V2 renames 'role::read' to 'role:read' in place, so a grant made before the upgrade
     * still holds. Run on a separate schema: migrated to V1, filled, then migrated to the latest.
     */
    @Test
    void v2RenamesPermissionsToTheSingleColonFormatAndKeepsTheGrants() {
        String schema = "arc01_v2_check";
        try {
            flyway(schema).target("1").load().migrate();
            jdbc.update("insert into " + schema + ".permission (id, name, created_at) values (1, 'role::read', now())");
            jdbc.update(
                    "insert into " + schema + ".role (id, name, version, created_at) values (1, 'ADMIN', 0, now())");
            jdbc.update("insert into " + schema
                    + ".role_permission (id, role_id, permission_id, created_at) values (1, 1, 1, now())");

            flyway(schema).load().migrate();

            assertThat(jdbc.queryForObject("select name from " + schema + ".permission where id = 1", String.class))
                    .isEqualTo("role:read");
            assertThat(jdbc.queryForObject(
                            "select p.name from " + schema + ".role_permission rp join " + schema
                                    + ".permission p on p.id = rp.permission_id where rp.role_id = 1",
                            String.class))
                    .isEqualTo("role:read");
        } finally {
            jdbc.execute("drop schema if exists " + schema + " cascade");
        }
    }

    /** BUG-10: V3 marks the roles that already exist as ADMIN and USER as system roles, and only those. */
    @Test
    void v3MarksTheExistingSystemRoles() {
        String schema = "bug10_v3_check";
        try {
            flyway(schema).target("2").load().migrate();
            for (String[] role : new String[][] {{"1", "ADMIN"}, {"2", "USER"}, {"3", "EDITOR"}}) {
                jdbc.update(
                        "insert into " + schema + ".role (id, name, version, created_at) values (?, ?, 0, now())",
                        Long.parseLong(role[0]),
                        role[1]);
            }

            flyway(schema).load().migrate();

            assertThat(jdbc.queryForList(
                            "select name from " + schema + ".role where system order by name", String.class))
                    .containsExactly("ADMIN", "USER");
        } finally {
            jdbc.execute("drop schema if exists " + schema + " cascade");
        }
    }

    private FluentConfiguration flyway(String schema) {
        return Flyway.configure()
                .dataSource(dataSource)
                .schemas(schema)
                .defaultSchema(schema)
                .locations("classpath:db/migration");
    }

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
