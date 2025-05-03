package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class AmazonBookSearcher implements WebSearcher{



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
