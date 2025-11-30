package minithesis;

import java.awt.*;
import javax.swing.*;

public class OpenWindow {

    String companyName = "STI";

    JFrame window = new JFrame("Inventory Manager");

    String fileUsername;
    String filePassword;

    public OpenWindow() {

        loadCredentials();

        window.setSize(360, 680);
        window.setLayout(null);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setLocationRelativeTo(null);
        window.getContentPane().setBackground(new Color(50, 50, 50));
        window.setResizable(false);

        ImageIcon rawLogo = new ImageIcon(getClass().getResource("/minithesis/mylogo.png"));
        Image scaledLogo = rawLogo.getImage().getScaledInstance(70, 50, Image.SCALE_SMOOTH);
        JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
        logoLabel.setBounds(10, 10, 70, 50);
        window.add(logoLabel);

        JLabel yokuzo = new JLabel("INVENTORY MANAGER");
        yokuzo.setBounds(90, 10, 250, 50);
        yokuzo.setFont(new Font("SansSerif", Font.BOLD, 18));
        yokuzo.setForeground(Color.WHITE);
        window.add(yokuzo);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBounds(0, 60, 360, 620);
        tabs.setBackground(new Color(50, 50, 50));
        tabs.setForeground(Color.WHITE);
        tabs.addTab("Faculty", new FacultyLoginPanel(this));
        tabs.addTab("Student", new StudentLoginPanel(this));
        window.add(tabs);

        window.setVisible(true);
    }

    private void loadCredentials() {
        // Assuming credentials.txt is loaded as before
        fileUsername = "root";
        filePassword = "root";
    }

    public void login(boolean isFaculty) {
        window.dispose();
        new InventoryPage(isFaculty);
    }

}