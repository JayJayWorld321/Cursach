package org.example;

import java.math.BigDecimal;
import java.sql.*;
import java.util.HashMap;
import java.util.Map;

public class TicketSalesProcessor {

    private Connection conn;

    public TicketSalesProcessor() throws SQLException {
        this.conn = DBConnection.getConnection(); // Підключення до бази
    }

    public Map<Integer, String> getClients() throws SQLException {
        Map<Integer, String> clients = new HashMap<>();
        String sql = "SELECT ID, ПІБ FROM Клієнт ORDER BY ID";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                clients.put(rs.getInt("ID"), rs.getString("ПІБ"));
            }
        }
        return clients;
    }

    public Map<Integer, String> getConcerts() throws SQLException {
        Map<Integer, String> concerts = new HashMap<>();
        String sql = "SELECT ID, Назва FROM Концерт";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                concerts.put(rs.getInt("ID"), rs.getString("Назва"));
            }
        }
        return concerts;
    }

    public Map<String, BigDecimal> getCategories() throws SQLException {
        Map<String, BigDecimal> categories = new HashMap<>();
        String sql = "SELECT Назва_категорії, ціна FROM Категорія_Квитка";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                categories.put(rs.getString("Назва_категорії"),
                        new BigDecimal(rs.getString("ціна").trim()));
            }
        }
        return categories;
    }

    public void createTickets(int clientId, int concertId, String category, int quantity, BigDecimal pricePerTicket) throws SQLException {
        conn.setAutoCommit(false);
        try {
            for (int i = 0; i < quantity; i++) {
                // Квиток
                int ticketId = -1;
                String sqlTicket = "INSERT INTO Квиток (Ціна, Категорія_місця, ID_Концерту, ID_Клієнта) VALUES (?, ?, ?, ?) RETURNING ID";
                try (PreparedStatement ps = conn.prepareStatement(sqlTicket)) {
                    ps.setBigDecimal(1, pricePerTicket);
                    ps.setString(2, category);
                    ps.setInt(3, concertId);
                    ps.setInt(4, clientId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) ticketId = rs.getInt("ID");
                    }
                }

                // Продаж
                int saleId = -1;
                String sqlSale = "INSERT INTO Продаж (ID_Квитка, ID_Клієнта, Дата_продажу, Сума) VALUES (?, ?, CURRENT_DATE, ?) RETURNING ID";
                try (PreparedStatement ps = conn.prepareStatement(sqlSale)) {
                    ps.setInt(1, ticketId);
                    ps.setInt(2, clientId);
                    ps.setBigDecimal(3, pricePerTicket);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) saleId = rs.getInt("ID");
                    }
                }

                // Платіж
                int paymentSystemId = 1;
                String sqlPayment = "INSERT INTO Платіж (Сума, Дата, ID_Продажу, ID_Платіжної_системи) VALUES (?, CURRENT_DATE, ?, ?)";
                try (PreparedStatement ps = conn.prepareStatement(sqlPayment)) {
                    ps.setBigDecimal(1, pricePerTicket);
                    ps.setInt(2, saleId);
                    ps.setInt(3, paymentSystemId);
                    ps.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
