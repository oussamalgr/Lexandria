package be.esi.lexandria.model.util;

public interface WebSearcher {

    /**
     * Opens the default web browser to display website search results for the provided ISBN.
     *
     * @param ISBN The ISBN of the book to search for.
     */
    void  getBookResults(String ISBN);

    /**
     * Builds a website search URL using the provided ISBN.
     *
     * @param ISBN The ISBN of the book to search for.
     * @return A complete URL that performs a search on Fnac for the given ISBN.
     */
    String buildSearchUrl(String ISBN);
}
