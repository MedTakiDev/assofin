package com.association.assofin.user.entity;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.role.entity.Role;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class UserTest {

    @Test
    void theEmailIsStoredNormalized() {
        User user = User.builder()
                .email("  John.Doe@Example.ORG ")
                .password("hash")
                .role(role())
                .build();

        assertThat(user.getEmail()).isEqualTo("john.doe@example.org");
        assertThat(user.getUsername()).as("the login identifier").isEqualTo("john.doe@example.org");
    }

    @Test
    void normalizeEmailTrimsAndLowerCases() {
        assertThat(User.normalizeEmail(" A@B.Org")).isEqualTo("a@b.org");
        assertThat(User.normalizeEmail(null)).isNull();
    }

    @Test
    void aNewAccountIsNeverLocked() {
        User user =
                User.builder().email("a@b.org").password("hash").role(role()).build();
        assertThat(user.isAccountNonLocked()).isTrue();
    }

    private static Role role() {
        Role role = Role.named("USER");
        ReflectionTestUtils.setField(role, "id", 1L);
        return role;
    }
}
