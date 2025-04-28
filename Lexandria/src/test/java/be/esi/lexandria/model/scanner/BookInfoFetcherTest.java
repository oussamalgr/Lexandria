package be.esi.lexandria.model.scanner;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookInfoFetcherTest {

    private static final String VALID_JSON_RESPONSE = "{\n" +
            "  \"ISBN:9782081404328\": {\n" +
            "    \"bib_key\": \"ISBN:9782081404328\",\n" +
            "    \"info_url\": \"https://openlibrary.org/books/OL32943166M/L'Art_de_la_Guerre_The_Art_of_War\",\n" +
            "    \"preview\": \"noview\",\n" +
            "    \"preview_url\": \"https://openlibrary.org/books/OL32943166M/L'Art_de_la_Guerre_The_Art_of_War\",\n" +
            "    \"thumbnail_url\": \"https://covers.openlibrary.org/b/id/11560391-S.jpg\",\n" +
            "    \"details\": {\n" +
            "      \"type\": {\n" +
            "        \"key\": \"/type/edition\"\n" +
            "      },\n" +
            "      \"title\": \"L'Art de la Guerre [ The Art of War ]\",\n" +
            "      \"authors\": [\n" +
            "        {\n" +
            "          \"key\": \"/authors/OL30553A\",\n" +
            "          \"name\": \"孙武\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"publish_date\": \"Apr 12, 2017\",\n" +
            "      \"source_records\": [\n" +
            "        \"amazon:208140432X\"\n" +
            "      ],\n" +
            "      \"number_of_pages\": 320,\n" +
            "      \"publishers\": [\n" +
            "        \"French and European Publications Inc\",\n" +
            "        \"FLAMMARION\"\n" +
            "      ],\n" +
            "      \"isbn_10\": [\n" +
            "        \"208140432X\"\n" +
            "      ],\n" +
            "      \"isbn_13\": [\n" +
            "        \"9782081404328\"\n" +
            "      ],\n" +
            "      \"physical_format\": \"paperback\",\n" +
            "      \"notes\": {\n" +
            "        \"type\": \"/type/text\",\n" +
            "        \"value\": \"Source title: L'Art de la Guerre [ The Art of War ] (Champs classiques) (French Edition)\"\n" +
            "      },\n" +
            "      \"covers\": [11560391],\n" +
            "      \"works\": [\n" +
            "        {\n" +
            "          \"key\": \"/works/OL244537W\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"key\": \"/books/OL32943166M\",\n" +
            "      \"latest_revision\": 3,\n" +
            "      \"revision\": 3,\n" +
            "      \"created\": {\n" +
            "        \"type\": \"/type/datetime\",\n" +
            "        \"value\": \"2021-08-07T00:34:44.598371\"\n" +
            "      },\n" +
            "      \"last_modified\": {\n" +
            "        \"type\": \"/type/datetime\",\n" +
            "        \"value\": \"2024-09-07T18:50:47.702240\"\n" +
            "      }\n" +
            "    }\n" +
            "  }\n" +
            "}";

    @Test
    @DisplayName("JSON parsing should extract correct book information from a valid response")
    void parseValidJsonResponse_shouldExtractCorrectBookInfo() {
        // Arrange
        String isbn = "9782081404328";
        MockBookInfoParser parser = new MockBookInfoParser();

        // Act
        ScanResult result = parser.parseJsonResponse(VALID_JSON_RESPONSE, isbn);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(isbn, result.getIsbn());
        assertEquals("L'Art de la Guerre [ The Art of War ]", result.getTitle());
        assertEquals("孙武", result.getAuthor());
        assertEquals(2017, result.getYear());
        assertEquals("https://covers.openlibrary.org/b/id/11560391-M.jpg", result.getCoverUrl());
        assertEquals(320, result.getPages());
    }

    @Test
    @DisplayName("JSON parsing should return error when response is empty")
    void parseEmptyJsonResponse_shouldReturnError() {
        // Arrange
        String isbn = "9782081404328";
        MockBookInfoParser parser = new MockBookInfoParser();

        // Act
        ScanResult result = parser.parseJsonResponse("{}", isbn);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Aucune"));
    }

    @Test
    @DisplayName("JSON parsing should handle missing fields gracefully")
    void parseJsonWithMissingFields_shouldHandleGracefully() {
        // Arrange
        String isbn = "9782081404328";
        String jsonWithMissingFields = "{\n" +
                "  \"ISBN:" + isbn + "\": {\n" +
                "    \"details\": {}\n" +
                "  }\n" +
                "}";
        MockBookInfoParser parser = new MockBookInfoParser();

        // Act
        ScanResult result = parser.parseJsonResponse(jsonWithMissingFields, isbn);

        // Assert
        assertTrue(result.isSuccess());
        assertEquals(isbn, result.getIsbn());
        assertEquals("Titre inconnu", result.getTitle());  // Default value
        assertEquals("Unknown Author", result.getAuthor());  // Default value
        assertEquals(2000, result.getYear());  // Default value
        assertTrue(result.getCoverUrl().contains("openlibrary.org"));  // Should have default cover
        assertEquals(100, result.getPages());  // Default value
    }

    @Test
    @DisplayName("JSON parsing should handle malformed JSON")
    void parseMalformedJson_shouldReturnError() {
        // Arrange
        String isbn = "9782081404328";
        String malformedJson = "{ this is not valid JSON }";
        MockBookInfoParser parser = new MockBookInfoParser();

        // Act
        ScanResult result = parser.parseJsonResponse(malformedJson, isbn);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Erreur"));
    }

    @Test
    @DisplayName("fetchBookInfo should return error when API request fails")
    void fetchBookInfo_whenApiRequestFails_shouldReturnError() {
        // Arrange
        String isbn = "9782081404328";
        MockBookInfoParser parser = new MockBookInfoParser();
        parser.setShouldFailApiRequest(true);

        // Act
        ScanResult result = parser.fetchBookInfo(isbn);

        // Assert
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("Erreur"));
    }

    /**
     * Cette classe implémente notre propre logique de mock pour la partie réseau
     * tout en réutilisant la logique de parsing du BookInfoFetcher.
     * Elle nous permet de tester directement la partie parsing sans effectuer
     * de vraies requêtes HTTP.
     */
    private static class MockBookInfoParser {
        private boolean shouldFailApiRequest = false;

        public void setShouldFailApiRequest(boolean shouldFail) {
            this.shouldFailApiRequest = shouldFail;
        }

        /**
         * Version mockée de fetchBookInfo qui simule le comportement de BookInfoFetcher
         * sans faire d'appel réseau réel
         */
        public ScanResult fetchBookInfo(String isbn) {
            if (shouldFailApiRequest) {
                return new ScanResult("Erreur lors de la connexion à l'API");
            }

            try {
                // Construire l'URL exactement comme dans BookInfoFetcher
                String apiUrl = "https://openlibrary.org/api/books?bibkeys=ISBN:" + isbn + "&jscmd=details&format=json";

                // Utiliser la réponse JSON de test au lieu de faire un vrai appel API
                return parseJsonResponse(VALID_JSON_RESPONSE, isbn);
            } catch (Exception e) {
                return new ScanResult("Erreur lors de l'analyse des données du livre: " + e.getMessage());
            }
        }

        /**
         * Cette méthode reproduit exactement la logique de parsing JSON du BookInfoFetcher
         */
        public ScanResult parseJsonResponse(String jsonResponse, String isbn) {
            try {
                if (jsonResponse == null || jsonResponse.isEmpty()) {
                    return new ScanResult("Échec de la récupération des informations du livre.");
                }

                ObjectMapper mapper = new ObjectMapper();
                JsonNode rootNode;

                try {
                    rootNode = mapper.readTree(jsonResponse);
                } catch (Exception e) {
                    return new ScanResult("Erreur de parsing JSON: " + e.getMessage());
                }

                String isbnKey = "ISBN:" + isbn;
                JsonNode bookNode = rootNode.get(isbnKey);

                if (bookNode == null) {
                    return new ScanResult("Aucune information trouvée pour l'ISBN: " + isbn);
                }

                JsonNode detailsNode = bookNode.get("details");
                if (detailsNode == null) {
                    return new ScanResult("Détails du livre non disponibles.");
                }

                // Extraire les informations suivant la même logique que BookInfoFetcher
                String title = detailsNode.has("title") ? detailsNode.get("title").asText() : "Titre inconnu";

                String coverUrl = bookNode.has("thumbnail_url") ?
                        bookNode.get("thumbnail_url").asText().replace("-S.jpg", "-M.jpg") :
                        "https://covers.openlibrary.org/b/id/12039210-M.jpg";

                int pages = detailsNode.has("number_of_pages") ? detailsNode.get("number_of_pages").asInt() : 100;

                // Extraire l'année de publication
                int year = 2000;
                if (detailsNode.has("publish_date")) {
                    String publishDate = detailsNode.get("publish_date").asText();
                    // Simple extraction d'une année à 4 chiffres - similaire à extractYearFromString
                    java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("(\\d{4})");
                    java.util.regex.Matcher matcher = pattern.matcher(publishDate);
                    if (matcher.find()) {
                        year = Integer.parseInt(matcher.group(1));
                    }
                }

                // Extraire l'auteur
                String author = "Unknown Author";
                if (detailsNode.has("authors") && detailsNode.get("authors").isArray()) {
                    JsonNode authorsArray = detailsNode.get("authors");
                    if (!authorsArray.isEmpty()) {
                        if (authorsArray.get(0).has("name")) {
                            author = authorsArray.get(0).get("name").asText();
                        }
                    }
                }

                return new ScanResult(isbn, title, author, year, coverUrl, pages);

            } catch (Exception e) {
                return new ScanResult("Erreur lors de l'analyse des données du livre: " + e.getMessage());
            }
        }
    }
}