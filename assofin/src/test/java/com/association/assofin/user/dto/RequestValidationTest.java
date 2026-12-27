package com.association.assofin.user.dto;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.auth.dto.request.AuthenticationRequestDTO;
import com.association.assofin.user.dto.request.CreateUserRequestDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** One password policy where a password is set; none where it is only checked (login). */
class RequestValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void open() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void close() {
        factory.close();
    }

    @Test
    void creatingAUserAppliesThePasswordPolicy() {
        assertThat(fieldsInError(newUser("short-pass"))).containsExactly("password");
        assertThat(fieldsInError(newUser("x".repeat(73)))).containsExactly("password");
        assertThat(fieldsInError(newUser("a-long-enough-password"))).isEmpty();
    }

    @Test
    void creatingAUserRejectsBlankNames() {
        var request = new CreateUserRequestDTO(" ", "", "a@b.org", "a-long-enough-password", 1L, true);
        assertThat(fieldsInError(request)).containsExactlyInAnyOrder("firstname", "lastname");
    }

    @Test
    void creatingAUserAcceptsAnEmailPastedWithSpacesAround() {
        var request =
                new CreateUserRequestDTO("Jane", "Doe", "  jane@example.org\t", "a-long-enough-password", 1L, true);
        assertThat(request.email()).isEqualTo("jane@example.org");
        assertThat(fieldsInError(request)).isEmpty();
    }

    @Test
    void loginOnlyRequiresBothFields() {
        assertThat(validator.validate(new AuthenticationRequestDTO("not-an-email", "short")))
                .as("no format or length rule at login")
                .isEmpty();
        assertThat(validator.validate(new AuthenticationRequestDTO(" ", ""))).hasSize(2);
    }

    private static CreateUserRequestDTO newUser(String password) {
        return new CreateUserRequestDTO("Jane", "Doe", "jane@example.org", password, 1L, true);
    }

    private static <T> Set<String> fieldsInError(T request) {
        Set<ConstraintViolation<T>> violations = validator.validate(request);
        return violations.stream()
                .map(violation -> violation.getPropertyPath().toString())
                .collect(java.util.stream.Collectors.toSet());
    }
}
