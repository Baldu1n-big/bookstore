package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Модульний тест сервісу: репозиторій замокано, маппер справжній (він простий).
 * Перевіряємо лише логіку BookServiceImpl.
 */
class BookServiceImplTest {

    private final BookRepository repository = mock(BookRepository.class);
    private final BookMapper mapper = new BookMapper();
    private final BookService service = new BookServiceImpl(repository, mapper);

    private Book sampleBook() {
        return new Book(1L, "Інтернат", "Сергій Жадан", "Meridian Czernowitz",
                new BigDecimal("350.00"), 336, 2017, "/covers/internat.jpg",
                "Опис", "Проза", List.of("війна"));
    }

    private BookRequest sampleRequest() {
        return new BookRequest("Місто", "Валер'ян Підмогильний", "Основи",
                new BigDecimal("270.00"), 304, 2017, "/covers/misto.jpg", "Опис", "Проза",
                List.of("класика"));
    }

    @Test
    void findAll_withoutGenre_returnsAllCards() {
        when(repository.findAll()).thenReturn(List.of(sampleBook()));

        List<BookCardDto> cards = service.findAll(null);

        assertThat(cards).hasSize(1);
        assertThat(cards.get(0).title()).isEqualTo("Інтернат");
    }

    @Test
    void findAll_withGenre_filtersByGenre() {
        when(repository.findByGenre("Проза")).thenReturn(List.of(sampleBook()));

        List<BookCardDto> cards = service.findAll("Проза");

        assertThat(cards).hasSize(1);
        verify(repository).findByGenre("Проза");
    }

    @Test
    void findById_returnsDetailWithTags() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleBook()));

        BookDetailDto detail = service.findById(1L);

        assertThat(detail.id()).isEqualTo(1L);
        assertThat(detail.tags()).containsExactly("війна");
    }

    @Test
    void findById_whenMissing_throws() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void create_savesBookWithAssignedId() {
        when(repository.save(any(Book.class))).thenAnswer(inv -> {
            Book b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });

        BookDetailDto created = service.create(sampleRequest());

        assertThat(created.id()).isEqualTo(10L);
        assertThat(created.title()).isEqualTo("Місто");
    }

    @Test
    void update_existingBook_keepsId() {
        when(repository.findById(1L)).thenReturn(Optional.of(sampleBook()));
        when(repository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookDetailDto updated = service.update(1L, sampleRequest());

        assertThat(updated.id()).isEqualTo(1L);
        assertThat(updated.title()).isEqualTo("Місто");
    }

    @Test
    void update_missingBook_throws() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, sampleRequest()))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void delete_existingBook_ok() {
        when(repository.deleteById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_missingBook_throws() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(BookNotFoundException.class);
    }
}
