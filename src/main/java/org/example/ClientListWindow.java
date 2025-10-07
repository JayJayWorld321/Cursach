package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class ClientListWindow extends JFrame {
    private DefaultListModel<String> clientListModel = new DefaultListModel<>();
    private JList<String> clientList = new JList<>(clientListModel);
    private JComboBox<String> concertComboBox = new JComboBox<>();
    private JComboBox<String> filterConcertBox = new JComboBox<>();
    public ClientListWindow() {
        setTitle("Список клієнтів");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("🔄 Оновити");
        topPanel.add(refreshBtn);
        topPanel.add(new JLabel("Фільтр за концертом:"));
        topPanel.add(filterConcertBox);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(clientList), BorderLayout.CENTER);
        refreshBtn.addActionListener(e -> loadClients());
        filterConcertBox.addActionListener(e -> loadClients());
        loadConcerts();
        loadClients();
    }
    private void loadClients() {
        clientListModel.clear();
        String selectedFilter = (String) filterConcertBox.getSelectedItem();
        boolean фільтрація = selectedFilter != null && !selectedFilter.equals("Усі");
        String sql = фільтрація
                ? """
SELECT DISTINCT cl.ПІБ, cl.Телефон, cl.Електронна_пошта
FROM Клієнт cl
JOIN Квиток k ON k.ID_Клієнта = cl.ID
JOIN Концерт c ON c.ID = k.ID_Концерту
WHERE c.Назва = ?
ORDER BY cl.ПІБ
"""
                : "SELECT ПІБ, Телефон, Електронна_пошта FROM Клієнт ORDER BY ПІБ";
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            if (фільтрація) {
                stmt.setString(1, selectedFilter);
            }
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                String піб = rs.getString("ПІБ");
                String телефон = rs.getString("Телефон");
                String пошта = rs.getString("Електронна_пошта");
                clientListModel.addElement(піб + " | 📞 " + телефон + " | ✉ " + пошта);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void loadConcerts() {
        concertComboBox.removeAllItems();
        filterConcertBox.removeAllItems();
        filterConcertBox.addItem("Усі");
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT Назва FROM Концерт");
            while (rs.next()) {
                filterConcertBox.addItem(rs.getString("Назва"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "Помилка: " + e.getMessage());
    }
}

