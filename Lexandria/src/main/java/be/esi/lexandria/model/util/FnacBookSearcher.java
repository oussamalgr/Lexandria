package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;


/**
 * Implementation of {@link WebSearcher} that performs a book search on the Fnac website
 * using a given ISBN.
 *
 * <p>This class builds a search URL for Fnac and opens the user's default browser to display the results.
 */
public class FnacBookSearcher implements WebSearcher{

    /**
     * Builds a Fnac search URL using the provided ISBN.
     *
     * @param ISBN The ISBN of the book to search for.
     * @return A complete URL that performs a search on Fnac for the given ISBN.
     */
    public String buildSearchUrl(String ISBN) {
        return "https://www.fnac.com/SearchResult/ResultList.aspx?Search="
               + URLEncoder.encode(ISBN, StandardCharsets.UTF_8);
    }



    @Override
    public void getBookResults(String ISBN) {
        String fnacSearchURL = buildSearchUrl(ISBN);
        try {
            Desktop.getDesktop().browse(new URI(fnacSearchURL));
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (URISyntaxException e) {
            System.err.println("Error : " + e);
        }
    }
}
