package book_recommendation_system_v2.repository;

import book_recommendation_system_v2.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository för boktabellen.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, String> {

    List<Book> findAll();
}
