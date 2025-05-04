package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class FnacBookSearcher implements WebSearcher{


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
