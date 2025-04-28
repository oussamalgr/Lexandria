package be.esi.lexandria.model.scanner;

/**
 * Classe contenant le résultat d'un scan
 * Contient toutes les informations extraites d'un livre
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

    // Constructeur pour succès
    public ScanResult(String isbn, String title, String author, int year, String coverUrl, int pages) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.year = year;
        this.coverUrl = coverUrl;
        this.pages = pages;
        this.success = true;
    }

    // Constructeur pour échec
    public ScanResult(String errorMessage) {
        this.success = false;
        this.errorMessage = errorMessage;
    }

    // Getters et setters
    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getYear() {
        return year;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public int getPages() {
        return pages;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}