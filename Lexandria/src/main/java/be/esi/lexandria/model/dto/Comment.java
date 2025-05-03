package be.esi.lexandria.model.dto;

import java.time.LocalDate;
import java.util.Objects;

public class Comment {
    private int id;
    private String comment_text;
    private LocalDate comment_date;
    private long  book_isbn;
    private int num_user;
    private String pseudo;

    public Comment(int id, String comment_text, LocalDate comment_date, long book_isbn, int num_user) {
        this.id = id;
        this.comment_text = comment_text;
        this.comment_date = comment_date;
        this.book_isbn = book_isbn;
        this.num_user = num_user;
    }

    public Comment(int id, String comment_text, LocalDate comment_date, long book_isbn, int num_user,String pseudo) {
        this.id = id;
        this.comment_text = comment_text;
        this.comment_date = comment_date;
        this.book_isbn = book_isbn;
        this.num_user = num_user;
        this.pseudo = pseudo;
    }


    public String getPseudo() {
        return pseudo;
    }

    public void setComment_text(String comment_text) {
        this.comment_text = comment_text;
    }

    public int getId() {
        return id;
    }

    public String getComment_text() {
        return comment_text;
    }

    public LocalDate getComment_date() {
        return comment_date;
    }

    public long getBook_isbn() {
        return book_isbn;
    }

    public int getNum_user() {
        return num_user;
    }


    @Override
    public String toString() {
        return "Comment{" +
               "id=" + id +
               ", comment_text='" + comment_text + '\'' +
               ", comment_date=" + comment_date +
               ", book_isbn=" + book_isbn +
               ", num_user=" + num_user +
               ", pseudo='" + pseudo + '\'' +
               '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Comment comment = (Comment) o;
        return id == comment.id && book_isbn == comment.book_isbn && num_user == comment.num_user && Objects.equals(comment_text, comment.comment_text) && Objects.equals(comment_date, comment.comment_date) && Objects.equals(pseudo, comment.pseudo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, comment_text, comment_date, book_isbn, num_user, pseudo);
    }
}
