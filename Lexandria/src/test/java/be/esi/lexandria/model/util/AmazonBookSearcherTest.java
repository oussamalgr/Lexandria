package be.esi.lexandria.model.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AmazonBookSearcherTest {

    @Test
    void buildSearchUrl_returnsCorrectUrl() {
        AmazonBookSearcher searcher = new AmazonBookSearcher();
        String isbn = "9782253006329";

        String expected = "https://www.amazon.fr/s?k=9782253006329";
        String actual = searcher.buildSearchUrl(isbn);

        assertEquals(expected, actual);
    }

}