package be.esi.lexandria.model.dto;

public class Rating {
    private long book_isbn;
    private int romance_rating;
    private int thriller_rating;
    private int fantasy_rating;
    private int fun_rating;
    private int educational_rating;
    private int originality_rating;
    private int idUser;

    public Rating(long book_isbn, int romance_rating, int thriller_rating, int fantasy_rating, int fun_rating, int educational_rating, int original_rating,int idUser) {
        this.book_isbn = book_isbn;
        this.romance_rating = romance_rating;
        this.thriller_rating = thriller_rating;
        this.fantasy_rating = fantasy_rating;
        this.fun_rating = fun_rating;
        this.educational_rating = educational_rating;
        this.originality_rating = original_rating;
        this.idUser = idUser;
    }


    public int getIdUser() {
        return idUser;
    }

    public long getBook_isbn() {
        return book_isbn;
    }

    public int getRomance_rating() {
        return romance_rating;
    }

    void setRomance_rating(int romance_rating) {
        this.romance_rating = romance_rating;
    }

    public int getThriller_rating() {
        return thriller_rating;
    }

    void setThriller_rating(int thriller_rating) {
        this.thriller_rating = thriller_rating;
    }

    public int getFantasy_rating() {
        return fantasy_rating;
    }

    void setFantasy_rating(int fantasy_rating) {
        this.fantasy_rating = fantasy_rating;
    }

    public int getFun_rating() {
        return fun_rating;
    }

    void setFun_rating(int fun_rating) {
        this.fun_rating = fun_rating;
    }

    public int getEducational_rating() {
        return educational_rating;
    }

    void setEducational_rating(int educational_rating) {
        this.educational_rating = educational_rating;
    }

    public int getOriginal_rating() {
        return originality_rating;
    }

    void setOriginal_rating(int original_rating) {
        this.originality_rating = original_rating;
    }
}
