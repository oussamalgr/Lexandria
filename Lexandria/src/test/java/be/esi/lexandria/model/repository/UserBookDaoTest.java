package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Rating;
import be.esi.lexandria.model.dto.UserBook;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserBookDaoTest {


    private static Connection connection;
    private UserBookDao userBookInstance;
    private final Book book;
    private final UserBook userBook;
    private final DateTimeFormatter formatter;
    private static int CURRENT_USER = 111;
    private static String USERNAME = "oussama";

    public UserBookDaoTest() {
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29", formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29", formatter);
        book = new Book(569887456L, "Kishimoto", "Naruto", "Lhistoire dun orphelin",
                "naruto.png", 120, "Kana", publishDate, addedDate);
        userBook = new UserBook(book.isbn(),2,1,null,null,false,
                CURRENT_USER,0,0,0,0,0,0);
    }


    @BeforeAll
    static void setUpDataBase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createBookTable());
            stmt.execute(createUserTable());
            stmt.execute(createReadingStatusTable());
            stmt.execute(createUserBookTable());

        }
    }



    @BeforeEach
    void setup() throws SQLException {
        userBookInstance = new UserBookDao(connection);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    INSERT INTO books (isbn, title, author, description, total_pages, cover_images, publishers, publish_date,added_date) VALUES
                        (9780140449136, 'The Odyssey', 'Homer', 'An epic poem attributed to Homer.', 560, 'https://example.com/odyssey.jpg', 'Penguin Classics', '2003-11-27','2025-11-27'),
                        (9780553212419, 'Pride and Prejudice', 'Jane Austen', 'A classic novel of manners.', 279, 'https://example.com/pride.jpg', 'Bantam Classics', '1983-01-01','2025-11-27'),
                        (9780141182803, '1984', 'George Orwell', 'Dystopian novel set in a totalitarian society.', 328, 'https://example.com/1984.jpg', 'Penguin Books', '2000-05-04','2025-11-27'),
                        (569887456, 'Naruto', 'Kishimoto','Lhistoire dun orphelin', 120, 'naruto.png', 'Kana', '2021-05-29','2025-04-29'),
                         (111111, 'Naruto', 'Kishimoto','Lhistoire dun orphelin', 120, 'naruto.png', 'Kana', '2021-05-29','2025-04-29');

                    """);
            stmt.execute("INSERT INTO users values" +
                         "(111,'oussama','ouss.png','hashedWord','SaltedWord')," +
                         "(110,'jashan','ouss.png','hashedWord','SaltedWord')");
            stmt.execute(
                    """
                            INSERT INTO userbook(isbn,num_user,status_id,favorite) VALUES
                            (9780140449136,111,3,1),
                            (569887456,111,2,0),
                            (9780553212419,111,1,0),
                            (111111,110,1,0),
                            (9780140449136,110,1,0)
                            """
            );
            stmt.execute(
                    """
                            INSERT INTO readingstatus(id,status) VALUES
                              (1, 'To be read'),
                              (2, 'In progress'),
                              (3, 'Finished'),
                              (4, 'Given up');
                            """
            );
        }

    }

    @AfterEach
    void cleanDataBase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM books");
            stmt.execute("DELETE FROM users");
            stmt.execute("DELETE FROM userbook");
            stmt.execute("DELETE FROM  readingstatus");

        }
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();

    }

    @Test
    void testSaveUserBookSuccess() {
        System.out.println("testSaveSuccess");
        UserBook newBook = new UserBook(9780141182803L, CURRENT_USER);
        boolean result = userBookInstance.save(newBook);
        assertTrue(result);

    }
    @Test
    void TestSaveUserBookFailed(){
        System.out.println("TestSaveUserBookFailed");
        UserBook newBook = new UserBook(9780140449136L, CURRENT_USER);
        // isbn already in the user Library + warning constraint primaryKey
        boolean result = userBookInstance.save(newBook);
        assertFalse(result);

    }

    @Test
    void testFindByIDSuccess(){
        System.out.println("testFindByIDSuccess");
        Optional<Book> expected = Optional.of(book);
        Optional<Book> result = userBookInstance.findByID(book.isbn(),CURRENT_USER);
        assertEquals(expected,result);
    }

    @Test
    void testFindByIDNonExistent(){
        System.out.println("testFindByIDSuccess");
        //user doesn't have the book in his library
        Optional<Book> nonExistentBook = userBookInstance.findByID(123654123L,CURRENT_USER);
        assertEquals(Optional.empty(),nonExistentBook);
    }


    @Test
    void testFindAll(){
        System.out.println("testFindAll");
        List<Book> allUserBook = userBookInstance.findAll(CURRENT_USER);
        assertEquals(3, allUserBook.size());

    }

    @Test
    void testFindFinishedBooks(){
        System.out.println("testFindFinishedBooks");
        List<Book> books  =  userBookInstance.findFinishedBooks(CURRENT_USER);
        assertEquals(1,books.size());

    }

    @Test
    void testFindToReadBooks(){
        System.out.println("testFindToReadBooks");
        List<Book> books =  userBookInstance.findToReadBooks(CURRENT_USER);
        assertEquals(1,books.size());
    }

    @Test
    void findAbandonedBooks(){
        System.out.println("findAbandonedBooks");
        List<Book> books =  userBookInstance.findAbandonedBooks(CURRENT_USER);
        assertTrue(books.isEmpty());
    }

    @Test
    void testFindInProgressBooks(){
        System.out.println("testFindInProgressBooks");
        List<Book> books = userBookInstance.findInProgressBooks(CURRENT_USER);
        assertEquals(1,books.size());
    }

    @Test
    void testFindFavoriteBooks(){
        System.out.println("testFindFavoriteBooks");
        List<Book> books = userBookInstance.findFavoriteBooks(CURRENT_USER);
        assertEquals(1,books.size());
    }

    @Test
    void testUpdateCurrentPageSuccess(){
        System.out.println("testUpdateCurrentPage");
        boolean result = userBookInstance.updateCurrentPage(book.isbn(),CURRENT_USER,3);
        assertTrue(result);
    }
    @Test
    void testUpdateCurrentPageFail(){
        System.out.println("testUpdateCurrentPageFail");
        boolean result = userBookInstance.updateCurrentPage(7801404436546L,CURRENT_USER,5);
        assertFalse(result);

    }


    @Test
    void testUpdateFavoriteSuccess(){
        System.out.println("testUpdateFavoriteSuccess");
        boolean addFav = userBookInstance.updateFavorite(1, book.isbn(),CURRENT_USER);
        assertTrue(addFav);
        boolean removeFav = userBookInstance.updateFavorite(0, book.isbn(),CURRENT_USER);
        assertTrue(removeFav);
    }

    @Test
    void testUpdateFavoriteFail(){
        System.out.println("testUpdateFavoriteFail");
        boolean result = userBookInstance.updateFavorite(3, book.isbn(), CURRENT_USER);
        assertFalse(result);
    }
    @Test
    void testUpdateStatusSuccess(){
        System.out.println("testUpdateStatusSuccess");
        boolean result = userBookInstance.updateStatus(ReadingStatus.TO_READ,book.isbn(),CURRENT_USER);
        assertTrue(result);
    }

    @Test
    void testUpdateStatusFailed(){
        System.out.println("testUpdateStatusFailed");
        //l'isbn 111111 n'est pas possédé par USERNAME
        boolean result = userBookInstance.updateStatus(ReadingStatus.TO_READ,111111L,CURRENT_USER);
        assertFalse(result);
    }

    @Test
    void testUpdateRatingSuccess(){
        System.out.println("testUpdateRatingSuccess");
        Rating rating = new Rating(book.isbn(),5,5,5,5,5,5,CURRENT_USER);
        boolean result = userBookInstance.updateRating(rating);
        assertTrue(result);
    }
    @Test
    void testUpdateRatingFailed(){
        System.out.println("testUpdateRatingFailed");
        Rating rating = new Rating(111111L,5,5,5,5,5,5,CURRENT_USER);

        boolean result =userBookInstance.updateRating(rating);
        //l'isbn 111111 n'est pas possédé par USERNAME
        assertFalse(result);
    }
    @Test
    void testUpdateDateFinishedSuccess(){
        System.out.println("testUpdateDateFinishedSuccess");
        LocalDate dateFinished = LocalDate.parse("2021-05-29", formatter);
        boolean result = userBookInstance.update_date_finished(book.isbn(), CURRENT_USER,dateFinished);
        assertTrue(result);
    }
    @Test
    void testUpdateDateFinishedFailed(){
        System.out.println("testUpdateDateFinishedFailed");
        LocalDate dateFinished = LocalDate.parse("2021-05-29", formatter);
        boolean result = userBookInstance.update_date_finished(111111L, CURRENT_USER,dateFinished);
        assertFalse(result);
    }

    @Test
    void testUpdateDateStartedSuccess(){
        System.out.println("testUpdateDateStartedSuccess");
        LocalDate dateStarted = LocalDate.parse("2021-05-29", formatter);
        boolean result = userBookInstance.update_date_started(book.isbn(), CURRENT_USER,dateStarted);
        assertTrue(result);
    }
    @Test
    void testUpdateDateStartedFailed(){
        System.out.println("testUpdateDateStartedFailed");
        LocalDate dateStarted = LocalDate.parse("2021-05-29", formatter);
        boolean result = userBookInstance.update_date_started(111111L, CURRENT_USER,dateStarted);
        assertFalse(result);
    }

    @Test
    void testGetStatus(){
        System.out.println("testGetStatus");
        ReadingStatus result = userBookInstance.getStatus(book.isbn(), CURRENT_USER);
        assertEquals(ReadingStatus.IN_PROGRESS,result);

    }


    @Test
    void testDeleteBookSuccess(){
        System.out.println("testDeleteBookSuccess");
        boolean deleted = userBookInstance.delete(book.isbn(),CURRENT_USER);
        assertTrue(deleted);

    }
    @Test
    void testDeleteBookFailed(){
        System.out.println("testDeleteBookFailed");
        boolean deleted = userBookInstance.delete(111111L,CURRENT_USER);
        assertFalse(deleted);
    }

    @Test
    void findUserBookByID(){
        System.out.println("testDeleteBookFailed");
        Optional<UserBook> except = Optional.of(userBook);
        Optional<UserBook> result = userBookInstance.findUserBookByID(book.isbn(),CURRENT_USER);
        assertEquals(except,result);
    }

    static String createUserBookTable() {
        return """
                CREATE TABLE "userbook" (
                    "isbn" INTEGER NOT NULL,
                    "status_id" INTEGER NOT NULL DEFAULT 1 CHECK("status_id" BETWEEN 1 AND 4),
                    "current_page" INTEGER NOT NULL DEFAULT 1,
                    "date_started" TEXT CHECK("date_started" <= "date_finished"),
                    "date_finished" TEXT,
                    "favorite" INTEGER NOT NULL DEFAULT 0,
                    "num_user" INTEGER NOT NULL,
                    "romance_rating" INTEGER NOT NULL DEFAULT 0,
                    "fantasy_rating" INTEGER NOT NULL DEFAULT 0,
                    "thriller_rating" INTEGER NOT NULL DEFAULT 0,
                    "fun_rating" INTEGER NOT NULL DEFAULT 0,
                    "educational_rating" BLOB NOT NULL DEFAULT 0,
                    "originality_rating" TEXT NOT NULL DEFAULT 0,
                    PRIMARY KEY("isbn","num_user"),
                    CONSTRAINT "isbnFK" FOREIGN KEY("isbn") REFERENCES "books"("isbn"),
                    CONSTRAINT "numUserFK" FOREIGN KEY("num_user") REFERENCES "users"("num_user"),
                    CONSTRAINT "statusFK" FOREIGN KEY("status_id") REFERENCES "readingstatus"("id")
                );
                """;

    }

    static String createBookTable() {
        return """
                CREATE TABLE "books" (
                	"isbn"	INTEGER NOT NULL,
                	"title"	TEXT NOT NULL,
                	"author"	TEXT,
                	"description"	TEXT,
                	"total_pages"	INTEGER CHECK("total_pages" IS null OR "total_pages" > 0),
                	"cover_images"	TEXT,
                	"publishers"	TEXT,
                	"publish_date"	TEXT NOT NULL,
                	"added_date"	TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
                	PRIMARY KEY("isbn")
                );
                """;

    }

    static String createUserTable() {
        return """
                CREATE TABLE "users" (
                	"num_user"	INTEGER NOT NULL,
                	"pseudo"	TEXT NOT NULL UNIQUE,
                	"profile_picture"	TEXT NOT NULL DEFAULT 'avatar.png',
                	"hashed_password"	TEXT,
                	"salt"	TEXT,
                	PRIMARY KEY("num_user")
                );

                """;

    }


    static String createReadingStatusTable() {
        return """
                CREATE TABLE "readingstatus" (
                	"id"	INTEGER NOT NULL,
                	"status"	TEXT NOT NULL CHECK("status" IN ('To be read', 'In progress', 'Finished', 'Given up')) UNIQUE,
                	PRIMARY KEY("id")
                );
                """;
    }
}