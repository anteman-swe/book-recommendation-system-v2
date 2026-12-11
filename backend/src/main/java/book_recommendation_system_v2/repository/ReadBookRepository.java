package book_recommendation_system_v2.repository;

import book_recommendation_system_v2.model.ReadBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository för read_books-tabellen.
 */
@Repository
public interface ReadBookRepository extends JpaRepository<ReadBook, book_recommendation_system_v2.model.ReadBookId> {

    /**
     * Hämtar alla bok_id som en användare har läst.
     */
    @Query(value = "SELECT book_id FROM read_books WHERE user_id = ?1", nativeQuery = true)
    List<String> findBookIdsByUserId(String userId);
}
