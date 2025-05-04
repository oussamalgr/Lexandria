package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Rating;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class RatingDAOTest {

    private static Connection connection;

    private RatingDAO ratingDAOInstance;
    private final Rating rating;
    private static final int CURRENT_USER = 111;

    public RatingDAOTest() {
        rating = new Rating(123456L, 5, 5, 5, 5, 5, 5, CURRENT_USER);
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
                            CREATE TABLE "Rating" (
                            	"book_isbn"	INTEGER NOT NULL,
                            	"romance_rating"	INTEGER DEFAULT 0 CHECK("romance_rating" BETWEEN 0 AND 10),
                            	"thriller_rating"	INTEGER DEFAULT 0 CHECK("thriller_rating" BETWEEN 0 AND 10),
                            	"fantasy_rating"	INTEGER DEFAULT 0 CHECK("fantasy_rating" BETWEEN 0 AND 10),
                            	"fun_rating"	INTEGER DEFAULT 0 CHECK("fun_rating" BETWEEN 0 AND 10),
                            	"educational_rating"	INTEGER DEFAULT 0 CHECK("educational_rating" BETWEEN 0 AND 10),
                            	"originality_rating"	INTEGER DEFAULT 0 CHECK("originality_rating" BETWEEN 0 AND 10),
                            	"num_user"	INTEGER,
                            	PRIMARY KEY("book_isbn","num_user"),
                            	FOREIGN KEY("num_user") REFERENCES "users"("num_user")
                            );
                            """


            );
        }

    }

    @BeforeEach
    void setup() throws SQLException {
        ratingDAOInstance = new RatingDAO(connection);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    INSERT INTO users (num_user,pseudo)
                    VALUES(111,'Oussama')
                            
                    """);
            stmt.execute(
                    """
                            INSERT INTO RATING
                             VALUES(123456,5,5,5,5,5,5,111);
                            """

            );
        }
    }

    @AfterEach
    void cleanDataBase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM rating");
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
        Rating rating1 = new Rating(1111L, 1, 1, 1, 1, 1, 1, CURRENT_USER);
        long expectedISBN = rating1.getBook_isbn();
        long resultISBN = ratingDAOInstance.save(rating1);
        assertEquals(expectedISBN, resultISBN);

    }

    @Test
    void testSaveShouldUpdate() {
        System.out.println("testSaveShouldUpdate");
        Rating rating1 = new Rating(rating.getBook_isbn(), 7, 7, 7, 7, 7, 7, CURRENT_USER);
        long resultISBN = ratingDAOInstance.save(rating1);
        assertEquals(rating1.getBook_isbn(), resultISBN);
        List<Rating> ratingsList = ratingDAOInstance.findAll();
        // Same book (same ISBN), so the save should update the existing entry.
        // Therefore, fun_rating should differ from the original rating.
        assertNotEquals(rating.getFun_rating(), ratingsList.get(0).getFun_rating());

    }

    @Test
    void testFindAll() {
        System.out.println("testFindAll");
        List<Rating> ratingsList = ratingDAOInstance.findAll();
        assertEquals(1,ratingsList.size());
    }

    @Test
    void testDeleteSuccess(){
        System.out.println("testDeleteSuccess");
        boolean result  = ratingDAOInstance.delete(rating.getBook_isbn());
        assertTrue(result);
    }

    @Test
    void testDeleteFailed(){
        System.out.println("testDeleteFailed");
        long wrongISBN  = 789654123L;
        boolean result = ratingDAOInstance.delete(wrongISBN);
        assertFalse(result);
    }
}