package com.mymoney.core;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@SpringBootTest
@Testcontainers
@Tag("integration")  // Requiere Docker — excluido de mvn test, activo en mvn verify -P integration-tests
class MyMoneyApplicationTests {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17-alpine");

    @Test
    void contextLoads() {
        // Valida que el ApplicationContext arranque y Flyway ejecute las migraciones.
        org.junit.jupiter.api.Assertions.assertTrue(postgres.isRunning());
    }
}
