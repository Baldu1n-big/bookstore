package com.ua.bookstore.repository;

import com.ua.bookstore.AbstractIntegrationTest;
import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.jpa.BookJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class BookRepositoryDataJpaTest extends AbstractIntegrationTest {

    @Autowired
    private BookJpaRepository repository;

    private Book book(String title, String author, String genre, String description) {
        return new Book(null, title, author, "Видавництво", new BigDecimal("200.00"),
                200, 2020, "/covers/x.jpg", description, genre, List.of());
    }

    @BeforeEach
    void setUp() {
        repository.deleteAll();
        repository.saveAndFlush(book("Місто", "Валер'ян Підмогильний", "Проза", "Роман про молодого селянина в Києві"));
        repository.saveAndFlush(book("Інтернат", "Сергій Жадан", "Проза", "Історія про війну на сході"));
        repository.saveAndFlush(book("Чорна рада", "Пантелеймон Куліш", "Історичний роман", "Перший український історичний роман"));
    }

    @Test
    void fullTextSearch_findsByTitleWord() {
        List<Book> found = repository.searchFullText("Місто");

        assertThat(found).extracting(Book::getTitle).contains("Місто");
    }

    @Test
    void fullTextSearch_findsByAuthorWord() {
        List<Book> found = repository.searchFullText("Жадан");

        assertThat(found).isNotEmpty();
        assertThat(found).allSatisfy(b -> assertThat(b.getAuthor()).contains("Жадан"));
    }

    @Test
    void fullTextSearch_secondWordNarrowsResult() {
        List<Book> broad = repository.searchFullText("роман");
        List<Book> narrow = repository.searchFullText("історичний роман");

        assertThat(narrow.size()).isLessThanOrEqualTo(broad.size());
    }

    @Test
    void findByGenreIgnoreCase_returnsMatchingBooks() {
        List<Book> prose = repository.findByGenreIgnoreCase("проза");

        assertThat(prose).hasSize(2);
        assertThat(prose).allSatisfy(b -> assertThat(b.getGenre()).isEqualTo("Проза"));
    }

    @Test
    void searchPage_returnsSliceWithTotals() {
        var page = repository.searchPage(null, null, null, null, PageRequest.of(0, 2));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isEqualTo(3);
    }
}
