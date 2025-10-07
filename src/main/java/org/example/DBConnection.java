package org.example;
import java.sql.Connection;
import java.sql.SQLException;
public class DBConnection {
    private static Connection conn;
    public static void setConnection(Connection connection) {
        DBConnection.conn = connection;
    }
    public static Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) {
            throw new SQLException("З'єднання не встановлено або вже закрито");
        }
        return conn;
    }
    public static void closeConnection() {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
                System.out.println("З'єднання з базою закрито.");
            }
        } catch (SQLException e) {
            System.err.println("Помилка при закритті з'єднання: " + e.getMessage());
        }
    }
}
