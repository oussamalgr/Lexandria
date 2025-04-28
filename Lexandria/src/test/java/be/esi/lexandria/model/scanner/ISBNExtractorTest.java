package be.esi.lexandria.model.scanner;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class ISBNExtractorTest {

    private ISBNExtractor isbnExtractor;

    @BeforeEach
    void setUp() {
        isbnExtractor = new ISBNExtractor();
    }

    @Test
    @DisplayName("Extract ISBN should return correct ISBN-13 directly after ISBN tag")
    void extractISBN_withDirectISBN13_shouldReturnCorrectISBN() {
        // Arrange
        String text = "This is a book with ISBN: 9781234567897 and some more text";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }

    @Test
    @DisplayName("Extract ISBN should return correct ISBN-10 directly after ISBN tag")
    void extractISBN_withDirectISBN10_shouldReturnCorrectISBN() {
        // Arrange
        String text = "This is a book with ISBN: 0451524934 and some more text";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("0451524934", result);
    }

    @Test
    @DisplayName("Extract ISBN should handle dashed ISBN-13")
    void extractISBN_withHyphenatedISBN13_shouldReturnCorrectISBN() {
        // Arrange
        String text = "ISBN: 978-1-234-56789-7 dashed ISBN";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }

    @Test
    @DisplayName("Extract ISBN should handle dashed ISBN-10")
    void extractISBN_withHyphenatedISBN10_shouldReturnCorrectISBN() {
        // Arrange
        String text = "ISBN: 0-451-52493-4 dashed ISBN";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("0451524934", result);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "97B1234567804", "97b1234567804", "97812345678o4", "97812345678O4", "978l234567804", "978I234567804",
            "9781234s67804", "9781234S67804", "9781Z34567804", "9781z34567804",
    })
    @DisplayName("Extract ISBN should handle common OCR errors")
    void extractISBN_withOCRErrors_shouldReturnCorrectISBN(String isbn) {
        // Arrange - O instead of 0, l instead of 1, Z instead of 2, S instead of 5, B instead of 8
        // Act
        String result = isbnExtractor.extractISBN(isbn);

        // Assert
        assertEquals("9781234567804", result);
    }

    @Test
    @DisplayName("Extract ISBN should find ISBN when 'ISBN' keyword is misread")
    void extractISBN_withMisreadISBNKeyword_shouldReturnCorrectISBN() {
        // Arrange - lSBN instead of ISBN
        String text = "This book has lSBN: 9781234567897";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }

    @Test
    @DisplayName("Extract ISBN should extract ISBN-13 from a long digit sequence")
    void extractISBN_fromLongDigitSequence_shouldReturnISBN13() {
        // Arrange
        String text = "Some text 12349781234567897567890 some more text";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }

    @Test
    @DisplayName("Extract ISBN should extract ISBN-10 from a long digit sequence")
    void extractISBN_fromLongDigitSequence_shouldReturnISBN10() {
        // Arrange
        String text = "Some text 12340451524934567890 some more text";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("0451524934", result);
    }

    @Test
    @DisplayName("Extract ISBN should return empty string for null input")
    void extractISBN_withNullInput_shouldReturnEmptyString() {
        // Act
        String result = isbnExtractor.extractISBN(null);

        // Assert
        assertEquals("", result);
    }

    @Test
    @DisplayName("Extract ISBN should return empty string for empty input")
    void extractISBN_withEmptyInput_shouldReturnEmptyString() {
        // Act
        String result = isbnExtractor.extractISBN("");

        // Assert
        assertEquals("", result);
    }

    @Test
    @DisplayName("Extract ISBN should return empty string when no ISBN is found")
    void extractISBN_withNoISBN_shouldReturnEmptyString() {
        // Arrange
        String text = "This text contains no ISBN at all";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("", result);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "This book has EAN: 9781234567897",
            "EAN-13: 9781234567897 for this book",
            "ISBN-13: 9781234567897 Check this out",
            "ISBN-10: 0451524934 is the code"
    })
    @DisplayName("Extract ISBN should handle various ISBN and EAN prefixes")
    void extractISBN_withVariousPrefixes_shouldReturnISBN(String text) {
        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertTrue(result.equals("9781234567897") || result.equals("0451524934"));
    }

    @Test
    @DisplayName("Extract ISBN should handle spaces in ISBN")
    void extractISBN_withSpacesInISBN_shouldReturnCorrectISBN() {
        // Arrange
        String text = "ISBN: 978 1 234 56789 7";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }

    @Test
    @DisplayName("Extract ISBN should prioritize ISBN-13 over ISBN-10 if both are present")
    void extractISBN_withBothISBNTypes_shouldPrioritizeISBN13() {
        // Arrange
        String text = "This text has both ISBN-10: 0451524934 and ISBN-13: 9781234567897";

        // Act
        String result = isbnExtractor.extractISBN(text);

        // Assert
        assertEquals("9781234567897", result);
    }
}