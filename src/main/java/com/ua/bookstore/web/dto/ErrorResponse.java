package com.ua.bookstore.web.dto;

import java.util.List;

/**
 * Єдиний формат тіла помилки для всього API: статус, тип, повідомлення і (за потреби)
 * перелік проблем валідації.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        List<String> details
) {
    public ErrorResponse(int status, String error, String message) {
        this(status, error, message, List.of());
    }
}
