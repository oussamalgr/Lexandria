package be.esi.lexandria.model.dto;

import java.time.LocalDate;
import java.util.Objects;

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

    // constructor for the new book added with default value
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

    public long getIsbn() {
        return isbn;
    }

    public LocalDate getDate_started() {
        return date_started;
    }

    public int getNum_user() {
        return num_user;
    }

    public int getCurrent_page() {
        return current_page;
    }

    public LocalDate getDate_finished() {
        return date_finished;
    }

    public boolean isFavorite() {
        return favorite;
    }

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
