package be.esi.lexandria.model.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClubBookSearcherTest {
    @Test
    void buildSearchUrl_returnsCorrectUrl() {
        ClubBookSearcher searcher = new ClubBookSearcher();
        String isbn = "9782253006329";

        String expected = "https://www.club.be/c/search?filter=search(9782253006329)&page=1&page_size=24&sort=RelevanceClub&sort_type=desc";
        String actual = searcher.buildSearchUrl(isbn);

        assertEquals(expected, actual);
    }
}