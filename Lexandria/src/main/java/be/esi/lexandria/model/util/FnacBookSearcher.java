package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class FnacBookSearcher implements WebSearcher{


    @Override
    public void getBookResults(String ISBN) {
        // Construction d'URL de recherche pré-remplie
        String fnacSearchURL = "https://www.fnac.com/SearchResult/ResultList.aspx?Search="
                               + URLEncoder.encode(ISBN, StandardCharsets.UTF_8);

        try {
            Desktop.getDesktop().browse(new URI(fnacSearchURL));
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (URISyntaxException e) {
            System.err.println("Error : "+ e);

        }

    }
}
