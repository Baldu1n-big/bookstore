package com.ua.bookstore.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ua.bookstore.AbstractIntegrationTest;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Наскрізний тест проти реального PostgreSQL (Testcontainers). Піднімає весь застосунок
 * із реальними бінами — контролер, сервіс, маппер, JPA-репозиторій.
 *
 * Перед кожним тестом сховище очищається, і тест сам створює рівно ті дані, що йому потрібні.
 * Контролер і сервіс не змінювалися порівняно з in-memory — працює та сама інверсія залежностей.
 */
@SpringBootTest
@AutoConfigureMockMvc
class BookApiIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository repository;

    @BeforeEach
    void clearState() {
        repository.deleteAll();
    }

    private long givenBook(String title, String genre) throws Exception {
        return givenBook(title, genre, new BigDecimal("250.00"));
    }

    private long givenBook(String title, String genre, BigDecimal price) throws Exception {
        BookRequest request = new BookRequest(title, "Автор", "Видавництво", price,
                200, 2020, "/covers/x.jpg", "опис", genre, List.of("тег"));
        String body = mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(body).get("id").asLong();
    }

    @Test
    void getAll_returnsExactlyWhatTestCreated() throws Exception {
        givenBook("Книга A", "Проза");
        givenBook("Книга B", "Поезія");

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getAll_whenEmpty_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void filter_byGenrePriceAndSearch() throws Exception {
        givenBook("Інтернат", "Проза", new BigDecimal("350.00"));
        givenBook("Місто", "Проза", new BigDecimal("270.00"));
        givenBook("Маруся Чурай", "Поезія", new BigDecimal("290.00"));

        mockMvc.perform(get("/api/books").param("genre", "Проза"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/books").param("minPrice", "280").param("maxPrice", "360"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));

        mockMvc.perform(get("/api/books").param("q", "місто"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Місто"));
    }

    @Test
    void getById_returnsDetailWithTags() throws Exception {
        long id = givenBook("Інтернат", "Проза");

        mockMvc.perform(get("/api/books/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.title").value("Інтернат"))
                .andExpect(jsonPath("$.genre").value("Проза"))
                .andExpect(jsonPath("$.tags").isArray())
                .andExpect(jsonPath("$.tags[0]").value("тег"));
    }

    @Test
    void genres_returnsDistinctSorted() throws Exception {
        givenBook("A", "Проза");
        givenBook("B", "Історичний роман");
        givenBook("C", "Проза");

        mockMvc.perform(get("/api/books/genres"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0]").value("Історичний роман"))
                .andExpect(jsonPath("$[1]").value("Проза"));
    }

    @Test
    void getById_missing_returns404() throws Exception {
        mockMvc.perform(get("/api/books/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void createReadDelete_fullCycle() throws Exception {
        long id = givenBook("Тигролови", "Пригоди");

        mockMvc.perform(get("/api/books/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Тигролови"));

        mockMvc.perform(delete("/api/books/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/books/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void create_invalid_returns400() throws Exception {
        String invalid = """
                { "title": "", "author": "", "price": -5, "genre": "" }
                """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void page_returnsRequestedSliceAndTotals() throws Exception {
        for (int i = 1; i <= 5; i++) {
            givenBook("Книга " + i, "Проза");
        }

        mockMvc.perform(get("/api/books/page").param("page", "1").param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void page_sortByPriceDesc() throws Exception {
        givenBook("Дешева", "Проза", new BigDecimal("100.00"));
        givenBook("Дорога", "Проза", new BigDecimal("900.00"));
        givenBook("Середня", "Проза", new BigDecimal("500.00"));

        mockMvc.perform(get("/api/books/page").param("sort", "price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Дорога"))
                .andExpect(jsonPath("$.content[2].title").value("Дешева"));
    }

    @Test
    void page_appliesFilterTogetherWithPaging() throws Exception {
        givenBook("Проза 1", "Проза");
        givenBook("Проза 2", "Проза");
        givenBook("Поезія 1", "Поезія");

        mockMvc.perform(get("/api/books/page").param("genre", "Проза").param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(2));
    }
}
