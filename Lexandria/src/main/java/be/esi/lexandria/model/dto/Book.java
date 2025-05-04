package be.esi.lexandria.model.dto;

import java.time.LocalDate;

/**
 * Represents a book in the Lexandria library system.
 * This record contains all the basic information about a book, including its
 * unique identifier (ISBN), author, title, summary, cover image, page count,
 * publisher information, and relevant dates.
 *
 * @param isbn        The unique ISBN (International Standard Book Number) that identifies the book
 * @param author      The name of the book's author
 * @param title       The title of the book
 * @param summary     A brief description or summary of the book's content
 * @param image       The URL or path to the book's cover image
 * @param nbPages     The total number of pages in the book
 * @param publishers  The name of the book's publisher
 * @param publishDate The date when the book was published
 * @param addedDate   The date when the book was added to the library
 */
public record Book(long isbn, String author, String title, String summary,
                   String image, int nbPages, String publishers,
                   LocalDate publishDate, LocalDate addedDate) {

    /**
     * Returns the ISBN of the book.
     *
     * @return the book's ISBN
     */
    public long getIsbn() {
        return isbn;
    }


    /**
     * Returns the author of the book.
     *
     * @return the book's author
     */
    public String getAuthor() {
        return author;
    }


    /**
     * Returns the title of the book.
     *
     * @return the book's title
     */
    public String getTitle() {
        return title;
    }


    /**
     * Returns the path or URL to the book's cover image.
     *
     * @return the book's cover image path or URL
     */
    public String getImage() {
        return image;
    }


    /**
     * Returns the total number of pages in the book.
     *
     * @return the book's page count
     */
    public int getNbPages() {
        return nbPages;
    }


    /**
     * Returns the publication date of the book.
     *
     * @return the book's publication date
     */
    public LocalDate getPublishDate() {
        return publishDate;
    }


    /**
     * Returns the date when the book was added to the library.
     *
     * @return the date when the book was added
     */
    public LocalDate getAddedDate() {
        return addedDate;
    }
}
