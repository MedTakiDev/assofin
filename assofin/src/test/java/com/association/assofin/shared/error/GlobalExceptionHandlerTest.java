package com.association.assofin.shared.error;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mail.MailSendException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Contract test for the API error format: status, catalog code and body of every kind of
 * failure, and proof that no internal detail (SQL, SMTP, parser, exception text) reaches the client.
 *
 * <p>{@link ThrowingController} is a test-only controller that throws each exception type on demand.
 * It is registered with {@code @Import}: Spring Boot's TestTypeExcludeFilter deliberately keeps
 * classes nested in test classes out of component scanning.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, GlobalExceptionHandlerTest.ThrowingController.class})
@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

    private static final String SECRET = "SECRET-DETAIL";

    @Autowired
    private MockMvc mockMvc;

    // ---------------------------------------------------------------------------------
    // The format itself (ERR-01): RFC 9457 Problem Details everywhere
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser
    void everyErrorIsAProblemDetailWithCodeTimestampAndInstance() throws Exception {
        mockMvc.perform(get("/test-errors/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("about:blank"))
                .andExpect(jsonPath("$.title").value(BusinessErrorCodes.ENTITY_NOT_FOUND.getDescription()))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Role with id 5 not found"))
                .andExpect(jsonPath("$.instance").value("/test-errors/not-found"))
                .andExpect(jsonPath("$.code").value("ENTITY_NOT_FOUND"))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T.+Z")))
                .andExpect(jsonPath("$.errorId").doesNotExist())
                .andExpect(jsonPath("$.errors").doesNotExist())
                // the old ExceptionResponse fields are gone
                .andExpect(jsonPath("$.businessCode").doesNotExist())
                .andExpect(jsonPath("$.exceptionDec").doesNotExist());
    }

    @Test
    @WithMockUser
    void frameworkErrorsUseTheSameFormat() throws Exception {
        mockMvc.perform(get("/test-errors/body"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.code").value("HTTP_METHOD_NOT_ALLOWED"))
                .andExpect(jsonPath("$.instance").value("/test-errors/body"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @WithMockUser
    void validationErrorsAreAListOfFieldAndMessage() throws Exception {
        mockMvc.perform(post("/test-errors/body")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"email\": \"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[*].field").value(containsInAnyOrder("name", "email")))
                .andExpect(jsonPath("$.errors[0].message").isString());
    }

    // ---------------------------------------------------------------------------------
    // Catch-all and infrastructure errors
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser
    void unexpectedExceptionReturnsGeneric500WithErrorIdThatIsLogged(CapturedOutput output) throws Exception {
        MvcResult result = mockMvc.perform(get("/test-errors/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.SERVER_ERROR.name()))
                .andExpect(content().string(not(containsString(SECRET))))
                .andReturn();

        String errorId = JsonPath.read(result.getResponse().getContentAsString(), "$.errorId");
        assertThatCode(() -> UUID.fromString(errorId)).doesNotThrowAnyException();
        assertThat(output).contains("Unhandled exception [errorId=" + errorId + "]");
    }

    @Test
    @WithMockUser
    void mailFailureReturns503WithoutSmtpDetails() throws Exception {
        mockMvc.perform(get("/test-errors/mail"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.MAIL_SERVICE_UNAVAILABLE.name()))
                .andExpect(jsonPath("$.errorId").exists())
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    @WithMockUser
    void dataIntegrityViolationReturns409WithoutDatabaseDetails() throws Exception {
        mockMvc.perform(get("/test-errors/data-integrity"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.DATA_CONFLICT.name()))
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    @WithMockUser
    void staleUpdateReturns409WithoutEntityDetails() throws Exception {
        mockMvc.perform(get("/test-errors/optimistic-lock"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.CONCURRENT_MODIFICATION.name()))
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    @WithMockUser
    void springMailFailureReturns503WithoutSmtpDetails() throws Exception {
        mockMvc.perform(get("/test-errors/spring-mail"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.MAIL_SERVICE_UNAVAILABLE.name()))
                .andExpect(content().string(not(containsString(SECRET))));
    }

    // ---------------------------------------------------------------------------------
    // Business exceptions (BUG-11)
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser
    void businessExceptionsTakeStatusAndCodeFromTheCatalog() throws Exception {
        mockMvc.perform(get("/test-errors/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_NOT_FOUND.name()))
                .andExpect(jsonPath("$.detail").value("Role with id 5 not found"));

        mockMvc.perform(get("/test-errors/already-exists"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_ALREADY_EXISTS.name()))
                .andExpect(jsonPath("$.detail").value("Role with name ADMIN already exists"));
    }

    /** Hibernate throws these with messages naming entity classes and ids: never returned. */
    @Test
    @WithMockUser
    void jpaExceptionsReturnTheCatalogTextOnly() throws Exception {
        mockMvc.perform(get("/test-errors/jpa-not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_NOT_FOUND.name()))
                .andExpect(content().string(not(containsString(SECRET))));

        mockMvc.perform(get("/test-errors/jpa-exists"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENTITY_ALREADY_EXISTS.name()))
                .andExpect(content().string(not(containsString(SECRET))));
    }

    // ---------------------------------------------------------------------------------
    // Spring MVC framework exceptions
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser
    void unknownUrlReturns404() throws Exception {
        mockMvc.perform(get("/test-errors/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ENDPOINT_NOT_FOUND.name()));
    }

    @Test
    void unknownUrlForAnonymousUserReturns401SoUrlsAreNotDisclosed() throws Exception {
        mockMvc.perform(get("/test-errors/does-not-exist")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser
    void wrongHttpMethodReturns405WithAllowHeader() throws Exception {
        mockMvc.perform(get("/test-errors/body"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string(HttpHeaders.ALLOW, containsString("POST")))
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.HTTP_METHOD_NOT_ALLOWED.name()));
    }

    @Test
    @WithMockUser
    void malformedJsonReturns400WithoutParserDetails() throws Exception {
        mockMvc.perform(post("/test-errors/body")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.MALFORMED_REQUEST.name()))
                .andExpect(content().string(not(containsString("JSON parse error"))))
                .andExpect(content().string(not(containsString("Source:"))));
    }

    @Test
    @WithMockUser
    void unsupportedContentTypeReturns415() throws Exception {
        mockMvc.perform(post("/test-errors/body")
                        .with(csrf())
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("hello"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.MEDIA_TYPE_NOT_SUPPORTED.name()));
    }

    @Test
    @WithMockUser
    void typeMismatchReturns400() throws Exception {
        mockMvc.perform(get("/test-errors/number/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.MALFORMED_REQUEST.name()));
    }

    // ---------------------------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser
    void invalidBodyReturns400WithFieldErrorsAndNeverTheRejectedValue() throws Exception {
        mockMvc.perform(post("/test-errors/body")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\", \"email\": \"" + SECRET + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.VALIDATION_FAILED.name()))
                .andExpect(jsonPath("$.errors[?(@.field == 'name')]").isNotEmpty())
                .andExpect(jsonPath("$.errors[?(@.field == 'email')]").isNotEmpty())
                .andExpect(content().string(not(containsString(SECRET))));
    }

    @Test
    @WithMockUser
    void invalidRequestParamReturns400WithParameterName() throws Exception {
        mockMvc.perform(get("/test-errors/param").param("page", "0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.VALIDATION_FAILED.name()))
                .andExpect(jsonPath("$.errors[?(@.field == 'page')]").isNotEmpty());
    }

    @Test
    @WithMockUser
    void constraintViolationReturns400WithFieldErrors() throws Exception {
        mockMvc.perform(get("/test-errors/constraint"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.VALIDATION_FAILED.name()))
                .andExpect(jsonPath("$.errors[?(@.field == 'email')]").isNotEmpty());
    }

    // ---------------------------------------------------------------------------------
    // Security
    // ---------------------------------------------------------------------------------

    @Test
    @WithMockUser // authenticated, but without role:read
    void missingPermissionReturns403FromAccessDeniedHandler() throws Exception {
        mockMvc.perform(get("/roles"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.instance").value("/roles"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.ACCESS_DENIED.name()));
    }

    @Test
    void anonymousUserReturns401FromEntryPoint() throws Exception {
        mockMvc.perform(get("/roles"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.title").value(BusinessErrorCodes.AUTHENTICATION_REQUIRED.getDescription()))
                .andExpect(jsonPath("$.instance").value("/roles"))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.code").value(BusinessErrorCodes.AUTHENTICATION_REQUIRED.name()));
    }

    @Test
    @WithMockUser
    void lockedDisabledAndWrongPasswordGiveIdenticalResponses() throws Exception {
        String badCredentials = bodyOf("/test-errors/bad-credentials");
        assertThat(bodyOf("/test-errors/locked")).isEqualTo(badCredentials);
        assertThat(bodyOf("/test-errors/disabled")).isEqualTo(badCredentials);
        assertThat(badCredentials).contains("\"code\":\"" + BusinessErrorCodes.BAD_CREDENTIALS.name() + "\"");
    }

    /** The body without the parts that differ per request (time and path), so bodies can be compared. */
    private String bodyOf(String url) throws Exception {
        return mockMvc.perform(get(url))
                .andExpect(status().isUnauthorized())
                .andReturn()
                .getResponse()
                .getContentAsString()
                // Each response has its own time and request id (LOG-01).
                .replaceAll("\"(timestamp|requestId)\":\"[^\"]*\"", "")
                .replaceAll("\"instance\":\"[^\"]*\"", "");
    }

    // ---------------------------------------------------------------------------------
    // Test-only controller
    // ---------------------------------------------------------------------------------

    record Payload(@NotBlank String name, @Email String email) {}

    @RestController
    @RequestMapping("/test-errors")
    static class ThrowingController {

        private final Validator validator;

        ThrowingController(Validator validator) {
            this.validator = validator;
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException(SECRET + ": select * from users where email = ?");
        }

        @GetMapping("/mail")
        void mail() throws MessagingException {
            throw new MessagingException(SECRET + ": 535 Authentication failed for smtp.internal.local");
        }

        @GetMapping("/spring-mail")
        void springMail() {
            throw new MailSendException(SECRET + ": 535 Authentication failed for smtp.internal.local");
        }

        @GetMapping("/not-found")
        void notFound() {
            throw new ResourceNotFoundException("Role with id 5 not found");
        }

        @GetMapping("/already-exists")
        void alreadyExists() {
            throw new ResourceAlreadyExistsException("Role with name ADMIN already exists");
        }

        @GetMapping("/jpa-not-found")
        void jpaNotFound() {
            throw new EntityNotFoundException(
                    SECRET + ": Unable to find com.association.assofin.role.entity.Role with id 5");
        }

        @GetMapping("/jpa-exists")
        void jpaExists() {
            throw new EntityExistsException(SECRET + ": detached entity passed to persist");
        }

        @GetMapping("/data-integrity")
        void dataIntegrity() {
            throw new DataIntegrityViolationException(SECRET + ": duplicate key violates constraint uk_user_email");
        }

        @GetMapping("/optimistic-lock")
        void optimisticLock() {
            throw new ObjectOptimisticLockingFailureException(SECRET + "Role", 42L);
        }

        @PostMapping("/body")
        void body(@Valid @RequestBody Payload payload) {}

        @GetMapping("/number/{id}")
        void number(@PathVariable Long id) {}

        @GetMapping("/param")
        void param(@RequestParam @Min(1) int page) {}

        @GetMapping("/constraint")
        void constraint() {
            throw new ConstraintViolationException(validator.validate(new Payload("name", "not-an-email")));
        }

        @GetMapping("/bad-credentials")
        void badCredentials() {
            throw new BadCredentialsException("Bad credentials");
        }

        @GetMapping("/locked")
        void locked() {
            throw new LockedException("User account is locked");
        }

        @GetMapping("/disabled")
        void disabled() {
            throw new DisabledException("User is disabled");
        }
    }
}
