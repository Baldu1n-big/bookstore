package com.ua.bookstore.repository.jpa;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaBookRepositoryAdapter implements BookRepository {

    private final BookJpaRepository jpa;

    public JpaBookRepositoryAdapter(BookJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Book> findAll() {
        return jpa.findAll();
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<Book> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q) {
        return jpa.search(likePattern(genre), minPrice, maxPrice, likePattern(q));
    }

    @Override
    public Page<Book> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable) {
        return jpa.searchPage(likePattern(genre), minPrice, maxPrice, likePattern(q), pageable);
    }

    @Override
    public List<String> findGenres() {
        return jpa.findDistinctGenres();
    }

    @Override
    public List<Book> searchFullText(String q) {
        return (q == null || q.isBlank()) ? List.of() : jpa.searchFullText(q.trim());
    }

    @Override
    public Optional<Book> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public Book save(Book book) {
        return jpa.save(book);
    }

    @Override
    public boolean deleteById(Long id) {
        if (jpa.existsById(id)) {
            jpa.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public void deleteAll() {
        jpa.deleteAll();
    }

    private static String likePattern(String value) {
        return (value == null || value.isBlank()) ? null : "%" + value.toLowerCase() + "%";
    }
}
