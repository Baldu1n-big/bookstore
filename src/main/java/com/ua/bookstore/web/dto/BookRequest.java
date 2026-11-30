package com.ua.bookstore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

/**
 * Тіло запиту на створення/оновлення книги — без id (його задає сервер або шлях).
 * Правила валідації перевіряє @Valid у контролері; порушення дає 400.
 */
public record BookRequest(
        @NotBlank(message = "назва обов'язкова")
        String title,

        @NotBlank(message = "автор обов'язковий")
        String author,

        String publisher,

        @Positive(message = "ціна має бути додатною")
        BigDecimal price,

        Integer pages,
        Integer publishedYear,
        String coverUrl,
        String description,

        @NotBlank(message = "жанр обов'язковий")
        String genre,

        List<String> tags
) {
}
