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
     *
     * @param file Fichier CSV à importer
     * @param progressCallback Callback optionnel pour mettre à jour la progression dans l'UI
     *                         Ce Consumer permet de recevoir des notifications en temps réel
     *                         sur l'état d'avancement de l'importation pour mettre à jour
     *                         l'interface utilisateur sans bloquer le thread principal.
     * @return Résultat de l'importation
     */
    public ImportStatus importBooks(File file, Consumer<ImportStatus> progressCallback) {
        // Réinitialiser les compteurs
        totalBooks.set(0);
        importedBooks.set(0);
        duplicateBooks.set(0);
        errorCount.set(0);

        try {
            // Analyser le fichier et obtenir les données des livres
            List<Book> books = parseCSV(file);
            totalBooks.set(books.size());

            // Traiter les livres en parallèle avec le WorkStealingPool
            books.forEach(book -> {
                threadPool.submit(() -> {
                    try {
                        processBook(book);
                    } catch (Exception e) {
                        errorCount.incrementAndGet();
                        System.err.println("Erreur lors du traitement du livre: " + e.getMessage());
                    } finally {
                        // Mise à jour de la progression via le callback (s'il est fourni)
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
                });
            });

            // Attendre la fin de toutes les tâches
            threadPool.shutdown();
            boolean terminated = threadPool.awaitTermination(5, TimeUnit.MINUTES);

            if (!terminated) {
                return new ImportStatus(
                        totalBooks.get(),
                        importedBooks.get(),
                        duplicateBooks.get(),
                        errorCount.get(),
                        "L'importation a été interrompue (délai d'attente dépassé)",
                        true
                );
            }

            return new ImportStatus(
                    totalBooks.get(),
                    importedBooks.get(),
                    duplicateBooks.get(),
                    errorCount.get(),
                    "Import terminé avec succès",
                    true
            );

        } catch (Exception e) {
            return new ImportStatus(
                    totalBooks.get(),
                    importedBooks.get(),
                    duplicateBooks.get(),
                    errorCount.get(),
                    "Erreur: " + e.getMessage(),
                    true
            );
        }
    }

    /**
     * Traite un livre individuel
     */
    private void processBook(Book book) {
        // Vérifier si le livre existe déjà
        Optional<Book> existingBook = bookRepository.findByID(book.getIsbn());

        // Si le livre n'existe pas dans la base, l'ajouter
        if (existingBook.isEmpty()) {
            // Sauvegarder le livre dans la base de données
            bookRepository.save(book);
        }

        // Vérifier si l'utilisateur a déjà ce livre
        Optional<Book> userHasBook = userBookRepository.findByID(book.getIsbn());

        // Si l'utilisateur n'a pas le livre, l'ajouter à sa bibliothèque
        if (userHasBook.isEmpty()) {
            // Utiliser le constructeur existant de UserBook avec seulement isbn et userId
            UserBook userBook = new UserBook(book.getIsbn(), userId);

            if (userBookRepository.save(userBook)) {
                importedBooks.incrementAndGet();
            } else {
                errorCount.incrementAndGet();
            }
        } else {
            duplicateBooks.incrementAndGet();
        }
    }

    /**
     * Parse le fichier CSV et extrait les données des livres avec traitement parallèle
     * Utilise systématiquement des threads pour le traitement, quelle que soit la taille du fichier
     */
    private List<Book> parseCSV(File csvFile) throws IOException {
        List<Book> books = new CopyOnWriteArrayList<>();
        boolean hasHeader = false;

        // Vérifier si la première ligne est un en-tête
        try (BufferedReader headerReader = new BufferedReader(new FileReader(csvFile))) {
            String firstLine = headerReader.readLine();
            if (firstLine != null && (firstLine.toLowerCase().contains("isbn") ||
                    firstLine.toLowerCase().contains("title"))) {
                hasHeader = true;
            }
        }

        // Utiliser Files.lines() avec parallel() pour traiter le fichier en parallèle
        try (Stream<String> lines = Files.lines(csvFile.toPath())) {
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
                    System.err.println("Erreur d'analyse de la ligne: " + line);
                    System.err.println("Détail: " + e.getMessage());
                }
            });

            if (errorCounter.get() > 0) {
                System.err.println(errorCounter.get() + " erreurs rencontrées lors de l'analyse du fichier");
            }
        }

        return books;
    }

    /**
     * Analyse une ligne du CSV et crée un objet Book
     * Seuls l'ISBN, le titre et la date de publication sont obligatoires
     */
    private Book parseBookLine(String line) {
        // Format CSV attendu: isbn,title,publishDate,author,summary,image,nbPages,publishers
        String[] parts = line.split(",(?=([^\"]*\"[^\"]*\")*[^\"]*$)"); // Divise tout en respectant les guillemets

        if (parts.length < 3) {
            return null;
            // throw new IllegalArgumentException("Format CSV invalide - minimum requis: isbn,titre,date_publication");
        }

        try {
            // Champs obligatoires
            long isbn;
            try {
                isbn = Long.parseLong(parts[0].trim());
            } catch (NumberFormatException e) {
                return null;
                //throw new IllegalArgumentException("ISBN invalide: " + parts[0].trim());
            }

            String title = parts[1].trim().replace("\"", "");
            if (title.isEmpty()) {
                return null;
                //throw new IllegalArgumentException("Le titre ne peut pas être vide");
            }

            // Date de publication (obligatoire)
            LocalDate publishDate;
            try {
                String dateStr = parts[2].trim();
                if (dateStr.isEmpty()) {
                    return null;
                    //throw new IllegalArgumentException("La date de publication est obligatoire");
                }
                publishDate = LocalDate.parse(dateStr, DATE_FORMATTER);
            } catch (DateTimeParseException e) {
                return null;
                //throw new IllegalArgumentException("Format de date de publication invalide (format attendu: yyyy-MM-dd)");
            }

            // Champs optionnels
            String author = parts.length > 3 && !parts[3].trim().isEmpty()
                    ? parts[3].trim().replace("\"", "") : "";

            String summary = parts.length > 4 && !parts[4].trim().isEmpty()
                    ? parts[4].trim().replace("\"", "") : "";

            String image = parts.length > 5 && !parts[5].trim().isEmpty()
                    ? parts[5].trim() : "";

            int nbPages = 0;
            if (parts.length > 6 && !parts[6].trim().isEmpty()) {
                try {
                    nbPages = Integer.parseInt(parts[6].trim());
                } catch (NumberFormatException e) {
                    // En cas d'erreur, on garde la valeur par défaut
                }
            }

            String publishers = parts.length > 7 && !parts[7].trim().isEmpty()
                    ? parts[7].trim() : "";

            // Date d'ajout (toujours la date actuelle)
            LocalDate addedDate = LocalDate.now();

            // Créer directement l'objet Book avec le constructeur existant
            return new Book(isbn, author, title, summary, image, nbPages, publishers, publishDate, addedDate);
        } catch (Exception e) {
            return null;
            //throw new IllegalArgumentException("Erreur lors de l'analyse de la ligne: " + e.getMessage());
        }
    }
}