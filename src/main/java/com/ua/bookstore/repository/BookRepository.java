package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Контракт сховища книг. Сервіс залежить саме від цього інтерфейсу, а не від
 * конкретної реалізації — тому заміна пам'яті на БД не торкнулася верхніх шарів.
 */
public interface BookRepository {

    List<Book> findAll();

    List<Book> findByGenre(String genre);

    /** Фільтр за жанром, діапазоном ціни і текстовим пошуком за назвою. Будь-який критерій опційний (null = не застосовувати). */
    List<Book> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q);

    /** Той самий фільтр, але повертає одну сторінку (з пагінацією й сортуванням із Pageable). */
    Page<Book> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable);

    /** Унікальні жанри для випадаючого списку. */
    List<String> findGenres();

    Optional<Book> findById(Long id);

    Book save(Book book);

    boolean deleteById(Long id);

    /** Очистити сховище — потрібно для ізоляції інтеграційних тестів. */
    void deleteAll();
}
