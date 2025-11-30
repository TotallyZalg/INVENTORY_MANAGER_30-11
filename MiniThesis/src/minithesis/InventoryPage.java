package minithesis;

import javax.swing.*;
import java.awt.*;

public class InventoryPage {

    JFrame invFrame = new JFrame("Inventory Manager");
    JTabbedPane tabs = new JTabbedPane();

    public InventoryPage(boolean isFaculty) {

        invFrame.setSize(360, 720);
        invFrame.setLayout(new BorderLayout());
        invFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        invFrame.setLocationRelativeTo(null);
        invFrame.getContentPane().setBackground(new Color(50, 50, 50));

        // Add header with logout button at top right
        JPanel header = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        header.setBackground(new Color(50, 50, 50));
        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        logoutBtn.setBackground(new Color(70, 70, 70));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(null, "Are you sure you want to log out?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                invFrame.dispose();
                new OpenWindow();
            }
        });
        header.add(logoutBtn);
        invFrame.add(header, BorderLayout.NORTH);

        tabs.setBackground(new Color(50, 50, 50));
        tabs.setForeground(Color.WHITE);

        if (isFaculty) {
            tabs.addTab("Products", new ProductsPanel());
            tabs.addTab("Stocks", new StocksPanel(true));
            tabs.addTab("Sales", new SalesPanel());
        } else {
            tabs.addTab("Stocks", new StocksPanel(false));
        }

        invFrame.add(tabs, BorderLayout.CENTER);
        invFrame.setVisible(true);
    }
}