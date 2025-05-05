package be.esi.lexandria.model.scanner;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service class that manages the book scanning process.
 * <p>
 * This class coordinates the OCR scanning, ISBN extraction, and book information retrieval.
 * It implements the Observer pattern using PropertyChangeListener to notify subscribers
 * about scan progress and results.
 * </p>
 */
public class ScannerService {

    // Constantes pour les noms des propriétés
    public static final String SCAN_STARTED = "scanStarted";
    public static final String SCAN_STATUS = "scanStatus";
    public static final String SCAN_COMPLETED = "scanCompleted";
    public static final String SCAN_ERROR = "scanError";

    private final ISBNExtractor isbnExtractor;
    private final BookInfoFetcher bookInfoFetcher;

    // Support pour les PropertyChangeListeners
    private final PropertyChangeSupport pcs;

    private ExecutorService executor;
    private CompletableFuture<ScanResult> currentScanFuture;

    /**
     * Default constructor.
     * <p>
     * Initializes the ISBN extractor, book info fetcher, and property change support.
     * </p>
     */
    public ScannerService() {
        this.isbnExtractor = new ISBNExtractor();
        this.bookInfoFetcher = new BookInfoFetcher();
        this.pcs = new PropertyChangeSupport(this);
    }

    /**
     * Adds a PropertyChangeListener for all events.
     *
     * @param listener The listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    /**
     * Adds a PropertyChangeListener for a specific event.
     *
     * @param propertyName The name of the event to listen for
     * @param listener     The listener to add
     */
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    /**
     * Removes a PropertyChangeListener.
     *
     * @param listener The listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    /**
     * Scans an image and extracts text using OCR.
     *
     * @param file The image file to scan
     * @return The extracted text
     * @throws Exception If OCR scanning fails
     */
    private String scanImage(File file) throws Exception {
        try {
            return performOcrScan(file);
        } catch (Exception e) {
            throw new Exception("Échec de l'OCR: " + e.getMessage(), e);
        }
    }

    /**
     * Performs OCR scan on an image file.
     *
     * @param file The image file to scan
     * @return The extracted text
     * @throws Exception If OCR scanning fails
     */
    private String performOcrScan(File file) throws Exception {
        OCRScanner scanner = new OCRScanner();
        String result = scanner.scan(file);

        if (result == null || result.trim().isEmpty()) {
            throw new Exception("Aucun texte détecté dans l'image.");
        }

        return result;
    }

    /**
     * Starts the book scanning process asynchronously.
     *
     * @param file The image file to scan
     * @return A CompletableFuture that will contain the scan result
     */
    public CompletableFuture<ScanResult> scan(File file) {
        notifyScanStarted(file);
        createExecutor();

        currentScanFuture = executeImageScanningAsync(file)
                .thenApplyAsync(this::fetchBookInfoAsync, executor)
                .whenComplete(this::handleScanCompletion);

        return currentScanFuture;
    }

    /**
     * Notifies listeners that scanning has started.
     *
     * @param file The file being scanned
     */
    private void notifyScanStarted(File file) {
        pcs.firePropertyChange(SCAN_STARTED, null, file);
    }

    /**
     * Creates an ExecutorService for running scan tasks.
     */
    private void createExecutor() {
        executor = createWorkStealingExecutorService();
    }

    /**
     * Asynchronously analyzes an image and extracts an ISBN.
     *
     * @param file The image file to analyze
     * @return A CompletableFuture containing the extracted ISBN
     */
    private CompletableFuture<String> executeImageScanningAsync(File file) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return extractIsbnFromImage(file);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, executor);
    }

    /**
     * Extracts an ISBN from an image.
     *
     * @param file The image file to extract from
     * @return The extracted ISBN
     * @throws Exception If extraction fails
     */
    private String extractIsbnFromImage(File file) throws Exception {
        updateStatus("Analyse de l'image...");
        String scanResult = scanImage(file);

        updateStatus("Extraction de l'ISBN...");
        String isbn = isbnExtractor.extractISBN(scanResult);
        System.out.println("ISBN extrait: " + isbn);

        if (isbn.isEmpty()) {
            throw new CompletionException(new Exception("Aucun ISBN valide détecté dans l'image."));
        }

        return isbn;
    }

    /**
     * Fetches book information from an ISBN.
     *
     * @param isbn The ISBN to look up
     * @return The ScanResult containing book information
     */
    private ScanResult fetchBookInfoAsync(String isbn) {
        updateStatus("Recherche du livre...");
        return bookInfoFetcher.fetchBookInfo(isbn);
    }

    /**
     * Handles scan completion (success or error).
     *
     * @param result    The scan result
     * @param throwable Any exception that occurred during scanning
     */
    private void handleScanCompletion(ScanResult result, Throwable throwable) {
        shutdownExecutor();

        if (throwable != null) {
            handleScanError(throwable);
        } else {
            handleScanSuccess(result);
        }
    }

    /**
     * Shuts down the executor service.
     */
    private void shutdownExecutor() {
        if (executor != null) {
            executor.shutdown();
            executor = null;
        }
    }

    /**
     * Handles scan errors.
     *
     * @param throwable The exception that caused the error
     */
    private void handleScanError(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        String errorMessage = cause.getMessage();

        // Notifier l'erreur
        pcs.firePropertyChange(SCAN_ERROR, null, errorMessage);
    }

    /**
     * Handles successful scan completion.
     *
     * @param result The scan result
     */
    private void handleScanSuccess(ScanResult result) {
        updateStatus("Livre trouvé: " + result.getTitle());

        // Notifier le succès
        pcs.firePropertyChange(SCAN_COMPLETED, null, result);
    }

    /**
     * Cancels the current scan if it's running.
     */
    public void cancelScan() {
        cancelCurrentScanIfRunning();
        stopExecutor();
    }

    /**
     * Cancels the current scan if it's running.
     */
    private void cancelCurrentScanIfRunning() {
        if (currentScanFuture != null && !currentScanFuture.isDone()) {
            currentScanFuture.completeExceptionally(
                    new InterruptedException("Scan annulé par l'utilisateur")
            );
            pcs.firePropertyChange(SCAN_ERROR, null, "Scan annulé par l'utilisateur");
        }
    }

    /**
     * Stops the executor.
     */
    private void stopExecutor() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    /**
     * Updates the scan status.
     *
     * @param message The status message
     */
    private void updateStatus(String message) {
        pcs.firePropertyChange(SCAN_STATUS, null, message);
    }

    /**
     * Creates a WorkStealingPool configured for scanning.
     *
     * @return The configured ExecutorService
     */
    private ExecutorService createWorkStealingExecutorService() {
        // Utilise workStealingPool au lieu de fixedThreadPool
        // Le workStealingPool distribue dynamiquement les tâches pour maximiser l'utilisation des ressources
        return Executors.newWorkStealingPool();
    }
}