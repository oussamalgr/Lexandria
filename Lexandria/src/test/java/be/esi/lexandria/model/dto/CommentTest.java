package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class CommentTest {

    @Test
    @DisplayName("Comment constructor and getters should work correctly without pseudo")
    void testCommentConstructionWithoutPseudo() {
        // Arrange
        int id = 1;
        String commentText = "This is a test comment";
        LocalDate commentDate = LocalDate.now();
        long bookIsbn = 9781234567897L;
        int numUser = 123;

        // Act
        Comment comment = new Comment(id, commentText, commentDate, bookIsbn, numUser);

        // Assert
        assertEquals(id, comment.getId());
        assertEquals(commentText, comment.getComment_text());
        assertEquals(commentDate, comment.getComment_date());
        assertEquals(bookIsbn, comment.getBook_isbn());
        assertEquals(numUser, comment.getNum_user());
        assertNull(comment.getPseudo(), "Pseudo should be null when not provided");
    }

    @Test
    @DisplayName("Comment constructor and getters should work correctly with pseudo")
    void testCommentConstructionWithPseudo() {
        // Arrange
        int id = 1;
        String commentText = "This is a test comment";
        LocalDate commentDate = LocalDate.now();
        long bookIsbn = 9781234567897L;
        int numUser = 123;
        String pseudo = "testUser";

        // Act
        Comment comment = new Comment(id, commentText, commentDate, bookIsbn, numUser, pseudo);

        // Assert
        assertEquals(id, comment.getId());
        assertEquals(commentText, comment.getComment_text());
        assertEquals(commentDate, comment.getComment_date());
        assertEquals(bookIsbn, comment.getBook_isbn());
        assertEquals(numUser, comment.getNum_user());
        assertEquals(pseudo, comment.getPseudo());
    }


    @Test
    @DisplayName("Comment toString should include all fields")
    void testCommentToString() {
        // Arrange
        int id = 1;
        String commentText = "This is a test comment";
        LocalDate commentDate = LocalDate.of(2023, 1, 15);
        long bookIsbn = 9781234567897L;
        int numUser = 123;
        String pseudo = "testUser";
        Comment comment = new Comment(id, commentText, commentDate, bookIsbn, numUser, pseudo);

        // Act
        String result = comment.toString();

        // Assert
        assertTrue(result.contains(String.valueOf(id)), "toString should include ID");
        assertTrue(result.contains(commentText), "toString should include comment text");
        assertTrue(result.contains(commentDate.toString()), "toString should include comment date");
        assertTrue(result.contains(String.valueOf(bookIsbn)), "toString should include book ISBN");
        assertTrue(result.contains(String.valueOf(numUser)), "toString should include user number");
        assertTrue(result.contains(pseudo), "toString should include pseudo");
    }

    @Test
    @DisplayName("Comment with null date and text should handle properly")
    void testCommentWithNullValues() {
        // Arrange & Act
        Comment comment = new Comment(1, null, null, 9781234567897L, 123);

        // Assert
        assertNull(comment.getComment_text());
        assertNull(comment.getComment_date());
        assertEquals(9781234567897L, comment.getBook_isbn());
        assertEquals(123, comment.getNum_user());
    }
}