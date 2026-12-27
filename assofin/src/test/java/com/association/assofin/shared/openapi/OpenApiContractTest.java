package com.association.assofin.shared.openapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.association.assofin.TestcontainersConfiguration;
import com.association.assofin.permission.PermissionRegistry;
import com.association.assofin.shared.security.permission.PermissionDefinition;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * The API contract, committed at {@code docs/api/openapi.json} (FE-05). Any change to an endpoint
 * or a DTO changes this file, so it shows in the pull request, and the front end regenerates its
 * types from it ({@code npm run generate:api}); front-end CI checks they match.
 *
 * <p>When the change is intended, update the snapshot:
 *
 * <pre>./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update</pre>
 *
 * <p>The path comes from the {@code openapi.contract} Maven property (pom.xml). The file is
 * normalized so it only changes with the API: keys sorted, no server URL (it depends on where the
 * API runs), and the version replaced by {@value #VERSION_PLACEHOLDER} (it changes with every
 * release, and OpenAPI requires one).
 */
@SpringBootTest(properties = "application.security.expose-api-docs=true")
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class OpenApiContractTest {

    static final String VERSION_PLACEHOLDER = "0.0.0";
    private static final Path ACTUAL = Path.of("target", "openapi.json");
    private static final ObjectMapper JSON = JsonMapper.builder().build();
    private static final Set<String> METHODS = Set.of("get", "put", "post", "delete", "patch", "head", "options");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PermissionRegistry permissionRegistry;

    @Test
    void theContractMatchesTheCommittedSnapshot() throws Exception {
        Path snapshot = snapshot();
        String actual = liveDocument();

        if (System.getProperty("openapi.update") != null) {
            Files.createDirectories(snapshot.getParent());
            Files.writeString(snapshot, actual);
            return;
        }
        Files.createDirectories(ACTUAL.getParent());
        Files.writeString(ACTUAL, actual);
        assertThat(Files.exists(snapshot))
                .as(
                        "No contract snapshot at %s. Create it: ./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update",
                        snapshot)
                .isTrue();
        assertThat(actual).as("""
                        The API contract changed. If that's intended:
                          1. ./mvnw test -Dtest=OpenApiContractTest -Dopenapi.update   (updates %s)
                          2. cd ../assofin-frontend && npm run generate:api            (updates the TypeScript types)
                          3. commit both. Compare: diff %s %s""", snapshot, snapshot, ACTUAL).isEqualTo(Files.readString(snapshot));
    }

    /** OpenAPI requires info.title and info.version: the normalization keeps the document valid. */
    @Test
    void theNormalizedDocumentKeepsTheRequiredInfo() throws Exception {
        Map<String, Object> info = map(document().get("info"));
        assertThat(info).containsEntry("version", VERSION_PLACEHOLDER).containsKey("title");
        assertThat(document()).doesNotContainKey("servers");
    }

    /** Exactly the registry's permissions: none missing, none invented. */
    @Test
    void thePermissionEnumIsTheRegistry() throws Exception {
        List<String> registered = permissionRegistry.all().stream()
                .map(PermissionDefinition::value)
                .sorted()
                .toList();
        assertThat(list(map(schemas().get("Permission")).get("enum"))).isEqualTo(registered);
    }

    /**
     * Every operation documents exactly one success status. With the handlers' @ResponseStatus
     * (ArchitectureTest makes the others declare @ApiResponse), it is the status they really send.
     */
    @Test
    void everyOperationDocumentsOneSuccessStatus() throws Exception {
        map(document().get("paths"))
                .forEach((path, item) -> map(item).forEach((method, operation) -> {
                    if (!METHODS.contains(method)) {
                        return;
                    }
                    List<String> success = map(map(operation).get("responses")).keySet().stream()
                            .filter(status -> status.startsWith("2"))
                            .toList();
                    assertThat(success).as("%s %s", method.toUpperCase(), path).hasSize(1);
                }));
    }

    /**
     * The schema names are the public contract, chosen with @Schema(name = ...): no DTO class name
     * leaks into it, so renaming a class doesn't break the front end. Generic wrappers keep the name
     * springdoc composes (PageResponse + Role = PageResponseRole): a @Schema name on them would drop
     * the type argument and make every page type collide.
     */
    @Test
    void noJavaClassNameLeaksIntoTheContract() throws Exception {
        assertThat(schemas().keySet()).noneMatch(name -> name.endsWith("DTO") || name.endsWith("Dto"));
    }

    /** What the front end relies on most: required fields and nullable ones, read from the records. */
    @Test
    void recordsSayWhatIsRequiredAndWhatMayBeNull() throws Exception {
        Map<String, Object> profile = map(schemas().get("UserProfile"));
        assertThat(list(profile.get("required"))).containsExactlyInAnyOrder("id", "email", "role");
        Map<String, Object> firstname = map(map(profile.get("properties")).get("firstname"));
        assertThat(list(firstname.get("type"))).containsExactlyInAnyOrder("string", "null");

        // PATCH: a missing field is left unchanged, so nothing is required.
        assertThat(map(schemas().get("UpdateRoleRequest"))).doesNotContainKey("required");
    }

    private static Path snapshot() {
        String path = System.getProperty("openapi.contract");
        assertThat(path)
                .as("System property openapi.contract is not set: run the tests through Maven (pom.xml sets it)")
                .isNotBlank();
        return Path.of(path).toAbsolutePath().normalize();
    }

    /** The document the running API serves now, normalized like the snapshot. */
    private String liveDocument() throws Exception {
        return normalized(mockMvc.perform(get("/v3/api-docs"))
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8));
    }

    private Map<String, Object> document() throws Exception {
        return map(JSON.readValue(liveDocument(), Map.class));
    }

    private Map<String, Object> schemas() throws Exception {
        return map(map(document().get("components")).get("schemas"));
    }

    static String normalized(String json) {
        Map<String, Object> document = map(JSON.readValue(json, Map.class));
        document.remove("servers");
        map(document.get("info")).put("version", VERSION_PLACEHOLDER);
        return JSON.writerWithDefaultPrettyPrinter().writeValueAsString(sorted(document)) + "\n";
    }

    /** Every object's keys in alphabetical order, at every level; arrays keep their order. */
    private static Object sorted(Object value) {
        if (value instanceof Map<?, ?> object) {
            Map<String, Object> result = new TreeMap<>();
            object.forEach((key, child) -> result.put(String.valueOf(key), sorted(child)));
            return result;
        }
        if (value instanceof List<?> array) {
            List<Object> result = new ArrayList<>();
            array.forEach(child -> result.add(sorted(child)));
            return result;
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> map(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<String> list(Object value) {
        return (List<String>) value;
    }
}
