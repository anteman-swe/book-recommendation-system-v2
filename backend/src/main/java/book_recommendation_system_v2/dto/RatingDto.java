package book_recommendation_system_v2.dto;

/**
 * DTO för betygdata som returneras till ml_module.
 */
public class RatingDto {

    private String userId;
    private String bookId;
    private Integer rating;

    public RatingDto() {}

    public RatingDto(String userId, String bookId, Integer rating) {
        this.userId = userId;
        this.bookId = bookId;
        this.rating = rating;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
}
