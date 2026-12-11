package book_recommendation_system_v2.repository;

import book_recommendation_system_v2.model.Rating;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository för betygstabellen.
 */
@Repository
public interface RatingRepository extends JpaRepository<Rating, book_recommendation_system_v2.model.RatingId> {

    List<Rating> findAll();
}
