package be.esi.lexandria.model.dto;

/**
 * Represents a user's rating for multiple aspects of a book.
 * This class stores ratings for different characteristics of a book such as romance,
 * thriller, fantasy elements, fun factor, educational value, and originality.
 * Each rating is an integer value, typically on a scale (e.g., 0-10).
 */
public class Rating {
    private long book_isbn;
    private int romance_rating;
    private int thriller_rating;
    private int fantasy_rating;
    private int fun_rating;
    private int educational_rating;
    private int originality_rating;
    private int idUser;

    /**
     * Creates a new rating for a book with scores for multiple aspects.
     *
     * @param book_isbn          The ISBN of the book being rated
     * @param romance_rating     Rating for romance elements (0-10)
     * @param thriller_rating    Rating for thriller/suspense elements (0-10)
     * @param fantasy_rating     Rating for fantasy elements (0-10)
     * @param fun_rating         Rating for entertainment value (0-10)
     * @param educational_rating Rating for educational content (0-10)
     * @param original_rating    Rating for originality (0-10)
     * @param idUser             ID of the user who created this rating
     */
    public Rating(long book_isbn, int romance_rating, int thriller_rating, int fantasy_rating, int fun_rating, int educational_rating, int original_rating, int idUser) {
        this.book_isbn = book_isbn;
        this.romance_rating = romance_rating;
        this.thriller_rating = thriller_rating;
        this.fantasy_rating = fantasy_rating;
        this.fun_rating = fun_rating;
        this.educational_rating = educational_rating;
        this.originality_rating = original_rating;
        this.idUser = idUser;
    }


    /**
     * Gets the ID of the user who created this rating.
     *
     * @return The user ID
     */
    public int getIdUser() {
        return idUser;
    }

    /**
     * Gets the ISBN of the book being rated.
     *
     * @return The book's ISBN
     */
    public long getBook_isbn() {
        return book_isbn;
    }

    /**
     * Gets the romance rating value.
     *
     * @return The romance rating (0-10)
     */
    public int getRomance_rating() {
        return romance_rating;
    }

    /**
     * Gets the thriller/suspense rating value.
     *
     * @return The thriller rating (0-10)
     */
    public int getThriller_rating() {
        return thriller_rating;
    }

    /**
     * Gets the fantasy elements rating value.
     *
     * @return The fantasy rating (0-10)
     */
    public int getFantasy_rating() {
        return fantasy_rating;
    }

    /**
     * Gets the entertainment/fun rating value.
     *
     * @return The fun rating (0-10)
     */
    public int getFun_rating() {
        return fun_rating;
    }

    /**
     * Gets the educational value rating.
     *
     * @return The educational rating (0-10)
     */
    public int getEducational_rating() {
        return educational_rating;
    }

    /**
     * Gets the originality rating value.
     *
     * @return The originality rating (0-10)
     */
    public int getOriginal_rating() {
        return originality_rating;
    }
}
