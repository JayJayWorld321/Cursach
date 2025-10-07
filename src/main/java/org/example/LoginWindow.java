package org.example;
import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
public class LoginWindow extends JFrame {
    private JTextField dbNameField;
    private JTextField userField;
    private JPasswordField passwordField;
    public LoginWindow() {
        setTitle("Підключення до бази даних");
        setSize(350, 220);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5, 1, 5, 5));
        dbNameField = new JTextField("concertdb");
        userField = new JTextField("postgres");
        passwordField = new JPasswordField();
        add(new JLabel("Назва бази даних:"));
        add(dbNameField);
        add(new JLabel("Ім'я користувача:"));
        add(userField);
        add(new JLabel("Пароль:"));
        add(passwordField);
        JButton connectBtn = new JButton("Підключитися");
        add(connectBtn);
        connectBtn.addActionListener(e -> connectToDatabase());
    }
    private void connectToDatabase() {
        String dbName = dbNameField.getText().trim();
        String user = userField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();
        try {
            String url = "jdbc:postgresql://localhost:5432/" + dbName;
// ❗️ НЕ закриваємо — зберігаємо глобально
            Connection conn = DriverManager.getConnection(url, user, password);
            DBConnection.setConnection(conn);
            JOptionPane.showMessageDialog(this, "Підключення успішне!");
            dispose(); // закриваємо вікно входу
            MainMenu menu = new MainMenu();
            menu.setVisible(true);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Помилка підключення: " + ex.getMessage(),
                    "Помилка", JOptionPane.ERROR_MESSAGE);
        }
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginWindow().setVisible(true));
    }
}
