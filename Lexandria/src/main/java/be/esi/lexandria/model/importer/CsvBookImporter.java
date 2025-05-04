package be.esi.lexandria.model.importer;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.repository.BookRepository;
import be.esi.lexandria.model.repository.DataAccessFacade;
import be.esi.lexandria.model.repository.UserBookRepository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Utility class for importing books from a CSV file.
 */
public class CsvBookImporter {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DataAccessFacade dataAccessFacade;
    private final int userId;

    // Compteurs pour les statistiques
    private final AtomicInteger totalBooks = new AtomicInteger(0);
    private final AtomicInteger importedBooks = new AtomicInteger(0);
    private final AtomicInteger duplicateBooks = new AtomicInteger(0);
    private final AtomicInteger errorCount = new AtomicInteger(0);

    // Pool de threads basé sur WorkStealing
    private final ExecutorService threadPool;

    /**
     * Constructor with system-adapted thread count.
     * <p>
     * Initializes the importer with a WorkStealingPool that automatically
     * adapts to the number of available cores in the system.
     * </p>
     *
     * @param dataAccessFacade The data access facade for database operations
     * @param userId           The ID of the user performing the import
     */
    public CsvBookImporter(DataAccessFacade dataAccessFacade, int userId) {
        this.dataAccessFacade = dataAccessFacade;
        this.userId = userId;
        // Utilisation explicite d'un WorkStealingPool
        this.threadPool = Executors.newWorkStealingPool();
    }

    /**
     * Analyzes the CSV file and imports the books (without progress callback).
     *
     * @param file CSV file to import
     * @return Result of the import operation
     */
    public ImportStatus importBooks(File file) {
        return importBooks(file, null);
    }

    /**
     * Analyzes the CSV file and imports the books with progress reporting.
     * <p>
     * This method parses the CSV file, extracts book information, and imports
     * the books into the database. It provides progress updates through the
     * optional callback.
     * </p>
     *
     * @param file             CSV file to import
     * @param progressCallback Optional callback for progress updates
     * @return Result of the import operation
     */
    public ImportStatus importBooks(File file, Consumer<ImportStatus> progressCallback) {
        resetCounters();

        try {
            List<Book> books = parseCSV(file);
            totalBooks.set(books.size());

            // Traiter les livres en parallèle
            processBooksList(books, progressCallback);

            // Attendre la fin de toutes les tâches
            return waitForCompletionAndGetResult();

        } catch (Exception e) {
            threadPool.shutdown();
            return createErrorStatus(e.getMessage());
        }
    }

    /**
     * Resets the counters at the beginning of the import operation.
     */
    private void resetCounters() {
        totalBooks.set(0);
        importedBooks.set(0);
        duplicateBooks.set(0);
        errorCount.set(0);
    }

    /**
     * Processes the list of books in parallel.
     *
     * @param books            List of books to process
     * @param progressCallback Optional callback for progress updates
     */
    private void processBooksList(List<Book> books, Consumer<ImportStatus> progressCallback) {
        // Traiter les livres en parallèle
        for (Book book : books) {
            threadPool.submit(() -> {
                try {
                    processBook(book);
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    System.err.println("Erreur lors du traitement du livre: " + e.getMessage());
                } finally {
                    // Mise à jour de la progression via le callback (s'il est fourni)
                    updateProgressIfNeeded(progressCallback);
                }
            });
        }

        System.out.println("Toutes les tâches d'importation ont été soumises");
    }

    /**
     * Updates the progress via the callback if provided.
     *
     * @param progressCallback The callback to update progress
     */
    private void updateProgressIfNeeded(Consumer<ImportStatus> progressCallback) {
        if (progressCallback != null) {
            ImportStatus status = new ImportStatus(
                    totalBooks.get(),
                    importedBooks.get(),
                    duplicateBooks.get(),
                    errorCount.get()
            );
            progressCallback.accept(status);
        }
    }

    /**
     * Waits for tasks to complete and returns the result.
     *
     * @return The final import status
     * @throws InterruptedException If the waiting is interrupted
     */
    private ImportStatus waitForCompletionAndGetResult() throws InterruptedException {
        System.out.println("Arrêt du pool de threads...");

        // D'abord arrêter l'acceptation de nouvelles tâches
        threadPool.shutdown();

        // Ensuite attendre la fin des tâches existantes
        System.out.println("Attente de la fin des tâches...");
        boolean terminated = threadPool.awaitTermination(5, TimeUnit.MINUTES);
        System.out.println("Fin de l'attente : " + (terminated ? "toutes les tâches terminées" : "timeout"));

        if (!terminated) {
            // Si le délai est dépassé, on force l'arrêt
            threadPool.shutdownNow();
            return createTimeoutStatus();
        }

        return createSuccessStatus();
    }

