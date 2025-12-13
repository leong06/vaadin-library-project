package hu.pte.mik.vaddinlibraryproject.repository;

import hu.pte.mik.vaddinlibraryproject.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIsbn(String isbn);

    List<Book> findByCategoryId(Long categoryId);

    List<Book> findByTitleContainingIgnoreCase(String title);

    @Query("SELECT DISTINCT b FROM Book b LEFT JOIN b.authors a " +
            "WHERE LOWER(b.title) LIKE LOWER(CONCAT('%', :term, '%')) " +
            "OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :term, '%')) " +
            "OR LOWER(a.name) LIKE LOWER(CONCAT('%', :term, '%'))")
    List<Book> searchByTerm(String term);
}
