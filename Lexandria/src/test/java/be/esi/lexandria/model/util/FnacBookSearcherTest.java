package be.esi.lexandria.model.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FnacBookSearcherTest {

    @Test
    void buildSearchUrl_returnsCorrectUrl() {
        FnacBookSearcher searcher = new FnacBookSearcher();
        String isbn = "9782253006329";

        String expected = "https://www.fnac.com/SearchResult/ResultList.aspx?Search=9782253006329";
        String actual = searcher.buildSearchUrl(isbn);

        assertEquals(expected, actual);
    }


}