    /**
     * Creates an ImportStatus object indicating a timeout.
     *
     * @return The timeout status
     */
    private ImportStatus createTimeoutStatus() {
        return new ImportStatus(
                totalBooks.get(),
                importedBooks.get(),
                duplicateBooks.get(),
                errorCount.get(),
                "L'importation a été interrompue (délai d'attente dépassé)",
                true
        );
    }

    /**
     * Creates an ImportStatus object indicating success.
     *
     * @return The success status
     */
    private ImportStatus createSuccessStatus() {
        return new ImportStatus(
                totalBooks.get(),
                importedBooks.get(),
                duplicateBooks.get(),
                errorCount.get(),
                "Import terminé avec succès",
                true
        );
    }

    /**
     * Creates an ImportStatus object indicating an error.
     *
     * @param errorMessage The error message
     * @return The error status
     */
    private ImportStatus createErrorStatus(String errorMessage) {
        return new ImportStatus(
                totalBooks.get(),
                importedBooks.get(),
                duplicateBooks.get(),
                errorCount.get(),
                "Erreur: " + errorMessage,
                true
        );
    }

    /**
     * Processes an individual book.
     * <p>
     * It's important to note that if the book already exists in BookRepo, its data will be displayed.
     * Example: If I adapt a version of Little Red Riding Hood that is 10 pages and the one in BookRepo is 300,
     * it will display 300 pages, not 10.
     * </p>
     * <p>
     * This is because the imported book is built using the UserBook constructor with 2 parameters
     * which only uses the ISBN and current user number. All bonus info like page count, publishers, cover etc.
     * are lost and not saved. The BookRepo data will be displayed due to the join on ISBN during display
     * (BookRepo data is considered more reliable than data from an unstable CSV import).
     * </p>
     * <p>
     * However, if the book was not in BookRepo initially, the new book imported by the user will be registered
     * in BookRepo and the information imported by the user will be displayed.
     * </p>
     *
     * @param book The book to process
     */
    private void processBook(Book book) {
        // Vérifier si le livre existe déjà dans la base générale
        Optional<Book> existingBook = dataAccessFacade.findBookById(book.getIsbn());

        // Si le livre n'existe pas dans la base, l'ajouter
        if (existingBook.isEmpty()) {
            dataAccessFacade.saveBook(book);
        }

        // Vérifier si l'utilisateur a déjà ce livre
        Optional<UserBook> userHasBook = dataAccessFacade.findUserBookByID(book.getIsbn());

        // Si l'utilisateur n'a pas le livre, l'ajouter à sa bibliothèque
        if (userHasBook.isEmpty()) {
            addBookToUserLibrary(book);
        } else {
            duplicateBooks.incrementAndGet();
        }
    }

    /**
     * Adds a book to the user's library.
     *
     * @param book The book to add
     */
    private void addBookToUserLibrary(Book book) {
        // Utiliser le constructeur existant de UserBook avec seulement isbn et userId
        UserBook userBook = new UserBook(book.getIsbn(), userId);

        if (dataAccessFacade.saveUserBook(userBook)) {
            importedBooks.incrementAndGet();
        } else {
            errorCount.incrementAndGet();
        }
    }

    /**
     * Parses the CSV file and extracts book data.
     *
     * @param csvFile The CSV file to parse
     * @return List of books extracted from the CSV
     * @throws IOException If an error occurs during file reading
     */
    private List<Book> parseCSV(File csvFile) throws IOException {
        List<Book> books = new CopyOnWriteArrayList<>();
        boolean hasHeader = checkForHeader(csvFile);

        try (Stream<String> lines = Files.lines(csvFile.toPath())) {
            processFileLines(lines, hasHeader, books);
        }

        return books;
    }

    /**
     * Checks if the CSV file has a header.
     *
     * @param csvFile The CSV file to check
     * @return true if the file has a header, false otherwise
     * @throws IOException If an error occurs during file reading
     */
    private boolean checkForHeader(File csvFile) throws IOException {
        try (BufferedReader headerReader = new BufferedReader(new FileReader(csvFile))) {
            String firstLine = headerReader.readLine();
            return firstLine != null &&
                    (firstLine.toLowerCase().contains("isbn") ||
                            firstLine.toLowerCase().contains("title"));
        }
    }

    /**
     * Processes each line of the file.
     *
     * @param lines     Stream of lines from the file
     * @param hasHeader Whether the file has a header
     * @param books     List to add the parsed books to
     */
    private void processFileLines(Stream<String> lines, boolean hasHeader, List<Book> books) {
        // Sauter l'en-tête si présent
        Stream<String> dataLines = hasHeader ? lines.skip(1) : lines;

        // Traiter chaque ligne en parallèle
        AtomicInteger errorCounter = new AtomicInteger(0);

        dataLines.parallel().forEach(line -> {
            try {
                if (line != null && !line.trim().isEmpty()) {
                    Book book = parseBookLine(line);
                    if (book != null) {
                        books.add(book);
                    }
                }
            } catch (Exception e) {
                errorCounter.incrementAndGet();
                System.err.println("Erreur d'analyse de la ligne: " + e.getMessage());
            }
        });

        if (errorCounter.get() > 0) {
            System.err.println(errorCounter.get() + " erreurs rencontrées lors de l'analyse du fichier");
        }
    }

