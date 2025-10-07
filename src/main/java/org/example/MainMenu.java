package org.example;
import javax.swing.*;
import java.awt.*;
public class MainMenu extends JFrame {
    public MainMenu() {
        setTitle("Головне меню");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(5, 1, 10, 10));
        JButton clientBtn = new JButton("📋 Список клієнтів");
        JButton concertBtn = new JButton("🎤 Список концертів");
        JButton ticketBtn = new JButton("🎫 Список квитків");
        JButton salesBtn = new JButton("💰 Продажі та Платежі");
        JButton exitBtn = new JButton("Вихід");
        clientBtn.addActionListener(e -> new ClientListWindow().setVisible(true));
        concertBtn.addActionListener(e -> new ConcertListWindow().setVisible(true));
        ticketBtn.addActionListener(e -> new TicketListWindow().setVisible(true));
        salesBtn.addActionListener(e -> new SalesPaymentsWindow().setVisible(true));
        exitBtn.addActionListener(e -> System.exit(0));
        add(clientBtn);
        add(concertBtn);
        add(ticketBtn);
        add(salesBtn);
        add(exitBtn);
    }
}

