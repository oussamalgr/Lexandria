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
     * @param file Fichier image à scanner
     * @return Le texte extrait de l'image
     * @throws Exception Si l'OCR échoue
     */
    public String scanImage(File file) throws Exception {

        try {
            // Ici, nous appellerions Tesseract via BetterAccuracyTwo
            // Cette implémentation dépend de la classe existante dans votre code
            OCRScanner scanner = new OCRScanner();
            String result = scanner.scan(file);

            if (result == null || result.trim().isEmpty()) {
                throw new Exception("Aucun texte détecté dans l'image.");
            }

            return result;
        } catch (Exception e) {
            throw new Exception("Échec de l'OCR: " + e.getMessage(), e);
        }
    }

    /**
     * Lance le processus de scan d'une image de livre
     */
    public CompletableFuture<ScanResult> scan(File file) {
        // Notifier le début du scan
        pcs.firePropertyChange(SCAN_STARTED, null, file);

        // Créer l'ExecutorService
        executor = createExecutorService();

        // Scanner l'image et extraire l'ISBN dans un thread séparé
        currentScanFuture = CompletableFuture.supplyAsync(() -> {
                    try {
                        updateStatus("Analyse de l'image...");
                        String scanResult = this.scanImage(file);

                        updateStatus("Extraction de l'ISBN...");
                        String isbn = isbnExtractor.extractISBN(scanResult);
                        System.out.println("ISBN extrait: " + isbn);

                        if (isbn.isEmpty()) {
                            throw new CompletionException(new Exception("Aucun ISBN valide détecté dans l'image."));
                        }

                        return isbn;
                    } catch (Exception e) {
                        throw new CompletionException(e);
                    }
                }, executor)
                .thenApplyAsync(isbn -> {
                    updateStatus("Recherche du livre...");
                    return bookInfoFetcher.fetchBookInfo(isbn);
                }, executor)
                .whenComplete((result, throwable) -> {
                    // Fermer l'ExecutorService
                    if (executor != null) {
                        executor.shutdown();
                        executor = null;
                    }

                    if (throwable != null) {
                        // Gérer l'erreur
                        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
                        String errorMessage = cause.getMessage();

                        // Notifier l'erreur
                        pcs.firePropertyChange(SCAN_ERROR, null, errorMessage);
                    } else {
                        // En cas de succès
                        updateStatus("Livre trouvé: " + result.getTitle());

                        // Notifier le succès
                        pcs.firePropertyChange(SCAN_COMPLETED, null, result);
                    }
                });

        return currentScanFuture;
    }

    /**
     * Annule le scan en cours s'il existe
     */
    public void cancelScan() {
        if (currentScanFuture != null && !currentScanFuture.isDone()) {
            currentScanFuture.completeExceptionally(new InterruptedException("Scan annulé par l'utilisateur"));
        }

        // Arrêter l'executor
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
     * Crée un ExecutorService configuré pour le scan
     */
    private ExecutorService createExecutorService() {
        return Executors.newFixedThreadPool(
                Math.min(4, Runtime.getRuntime().availableProcessors()),
                r -> {
                    Thread t = Executors.defaultThreadFactory().newThread(r);
                    t.setDaemon(true);
                    return t;
                }
        );
    }
}