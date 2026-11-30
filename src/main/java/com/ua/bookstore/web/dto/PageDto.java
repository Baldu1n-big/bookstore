package com.ua.bookstore.web.dto;

import java.util.List;

/**
 * Вузький контракт сторінки для відповіді API. Назовні не віддаємо повний Spring-тип
 * Page (у нього багато службового) — лише вміст і метадані для навігації.
 */
public record PageDto<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
