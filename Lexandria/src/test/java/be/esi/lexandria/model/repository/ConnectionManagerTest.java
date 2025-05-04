package be.esi.lexandria.model.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionManagerTest {

    @BeforeEach
    void setUp() {
        // S'assurer que la connexion est fermée avant chaque test
        ConnectionManager.close();
    }

    @AfterEach
    void tearDown() {
        ConnectionManager.close();
    }


    @Test
    void testGetConnectionShouldReturnConnection() {
        System.out.println("testGetConnectionShouldReturnConnection");
        Connection connection = ConnectionManager.getConnection();
        assertNotNull(connection, "La connexion ne doit pas être null");

    }

    @Test
    void testCloseShouldCloseConnection() throws SQLException {
        System.out.println("testCloseShouldCloseConnection");
        Connection connection = ConnectionManager.getConnection();
        assertNotNull(connection);
        ConnectionManager.close();
        assertTrue(connection.isClosed(), "La connexion doit être fermée après appel de close()");

    }

    @Test
    void testGetConnectionShouldReturnSameInstance() {
        System.out.println("testGetConnectionShouldReturnSameInstance");
        Connection first = ConnectionManager.getConnection();
        Connection second = ConnectionManager.getConnection();
        assertSame(first, second, "La méthode getConnection() doit retourner la même instance");
    }

}