package book_recommendation_system_v2.service;

import book_recommendation_system_v2.dto.BookDto;
import book_recommendation_system_v2.dto.RatingDto;
import book_recommendation_system_v2.model.Book;
import book_recommendation_system_v2.model.Rating;
import book_recommendation_system_v2.repository.BookRepository;
import book_recommendation_system_v2.repository.RatingRepository;
import book_recommendation_system_v2.repository.ReadBookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Tjänst för att exponera data till ml_module via REST API.
 */
@Service
@Transactional(readOnly = true)
public class DataService {

    private final BookRepository bookRepository;
    private final RatingRepository ratingRepository;
    private final ReadBookRepository readBookRepository;

    public DataService(BookRepository bookRepository,
                       RatingRepository ratingRepository,
                       ReadBookRepository readBookRepository) {
        this.bookRepository = bookRepository;
        this.ratingRepository = ratingRepository;
        this.readBookRepository = readBookRepository;
    }

    /**
     * Hämtar alla böcker.
     */
    public List<BookDto> getAllBooks() {
        return bookRepository.findAll().stream()
            .map(book -> new BookDto(
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getGenre(),
                book.getDescription()
            ))
            .collect(Collectors.toList());
    }

    /**
     * Hämtar alla betyg.
     */
    public List<RatingDto> getAllRatings() {
        return ratingRepository.findAll().stream()
            .map(rating -> new RatingDto(
                rating.getUserId(),
                rating.getBookId(),
                rating.getRating()
            ))
            .collect(Collectors.toList());
    }

    /**
     * Hämtar bok_id:n för böcker som en användare har läst.
     */
    public List<String> getReadBookIds(String userId) {
        return readBookRepository.findBookIdsByUserId(userId);
    }
}
