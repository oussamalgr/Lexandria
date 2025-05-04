package be.esi.lexandria.model.util;

import java.awt.*;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;

public class ClubBookSearcher implements WebSearcher {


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
