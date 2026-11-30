package com.ua.bookstore.repository.jpa;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * Репозиторій Spring Data для Book. Успадкування від JpaRepository дає готові
 * findAll, findById, save, deleteById, deleteAll — реалізацію генерує Spring Data.
 * Це не доменний інтерфейс BookRepository; їх поєднує адаптер.
 */
public interface BookJpaRepository extends JpaRepository<Book, Long> {

    List<Book> findByGenreIgnoreCase(String genre);

    /**
     * Фільтр + пошук. Кожен критерій опційний через патерн (:param IS NULL OR ...).
     * Пошук за назвою — через LIKE, тобто лише підрядок буква-в-букву (без словоформ,
     * помилок і ранжування). Для повноцінного пошуку потрібен FTS або окремий рушій.
     */
    @Query("""
            SELECT b FROM Book b
            WHERE (:genrePattern IS NULL OR LOWER(b.genre) LIKE CAST(:genrePattern AS string))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
              AND (:qPattern IS NULL OR LOWER(b.title) LIKE CAST(:qPattern AS string))
            ORDER BY b.id
            """)
    List<Book> search(@Param("genrePattern") String genrePattern,
                      @Param("minPrice") BigDecimal minPrice,
                      @Param("maxPrice") BigDecimal maxPrice,
                      @Param("qPattern") String qPattern);

    /**
     * Той самий фільтр, але сторінкою. Для Page потрібен окремий countQuery (загальна
     * кількість за тими самими критеріями). ORDER BY немає — порядок задає Pageable (?sort=).
     */
    @Query(value = """
            SELECT b FROM Book b
            WHERE (:genrePattern IS NULL OR LOWER(b.genre) LIKE CAST(:genrePattern AS string))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
              AND (:qPattern IS NULL OR LOWER(b.title) LIKE CAST(:qPattern AS string))
            """,
            countQuery = """
            SELECT count(b) FROM Book b
            WHERE (:genrePattern IS NULL OR LOWER(b.genre) LIKE CAST(:genrePattern AS string))
              AND (:minPrice IS NULL OR b.price >= :minPrice)
              AND (:maxPrice IS NULL OR b.price <= :maxPrice)
              AND (:qPattern IS NULL OR LOWER(b.title) LIKE CAST(:qPattern AS string))
            """)
    Page<Book> searchPage(@Param("genrePattern") String genrePattern,
                          @Param("minPrice") BigDecimal minPrice,
                          @Param("maxPrice") BigDecimal maxPrice,
                          @Param("qPattern") String qPattern,
                          Pageable pageable);

    @Query("SELECT DISTINCT b.genre FROM Book b WHERE b.genre IS NOT NULL ORDER BY b.genre")
    List<String> findDistinctGenres();
}
