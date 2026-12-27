package com.association.assofin.user.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/** The {@code users} table on a real PostgreSQL. These names are fixed in the Flyway baseline (PER-01). */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class UserPersistenceTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void theLdapLeftoversAreGone() {
        List<String> columns = jdbc.queryForList(
                "select column_name from information_schema.columns where table_name = 'users'", String.class);

        assertThat(columns).contains("email", "password", "firstname", "lastname");
        assertThat(columns).doesNotContain("username", "domain_name", "birth_date");
    }

    @Test
    void theEmailIsRequiredAndUnique() {
        String nullable = jdbc.queryForObject(
                "select is_nullable from information_schema.columns where table_name = 'users'"
                        + " and column_name = 'email'",
                String.class);
        assertThat(nullable).isEqualTo("NO");

        Integer constraints = jdbc.queryForObject(
                "select count(*) from information_schema.table_constraints where table_name = 'users'"
                        + " and constraint_type = 'UNIQUE' and constraint_name = 'uk_users_email'",
                Integer.class);
        assertThat(constraints).isEqualTo(1);
    }
}
