package com.association.assofin.shared.security.jwt;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.shared.security.AuthenticatedUser;
import com.association.assofin.shared.security.cookie.AuthCookieProperties;
import jakarta.servlet.http.Cookie;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * BUG-04: the filter no longer turns every failure into "anonymous". Here the user lookup fails as if
 * the database were down.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class JwtFilterFailureTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private AuthCookieProperties authCookieProperties;

    @MockitoBean
    private UserDetailsService userDetailsService;

    private Cookie token;

    @BeforeEach
    void aValidToken() {
        var someone = new AuthenticatedUser(1L, "someone@example.org", null, null, "x", true, false, Set.of());
        token = new Cookie(authCookieProperties.name(), jwtService.generateToken(someone));
        when(userDetailsService.loadUserByUsername(anyString()))
                .thenThrow(new DataAccessResourceFailureException("connection refused"));
    }

    /** Before: caught by catch (Exception), cookie cleared, 401, nothing logged. Now it reaches the container: a 5xx. */
    @Test
    void aDatabaseOutageIsNotDisguisedAsA401() {
        assertThatThrownBy(() -> mockMvc.perform(get("/roles").cookie(token)))
                .isInstanceOf(DataAccessResourceFailureException.class); // not swallowed: no 401, no cleared cookie
    }

    @Test
    void publicEndpointsSkipTheFilter() throws Exception {
        mockMvc.perform(post("/auth/logout").with(csrf()).cookie(token)).andExpect(status().isOk());

        verifyNoInteractions(userDetailsService);
    }
}
