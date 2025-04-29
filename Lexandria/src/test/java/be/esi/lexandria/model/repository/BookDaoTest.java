package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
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

class BookDaoTest {

    private static Connection  connection;

    private BookDao bookDaoInstance;
    private DateTimeFormatter formatter;

    private final Book book;


    public BookDaoTest(){
        this.formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29",formatter);
        book = new Book(569887456L,"Kishimoto","Naruto","Lhistoire dun orphelin",
                "naruto.png",120,"Kana",publishDate,addedDate);
    }

    @BeforeAll
    static void setUpDataBase() throws SQLException {
            connection = DriverManager.getConnection("jdbc:sqlite::memory:");
            try(Statement stmt = connection.createStatement()){
                stmt.execute("""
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
                        """);
            }
    }

    @BeforeEach
    void setup() throws SQLException {
        bookDaoInstance = new BookDao(connection);
        try(Statement stmt = connection.createStatement()){
            stmt.execute("""
                    INSERT INTO books (isbn, title, author, description, total_pages, cover_images, publishers, publish_date,added_date) VALUES
                        (9780140449136, 'The Odyssey', 'Homer', 'An epic poem attributed to Homer.', 560, 'https://example.com/odyssey.jpg', 'Penguin Classics', '2003-11-27','2025-11-27'),
                        (9780553212419, 'Pride and Prejudice', 'Jane Austen', 'A classic novel of manners.', 279, 'https://example.com/pride.jpg', 'Bantam Classics', '1983-01-01','2025-11-27'),
                        (9780141182803, '1984', 'George Orwell', 'Dystopian novel set in a totalitarian society.', 328, 'https://example.com/1984.jpg', 'Penguin Books', '2000-05-04','2025-11-27'),
                        (569887456, 'Naruto', 'Kishimoto','Lhistoire dun orphelin', 120, 'naruto.png', 'Kana', '2021-05-29','2025-04-29');
                    """);
        }

    }

    @AfterEach
    void cleanDataBase() throws SQLException {
        try(Statement stmt = connection.createStatement()){
            stmt.execute("DELETE FROM books");

        }
    }


    @AfterAll
    static void closeDatabase() throws SQLException{
        connection.close();

    }


    @Test
    void testFindBookByIdSuccess(){
        System.out.println("testFindBookByIdSuccess");
        Optional<Book> expected = Optional.of(book);
        Optional<Book> result = bookDaoInstance.findByID(569887456L);
        assertEquals(expected,result);
    }

    @Test
    void testFindBookByIdNonExistent(){
        System.out.println("testFindBookByIdFailed");
        Optional<Book> nonExistentBook = bookDaoInstance.findByID(45641231566L);
        assertEquals(Optional.empty(),nonExistentBook);
    }


    @Test
    void testFindAll(){
        System.out.println("testFindAll");
        List<Book> allBooks = bookDaoInstance.findAll();
        assertEquals(4,allBooks.size());
    }

    @Test
    void testDeleteBookSuccess(){
        System.out.println("testDeleteBookSuccess");
        assertTrue(bookDaoInstance.delete(9780140449136L));
    }
    @Test
    void testDeleteBookNonExistent(){
        System.out.println("testDeleteBookNonExistent");
        assertFalse(bookDaoInstance.delete(789654147L));

    }


    @Test
    void saveBookSuccess(){
        System.out.println("saveBookSuccess");
        LocalDate publishDate = LocalDate.parse("2021-05-29",formatter);
        LocalDate addedDate = LocalDate.parse("2025-04-29",formatter);
        Book bookSave = new Book(9780747532743L, "J.K. Rowling", "Harry Potter à l'école des sorciers",
                "Un jeune sorcier découvre ses pouvoirs et entre à Poudlard.", "harry_potter_cover.jpg",
                309, "Gallimard Jeunesse", publishDate,addedDate);

        assertTrue(bookDaoInstance.save(bookSave));
    }

    @Test
    void saveExistingBook(){
        System.out.println("saveExistingBook");
        assertFalse(bookDaoInstance.save(book));

    }







}