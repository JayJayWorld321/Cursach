package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class EditConcertDialog extends JDialog {
    private int concertId;
    private JTextField nameField = new JTextField();
    private JTextField dateField = new JTextField();
    private JTextField timeField = new JTextField();
    private JComboBox<String> artistBox = new JComboBox<>();
    private JComboBox<String> hallBox = new JComboBox<>();
    public EditConcertDialog(JFrame parent, int concertId) {
        super(parent, "Редагувати концерт", true);
        this.concertId = concertId;
        setSize(400, 300);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(0, 1, 5, 5));
        add(new JLabel("Назва концерту:"));
        add(nameField);
        add(new JLabel("Дата (YYYY-MM-DD):"));
        add(dateField);
        add(new JLabel("Час (HH:MM):"));
        add(timeField);
        add(new JLabel("Виконавець:"));
        add(artistBox);
        add(new JLabel("Зал:"));
        add(hallBox);
        JButton saveBtn = new JButton("💾 Зберегти");
        add(saveBtn);
        loadArtists();
        loadHalls();
        loadConcertData();
        saveBtn.addActionListener(e -> saveChanges());
    }
    private void loadConcertData() {
        try {
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT Назва, Дата_виступу, Час_початку, ID_Виконавця, ID_Залу FROM Концерт WHERE ID = ?");
            stmt.setInt(1, concertId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                nameField.setText(rs.getString("Назва"));
                dateField.setText(rs.getDate("Дата_виступу").toString());
                timeField.setText(rs.getTime("Час_початку").toString().substring(0, 5));
                setSelectedCombo(artistBox, rs.getInt("ID_Виконавця"));
                setSelectedCombo(hallBox, rs.getInt("ID_Залу"));
            }
            rs.close(); stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void saveChanges() {
        try {
            String name = nameField.getText();
            String date = dateField.getText();
            String time = timeField.getText();
            int artistId = Integer.parseInt(((String) artistBox.getSelectedItem()).split(":")[0]);
            int hallId = Integer.parseInt(((String) hallBox.getSelectedItem()).split(":")[0]);
            Connection conn = DBConnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "UPDATE Концерт SET Назва=?, Дата_виступу=?, Час_початку=?, ID_Виконавця=?, ID_Залу=? WHERE ID=?");
            stmt.setString(1, name);
            stmt.setDate(2, Date.valueOf(date));
            stmt.setTime(3, Time.valueOf(time + ":00"));
            stmt.setInt(4, artistId);
            stmt.setInt(5, hallId);
            stmt.setInt(6, concertId);
            stmt.executeUpdate();
            JOptionPane.showMessageDialog(this, "✅ Концерт оновлено!");
            dispose();
        } catch (Exception e) {
            showError(e);
        }
    }
    private void loadArtists() {
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT ID, ПІБ FROM Виконавець");
            while (rs.next()) {
                artistBox.addItem(rs.getInt("ID") + ": " + rs.getString("ПІБ"));
            }
            rs.close(); stmt.close();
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
            rs.close(); stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void setSelectedCombo(JComboBox<String> box, int id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).startsWith(id + ":")) {
                box.setSelectedIndex(i);
                break;
            }
        }
    }
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Помилка: " + e.getMessage());
    }
}

