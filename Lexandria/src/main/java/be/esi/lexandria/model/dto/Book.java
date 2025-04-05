package be.esi.lexandria.model.dto;

import java.time.LocalDate;

public record Book(long isbn, String author, String title, String summary,
                   String image, int nbPages, String publishers,
                   LocalDate publishDate, LocalDate addedDate) {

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


    public LocalDate getAddedDate() {
        return addedDate;
    }
}
