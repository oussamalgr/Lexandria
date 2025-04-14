package be.esi.lexandria.model.importer;

/**
 * Classe unifiée pour représenter à la fois la progression et le résultat d'importation
 */
public class ImportStatus {
    private final int totalBooks;
    private final int importedBooks;
    private final int duplicateBooks;
    private final int errorCount;
    private final String message;
    private final boolean isCompleted;

    /**
     * Constructeur pour une mise à jour de progression (en cours)
     */
    public ImportStatus(int totalBooks, int importedBooks, int duplicateBooks, int errorCount) {
        this(totalBooks, importedBooks, duplicateBooks, errorCount, null, false);
    }

    /**
     * Constructeur pour un résultat final avec message
     */
    public ImportStatus(int totalBooks, int importedBooks, int duplicateBooks, int errorCount,
                        String message, boolean isCompleted) {
        this.totalBooks = totalBooks;
        this.importedBooks = importedBooks;
        this.duplicateBooks = duplicateBooks;
        this.errorCount = errorCount;
        this.message = message;
        this.isCompleted = isCompleted;
    }

    /**
     * Crée un nouvel ImportStatus marqué comme terminé avec un message
     */
    public ImportStatus asCompleted(String message) {
        return new ImportStatus(totalBooks, importedBooks, duplicateBooks, errorCount, message, true);
    }

    /**
     * Vérifie si l'importation est terminée
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    public int getTotalBooks() {
        return totalBooks;
    }

    public int getImportedBooks() {
        return importedBooks;
    }

    public int getDuplicateBooks() {
        return duplicateBooks;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public String getMessage() {
        return message;
    }

    /**
     * Calcule le nombre de livres traités (importés + doublons + erreurs)
     */
    public int getProcessedBooks() {
        return importedBooks + duplicateBooks + errorCount;
    }

    /**
     * Calcule le pourcentage de progression
     */
    public double getProgressPercentage() {
        return totalBooks > 0 ? (double) getProcessedBooks() / totalBooks : 0;
    }

    /**
     * Vérifie si l'importation s'est terminée avec succès (pas d'erreurs)
     */
    public boolean isSuccessful() {
        return isCompleted && errorCount == 0;
    }
}