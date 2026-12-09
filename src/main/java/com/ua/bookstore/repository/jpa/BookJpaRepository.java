package com.ua.bookstore.repository.jpa;

import com.ua.bookstore.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookJpaRepository extends JpaRepository<Book, Long> {

    List<Book> findByGenreIgnoreCase(String genre);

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

    @Query(value = "SELECT * FROM books WHERE search_vector @@ plainto_tsquery('simple', :q) "
            + "ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id",
            nativeQuery = true)
    List<Book> searchFullText(@Param("q") String q);
}
