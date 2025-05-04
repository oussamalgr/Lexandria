package be.esi.lexandria.model.importer;

/**
 * Unified class to represent both import progress and result.
 * <p>
 * This class contains information about the progress and outcome of an import operation,
 * including counters for total books, imported books, duplicate books, and errors.
 * It can represent either an in-progress status update or a final result with a message.
 * </p>
 */
public class ImportStatus {
    private final int totalBooks;
    private final int importedBooks;
    private final int duplicateBooks;
    private final int errorCount;
    private final String message;
    private final boolean isCompleted;

    /**
     * Constructor for a progress update (in progress).
     *
     * @param totalBooks Total number of books being processed
     * @param importedBooks Number of books successfully imported
     * @param duplicateBooks Number of books that were already in the library
     * @param errorCount Number of errors encountered
     */
    public ImportStatus(int totalBooks, int importedBooks, int duplicateBooks, int errorCount) {
        this(totalBooks, importedBooks, duplicateBooks, errorCount, null, false);
    }

    /**
     * Constructor for a final result with message.
     *
     * @param totalBooks Total number of books processed
     * @param importedBooks Number of books successfully imported
     * @param duplicateBooks Number of books that were already in the library
     * @param errorCount Number of errors encountered
     * @param message Result message
     * @param isCompleted Whether the import process is completed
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
     * Creates a new ImportStatus marked as completed with a message.
     *
     * @param message The completion message
     * @return A new ImportStatus object marked as completed
     */
    public ImportStatus asCompleted(String message) {
        return new ImportStatus(totalBooks, importedBooks, duplicateBooks, errorCount, message, true);
    }

    /**
     * Checks if the import is completed.
     *
     * @return true if the import is completed, false otherwise
     */
    public boolean isCompleted() {
        return isCompleted;
    }

    /**
     * Gets the total number of books being processed.
     *
     * @return The total number of books
     */
    public int getTotalBooks() {
        return totalBooks;
    }

    /**
     * Gets the number of books successfully imported.
     *
     * @return The number of imported books
     */
    public int getImportedBooks() {
        return importedBooks;
    }

    /**
     * Gets the number of duplicate books.
     *
     * @return The number of duplicate books
     */
    public int getDuplicateBooks() {
        return duplicateBooks;
    }

    /**
     * Gets the number of errors encountered.
     *
     * @return The error count
     */
    public int getErrorCount() {
        return errorCount;
    }

    /**
     * Gets the result message.
     *
     * @return The message, or null if not completed
     */
    public String getMessage() {
        return message;
    }

    /**
     * Calculates the number of books processed (imported + duplicates + errors).
     *
     * @return The number of processed books
     */
    public int getProcessedBooks() {
        return importedBooks + duplicateBooks + errorCount;
    }

    /**
     * Calculates the progress percentage.
     *
     * @return The progress as a value between 0.0 and 1.0
     */
    public double getProgressPercentage() {
        return totalBooks > 0 ? (double) getProcessedBooks() / totalBooks : 0;
    }

    /**
     * Checks if the import completed successfully (no errors).
     *
     * @return true if the import completed with no errors, false otherwise
     */
    public boolean isSuccessful() {
        return isCompleted && errorCount == 0;
    }
}