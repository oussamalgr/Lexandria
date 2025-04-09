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
            // Construire l'URL de l'API
            String apiUrl = "https://openlibrary.org/api/books?bibkeys=ISBN:" + isbn + "&jscmd=details&format=json";

            // Récupérer les données JSON
            String jsonResponse = fetchJsonFromApi(apiUrl);

            if (jsonResponse == null || jsonResponse.isEmpty()) {
                return new ScanResult("Échec de la récupération des informations du livre.");
            }

            // Parser la réponse JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode = mapper.readTree(jsonResponse);

            // Obtenir le nœud ISBN
            String isbnKey = "ISBN:" + isbn;
            JsonNode bookNode = rootNode.get(isbnKey);

            if (bookNode == null) {
                return new ScanResult("Aucune information trouvée pour l'ISBN: " + isbn);
            }

            // Obtenir le nœud details
            JsonNode detailsNode = bookNode.get("details");

            if (detailsNode == null) {
                return new ScanResult("Détails du livre non disponibles.");
            }

            // Extraire les informations du livre
            String title = detailsNode.has("title") ? detailsNode.get("title").asText() : "Titre inconnu";
            String coverUrl = bookNode.has("thumbnail_url") ?
                    bookNode.get("thumbnail_url").asText().replace("-S.jpg", "-M.jpg") :
                    "https://covers.openlibrary.org/b/id/12039210-M.jpg";
            int pages = detailsNode.has("number_of_pages") ?
                    detailsNode.get("number_of_pages").asInt() : 100;

            // Extractions supplémentaires
            int year = extractPublicationYear(detailsNode);
            String author = extractAuthor(detailsNode);

            // Créer et retourner le résultat
            return new ScanResult(isbn, title, author, year, coverUrl, pages);

        } catch (Exception e) {
            return new ScanResult("Erreur lors de l'analyse des données du livre: " + e.getMessage());
        }
    }

    /**
     * Récupère les données JSON à partir d'une URL d'API
     *
     * @param apiUrl L'URL de l'API
     * @return La réponse JSON sous forme de chaîne
     */
    private String fetchJsonFromApi(String apiUrl) {
        StringBuilder response = new StringBuilder();
        try {
            URL url = new URL(apiUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(connection.getInputStream()));
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return response.toString();
            } else {
                System.err.println("API request failed with response code: " + responseCode);
                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Extrait l'année de publication à partir des détails du livre
     * @param detailsNode Le nœud JSON contenant les détails du livre
     * @return L'année de publication
     */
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

            // Essayer de trouver un motif d'année dans la chaîne
            Pattern pattern = Pattern.compile("(\\d{4})");
            Matcher matcher = pattern.matcher(publishDate);

            if (matcher.find()) {
                try {
                    year = Integer.parseInt(matcher.group(1));
                } catch (NumberFormatException e) {
                    // Garder l'année par défaut
                }
            } else {
                // Essayer d'extraire l'année du format comme "2004-09"
                String[] parts = publishDate.split("[-\\s]");  // Diviser par tiret ou espace
                if (parts.length > 0) {
                    try {
                        // Essayer d'analyser la première partie comme une année
                        year = Integer.parseInt(parts[0]);
                    } catch (NumberFormatException e) {
                        // Si cela échoue et c'est un format comme "September 2004"
                        if (parts.length > 1) {
                            try {
                                year = Integer.parseInt(parts[parts.length - 1]);
                            } catch (NumberFormatException ex) {
                                // Utiliser la valeur par défaut si toutes les analyses échouent
                            }
                        }
                    }
                }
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