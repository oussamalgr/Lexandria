package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Implementation of {@link WebSearcher} that performs a book search on the Amazon website
 * using a given ISBN.
 *
 * <p>This class builds a search URL for Amazon and opens the user's default browser to display the results.
 */
public class AmazonBookSearcher implements WebSearcher{


    /**
     * Builds a Amazon search URL using the provided ISBN.
     *
     * @param ISBN The ISBN of the book to search for.
     * @return A complete URL that performs a search on Amazon for the given ISBN.
     */
    public String buildSearchUrl(String ISBN) {
        return "https://www.amazon.fr/s?k=" + URLEncoder.encode(ISBN, StandardCharsets.UTF_8);
    }


    @Override
    public void getBookResults(String ISBN) {
        String amazonSearchURL = buildSearchUrl(ISBN);

        // Ouvrir l'URL dans le navigateur par défaut si possible
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            try {
                Desktop.getDesktop().browse(new URI(amazonSearchURL));
            } catch (IOException | URISyntaxException e) {
                System.err.println("Error : " + e);
            }
        }
    }

}
