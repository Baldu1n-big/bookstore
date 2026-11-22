package com.ua.bookstore.service;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.exception.BookNotFoundException;
import com.ua.bookstore.repository.BookRepository;
import com.ua.bookstore.service.mapper.BookMapper;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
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
    public BookDetailDto findById(Long id) {
        return bookRepository.findById(id)
                .map(bookMapper::toDetail)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    @Override
    public BookDetailDto create(BookRequest request) {
        Book book = bookMapper.toDomain(request);
        return bookMapper.toDetail(bookRepository.save(book));
    }

    @Override
    public BookDetailDto update(Long id, BookRequest request) {
        if (bookRepository.findById(id).isEmpty()) {
            throw new BookNotFoundException(id);
        }
        Book book = bookMapper.toDomain(request);
        book.setId(id);
        return bookMapper.toDetail(bookRepository.save(book));
    }

    @Override
    public void delete(Long id) {
        if (!bookRepository.deleteById(id)) {
            throw new BookNotFoundException(id);
        }
    }
}
