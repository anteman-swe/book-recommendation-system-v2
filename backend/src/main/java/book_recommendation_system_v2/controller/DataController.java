package book_recommendation_system_v2.controller;

import book_recommendation_system_v2.dto.BookDto;
import book_recommendation_system_v2.dto.RatingDto;
import book_recommendation_system_v2.service.DataService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST-controller som exponerar data till ml_module.
 * Endpoints:
 *   GET /api/data/books       - Alla böcker
 *   GET /api/data/ratings     - Alla betyg
 *   GET /api/data/read-books  - Böcker en användare har läst
 */
@RestController
@RequestMapping("/api/data")
public class DataController {

    private final DataService dataService;

    public DataController(DataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping("/books")
    public ResponseEntity<List<BookDto>> getAllBooks() {
        return ResponseEntity.ok(dataService.getAllBooks());
    }

    @GetMapping("/ratings")
    public ResponseEntity<List<RatingDto>> getAllRatings() {
        return ResponseEntity.ok(dataService.getAllRatings());
    }

    @GetMapping("/read-books")
    public ResponseEntity<List<String>> getReadBooks(@RequestParam String userId) {
        return ResponseEntity.ok(dataService.getReadBookIds(userId));
    }
}
