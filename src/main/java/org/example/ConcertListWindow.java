package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class ConcertListWindow extends JFrame {
    private DefaultListModel<String> concertListModel = new DefaultListModel<>();
    private JList<String> concertList = new JList<>(concertListModel);
    public ConcertListWindow() {
        setTitle("Список концертів");
        setSize(600, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
// Верхня панель з кнопками
        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("🔄 Оновити");
        JButton addConcertBtn = new JButton("➕ Додати концерт");
        JButton editBtn = new JButton("✏ Редагувати");
        topPanel.add(refreshBtn);
        topPanel.add(addConcertBtn);
        topPanel.add(editBtn);
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(concertList), BorderLayout.CENTER);
// Дії кнопок
        refreshBtn.addActionListener(e -> loadConcerts());
        addConcertBtn.addActionListener(e -> {
            new AddConcertDialog(this).setVisible(true);
            loadConcerts();
        });
        editBtn.addActionListener(e -> {
            String selected = concertList.getSelectedValue();
            if (selected == null) {
                JOptionPane.showMessageDialog(this, "Оберіть концерт для редагування.");
                return;
            }
            int id = extractConcertId(selected);
            new EditConcertDialog(this, id).setVisible(true);
            loadConcerts();
        });
        loadConcerts();
    }
    private void loadConcerts() {
        concertListModel.clear();
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("""
SELECT c.ID, c.Назва, c.Дата_виступу, c.Час_початку, z.Назва_залу, в.ПІБ
FROM Концерт c
JOIN Зал z ON z.ID = c.ID_Залу
JOIN Виконавець в ON в.ID = c.ID_Виконавця
ORDER BY c.Дата_виступу
""");
            while (rs.next()) {
                String s = rs.getInt("ID") + ": " +
                        rs.getString("Назва") + " | " +
                        rs.getDate("Дата_виступу") + " о " + rs.getTime("Час_початку").toString().substring(0,5) + " | " +
                        rs.getString("Назва_залу") + " | " +
                        rs.getString("ПІБ");
                concertListModel.addElement(s);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "❌ Помилка: " + e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
        }
    }
    private int extractConcertId(String s) {
// Припускаємо, що кожен запис починається з "ID: ..."
        try {
            return Integer.parseInt(s.split(":")[0].trim());
        } catch (Exception e) {
            return -1;
        }
    }
}
