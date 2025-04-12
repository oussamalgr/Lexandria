package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class AmazonBookSearcher implements WebSearcher{
    @Override
    public void getBookResults(String ISBN) {
        // Amazon search url
        String amazonSearchURL = "https://www.amazon.fr/s?k=" +
                                 URLEncoder.encode(ISBN, StandardCharsets.UTF_8);

        // Open URL in system default browser
        if(Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)){
            try {
                Desktop.getDesktop().browse(new URI(amazonSearchURL));
            } catch (IOException | URISyntaxException e) {
                System.err.println("Error : "+ e);
            }
        }

    }


}
