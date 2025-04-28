package be.esi.lexandria.model.stats;

import be.esi.lexandria.model.dto.ReadingStatistics;
import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.repository.UserBookRepository;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Classe qui génère des statistiques de lecture et les exporte au format CSV.
 */
public class ReadingStatisticsGenerator {
    private final DataAccessFacade dataAccessFacade;

    public ReadingStatisticsGenerator(DataAccessFacade dataAccessFacade) {
        if (dataAccessFacade == null) {
            throw new NullPointerException("No null facade is valid");
        }
        this.dataAccessFacade = dataAccessFacade;
    }

    /**
     * Génère les statistiques de lecture et les exporte vers un fichier CSV sur le bureau.
     *
     * @return Le chemin vers le fichier CSV généré
     * @throws IOException Si une erreur survient lors de l'écriture du fichier
     */
    private String generateAndExportStatistics() throws IOException {
        ReadingStatistics statistics = collectStatistics();
        return exportToCsv(statistics);
    }

    /**
     * Collecte les statistiques de lecture pour l'utilisateur.
     *
     * @return Un objet ReadingStatistics contenant les données de lecture de l'utilisateur
     */
    private ReadingStatistics collectStatistics() {
        int totalBooks = dataAccessFacade.findAllUserBooks().size();
        int booksInProgress = dataAccessFacade.findInProgressBooks().size();
        int booksFinished = dataAccessFacade.findFinishedBooks().size();
        int favoriteBooks = dataAccessFacade.findFavoriteBooks().size();
        int booksAbandoned = dataAccessFacade.findAbandonedBooks().size();

        return new ReadingStatistics(
                totalBooks,
                booksInProgress,
                booksFinished,
                favoriteBooks,
                booksAbandoned
        );
    }

    /**
     * Exporte les statistiques de lecture vers un fichier CSV sur le bureau.
     *
     * @param statistics Les statistiques à exporter
     * @return Le chemin vers le fichier CSV généré
     * @throws IOException Si une erreur survient lors de l'écriture du fichier
     */
    private String exportToCsv(ReadingStatistics statistics) throws IOException {
        // Obtenir le chemin du bureau
        String desktopPath = System.getProperty("user.home") + File.separator + "Desktop";

        // Créer un nom de fichier avec horodatage pour garantir l'unicité
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        String fileName = "statistiques_lecture_" + timestamp + ".csv";

        // Créer le chemin complet du fichier
        String filePath = desktopPath + File.separator + fileName;

        // Créer le fichier et écrire les statistiques
        try (FileWriter writer = new FileWriter(filePath, StandardCharsets.UTF_8)) {
            // Écrire l'en-tête CSV
            writer.write("Catégorie,Nombre\n");

            // Écrire les données statistiques
            writer.write("Nombre total de livres : " + statistics.getTotalBooks() + "\n");
            writer.write("Livres en cours de lecture : " + statistics.getBooksInProgress() + "\n");
            writer.write("Livres terminés : " + statistics.getBooksFinished() + "\n");
            writer.write("Livres favoris : " + statistics.getFavoriteBooks() + "\n");
            writer.write("Livres abandonnés : " + statistics.getBooksAbandoned() + "\n");
        }

        return filePath;
    }

    /**
     * Méthode principale pour générer des statistiques pour un utilisateur.
     * Cette méthode peut être liée à un clic sur un bouton dans l'interface utilisateur.
     *
     * @return Le chemin vers le fichier CSV généré
     * @throws IOException Si une erreur survient lors de l'écriture du fichier
     */
    String generateStatisticsForUser() throws IOException {
        return generateAndExportStatistics();
    }
}