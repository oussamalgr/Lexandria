package be.esi.lexandria.model.dto;

public record ReadingStatistics(
        int totalBooks, int booksInProgress, int booksFinished,
        int favoriteBooks, int booksAbandoned
) {
    public int getTotalBooks() {
        return totalBooks;
    }

    public int getBooksInProgress() {
        return booksInProgress;
    }

    public int getBooksFinished() {
        return booksFinished;
    }

    public int getFavoriteBooks() {
        return favoriteBooks;
    }

    public int getBooksAbandoned() {
        return booksAbandoned;
    }
}
