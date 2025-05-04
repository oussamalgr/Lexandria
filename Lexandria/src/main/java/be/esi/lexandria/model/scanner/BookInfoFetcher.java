package be.esi.lexandria.model.scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Retrieves book information from an ISBN using the OpenLibrary API.
 * <p>
 * This class is responsible for fetching book details such as title, author,
 * publication year, cover image URL, and page count when provided with an ISBN.
 * It communicates with the OpenLibrary API to retrieve this information.
 */
public class BookInfoFetcher {

    /**
     * Retrieves book information from an ISBN.
     * <p>
     * This method connects to the OpenLibrary API to fetch details about a book
     * identified by its ISBN. It parses the JSON response and extracts relevant
     * information such as title, author, publication year, cover image URL, and
     * page count.
     *
     * @param isbn The ISBN of the book to look up
     * @return A ScanResult object containing the book information if found,
     * or a ScanResult with an error message if the book could not be found
     */
    public ScanResult fetchBookInfo(String isbn) {
        try {
            String apiUrl = buildApiUrl(isbn);
            String jsonResponse = fetchJsonFromApi(apiUrl);
            if (isResponseEmpty(jsonResponse)) {
                return new ScanResult("Échec de la récupération des informations du livre.");
            }
            JsonNode rootNode = parseJsonResponse(jsonResponse);
            JsonNode bookNode = getBookNode(rootNode, isbn);
            if (bookNode == null) {
                return new ScanResult("Aucune information trouvée pour l'ISBN: " + isbn);
            }
            JsonNode detailsNode = bookNode.get("details");
            if (detailsNode == null) {
                return new ScanResult("Détails du livre non disponibles.");
            }
            return buildScanResult(isbn, bookNode, detailsNode);
        } catch (Exception e) {
            return new ScanResult("Erreur lors de l'analyse des données du livre: " + e.getMessage());
        }
    }

    /**
     * Builds the API URL for the OpenLibrary service based on the ISBN.
     *
     * @param isbn The ISBN to build the URL for
     * @return The complete API URL string
     */
    private String buildApiUrl(String isbn) {
        return "https://openlibrary.org/api/books?bibkeys=ISBN:" + isbn + "&jscmd=details&format=json";
    }

    /**
     * Checks if the JSON response from the API is empty.
     *
     * @param jsonResponse The JSON response string to check
     * @return true if the response is null or empty, false otherwise
     */
    private boolean isResponseEmpty(String jsonResponse) {
        return jsonResponse == null || jsonResponse.isEmpty();
    }

