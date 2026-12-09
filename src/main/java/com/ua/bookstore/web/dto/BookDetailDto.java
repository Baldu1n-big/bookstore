package com.ua.bookstore.web.dto;

import java.math.BigDecimal;
import java.util.List;

public record BookDetailDto(
        Long id,
        String title,
        String author,
        String publisher,
        BigDecimal price,
        Integer pages,
        Integer publishedYear,
        String coverUrl,
        String description,
        String genre,
        List<String> tags
) {
}
