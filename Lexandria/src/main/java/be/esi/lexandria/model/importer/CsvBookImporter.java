package be.esi.lexandria.model.importer;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.UserBook;
import be.esi.lexandria.model.repository.BookRepository;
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
 * Classe utilitaire pour importer des livres depuis un fichier CSV.
 * Utilise un WorkStealingPool pour optimiser le traitement parallèle.
 * <p>
 * Deux niveaux de parallélisme :
 * 1. Parsing du fichier : dataLines.parallel() pour traiter les lignes du CSV en parallèle (création des objets Book)
 * 2. Importation en base : ExecutorService pour importer ces livres en parallèle dans la base de données
 */
public class CsvBookImporter {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final BookRepository bookRepository;
    private final UserBookRepository userBookRepository;
    private final int userId;

    // Compteurs pour les statistiques
    private final AtomicInteger totalBooks = new AtomicInteger(0);
    private final AtomicInteger importedBooks = new AtomicInteger(0);
    private final AtomicInteger duplicateBooks = new AtomicInteger(0);
    private final AtomicInteger errorCount = new AtomicInteger(0);

    // Pool de threads basé sur WorkStealing
    private final ExecutorService threadPool;

    /**
     * Constructeur avec un nombre de threads adapté au système
     */
    public CsvBookImporter(BookRepository bookRepository, UserBookRepository userBookRepository, int userId) {
        this.bookRepository = bookRepository;
        this.userBookRepository = userBookRepository;
        this.userId = userId;
        // Utilisation explicite d'un WorkStealingPool
        this.threadPool = Executors.newWorkStealingPool();
    }

    /**
     * Analyse le fichier CSV et importe les livres (sans callback de progression)
     *
     * @param file Fichier CSV à importer
     * @return Résultat de l'importation
     */
    public ImportStatus importBooks(File file) {
        return importBooks(file, null);
    }

    /**
     * Analyse le fichier CSV et importe les livres
     */
    public ImportStatus importBooks(File file, Consumer<ImportStatus> progressCallback) {
        resetCounters();
        System.out.println("start importbooks");

        try {
            List<Book> books = parseCSV(file);
            totalBooks.set(books.size());

            System.out.println("processbookslists");
            // Traiter les livres en parallèle
            processBooksList(books, progressCallback);

            System.out.println("waitforcompletionandgetresult");
            // Attendre la fin de toutes les tâches
            return waitForCompletionAndGetResult();

        } catch (Exception e) {
            threadPool.shutdown();
            return createErrorStatus(e.getMessage());
        }
    }

    /**
     * Réinitialise les compteurs au début de l'importation
     */
    private void resetCounters() {
        totalBooks.set(0);
        importedBooks.set(0);
        duplicateBooks.set(0);
        errorCount.set(0);
    }

    /**
     * Traite la liste de livres en parallèle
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
     * Met à jour la progression via le callback si fourni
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
     * Attend la fin des tâches et retourne le résultat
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
     * Crée un objet ImportStatus indiquant un timeout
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
     * Crée un objet ImportStatus indiquant un succès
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
     * Crée un objet ImportStatus indiquant une erreur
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
     * Traite un livre individuel
     * <p>
     * Il est important de noter que si le livre est déjà dans BookRepo, ce sont ses données qui seront affichés
     * Exemple : Si j'adapte une version du Petit Chaperon Rouge qui fait 10 pages et celui dans BookRepo en fait 300,
     * Il sera affiché 300 pages et non 10
     * C'est dû au fait que le livre importé est construit via le constructeur à 2 paramètres d'UserBook qui n'utilise
     * que l'isbn et le numéro de l'user actuel, toutes les infos bonus style nombre de pages, publishers, cover etc.
     * passent à la trappe et ne sont pas sauvegardées, ce sont celles de BookRepo qui seront affichées due à la
     * jointure sur l'isbn lors de l'afficahge (on considère les infos de BookRepo plus fiables que celles d'un user
     * utilisant un csv instable
     * <p>
     * Par contre, si le livre n'était pas dans BookRepo de base, le nouveau livre importé par l'user sera enregistré
     * dans BookRepo et ce sont les infos que l'user a importées qui seront affichées
     */
    private void processBook(Book book) {
        // Vérifier si le livre existe déjà dans la base générale
        Optional<Book> existingBook = bookRepository.findByID(book.getIsbn());

        // Si le livre n'existe pas dans la base, l'ajouter
        if (existingBook.isEmpty()) {
            bookRepository.save(book);
        }

        // Vérifier si l'utilisateur a déjà ce livre
        Optional<Book> userHasBook = userBookRepository.findByID(book.getIsbn());

        // Si l'utilisateur n'a pas le livre, l'ajouter à sa bibliothèque
        if (userHasBook.isEmpty()) {
            addBookToUserLibrary(book);
        } else {
            duplicateBooks.incrementAndGet();
        }
    }

    /**
     * Ajoute un livre à la bibliothèque de l'utilisateur
     */
    private void addBookToUserLibrary(Book book) {
        // Utiliser le constructeur existant de UserBook avec seulement isbn et userId
        UserBook userBook = new UserBook(book.getIsbn(), userId);

        if (userBookRepository.save(userBook)) {
            importedBooks.incrementAndGet();
        } else {
            errorCount.incrementAndGet();
        }
    }

    /**
     * Parse le fichier CSV et extrait les données des livres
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
     * Vérifie si le fichier CSV a un en-tête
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
     * Traite chaque ligne du fichier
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
     * Analyse une ligne du CSV et crée un objet Book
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
     * Divise une ligne CSV en respectant les guillemets
     */
    private String[] splitCsvLine(String line) {
        // Diviser en respectant les guillemets dans les champs CSV
        return line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)", -1);
    }

    /**
     * Parse l'ISBN à partir d'une chaîne
     */
    private long parseIsbn(String isbnStr) throws NumberFormatException {
        String trimmed = isbnStr.trim();
        if (trimmed.isEmpty()) {
            throw new NumberFormatException("ISBN vide");
        }
        return Long.parseLong(trimmed);
    }

    /**
     * Parse le titre d'un livre
     */
    private String parseTitle(String titleStr) {
        String title = titleStr.trim().replace("\"", "");
        if (title.isEmpty()) {
            throw new IllegalArgumentException("Le titre ne peut pas être vide");
        }
        return title;
    }

    /**
     * Parse la date de publication, avec gestion des cas où seule l'année est fournie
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
     * Crée une date à partir d'une année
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
     * Parse un champ optionnel avec valeur par défaut
     */
    private String parseOptionalField(String[] parts, int index, String defaultValue) {
        if (parts.length > index && !parts[index].trim().isEmpty()) {
            return parts[index].trim().replace("\"", "");
        }
        return defaultValue;
    }

    /**
     * Parse le nombre de pages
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