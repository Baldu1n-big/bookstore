package com.ua.bookstore.config;

import com.ua.bookstore.domain.Book;
import com.ua.bookstore.repository.BookRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

/**
 * Наповнює сховище стартовими книгами при запуску, щоб перелік не був порожній.
 * На PostgreSQL дані вже вставляє Liquibase (gz 2.2), тому сідер спрацьовує лише коли
 * база порожня — наприклад під профілем inmemory. Guard isEmpty() не дає дублювати книги
 * при кожному перезапуску.
 */
@Component
public class BookSeeder implements ApplicationRunner {

    private final BookRepository bookRepository;

    public BookSeeder(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (bookRepository.findAll().isEmpty()) {
            seed();
        }
    }

    public void seed() {
        bookRepository.save(new Book(null, "Інтернат", "Сергій Жадан", "Meridian Czernowitz",
                new BigDecimal("350.00"), 336, 2017, "/covers/internat.jpg",
                "Три дні з життя вчителя, який їде через охоплене війною місто, щоб забрати племінника з інтернату.",
                "Проза", List.of("війна", "сучасна проза")));

        bookRepository.save(new Book(null, "Felix Austria", "Софія Андрухович", "Видавництво Старого Лева",
                new BigDecimal("320.00"), 288, 2014, "/covers/felix-austria.jpg",
                "Історія служниці та її господині у Станиславові на початку ХХ століття.",
                "Історичний роман", List.of("Галичина", "початок ХХ ст.")));

        bookRepository.save(new Book(null, "Солодка Даруся", "Марія Матіос", "Піраміда",
                new BigDecimal("260.00"), 224, 2004, "/covers/solodka-darusia.jpg",
                "Драма про долю буковинського села через кілька поколінь.",
                "Проза", List.of("Буковина", "драма")));

        bookRepository.save(new Book(null, "Маруся Чурай", "Ліна Костенко", "А-ба-ба-га-ла-ма-га",
                new BigDecimal("290.00"), 224, 2011, "/covers/marusia-churai.jpg",
                "Історичний роман у віршах про легендарну полтавську піснярку.",
                "Поезія", List.of("класика", "роман у віршах")));

        bookRepository.save(new Book(null, "Захар Беркут", "Іван Франко", "Фоліо",
                new BigDecimal("180.00"), 192, 2019, "/covers/zakhar-berkut.jpg",
                "Повість про боротьбу карпатської громади з монгольською навалою.",
                "Історичний роман", List.of("класика", "Карпати")));
    }
}