    /**
     * Parses the JSON response from the API.
     *
     * @param jsonResponse The JSON response string to parse
     * @return A JsonNode containing the parsed JSON
     * @throws IOException If there is an error parsing the JSON
     */
    private JsonNode parseJsonResponse(String jsonResponse) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readTree(jsonResponse);
    }

    /**
     * Gets the book node from the root JSON node based on the ISBN.
     *
     * @param rootNode The root JSON node
     * @param isbn     The ISBN to look for
     * @return The book node if found, null otherwise
     */
    private JsonNode getBookNode(JsonNode rootNode, String isbn) {
        String isbnKey = "ISBN:" + isbn;
        return rootNode.get(isbnKey);
    }

    /**
     * Builds a ScanResult object from the book information.
     *
     * @param isbn        The ISBN of the book
     * @param bookNode    The book JSON node
     * @param detailsNode The details JSON node
     * @return A ScanResult containing the book information
     */
    private ScanResult buildScanResult(String isbn, JsonNode bookNode, JsonNode detailsNode) {
        String title = detailsNode.has("title") ? detailsNode.get("title").asText() : "Titre inconnu";
        String coverUrl = extractCoverUrl(bookNode);
        int pages = detailsNode.has("number_of_pages") ? detailsNode.get("number_of_pages").asInt() : 100;

        int year = extractPublicationYear(detailsNode);
        String author = extractAuthor(detailsNode);

        return new ScanResult(isbn, title, author, year, coverUrl, pages);
    }

    /**
     * Extracts the cover URL from the book JSON node.
     *
     * @param bookNode The book JSON node
     * @return The cover URL string, or a default cover URL if none was found
     */
    private String extractCoverUrl(JsonNode bookNode) {
        return bookNode.has("thumbnail_url") ?
                bookNode.get("thumbnail_url").asText().replace("-S.jpg", "-M.jpg") :
                "https://covers.openlibrary.org/b/id/12039210-M.jpg";
    }


    /**
     * Fetches JSON data from an API URL.
     *
     * @param apiUrl The URL to fetch data from
     * @return The JSON response as a string, or null if an error occurred
     */
    private String fetchJsonFromApi(String apiUrl) {
        try {
            HttpURLConnection connection = initializeConnection(apiUrl);
            int responseCode = connection.getResponseCode();

            if (responseCode == HttpURLConnection.HTTP_OK) {
                return readResponse(connection);
            } else {
                handleErrorResponse(responseCode);
                return null;
            }
        } catch (IOException e) {
            System.out.println("Erreur fetch json from api : " + e.getMessage());
            return null;
        }
    }

    /**
     * Initializes an HTTP connection to the API.
     *
     * @param apiUrl The URL to connect to
     * @return An initialized HttpURLConnection
     * @throws IOException If there is an error opening the connection
     */
    private HttpURLConnection initializeConnection(String apiUrl) throws IOException {
        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        return connection;
    }

    /**
     * Reads the HTTP response from a connection.
     *
     * @param connection The HTTP connection to read from
     * @return The response as a string
     * @throws IOException If there is an error reading the response
     */
    private String readResponse(HttpURLConnection connection) throws IOException {
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
        }
        return response.toString();
    }

    /**
     * Handles error responses from the API.
     *
     * @param responseCode The HTTP response code
     */
    private void handleErrorResponse(int responseCode) {
        System.err.println("API request failed with response code: " + responseCode);
    }

    /**
     * Extracts the publication year from the book details.
     *
     * @param detailsNode The details JSON node
     * @return The publication year as an integer, or a default year if not found
     */
    private int extractPublicationYear(JsonNode detailsNode) {
        int year = 2000;  // Année par défaut
        if (detailsNode.has("publish_date")) {
            String publishDate = detailsNode.get("publish_date").asText();
            year = extractYearFromString(publishDate, year);
        }
        return year;
    }

    /**
     * Extracts a year from a string containing a date.
     *
     * @param publishDate The string containing the date
     * @param defaultYear The default year to return if extraction fails
     * @return The extracted year, or the default year if extraction failed
     */
    private int extractYearFromString(String publishDate, int defaultYear) {
        int year;
        Pattern pattern = Pattern.compile("(\\d{4})");
        Matcher matcher = pattern.matcher(publishDate);
        if (matcher.find()) {
            year = parseYear(matcher.group(1), defaultYear);
        } else {
            year = tryExtractYearFromFormat(publishDate, defaultYear);
        }
        return year;
    }

    /**
     * Parses a year string to an integer.
     *
     * @param yearString  The year string to parse
     * @param defaultYear The default year to return if parsing fails
     * @return The parsed year, or the default year if parsing failed
     */
    private int parseYear(String yearString, int defaultYear) {
        try {
            return Integer.parseInt(yearString);
        } catch (NumberFormatException e) {
            return defaultYear;
        }
    }

    /**
     * Attempts to extract a year from a formatted date string.
     *
     * @param publishDate The date string to extract from
     * @param defaultYear The default year to return if extraction fails
     * @return The extracted year, or the default year if extraction failed
     */
    private int tryExtractYearFromFormat(String publishDate, int defaultYear) {
        int year = defaultYear;
        String[] parts = publishDate.split("[-\\s]");
        if (parts.length > 0) {
            year = parseYear(parts[0], defaultYear);
            if (year == defaultYear && parts.length > 1) {
                year = parseYear(parts[parts.length - 1], defaultYear);
            }
        }
        return year;
    }


    /**
     * Extracts author information from the book details.
     *
     * @param detailsNode The details JSON node
     * @return The author's name, or "Unknown Author" if not found
     */
    private String extractAuthor(JsonNode detailsNode) {
        String author = "Unknown Author";

        // Vérifier si le tableau des auteurs existe et n'est pas vide
        if (detailsNode.has("authors") && detailsNode.get("authors").isArray()) {
            JsonNode authorsArray = detailsNode.get("authors");
            if (!authorsArray.isEmpty()) {
                if (authorsArray.get(0).has("name")) {
                    author = authorsArray.get(0).get("name").asText();
                }
            }
        }

        return author;
    }
}