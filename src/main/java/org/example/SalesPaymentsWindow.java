package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.*;
public class SalesPaymentsWindow extends JFrame {
    private DefaultListModel<String> salesModel = new DefaultListModel<>();
    private DefaultListModel<String> paymentsModel = new DefaultListModel<>();
    private JList<String> salesList = new JList<>(salesModel);
    private JList<String> paymentsList = new JList<>(paymentsModel);
    public SalesPaymentsWindow() {
        setTitle("Продажі та Платежі");
        setSize(800, 400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("🔄 Оновити");
        topPanel.add(refreshBtn);
        add(topPanel, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        centerPanel.add(new JScrollPane(salesList));
        centerPanel.add(new JScrollPane(paymentsList));
        salesList.setBorder(BorderFactory.createTitledBorder("🧾 Продажі"));
        paymentsList.setBorder(BorderFactory.createTitledBorder("💳 Платежі"));
        add(centerPanel, BorderLayout.CENTER);
        refreshBtn.addActionListener(e -> {
            loadSales();
            loadPayments();
        });
        loadSales();
        loadPayments();
    }
    private void loadSales() {
        salesModel.clear();
        String sql = """
SELECT p.ID, cl.ПІБ, k.Ціна, p.Дата_продажу
FROM Продаж p
JOIN Клієнт cl ON cl.ID = p.ID_Клієнта
JOIN Квиток k ON k.ID = p.ID_Квитка
ORDER BY p.Дата_продажу DESC
""";
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String info = "#" + rs.getInt("ID") + " | " +
                        rs.getString("ПІБ") + " | ₴" +
                        rs.getBigDecimal("Ціна") + " | " +
                        rs.getDate("Дата_продажу");
                salesModel.addElement(info);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void loadPayments() {
        paymentsModel.clear();
        String sql = """
SELECT pl.ID, pl.Сума, pl.Дата, ps.Назва
FROM Платіж pl
JOIN Платіжна_система ps ON ps.ID = pl.ID_Платіжної_системи
ORDER BY pl.Дата DESC
""";
        try {
            Connection conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                String info = "#" + rs.getInt("ID") + " | ₴" +
                        rs.getBigDecimal("Сума") + " | " +
                        rs.getDate("Дата") + " | " +
                        rs.getString("Назва");
                paymentsModel.addElement(info);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            showError(e);
        }
    }
    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "Помилка: " + e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
    }
}

