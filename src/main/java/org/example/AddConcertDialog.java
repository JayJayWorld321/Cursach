package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class AddConcertDialog extends JDialog {
    private JTextField nameField = new JTextField();
    private JTextField dateField = new JTextField("2025-09-01");
    private JTextField timeField = new JTextField("18:00");
    private JComboBox<String> artistBox = new JComboBox<>();
    private JComboBox<String> hallBox = new JComboBox<>();
    public AddConcertDialog(JFrame parent) {
        super(parent, "Додати концерт", true);
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(0, 1, 5, 5));
        add(new JLabel("Назва концерту:"));
        add(nameField);
        add(new JLabel("Дата виступу (YYYY-MM-DD):"));
        add(dateField);
        add(new JLabel("Час початку (HH:MM):"));
        add(timeField);
        add(new JLabel("Виконавець:"));
        add(artistBox);
        add(new JLabel("Зал:"));
        add(hallBox);
        JButton saveBtn = new JButton("💾 Зберегти");
        add(saveBtn);
        loadArtists();
        loadHalls();
        saveBtn.addActionListener(e -> saveConcert());
    }
    private void loadArtists() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT ID, ПІБ FROM Виконавець");
            while (rs.next()) {
                artistBox.addItem(rs.getInt("ID") + ": " + rs.getString("ПІБ"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void loadHalls() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT ID, Назва_залу FROM Зал");
            while (rs.next()) {
                hallBox.addItem(rs.getInt("ID") + ": " + rs.getString("Назва_залу"));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void saveConcert() {
        try {
            Connection conn = DBConnection.getConnection();
            String назва = nameField.getText();
            String дата = dateField.getText();
            String час = timeField.getText();
            int idВиконавця = Integer.parseInt(((String) artistBox.getSelectedItem()).split(":")[0]);
            int idЗалу = Integer.parseInt(((String) hallBox.getSelectedItem()).split(":")[0]);
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO Концерт (Назва, Дата_виступу, Час_початку, ID_Виконавця, ID_Залу) VALUES (?, ?, ?, ?, ?)");
            stmt.setString(1, назва);
            stmt.setDate(2, Date.valueOf(дата));
            stmt.setTime(3, Time.valueOf(час + ":00"));
            stmt.setInt(4, idВиконавця);
            stmt.setInt(5, idЗалу);
            stmt.executeUpdate();
            stmt.close();
            JOptionPane.showMessageDialog(this, "Концерт додано!");
            dispose();
        } catch (Exception e) {
            showError(e);
        }
    }
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Помилка: " + e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
    }
}

