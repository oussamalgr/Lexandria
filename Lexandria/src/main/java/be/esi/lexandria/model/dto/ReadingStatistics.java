package be.esi.lexandria.model.dto;

/**
 * Contains statistical information about a user's reading activity.
 * This record provides a summary of a user's book collection, including total counts
 * of books in different states (in progress, finished, abandoned) and favorite books.
 * It's used for generating reports and displaying statistics in the UI.
 *
 * @param totalBooks      The total number of books in the user's library
 * @param booksInProgress The number of books currently being read
 * @param booksFinished   The number of books that have been finished
 * @param favoriteBooks   The number of books marked as favorites
 * @param booksAbandoned  The number of books abandoned before completion
 */
public record ReadingStatistics(
        int totalBooks, int booksInProgress, int booksFinished,
        int favoriteBooks, int booksAbandoned
) {
    /**
     * Gets the total number of books in the user's library.
     *
     * @return The total book count
     */
    public int getTotalBooks() {
        return totalBooks;
    }

    /**
     * Gets the number of books currently being read.
     *
     * @return The count of books in progress
     */
    public int getBooksInProgress() {
        return booksInProgress;
    }

    /**
     * Gets the number of books the user has finished reading.
     *
     * @return The count of finished books
     */
    public int getBooksFinished() {
        return booksFinished;
    }

    /**
     * Gets the number of books marked as favorites.
     *
     * @return The count of favorite books
     */
    public int getFavoriteBooks() {
        return favoriteBooks;
    }

    /**
     * Gets the number of books abandoned before completion.
     *
     * @return The count of abandoned books
     */
    public int getBooksAbandoned() {
        return booksAbandoned;
    }
}
