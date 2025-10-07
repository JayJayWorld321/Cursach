package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class TicketListWindow extends JFrame {
    private DefaultListModel<String> ticketListModel = new DefaultListModel<>();
    private JList<String> ticketList = new JList<>(ticketListModel);
    public TicketListWindow() {
        setTitle("Список квитків");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JButton refreshBtn = new JButton("🔄 Оновити");
        JButton addTicketBtn = new JButton("➕ Додати квиток");
        JPanel topPanel = new JPanel(new FlowLayout());
        topPanel.add(refreshBtn);
        topPanel.add(addTicketBtn);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(ticketList), BorderLayout.CENTER);
        refreshBtn.addActionListener(e -> loadTickets());
        addTicketBtn.addActionListener(e -> {
            try {
                // 1. Створюємо сервіс
                TicketSalesProcessor service = new TicketSalesProcessor();

                // 2. Викликаємо діалог
                TicketDialog dialog = new TicketDialog(this, service); // this -> TicketListWindow
                dialog.setVisible(true);

                // 3. Оновлюємо список квитків після закриття діалогу
                loadTickets();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Помилка: " + ex.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
            }
        });

        loadTickets();
    }
    private void loadTickets() {
        ticketListModel.clear();
        String sql = """
SELECT t.ID, c.Назва AS Концерт, cl.ПІБ AS Клієнт,
t.Ціна, t.Категорія_місця
FROM Квиток t
JOIN Клієнт cl ON cl.ID = t.ID_Клієнта
JOIN Концерт c ON c.ID = t.ID_Концерту
ORDER BY t.ID DESC
""";
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String info = "#" + rs.getInt("ID") + " | "
                        + rs.getString("Концерт") + " | "
                        + rs.getString("Клієнт") + " | "
                        + rs.getString("Категорія_місця") + " | ₴"
                        + rs.getDouble("Ціна");
                ticketListModel.addElement(info);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Помилка: " + e.getMessage());
        }
    }
}

