package com.ua.bookstore;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * База для інтеграційних тестів із реальним PostgreSQL. Один статичний контейнер на весь
 * прогін (singleton): інакше кожен @SpringBootTest-клас піднімав би свій контейнер на новому
 * порту, що з вимкненим Ryuk давало б конфлікти. @DynamicPropertySource прокидає url/user/pass
 * контейнера в datasource. JVM зупиняє контейнер сама при завершенні.
 */
public abstract class AbstractIntegrationTest {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        POSTGRES.start();
    }

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }
}
