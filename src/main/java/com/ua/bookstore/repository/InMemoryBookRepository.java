package com.ua.bookstore.repository;

import com.ua.bookstore.domain.Book;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryBookRepository implements BookRepository {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    @Override
    public List<Book> findAll() {
        return books.values().stream()
                .sorted(Comparator.comparing(Book::getId))
                .toList();
    }

    @Override
    public List<Book> findByGenre(String genre) {
        return findAll().stream()
                .filter(book -> genre.equalsIgnoreCase(book.getGenre()))
                .toList();
    }

    @Override
    public List<Book> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q) {
        String genreLower = genre == null ? null : genre.toLowerCase();
        String qLower = q == null ? null : q.toLowerCase();
        return findAll().stream()
                .filter(b -> genreLower == null
                        || (b.getGenre() != null && b.getGenre().toLowerCase().contains(genreLower)))
                .filter(b -> minPrice == null || b.getPrice().compareTo(minPrice) >= 0)
                .filter(b -> maxPrice == null || b.getPrice().compareTo(maxPrice) <= 0)
                .filter(b -> qLower == null || b.getTitle().toLowerCase().contains(qLower))
                .toList();
    }

    @Override
    public Page<Book> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable) {
        List<Book> all = search(genre, minPrice, maxPrice, q);
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    @Override
    public List<String> findGenres() {
        return books.values().stream()
                .map(Book::getGenre)
                .filter(g -> g != null)
                .distinct()
                .sorted()
                .toList();
    }

    @Override
    public List<Book> searchFullText(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        String[] words = q.toLowerCase().trim().split("\\s+");
        return findAll().stream()
                .filter(b -> {
                    String haystack = ((b.getTitle() == null ? "" : b.getTitle()) + " "
                            + (b.getAuthor() == null ? "" : b.getAuthor()) + " "
                            + (b.getDescription() == null ? "" : b.getDescription())).toLowerCase();
                    for (String w : words) {
                        if (!haystack.contains(w)) {
                            return false;
                        }
                    }
                    return true;
                })
                .toList();
    }

    @Override
    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(books.get(id));
    }

    @Override
    public Book save(Book book) {
        if (book.getId() == null) {
            book.setId(idGenerator.incrementAndGet());
        }
        books.put(book.getId(), book);
        return book;
    }

    @Override
    public boolean deleteById(Long id) {
        return books.remove(id) != null;
    }

    @Override
    public void deleteAll() {
        books.clear();
        idGenerator.set(0);
    }
}
