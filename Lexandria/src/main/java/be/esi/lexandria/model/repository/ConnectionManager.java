package be.esi.lexandria.model.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class for managing the database connection.
 * Provides methods to obtain and close a single connection to the database.
 */
public class ConnectionManager {

    private static Connection connection;

    /**
     * Retrieves the current database connection.
     * If no connection exists, a new one is created and returned.
     *
     * @return the database connection if successful, or null if the connection could not be established
     */
    static Connection getConnection(){
        if(connection == null){
            try {
                String url = "jdbc:sqlite:sql-data/demo.db";
                connection = DriverManager.getConnection(url);
            }catch (SQLException ex){
                System.err.println("error : "+ ex);
            }
        }
        return connection;
    }

    /**
     * Closes the current database connection if it is open.
     * If the connection is already closed, nothing happens.
     */
    static void close(){
        try {
            if(connection != null && !connection.isClosed()){
                connection.close();

            }
        }catch (SQLException ex){
            System.err.println("error : "+ ex);
        }
    }


}
