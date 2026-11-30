package com.ua.bookstore.service.mapper;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.web.dto.BookCardDto;
import com.ua.bookstore.web.dto.BookDetailDto;
import com.ua.bookstore.web.dto.BookRequest;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Перетворення Book у DTO й назад. Винесено окремо від сервісу, щоб мапінг був в одному місці.
 */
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
        // Копіюємо tags у звичайний список прямо тут, у транзакції: це змушує ліниву
        // колекцію завантажитись із БД. Інакше в DTO потрапив би проксі, і серіалізація
        // поза сесією впала б LazyInitializationException.
        List<String> tags = book.getTags() == null ? List.of() : List.copyOf(book.getTags());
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
                book.getGenre(),
                tags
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
        book.setTags(request.tags() == null ? List.of() : List.copyOf(request.tags()));
        return book;
    }
}