    /**
     * Parses a line from the CSV and creates a Book object.
     *
     * @param line The line to parse
     * @return The created Book object, or null if parsing failed
     */
    private Book parseBookLine(String line) {
        // Diviser la ligne en parties
        String[] parts = splitCsvLine(line);

        if (parts.length < 3) {
            return null;
        }

        try {
            long isbn = parseIsbn(parts[0]);
            String title = parseTitle(parts[1]);
            LocalDate publishDate = parsePublishDate(parts[2]);

            // Champs optionnels
            String author = parseOptionalField(parts, 3, "");
            String summary = parseOptionalField(parts, 4, "");
            String image = parseOptionalField(parts, 5, "");
            int nbPages = parsePageCount(parts, 6);
            String publishers = parseOptionalField(parts, 7, "");

            // Date d'ajout (toujours la date actuelle)
            LocalDate addedDate = LocalDate.now();

            // Créer l'objet Book
            return new Book(isbn, author, title, summary, image, nbPages, publishers, publishDate, addedDate);

        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Splits a CSV line respecting quotes.
     *
     * @param line The line to split
     * @return Array of fields from the line
     */
    private String[] splitCsvLine(String line) {
        // Diviser en respectant les guillemets dans les champs CSV
        return line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    /**
     * Parses an ISBN from a string.
     *
     * @param isbnStr The string to parse
     * @return The parsed ISBN
     * @throws NumberFormatException If parsing fails
     */
    private long parseIsbn(String isbnStr) throws NumberFormatException {
        String trimmed = isbnStr.trim();
        if (trimmed.isEmpty()) {
            throw new NumberFormatException("ISBN vide");
        }
        return Long.parseLong(trimmed);
    }

    /**
     * Parses a book title.
     *
     * @param titleStr The string to parse
     * @return The parsed title
     * @throws IllegalArgumentException If the title is empty
     */
    private String parseTitle(String titleStr) {
        String title = titleStr.trim().replace("\"", "");
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }
        return title;
    }

    /**
     * Parses a publication date, handling cases where only the year is provided.
     *
     * @param dateStr The string to parse
     * @return The parsed date
     * @throws IllegalArgumentException If the date is invalid
     */
    private LocalDate parsePublishDate(String dateStr) {
        String date = dateStr.trim();
        if (date.isEmpty()) {
            throw new IllegalArgumentException("La date de publication est obligatoire");
        }

        // Vérifier si la chaîne contient seulement une année (uniquement des chiffres)
        if (date.matches("\\d+")) {
            return createDateFromYear(date);
        }

        // Si ce n'est pas juste une année, essayer de parser au format standard yyyy-MM-dd
        try {
            return LocalDate.parse(date, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Format de date invalide. Utilisez le format YYYY-MM-DD ou simplement l'année: " + date);
        }
    }

    /**
     * Creates a date from a year.
     *
     * @param yearStr The year string
     * @return The created date (January 1st of the given year)
     * @throws IllegalArgumentException If the year is invalid
     */
    private LocalDate createDateFromYear(String yearStr) {
        try {
            int year = Integer.parseInt(yearStr.trim());
            return LocalDate.of(year, 1, 1);
        } catch (NumberFormatException | java.time.DateTimeException e) {
            throw new IllegalArgumentException("Année invalide: " + yearStr);
        }
    }

    /**
     * Parses an optional field with a default value.
     *
     * @param parts        The parts array from the CSV line
     * @param index        The index of the field to parse
     * @param defaultValue The default value to use if the field is missing
     * @return The parsed field value or the default value
     */
    private String parseOptionalField(String[] parts, int index, String defaultValue) {
        if (parts.length > index && !parts[index].trim().isEmpty()) {
            return parts[index].trim().replace("\"", "");
        }
        return defaultValue;
    }

    /**
     * Parses the page count.
     *
     * @param parts The parts array from the CSV line
     * @param index The index of the field to parse
     * @return The parsed page count or 100 if parsing fails
     */
    private int parsePageCount(String[] parts, int index) {
        if (parts.length > index && !parts[index].trim().isEmpty()) {
            try {
                return Integer.parseInt(parts[index].trim());
            } catch (NumberFormatException e) {
                // En cas d'erreur, on garde la valeur par défaut
            }
        }
        return 100;
    }
}