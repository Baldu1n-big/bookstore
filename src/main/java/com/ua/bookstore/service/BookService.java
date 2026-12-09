package com.ua.bookstore.service;

import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import com.ua.bookstore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

public interface BookService {

    List<BookCardDto> findAll(String genre);

    List<BookCardDto> search(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q);

    PageDto<BookCardDto> searchPage(String genre, BigDecimal minPrice, BigDecimal maxPrice, String q, Pageable pageable);

    List<String> findGenres();

    List<BookCardDto> searchFullText(String q);

    BookDetailDto findById(Long id);

    BookDetailDto create(BookRequest request);

    BookDetailDto update(Long id, BookRequest request);

    void delete(Long id);
}
