package com.association.assofin.role.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.association.assofin.TestcontainersConfiguration;
import com.jayway.jsonpath.JsonPath;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/**
 * BUG-09: GET /roles paging. Other tests may add roles to the shared database, so these assertions
 * never rely on an exact number of roles.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
@WithMockUser(authorities = "role:read")
class RolePagingTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void withoutParametersReturnsTheFirstPageOf20() throws Exception {
        mockMvc.perform(get("/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").isNumber())
                .andExpect(jsonPath("$.totalPages").isNumber())
                .andExpect(jsonPath("$.content[*].name").value(hasItem("ADMIN")));
    }

    @Test
    void sizeAndPageAreApplied() throws Exception {
        mockMvc.perform(get("/roles").param("size", "1").param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.content.length()").value(1))
                // ADMIN and USER at least: two pages of one
                .andExpect(jsonPath("$.totalPages").value(greaterThanOrEqualTo(2)));
    }

    @Test
    void sortsByNameDescending() throws Exception {
        String body = mockMvc.perform(get("/roles").param("sort", "name").param("direction", "desc"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<String> names = JsonPath.read(body, "$.content[*].name");
        assertThat(names).hasSizeGreaterThanOrEqualTo(2).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test
    void theDefaultOrderIsById() throws Exception {
        String body = mockMvc.perform(get("/roles"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<Integer> ids = JsonPath.read(body, "$.content[*].id");
        assertThat(ids).isSorted();
    }

    @ParameterizedTest(name = "{0}={1} -> 400 on {0}")
    @CsvSource({
        "size, 500", // over the maximum: refused, not silently capped
        "size, 0",
        "page, -1",
        "sort, password", // not whitelisted
        "direction, sideways",
        "page, abc" // not even a number
    })
    void anInvalidParameterIsA400NamingTheParameter(String name, String value) throws Exception {
        mockMvc.perform(get("/roles").param(name, value))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value(name))
                // never Spring's conversion message, which names Java types
                .andExpect(jsonPath("$.errors[*].message").value(not(hasItem(containsString("java.")))));
    }
}
