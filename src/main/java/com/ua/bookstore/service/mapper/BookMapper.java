package com.ua.bookstore.service.mapper;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.springframework.stereotype.Component;

@Component
public class BookMapper {

    public BookCardDto toCard(Book book) {
        return new BookCardDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPrice(),
                book.getCoverUrl()
        );
    }

    public BookDetailDto toDetail(Book book) {
        return new BookDetailDto(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getPrice(),
                book.getPages(),
                book.getPublishedYear(),
                book.getCoverUrl(),
                book.getDescription(),
                book.getGenre()
        );
    }

    public Book toDomain(BookRequest request) {
        Book book = new Book();
        book.setTitle(request.title());
        book.setAuthor(request.author());
        book.setPublisher(request.publisher());
        book.setPrice(request.price());
        book.setPages(request.pages());
        book.setPublishedYear(request.publishedYear());
        book.setCoverUrl(request.coverUrl());
        book.setDescription(request.description());
        book.setGenre(request.genre());
        return book;
    }
}
