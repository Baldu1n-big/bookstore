package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import com.ua.bookstore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Залежить від абстракцій — інтерфейсу сховища й мапера, що приходять через конструктор.
 *
 * @Transactional(readOnly = true) на класі тримає сесію Hibernate відкритою на час методу,
 * тому мапінг у DTO встигає завантажити ліниву колекцію tags до закриття сесії (при
 * open-in-view=false інакше була б LazyInitializationException). Методи, що змінюють дані,
 * перекривають це на звичайну транзакцію.
 */
@Service
@Transactional(readOnly = true)
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookMapper bookMapper;

    public BookServiceImpl(BookRepository bookRepository, BookMapper bookMapper) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public List<BookCardDto> findAll(String genre) {
        List<Book> books = (genre == null || genre.isBlank())
                ? bookRepository.findAll()
                : bookRepository.findByGenre(genre.trim());
        return books.stream()
                .map(bookMapper::toCard)
                .toList();
    }

    @Override
    public List<BookCardDto> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q) {
        String g = (genre == null || genre.isBlank()) ? null : genre.trim();
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return bookRepository.search(g, minPrice, maxPrice, query).stream()
                .map(bookMapper::toCard)
                .toList();
    }

    @Override
    public PageDto<BookCardDto> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable) {
        String g = (genre == null || genre.isBlank()) ? null : genre.trim();
        String query = (q == null || q.isBlank()) ? null : q.trim();
        Page<Book> page = bookRepository.searchPage(g, minPrice, maxPrice, query, pageable);
        List<BookCardDto> content = page.getContent().stream()
                .map(bookMapper::toCard)
                .toList();
        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public List<String> findGenres() {
        return bookRepository.findGenres();
    }

    @Override
    public BookDetailDto findById(Long id) {
        return bookRepository.findById(id)
                .map(bookMapper::toDetail)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @Override
    @Transactional
    public BookDetailDto create(BookRequest request) {
        Book book = bookMapper.toDomain(request);
        book.setId(null);
        return bookMapper.toDetail(bookRepository.save(book));
    }

    @Override
    @Transactional
    public BookDetailDto update(Long id, BookRequest request) {
        if (bookRepository.findById(id).isEmpty()) {
            throw new BookNotFoundException(id);
        }
        Book book = bookMapper.toDomain(request);
        book.setId(id);
        return bookMapper.toDetail(bookRepository.save(book));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
