package org.horseracegame.database;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * This class manages a database connection using the Singleton pattern.
 * It ensures that only one connection is open at a time and reuses the
 * connection when needed.
 */
public class DBConnection {

    private Connection connection;
    private static DBConnection instance;

    /**
     * Private constructor to prevent external instantiation.
     * The connection will be created only when needed.
     */
    private DBConnection() {
    }

    /**
     * Opens a new connection to the database if one is not already open.
     * If the connection is already open, it will return the existing connection.
     *
     * @return the active database connection, or null if an error occurs while opening the connection.
     */
    public Connection openConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(DBInfo.URL, DBInfo.USER, DBInfo.PASSWORD);
            } catch (SQLException e) {
                System.out.println("Error opening connection: " + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Returns the singleton instance of the DBConnection class.
     * If the instance does not exist, it creates a new one.
     *
     * @return the singleton instance of DBConnection.
     */
    public static DBConnection getInstance() {
        if (instance == null) {
            instance = new DBConnection();
        }
        return instance;
    }

    /**
     * Closes the current database connection if it is open.
     * After closing the connection, the connection object is set to null.
     */
    public void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException e) {
                System.out.println("Error closing connection: " + e.getMessage());
            }
        }
    }
}
