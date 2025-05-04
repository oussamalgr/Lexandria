package be.esi.lexandria.model.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents the ownership between a user and a book in the Lexandria system.
 * This class tracks a user's interaction with a specific book, including reading
 * status, progress, start and finish dates, ratings for various aspects, and whether
 * the book is marked as a favorite.
 */
public class UserBook {
    private long isbn;
    private int status_id;
    private int current_page;
    private LocalDate date_started;
    private LocalDate date_finished;
    private boolean favorite;
    private int num_user;
    private int romance_rating;
    private int fantasy_rating;
    private int thriller_rating;
    private int fun_rating;
    private int educational_rating;
    private int originality_rating;

    /**
     * Creates a new UserBook with full details.
     *
     * @param isbn               The ISBN of the book
     * @param status_id          The reading status ID
     * @param current_page       The current page number
     * @param date_started       The date when reading started
     * @param date_finished      The date when reading finished
     * @param favorite           Whether the book is marked as a favorite
     * @param num_user           The user ID
     * @param romance_rating     Rating for romance elements
     * @param fantasy_rating     Rating for fantasy elements
     * @param thriller_rating    Rating for thriller elements
     * @param fun_rating         Rating for entertainment value
     * @param educational_rating Rating for educational content
     * @param originality_rating Rating for originality
     */
    public UserBook(long isbn, int status_id, int current_page, LocalDate date_started, LocalDate date_finished, boolean favorite, int num_user, int romance_rating, int fantasy_rating, int thriller_rating, int fun_rating, int educational_rating, int originality_rating) {
        this.isbn = isbn;
        this.status_id = status_id;
        this.current_page = current_page;
        this.date_started = date_started;
        this.date_finished = date_finished;
        this.favorite = favorite;
        this.num_user = num_user;
        this.romance_rating = romance_rating;
        this.fantasy_rating = fantasy_rating;
        this.thriller_rating = thriller_rating;
        this.fun_rating = fun_rating;
        this.educational_rating = educational_rating;
        this.originality_rating = originality_rating;
    }

    /**
     * Creates a new UserBook with default values for a newly added book.
     * <p>
     * Sets status to "to read" (1), current page to 1, no dates,
     * not a favorite, and all ratings to 0.
     *
     * @param isbn     The ISBN of the book
     * @param num_user The user ID
     */
    public UserBook(long isbn, int num_user) {
        this.isbn = isbn;
        this.status_id = 1;
        this.current_page = 1;
        this.date_started = null;
        this.date_finished = null;
        this.favorite = false;
        this.num_user = num_user;
        this.romance_rating = 0;
        this.fantasy_rating = 0;
        this.thriller_rating = 0;
        this.fun_rating = 0;
        this.educational_rating = 0;
        this.originality_rating = 0;
    }

    /**
     * Gets the ISBN of the book.
     *
     * @return The book's ISBN
     */
    public long getIsbn() {
        return isbn;
    }

    /**
     * Gets the date when the user started reading.
     *
     * @return The start date
     */
    public LocalDate getDate_started() {
        return date_started;
    }

    /**
     * Gets the user ID.
     *
     * @return The user ID
     */
    public int getNum_user() {
        return num_user;
    }

    /**
     * Gets the current page number.
     *
     * @return The current page
     */
    public int getCurrent_page() {
        return current_page;
    }

    /**
     * Gets the date when the user finished reading.
     *
     * @return The finish date
     */
    public LocalDate getDate_finished() {
        return date_finished;
    }

    /**
     * Checks if the book is marked as a favorite.
     *
     * @return true if the book is a favorite, false otherwise
     */
    public boolean isFavorite() {
        return favorite;
    }

    /**
     * Returns a string representation of the UserBook object.
     *
     * @return A string containing all UserBook details
     */
    @Override
    public String toString() {
        return "UserBook{" +
                "isbn=" + isbn +
                ", status_id=" + status_id +
                ", current_page=" + current_page +
                ", date_started=" + date_started +
                ", date_finished=" + date_finished +
                ", favorite=" + favorite +
                ", num_user=" + num_user +
                ", romance_rating=" + romance_rating +
                ", fantasy_rating=" + fantasy_rating +
                ", thriller_rating=" + thriller_rating +
                ", fun_rating=" + fun_rating +
                ", educational_rating=" + educational_rating +
                ", originality_rating=" + originality_rating +
                '}';
    }


    /**
     * Checks if this UserBook is equal to another object.
     *
     * @param o The object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserBook userBook = (UserBook) o;
        return isbn == userBook.isbn && status_id == userBook.status_id && current_page == userBook.current_page && favorite == userBook.favorite && num_user == userBook.num_user && romance_rating == userBook.romance_rating && fantasy_rating == userBook.fantasy_rating && thriller_rating == userBook.thriller_rating && fun_rating == userBook.fun_rating && educational_rating == userBook.educational_rating && originality_rating == userBook.originality_rating && Objects.equals(date_started, userBook.date_started) && Objects.equals(date_finished, userBook.date_finished);
    }

    @Override
    public int hashCode() {
        return Objects.hash(isbn, status_id, current_page, date_started, date_finished, favorite, num_user, romance_rating, fantasy_rating, thriller_rating, fun_rating, educational_rating, originality_rating);
    }
}
