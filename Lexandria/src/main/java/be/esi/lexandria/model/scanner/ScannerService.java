package be.esi.lexandria.model.scanner;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Implémentation du service de scan avec PropertyChangeListener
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
     * Constructeur par défaut
     */
    public ScannerService() {
        this.isbnExtractor = new ISBNExtractor();
        this.bookInfoFetcher = new BookInfoFetcher();
        this.pcs = new PropertyChangeSupport(this);
    }

    /**
     * Ajoute un écouteur pour tous les événements
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    /**
     * Ajoute un écouteur pour un type d'événement spécifique
     */
    public void addPropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(propertyName, listener);
    }

    /**
     * Supprime un écouteur
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }

    /**
     * Supprime un écouteur pour un type d'événement spécifique
     */
    public void removePropertyChangeListener(String propertyName, PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(propertyName, listener);
    }

    /**
     * Scanne une image et en extrait le texte
     *
     * @param file Fichier image à scanner
     * @return Le texte extrait de l'image
     * @throws Exception Si l'OCR échoue
     */
    public String scanImage(File file) throws Exception {
        try {
            return performOcrScan(file);
        } catch (Exception e) {
            throw new Exception("Échec de l'OCR: " + e.getMessage(), e);
        }
    }

    /**
     * Exécute le scan OCR sur le fichier image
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
     * Lance le processus de scan d'une image de livre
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
     * Notifie les écouteurs que le scan a commencé
     */
    private void notifyScanStarted(File file) {
        pcs.firePropertyChange(SCAN_STARTED, null, file);
    }

    /**
     * Crée l'ExecutorService (utilise WorkStealingPool)
     */
    private void createExecutor() {
        executor = createWorkStealingExecutorService();
    }

    /**
     * Analyse l'image de manière asynchrone et extrait l'ISBN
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
     * Extrait l'ISBN d'une image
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
     * Récupère les informations du livre à partir de l'ISBN
     */
    private ScanResult fetchBookInfoAsync(String isbn) {
        updateStatus("Recherche du livre...");
        return bookInfoFetcher.fetchBookInfo(isbn);
    }

    /**
     * Gère la fin du scan (succès ou erreur)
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
     * Arrête l'executor
     */
    private void shutdownExecutor() {
        if (executor != null) {
            executor.shutdown();
            executor = null;
        }
    }

    /**
     * Gère l'erreur de scan
     */
    private void handleScanError(Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        String errorMessage = cause.getMessage();

        // Notifier l'erreur
        pcs.firePropertyChange(SCAN_ERROR, null, errorMessage);
    }

    /**
     * Gère le succès du scan
     */
    private void handleScanSuccess(ScanResult result) {
        updateStatus("Livre trouvé: " + result.getTitle());

        // Notifier le succès
        pcs.firePropertyChange(SCAN_COMPLETED, null, result);
    }

    /**
     * Annule le scan en cours s'il existe
     */
    public void cancelScan() {
        cancelCurrentScanIfRunning();
        stopExecutor();
    }

    /**
     * Annule le scan en cours s'il est en cours d'exécution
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
     * Arrête l'executor de manière forcée
     */
    private void stopExecutor() {
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    /**
     * Met à jour le statut du scan
     */
    private void updateStatus(String message) {
        pcs.firePropertyChange(SCAN_STATUS, null, message);
    }

    /**
     * Crée un WorkStealingPool configuré pour le scan
     * Remplace le FixedThreadPool par un WorkStealingPool plus efficace
     */
    private ExecutorService createWorkStealingExecutorService() {
        // Utilise workStealingPool au lieu de fixedThreadPool
        // Le workStealingPool distribue dynamiquement les tâches pour maximiser l'utilisation des ressources
        return Executors.newWorkStealingPool();
    }
}