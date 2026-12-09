package com.ua.bookstore.service.mapper;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BookMapperTest {

    private final BookMapper mapper = new BookMapper();

    private Book sample() {
        return new Book(1L, "Інтернат", "Сергій Жадан", "Meridian Czernowitz",
                new BigDecimal("350.00"), 336, 2017, "/covers/internat.jpg",
                "Опис", "Проза", List.of("війна", "сучасна проза"));
    }

    @Test
    void toCard_takesOnlyCardFields() {
        BookCardDto card = mapper.toCard(sample());

        assertThat(card.id()).isEqualTo(1L);
        assertThat(card.title()).isEqualTo("Інтернат");
        assertThat(card.author()).isEqualTo("Сергій Жадан");
        assertThat(card.price()).isEqualByComparingTo("350.00");
        assertThat(card.coverUrl()).isEqualTo("/covers/internat.jpg");
    }

    @Test
    void toDetail_copiesAllFieldsAndTags() {
        BookDetailDto detail = mapper.toDetail(sample());

        assertThat(detail.publisher()).isEqualTo("Meridian Czernowitz");
        assertThat(detail.pages()).isEqualTo(336);
        assertThat(detail.genre()).isEqualTo("Проза");
        assertThat(detail.tags()).containsExactly("війна", "сучасна проза");
    }

    @Test
    void toDomain_mapsRequestFieldsWithoutId() {
        BookRequest request = new BookRequest("Місто", "Валер'ян Підмогильний", "Основи",
                new BigDecimal("270.00"), 304, 2017, "/covers/misto.jpg", "Опис", "Проза",
                List.of("класика"));

        Book book = mapper.toDomain(request);

        assertThat(book.getId()).isNull();
        assertThat(book.getTitle()).isEqualTo("Місто");
        assertThat(book.getGenre()).isEqualTo("Проза");
        assertThat(book.getTags()).containsExactly("класика");
    }
}
