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
 * Generates reading statistics and exports them to CSV format.
 * <p>
 * This class collects information about a user's reading habits such as the number
 * of books in different statuses (e.g., in progress, finished, abandoned) and
 * exports this information to a CSV file that is saved on the user's desktop.
 */
public class ReadingStatisticsGenerator {
    private final DataAccessFacade dataAccessFacade;

    /**
     * Constructor for the statistics generator.
     *
     * @param dataAccessFacade The data access facade used to retrieve reading statistics
     * @throws NullPointerException If the provided facade is null
     */
    public ReadingStatisticsGenerator(DataAccessFacade dataAccessFacade) {
        if (dataAccessFacade == null) {
            throw new NullPointerException("No null facade is valid");
        }
        this.dataAccessFacade = dataAccessFacade;
    }

    /**
     * Generates statistics and exports them to a CSV file on the desktop.
     *
     * @return The path to the generated CSV file
     * @throws IOException If an error occurs during file writing
     */
    private String generateAndExportStatistics() throws IOException {
        ReadingStatistics statistics = collectStatistics();
        return exportToCsv(statistics);
    }

    /**
     * Collects reading statistics for the current user.
     * <p>
     * Gathers information about the user's books, including:
     * - Total number of books
     * - Number of books in progress
     * - Number of finished books
     * - Number of favorite books
     * - Number of abandoned books
     * </p>
     *
     * @return A ReadingStatistics object containing the collected data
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
     * Exports the reading statistics to a CSV file on the user's desktop.
     * <p>
     * The file is named with a timestamp to ensure uniqueness.
     * Format: "statistiques_lecture_yyyyMMdd_HHmmss.csv"
     * </p>
     *
     * @param statistics The statistics to export
     * @return The path to the generated CSV file
     * @throws IOException If an error occurs during file writing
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
     * Main method to generate statistics for the current user.
     * <p>
     * This method can be linked to a button click in the user interface.
     * </p>
     *
     * @return The path to the generated CSV file
     * @throws IOException If an error occurs during file writing
     */
    String generateStatisticsForUser() throws IOException {
        return generateAndExportStatistics();
    }
}