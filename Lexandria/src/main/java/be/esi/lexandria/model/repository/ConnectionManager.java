package be.esi.lexandria.model.repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    private static Connection connection;


    static Connection getConnection(){
        if(connection == null){
            try {
                String url = "jdbc:sqlite:sql-data/demo.db";
                connection = DriverManager.getConnection(url);
            }catch (SQLException ex){
                throw new RepositoryException("Failed to connect",ex);
            }
        }
        return connection;
    }

    static void close(){
        try {
            if(connection != null && !connection.isClosed()){
                connection.close();
            }
        }catch (SQLException ex){
            throw new RepositoryException("Unable to close",ex);
        }
    }


}
