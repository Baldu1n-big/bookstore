package com.ua.bookstore;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Перевіряє, що контекст піднімається. Контекст тепер потребує datasource, тому тест
 * іде проти контейнера PostgreSQL (через AbstractIntegrationTest).
 */
@SpringBootTest
class BookstoreApplicationTests extends AbstractIntegrationTest {

    @Test
    void contextLoads() {
    }

}
