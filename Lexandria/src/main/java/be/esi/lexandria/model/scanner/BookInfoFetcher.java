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
 * Classe responsable de récupérer les informations d'un livre à partir d'un ISBN
 * Utilise l'API OpenLibrary pour obtenir les détails du livre
 */
public class BookInfoFetcher {

    /**
     * Récupère les informations d'un livre à partir de son ISBN
     *
     * @param isbn L'ISBN du livre
     * @return Un objet ScanResult contenant les informations du livre ou une erreur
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

    private String buildApiUrl(String isbn) {
        return "https://openlibrary.org/api/books?bibkeys=ISBN:" + isbn + "&jscmd=details&format=json";
    }

    private boolean isResponseEmpty(String jsonResponse) {
        return jsonResponse == null || jsonResponse.isEmpty();
    }

    private JsonNode parseJsonResponse(String jsonResponse) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.readTree(jsonResponse);
    }

    private JsonNode getBookNode(JsonNode rootNode, String isbn) {
        String isbnKey = "ISBN:" + isbn;
        return rootNode.get(isbnKey);
    }

    private ScanResult buildScanResult(String isbn, JsonNode bookNode, JsonNode detailsNode) {
        String title = detailsNode.has("title") ? detailsNode.get("title").asText() : "Titre inconnu";
        String coverUrl = extractCoverUrl(bookNode);
        int pages = detailsNode.has("number_of_pages") ? detailsNode.get("number_of_pages").asInt() : 100;

        int year = extractPublicationYear(detailsNode);
        String author = extractAuthor(detailsNode);

        return new ScanResult(isbn, title, author, year, coverUrl, pages);
    }

    private String extractCoverUrl(JsonNode bookNode) {
        return bookNode.has("thumbnail_url") ?
                bookNode.get("thumbnail_url").asText().replace("-S.jpg", "-M.jpg") :
                "https://covers.openlibrary.org/b/id/12039210-M.jpg";
    }


    /**
     * Récupère les données JSON à partir d'une URL d'API
     *
     * @param apiUrl L'URL de l'API
     * @return La réponse JSON sous forme de chaîne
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

    private HttpURLConnection initializeConnection(String apiUrl) throws IOException {
        URL url = new URL(apiUrl);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        return connection;
    }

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

    private void handleErrorResponse(int responseCode) {
        System.err.println("API request failed with response code: " + responseCode);
    }

    /**
     * Extrait l'année de publication à partir des détails du livre
     *
     * @param detailsNode Le nœud JSON contenant les détails du livre
     * @return L'année de publication
     */
    private int extractPublicationYear(JsonNode detailsNode) {
        int year = 2000;  // Année par défaut
        if (detailsNode.has("publish_date")) {
            String publishDate = detailsNode.get("publish_date").asText();
            year = extractYearFromString(publishDate, year);
        }
        return year;
    }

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

    private int parseYear(String yearString, int defaultYear) {
        try {
            return Integer.parseInt(yearString);
        } catch (NumberFormatException e) {
            return defaultYear;  // En cas d'erreur, garder la valeur par défaut
        }
    }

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
     * Extrait les informations d'auteur à partir des détails du livre
     *
     * @param detailsNode Le nœud JSON contenant les détails du livre
     * @return Le nom de l'auteur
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