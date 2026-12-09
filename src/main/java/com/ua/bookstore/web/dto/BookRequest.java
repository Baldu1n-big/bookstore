package com.ua.bookstore.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.util.List;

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
