package be.esi.lexandria.model.scanner;

/**
 * Contains the result of a book scan operation.
 * <p>
 * This class holds all information extracted from a scanned book,
 * including ISBN, title, author, publication year, cover URL, and page count.
 * It can also represent a failed scan with an error message.
 */
public class ScanResult {
    private String isbn;
    private String title;
    private String author;
    private int year;
    private String coverUrl;
    private int pages;
    private boolean success;
    private String errorMessage;

    /**
     * Constructor for a successful scan.
     *
     * @param isbn     The ISBN of the book
     * @param title    The title of the book
     * @param author   The author of the book
     * @param year     The publication year of the book
     * @param coverUrl The URL of the book cover image
     * @param pages    The number of pages in the book
     */
    public ScanResult(String isbn, String title, String author, int year, String coverUrl, int pages) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
        this.coverUrl = coverUrl;
        this.pages = pages;
        this.success = true;
    }

    /**
     * Constructor for a failed scan.
     *
     * @param errorMessage The error message
     */
    public ScanResult(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
    }

    /**
     * Gets the ISBN of the book.
     *
     * @return The ISBN
     */
    public String getIsbn() {
        return isbn;
    }

    /**
     * Gets the title of the book.
     *
     * @return The title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Gets the author of the book.
     *
     * @return The author
     */
    public String getAuthor() {
        return author;
    }

    /**
     * Gets the publication year of the book.
     *
     * @return The publication year
     */
    public int getYear() {
        return year;
    }

    /**
     * Gets the URL of the book cover image.
     *
     * @return The cover URL
     */
    public String getCoverUrl() {
        return coverUrl;
    }

    /**
     * Gets the number of pages in the book.
     *
     * @return The page count
     */
    public int getPages() {
        return pages;
    }

    /**
     * Checks if the scan was successful.
     *
     * @return true if the scan was successful, false otherwise
     */
    public boolean isSuccess() {
        return success;
    }

    /**
     * Gets the error message for a failed scan.
     *
     * @return The error message, or null if the scan was successful
     */
    public String getErrorMessage() {
        return errorMessage;
    }
}