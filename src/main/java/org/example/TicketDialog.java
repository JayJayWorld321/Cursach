package org.example;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.Map;

public class TicketDialog extends JDialog {

    private JComboBox<String> clientBox = new JComboBox<>();
    private JComboBox<String> concertBox = new JComboBox<>();
    private JComboBox<String> categoryBox = new JComboBox<>();
    private JTextField quantityField = new JTextField("1");
    private JLabel priceLabel = new JLabel("₴0.00");

    private Map<String, BigDecimal> categoryPrices;
    private TicketSalesProcessor service;

    public TicketDialog(JFrame parent, TicketSalesProcessor service) {
        super(parent, "Видати квиток", true);
        this.service = service;

        setSize(450, 350);
        setLocationRelativeTo(parent);
        setLayout(new GridLayout(0, 1, 5, 5));

        add(new JLabel("Оберіть клієнта:"));
        add(clientBox);
        add(new JLabel("Оберіть концерт:"));
        add(concertBox);
        add(new JLabel("Категорія місця:"));
        add(categoryBox);
        add(new JLabel("Кількість квитків:"));
        add(quantityField);
        add(new JLabel("Загальна ціна:"));
        add(priceLabel);

        JButton confirm = new JButton("Підтвердити");
        add(confirm);

        loadClients();
        loadConcerts();
        loadCategories();

        // Динамічне оновлення ціни
        quantityField.getDocument().addDocumentListener((SimpleDocumentListener) e -> updatePrice());
        categoryBox.addActionListener(e -> updatePrice());

        confirm.addActionListener(e -> createTickets());
    }

    private void loadClients() {
        try {
            Map<Integer, String> clients = service.getClients();
            for (Map.Entry<Integer, String> entry : clients.entrySet()) {
                clientBox.addItem(entry.getKey() + ": " + entry.getValue());
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadConcerts() {
        try {
            Map<Integer, String> concerts = service.getConcerts();
            for (Map.Entry<Integer, String> entry : concerts.entrySet()) {
                concertBox.addItem(entry.getKey() + ": " + entry.getValue());
            }
        } catch (Exception e) {
            showError(e);
        }
    }

    private void loadCategories() {
        try {
            categoryPrices = service.getCategories();
            for (String category : categoryPrices.keySet()) {
                categoryBox.addItem(category);
            }
            updatePrice();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void updatePrice() {
        try {
            int qty = Integer.parseInt(quantityField.getText().trim());
            String category = (String) categoryBox.getSelectedItem();
            if (category != null && categoryPrices.containsKey(category)) {
                BigDecimal price = categoryPrices.get(category);
                BigDecimal total = price.multiply(BigDecimal.valueOf(qty));
                priceLabel.setText("₴" + total);
            }
        } catch (Exception e) {
            priceLabel.setText("₴0.00");
        }
    }

    private void createTickets() {
        try {
            int clientId = Integer.parseInt(((String) clientBox.getSelectedItem()).split(":")[0]);
            int concertId = Integer.parseInt(((String) concertBox.getSelectedItem()).split(":")[0]);
            String category = (String) categoryBox.getSelectedItem();
            int quantity = Integer.parseInt(quantityField.getText().trim());
            BigDecimal pricePerTicket = categoryPrices.get(category);

            service.createTickets(clientId, concertId, category, quantity, pricePerTicket);

            JOptionPane.showMessageDialog(this, "✅ Успішно створено " + quantity + " квитків!");
            dispose();
        } catch (Exception e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this, "❌ Помилка: " + e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    interface SimpleDocumentListener extends javax.swing.event.DocumentListener {
        void update(javax.swing.event.DocumentEvent e);
        default void insertUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        default void removeUpdate(javax.swing.event.DocumentEvent e) { update(e); }
        default void changedUpdate(javax.swing.event.DocumentEvent e) { update(e); }
    }
}
