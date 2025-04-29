package be.esi.lexandria.model.dto;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

public class BookTest {

    @Test
    @DisplayName("Book record construction and getter methods should work correctly")
    void testBookConstruction() {
        // Arrange
        long isbn = 9781234567897L;
        String author = "Test Author";
        String title = "Test Title";
        String summary = "Test Summary";
        String image = "test.jpg";
        int nbPages = 300;
        String publishers = "Test Publisher";
        LocalDate publishDate = LocalDate.of(2023, 1, 1);
        LocalDate addedDate = LocalDate.now();

        // Act
        Book book = new Book(isbn, author, title, summary, image, nbPages, publishers, publishDate, addedDate);

        // Assert
        assertEquals(isbn, book.isbn());
        assertEquals(isbn, book.getIsbn());
        assertEquals(author, book.author());
        assertEquals(author, book.getAuthor());
        assertEquals(title, book.title());
        assertEquals(title, book.getTitle());
        assertEquals(summary, book.summary());
        assertEquals(image, book.image());
        assertEquals(image, book.getImage());
        assertEquals(nbPages, book.nbPages());
        assertEquals(nbPages, book.getNbPages());
        assertEquals(publishers, book.publishers());
        assertEquals(publishDate, book.publishDate());
        assertEquals(publishDate, book.getPublishDate());
        assertEquals(addedDate, book.addedDate());
        assertEquals(addedDate, book.getAddedDate());
    }

    @Test
    @DisplayName("Book records with same values should be equal")
    void testBookEquality() {
        // Arrange
        LocalDate publishDate = LocalDate.of(2023, 1, 1);
        LocalDate addedDate = LocalDate.now();
        Book book1 = new Book(9781234567897L, "Author", "Title", "Summary", "image.jpg", 300, "Publisher", publishDate, addedDate);
        Book book2 = new Book(9781234567897L, "Author", "Title", "Summary", "image.jpg", 300, "Publisher", publishDate, addedDate);
        Book differentBook = new Book(1234567890123L, "Another Author", "Another Title", "Another Summary", "different.jpg", 400, "Another Publisher", publishDate, addedDate);

        // Assert
        assertEquals(book1, book2, "Books with identical attributes should be equal");
        assertNotEquals(book1, differentBook, "Books with different attributes should not be equal");
        assertEquals(book1.hashCode(), book2.hashCode(), "Equal books should have the same hash code");
    }

    @Test
    @DisplayName("Book toString method should contain book information")
    void testBookToString() {
        // Arrange
        LocalDate publishDate = LocalDate.of(2023, 1, 1);
        LocalDate addedDate = LocalDate.of(2023, 1, 2);
        Book book = new Book(9781234567897L, "Author", "Title", "Summary", "image.jpg", 300, "Publisher", publishDate, addedDate);

        // Act
        String bookString = book.toString();

        // Assert
        assertTrue(bookString.contains("9781234567897"), "toString should contain ISBN");
        assertTrue(bookString.contains("Author"), "toString should contain author");
        assertTrue(bookString.contains("Title"), "toString should contain title");
    }
}