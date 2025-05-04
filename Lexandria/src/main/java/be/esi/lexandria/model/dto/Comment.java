package be.esi.lexandria.model.dto;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents a user comment on a book in the Lexandria library system.
 * This class stores the content of a comment, when it was made, which book it belongs to,
 * and information about who made the comment.
 */
public class Comment {
    private int id;
    private String comment_text;
    private LocalDate comment_date;
    private long book_isbn;
    private int num_user;
    private String pseudo;

    /**
     * Creates a new comment with basic information.
     *
     * @param id           Unique identifier for the comment
     * @param comment_text The content of the comment
     * @param comment_date The date when the comment was made
     * @param book_isbn    The ISBN of the book this comment belongs to
     * @param num_user     The user ID of the comment author
     */
    public Comment(int id, String comment_text, LocalDate comment_date, long book_isbn, int num_user) {
        this.id = id;
        this.comment_text = comment_text;
        this.comment_date = comment_date;
        this.book_isbn = book_isbn;
        this.num_user = num_user;
    }

    /**
     * Creates a new comment with complete information including the user's pseudonym.
     *
     * @param id           Unique identifier for the comment
     * @param comment_text The content of the comment
     * @param comment_date The date when the comment was made
     * @param book_isbn    The ISBN of the book this comment belongs to
     * @param num_user     The user ID of the comment author
     * @param pseudo       The username/pseudonym of the comment author
     */
    public Comment(int id, String comment_text, LocalDate comment_date, long book_isbn, int num_user, String pseudo) {
        this.id = id;
        this.comment_text = comment_text;
        this.comment_date = comment_date;
        this.book_isbn = book_isbn;
        this.num_user = num_user;
        this.pseudo = pseudo;
    }


    /**
     * Gets the pseudonym/username of the comment author.
     *
     * @return The username of the comment author
     */
    public String getPseudo() {
        return pseudo;
    }

    /**
     * Gets the unique identifier of the comment.
     *
     * @return The comment ID
     */
    public int getId() {
        return id;
    }

    /**
     * Gets the text content of the comment.
     *
     * @return The comment text
     */
    public String getComment_text() {
        return comment_text;
    }

    /**
     * Gets the date when the comment was posted.
     *
     * @return The comment posting date
     */
    public LocalDate getComment_date() {
        return comment_date;
    }

    /**
     * Gets the ISBN of the book this comment refers to.
     *
     * @return The book's ISBN
     */
    public long getBook_isbn() {
        return book_isbn;
    }

    /**
     * Gets the user ID of the comment author.
     *
     * @return The user ID
     */
    public int getNum_user() {
        return num_user;
    }


    /**
     * Returns a string representation of the comment object.
     *
     * @return A string containing all comment details
     */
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

    /**
     * Method comparing the values of two objects
     *
     * @param o The object to compare the calling one too
     * @return whether the objets are equals or not
     */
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
