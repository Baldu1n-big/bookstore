package com.ua.bookstore;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Перевіряє роботу Liquibase. Під час старту контексту (проти реального PostgreSQL)
 * міграції застосовуються і фіксуються в DATABASECHANGELOG. Тут звертаємось напряму до БД
 * через JdbcTemplate, бо предмет перевірки — факт міграції, а не HTTP-контракт.
 */
@SpringBootTest
class LiquibaseMigrationIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void changelogTable_recordsOurChangeSets() {
        List<String> appliedIds = jdbc.queryForList(
                "SELECT id FROM databasechangelog ORDER BY orderexecuted", String.class);

        assertThat(appliedIds).contains("001-create-books", "002-seed-books", "003-seed-more-books");
    }

    @Test
    void schemaCreatedByMigration_tablesExist() {
        assertThat(tableExists("books")).isTrue();
        assertThat(tableExists("book_tags")).isTrue();
    }

    @Test
    void seedMigration_wasApplied() {
        // Кількість рядків у books не перевіряємо: інші автономні тести в тому самому прогоні
        // викликають deleteAll() на спільній БД. Журнал Liquibase deleteAll() не чіпає.
        Integer applied = jdbc.queryForObject(
                "SELECT count(*) FROM databasechangelog WHERE id = '002-seed-books'", Integer.class);
        assertThat(applied).isEqualTo(1);
    }

    private boolean tableExists(String table) {
        Integer n = jdbc.queryForObject(
                "SELECT count(*) FROM information_schema.tables "
                        + "WHERE table_schema = 'public' AND table_name = ?",
                Integer.class, table);
        return n != null && n > 0;
    }
}
