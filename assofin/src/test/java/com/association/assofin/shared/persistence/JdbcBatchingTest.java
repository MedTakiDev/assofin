package com.association.assofin.shared.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.association.assofin.TestcontainersConfiguration;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/** The batching settings in application.yml really reach Hibernate. */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class JdbcBatchingTest {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void insertsAndUpdatesAreBatchedInBlocksOfFifty() {
        var properties = entityManagerFactory.getProperties();

        assertThat(properties.get("hibernate.jdbc.batch_size")).hasToString("50");
        assertThat(properties.get("hibernate.order_inserts")).hasToString("true");
        assertThat(properties.get("hibernate.order_updates")).hasToString("true");
    }
}
