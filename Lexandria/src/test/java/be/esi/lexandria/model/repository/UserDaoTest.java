package be.esi.lexandria.model.repository;

import be.esi.lexandria.model.dto.Book;
import be.esi.lexandria.model.dto.Comment;
import be.esi.lexandria.model.dto.UserDTO;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class UserDaoTest {

    private static Connection connection;

    private UserDao userDAOInstance;
    private final UserDTO user;


    public UserDaoTest() {
        user = new UserDTO("Oussama", "hash","salt");
    }

    @BeforeAll
    static void setUpDataBase() throws SQLException {
        connection = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    CREATE TABLE "users" (
                    	"num_user"	INTEGER NOT NULL,
                    	"pseudo"	TEXT NOT NULL UNIQUE,
                     	"hashed_password"	TEXT,
                     	"salt"	TEXT,
                        PRIMARY KEY("num_user")
                    );
                    """);
        }

    }

    @BeforeEach
    void setUp() throws SQLException {
        userDAOInstance = new UserDao(connection);
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("""
                    INSERT INTO users (num_user,pseudo,hashed_password,salt)
                    VALUES(111,'Oussama','hash','salt')
                    """);

        }
    }

    @AfterEach
    void cleanDataBase() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("DELETE FROM users");
        }
    }

    @AfterAll
    static void closeDatabase() throws SQLException {
        connection.close();

    }



    @Test
    void testSaveUserSuccess() {
        System.out.println("testSaveUserSuccess");
        UserDTO USER = new UserDTO("jashan", "HashedPassword", "saltedPassword");
        boolean result = userDAOInstance.save(USER);
        assertTrue(result);
    }

    @Test
    void testSaveUserFailed() {
        System.out.println("testSaveUserFailed");
        UserDTO USER = new UserDTO("jashan", "HashedPassword", "saltedPassword");
        boolean result = userDAOInstance.save(USER);
        assertTrue(result);
    }

    @Test
    void testFindAllUser() {
        System.out.println("testFindAllUser");
        List<UserDTO> users = userDAOInstance.findAll();
        assertEquals(1, users.size());
    }

    @Test
    void testDeleteSuccess(){
        System.out.println("testDeleteSuccess");
        boolean result = userDAOInstance.delete("Oussama");
        assertTrue(result);
    }
    @Test
    void testDeleteFailed(){
        System.out.println("testDeleteFailed");
        boolean result  = userDAOInstance.delete("doesnotexist");
        assertFalse(result);
    }

    @Test
    void testFindCredentialsByPseudoSuccess(){
        System.out.println("testFindCredentialsByPseudoSuccess");
        Optional<UserDTO> userDTO = userDAOInstance.findCredentialsByPseudo("Oussama");
        assertNotNull(userDTO.get().getHashedPassword());
        assertNotNull(userDTO.get().getSalt());

    }

    @Test
    void findIdByPseudoSuccess(){
        System.out.println("findIdByPseudoSuccess");
        int idUser = userDAOInstance.findIDByPseudo("Oussama");
        assertNotEquals(0,idUser);
    }
    @Test
    void findIdByPseudoFailed(){
        System.out.println("findIdByPseudoFailed");
        int idUser = userDAOInstance.findIDByPseudo("unknown");
        assertEquals(0,idUser);
    }


}