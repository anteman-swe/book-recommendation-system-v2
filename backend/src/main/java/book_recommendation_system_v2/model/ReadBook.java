package book_recommendation_system_v2.model;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "read_books")
@IdClass(ReadBookId.class)
public class ReadBook {

    @Id
    @Column(name = "user_id")
    private String userId;

    @Id
    @Column(name = "book_id")
    private String bookId;

    public ReadBook() {}

    public ReadBook(String userId, String bookId) {
        this.userId = userId;
        this.bookId = bookId;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ReadBook readBook = (ReadBook) o;
        return Objects.equals(userId, readBook.userId) && Objects.equals(bookId, readBook.bookId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, bookId);
    }
}
