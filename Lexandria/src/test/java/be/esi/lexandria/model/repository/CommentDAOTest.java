package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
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

class CommentDAOTest {

    private static Connection connection;

    private CommentDAO commentDAOInstance;
    private DateTimeFormatter dateTimeFormatter;
    private final Comment comment;
    private static int CURRENT_USER = 111;

    public CommentDAOTest() {
        this.dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        comment = new Comment(1, "je recommande", publishDate, 12345L, CURRENT_USER);
    }

    @BeforeAll
    static void setUpDataBase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {

            stmt.execute("""
                    CREATE TABLE "users" (
                    	"num_user"	INTEGER NOT NULL,
                    	"pseudo"	TEXT NOT NULL UNIQUE,
                        PRIMARY KEY("num_user")
                    );
                                        
                    """);
            stmt.execute(
                    """
                            CREATE TABLE "Comments" (
                            	"id"	INTEGER,
                            	"comment_text"	TEXT NOT NULL,
                            	"comment_date"	DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                            	"book_isbn"	INTEGER NOT NULL,
                            	"NumUser"	INTEGER NOT NULL,
                            	FOREIGN KEY("NumUser") REFERENCES "Users"("num_user"),
                                PRIMARY KEY("id")
                            );
                            """
            );

        }
    }

    @BeforeEach
    void setUp() throws SQLException {
        commentDAOInstance = new CommentDAO(connection);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    INSERT INTO users (num_user,pseudo)
                    VALUES(111,'Oussama')
        
                    """);
            stmt.execute("""
                        INSERT INTO Comments (id, comment_text, comment_date, book_isbn, NumUser)
                        VALUES (1, 'je recommande', '2021-05-29', 12345, 111);
                    """);
        }
    }

    @AfterEach
    void cleanDataBase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM comments");
            stmt.execute("DELETE FROM users");


        }
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();

    }

    @Test
    void testSaveSuccess() {
        System.out.println("testSaveSuccess");
        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        long isbn = 123456789L;
        Comment comment = new Comment(2, "saveSuccess", publishDate, isbn, CURRENT_USER);
        int result = commentDAOInstance.save(comment);
        // save return -1 if not saved or current_id
        assertEquals(2, result);
    }

    @Test
    void testSaveShouldUpdate() {
        System.out.println("testSaveShouldUpdate");
        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        long isbn = 123456789L;
        //same id as the first one
        Comment comment = new Comment(1, "saveSuccess", publishDate, isbn, CURRENT_USER);
        int result = commentDAOInstance.save(comment);
        assertEquals(1, result);
        Optional<Comment> comments = commentDAOInstance.findById(1);
        assertEquals("saveSuccess", comments.get().getComment_text());
    }

    @Test
    void testUpdateSuccess() {
        System.out.println("testUpdateSuccess");
        long isbn = 123456789L;
        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        Comment comment = new Comment(1, "updateSuccess", publishDate, isbn, CURRENT_USER);
        int result = commentDAOInstance.update(comment);
        assertEquals(1, result);
    }


    @Test
    void testUpdateFailed() {
        System.out.println("testUpdateFailed");
        long isbn = 123456789L;
        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        Comment comment = new Comment(2, "updateSuccess", publishDate, isbn, CURRENT_USER);
        int result = commentDAOInstance.update(comment);
        // 0 row updated
        assertEquals(0, result);
    }

    @Test
    void testFindAll() {
        System.out.println("testFindAll");
        List<Comment> allccomments = commentDAOInstance.findAll();
        assertEquals(1, allccomments.size());
        assertEquals(CURRENT_USER, allccomments.get(0).getNum_user());
    }

    @Test
    void testFindByIDSuccess() {
        System.out.println("testFindByIDSuccess");
        Optional<Comment> excepted = Optional.of(comment);
        Optional<Comment> result = commentDAOInstance.findById(1);
        assertEquals(excepted, result);
    }

    @Test
    void testFindByIDFailed() {
        System.out.println("testFindByIDFailed");
        Optional<Comment> result = commentDAOInstance.findById(2);
        assertEquals(Optional.empty(), result);
    }

    @Test
    void testDeleteSuccess() {
        System.out.println("testDeleteSuccess");
        boolean result = commentDAOInstance.delete(1);
        assertTrue(result);
    }

    @Test
    void testDeleteFailed() {
        System.out.println("testDeleteFailed");
        boolean result = commentDAOInstance.delete(2);
        assertFalse(result);
    }

    @Test
    void testFindAllCommentOfISBN() {
        System.out.println("testFindAllCommentOfISBN");

        LocalDate publishDate = LocalDate.parse("2021-05-29", dateTimeFormatter);
        Comment comment1 = new Comment(2, "autre commentaire", publishDate, comment.getBook_isbn(), CURRENT_USER);
        commentDAOInstance.save(comment1);
        List<Comment> allISBNComments = commentDAOInstance.findAllCommentsOfISBN(this.comment.getBook_isbn());
        assertEquals(2, allISBNComments.size());
    }


}