package org.zoho.searching.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBUtil — Centralised JDBC connection factory.
 * Provides a single shared Connection (application-scoped singleton).
 * All new DAO classes use this instead of repeating DriverManager calls.
 */
public class DBUtil {

    private static final String URL      = System.getenv("DB_URL") != null ? System.getenv("DB_URL") : "jdbc:mysql://localhost:3306/searchingfile?useSSL=false&serverTimezone=UTC";
    private static final String USER     = System.getenv("USER") != null ? System.getenv("USER") : "root";
    private static final String PASSWORD = System.getenv("PASSWORD") != null ? System.getenv("PASSWORD") :"Tamizh@7821";

    private static Connection connection;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (Exception e) {
            e.printStackTrace();
            throw new ExceptionInInitializerError("DBUtil: Cannot connect to DB — " + e.getMessage());
        }
    }

    private DBUtil() {}

    /**
     * Returns the shared application-level Connection.
     * For production use a connection pool (HikariCP); for this project
     * a single connection matches the existing LuceneDb pattern.
     */
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }
}
