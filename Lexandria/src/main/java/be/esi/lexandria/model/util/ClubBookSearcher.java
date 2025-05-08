package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
/**
 * Implementation of {@link WebSearcher} that performs a book search on the Club website
 * using a given ISBN.
 *
 * <p>This class builds a search URL for Club and opens the user's default browser to display the results.
 */
public class ClubBookSearcher implements WebSearcher {

    /**
     * Builds a Club search URL using the provided ISBN.
     *
     * @param ISBN The ISBN of the book to search for.
     * @return A complete URL that performs a search on Club for the given ISBN.
     */
    public String buildSearchUrl(String ISBN) {
        return "https://www.club.be/c/search?filter=search(" + ISBN +
               ")&page=1&page_size=24&sort=RelevanceClub&sort_type=desc";
    }

    @Override
    public void getBookResults(String ISBN) {
        String clubSearchUrl = buildSearchUrl(ISBN);
        try {
            Desktop.getDesktop().browse(new URI(clubSearchUrl));
        } catch (IOException | URISyntaxException e) {
            System.err.println("Error : " + e);
        }
    }

}
