package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BookRepository {

    List<Book> findAll();

    List<Book> findByGenre(String genre);

    List<Book> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q);

    Page<Book> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable);

    List<String> findGenres();

    List<Book> searchFullText(String q);

    Optional<Book> findById(Long id);

    Book save(Book book);

    boolean deleteById(Long id);

    void deleteAll();
}
