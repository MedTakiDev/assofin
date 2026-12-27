package com.association.assofin.ops;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * OPS-01 with a real server: Actuator answers on the management port only, the probes work without
 * a login, and the API port has no Actuator at all.
 */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "management.server.port=0")
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ActuatorTest {

    private final HttpClient http = HttpClient.newHttpClient();

    @Value("${local.server.port}")
    private int apiPort;

    @Value("${local.management.port}")
    private int managementPort;

    @Test
    void theProbesAnswerOnTheManagementPortWithoutALogin() throws Exception {
        HttpResponse<String> readiness = get(managementPort, "/actuator/health/readiness");
        assertThat(readiness.statusCode()).isEqualTo(200);
        assertThat(readiness.body())
                .contains("\"status\":\"UP\"")
                .contains("\"db\"")
                .doesNotContain("redis");

        assertThat(get(managementPort, "/actuator/health/liveness").statusCode())
                .isEqualTo(200);
    }

    /** The tests have no SMTP server: exactly the case readiness is designed for. */
    @Test
    void aMailOutageShowsInHealthButKeepsTheInstanceInService() throws Exception {
        HttpResponse<String> health = get(managementPort, "/actuator/health");
        assertThat(health.statusCode()).isEqualTo(503);
        assertThat(health.body())
                .contains("\"mail\":{\"status\":\"DOWN\"}", "\"db\":{\"status\":\"UP\"}", "\"redis\"")
                .doesNotContain("\"details\"");

        assertThat(get(managementPort, "/actuator/health/readiness").statusCode())
                .isEqualTo(200);
    }

    @Test
    void prometheusAndInfoAreAvailableToTheInternalNetwork() throws Exception {
        HttpResponse<String> prometheus = get(managementPort, "/actuator/prometheus");
        assertThat(prometheus.statusCode()).isEqualTo(200);
        assertThat(prometheus.body()).contains("jvm_memory_used_bytes", "hikaricp_connections");

        HttpResponse<String> info = get(managementPort, "/actuator/info");
        assertThat(info.statusCode()).isEqualTo(200);
        assertThat(info.body()).contains("\"build\"", "\"java\"");
    }

    @Test
    void onlyTheListedEndpointsAreExposed() throws Exception {
        for (String hidden :
                new String[] {"/actuator/env", "/actuator/beans", "/actuator/heapdump", "/actuator/loggers"}) {
            // Not exposed, so not an endpoint: the API's deny-by-default rule answers instead.
            HttpResponse<String> response = get(managementPort, hidden);
            assertThat(response.statusCode()).as(hidden).isIn(401, 404);
            assertThat(response.body()).as(hidden).doesNotContain("propertySources", "contexts");
        }
    }

    @Test
    void theApiPortHasNoActuator() throws Exception {
        for (String path :
                new String[] {"/actuator/health", "/api/v1/actuator/health", "/api/v1/actuator/prometheus"}) {
            assertThat(get(apiPort, path).statusCode()).as(path).isIn(401, 404);
            assertThat(get(apiPort, path).body()).as(path).doesNotContain("\"status\":\"UP\"");
        }
    }

    private HttpResponse<String> get(int port, String path) throws IOException, InterruptedException {
        return http.send(
                HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }
}
