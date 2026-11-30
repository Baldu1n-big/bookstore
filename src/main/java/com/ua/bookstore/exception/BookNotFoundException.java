package com.ua.bookstore.exception;

/**
 * Книгу за id не знайдено. З pz 1.5 цей виняток обробляє GlobalExceptionHandler і повертає
 * 404 зі структурованим тілом, тому @ResponseStatus тут більше не потрібен.
 */
public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("Книгу з id " + id + " не знайдено");
    }
}
