package be.esi.lexandria.model.dto;

import java.time.LocalDate;

public class UserLibrary {
    private long isbn;
    private int status_id;
    private  int current_page;
    private LocalDate date_started;
    private LocalDate date_finished;
    private boolean favorite;
    private int num_user;

    public UserLibrary(long isbn, int status_id, int current_page, LocalDate date_started, LocalDate date_finished, boolean favorite, int num_user) {
        this.isbn = isbn;
        this.status_id = status_id;
        this.current_page = current_page;
        this.date_started = date_started;
        this.date_finished = date_finished;
        this.favorite = favorite;
        this.num_user = num_user;
    }

    public long getIsbn() {
        return isbn;
    }

    public int getStatus_id() {
        return status_id;
    }

    public int getCurrent_page() {
        return current_page;
    }

    public LocalDate getDate_started() {
        return date_started;
    }

    public LocalDate getDate_finished() {
        return date_finished;
    }

    public boolean isFavorite() {
        return favorite;
    }

    public int getNum_user() {
        return num_user;
    }


    public void setStatus_id(int status_id) {
        this.status_id = status_id;
    }

    public void setCurrent_page(int current_page) {
        this.current_page = current_page;
    }

    public void setDate_started(LocalDate date_started) {
        this.date_started = date_started;
    }

    public void setDate_finished(LocalDate date_finished) {
        this.date_finished = date_finished;
    }

    public void setFavorite(boolean favorite) {
        this.favorite = favorite;
    }
}
