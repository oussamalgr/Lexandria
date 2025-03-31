package be.esi.lexandria.model.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Book(long isbn, String author, String title, String summary,
                   String image, int nbPages, String publishers,
                   LocalDate publishDate, LocalDateTime addedDate) {

    public long getIsbn() {
        return isbn;
    }


    public String getAuthor() {
        return author;
    }


    public String getTitle() {
        return title;
    }


    public String getSummary() {
        return summary;
    }


    public String getImage() {
        return image;
    }


    public int getNbPages() {
        return nbPages;
    }


    public String getPublishers() {
        return publishers;
    }


    public LocalDate getPublishDate() {
        return publishDate;
    }


    public LocalDateTime getAddedDate() {
        return addedDate;
    }
}
