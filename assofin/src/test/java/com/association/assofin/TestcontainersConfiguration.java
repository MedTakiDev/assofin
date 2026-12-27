package com.association.assofin;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Starts a throwaway PostgreSQL and Redis (same images as compose.yaml) and wires the application to
 * them through {@code @ServiceConnection}. Import it with {@code @Import(TestcontainersConfiguration.class)}
 * together with {@code @ActiveProfiles("test")}.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    /** Must match compose.yaml: LocalEnvironmentContractTest fails if they differ. */
    public static final String POSTGRES_IMAGE = "postgres:17.11-trixie";

    /** Must match compose.yaml too. */
    public static final String REDIS_IMAGE = "redis:8.10.2-alpine";

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer(DockerImageName.parse(POSTGRES_IMAGE));
    }

    /** Refresh tokens (AUTH-01). No password here: the container is private to the test run. */
    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redisContainer() {
        return new GenericContainer<>(DockerImageName.parse(REDIS_IMAGE)).withExposedPorts(6379);
    }
}
