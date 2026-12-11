package book_recommendation_system_v2.dto;

/**
 * DTO för bokdata som returneras till ml_module.
 */
public class BookDto {

    private String bookId;
    private String title;
    private String author;
    private String genre;
    private String description;

    public BookDto() {}

    public BookDto(String bookId, String title, String author, String genre, String description) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.description = description;
    }

    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
