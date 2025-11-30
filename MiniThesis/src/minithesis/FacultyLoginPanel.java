package minithesis;

import javax.swing.*;
import java.awt.*;

public class FacultyLoginPanel extends JPanel {

    private OpenWindow parent;

    JTextField employeeIDField = new JTextField();
    JTextField usernameField = new JTextField();
    JPasswordField passwordField = new JPasswordField();
    JButton loginBtn = new JButton("Login");

    public FacultyLoginPanel(OpenWindow parent) {
        this.parent = parent;

        setLayout(null);
        setBackground(new Color(50, 50, 50));

        JLabel idLabel = new JLabel("Employee ID:");
        idLabel.setBounds(20, 20, 300, 30);
        idLabel.setForeground(Color.WHITE);
        add(idLabel);

        employeeIDField.setBounds(20, 50, 300, 50);
        employeeIDField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        employeeIDField.setBackground(new Color(70, 70, 70));
        employeeIDField.setForeground(Color.WHITE);
        employeeIDField.setCaretColor(Color.WHITE);
        add(employeeIDField);

        JLabel userLabel = new JLabel("Username:");
        userLabel.setBounds(20, 110, 300, 30);
        userLabel.setForeground(Color.WHITE);
        add(userLabel);

        usernameField.setBounds(20, 140, 300, 50);
        usernameField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        usernameField.setBackground(new Color(70, 70, 70));
        usernameField.setForeground(Color.WHITE);
        usernameField.setCaretColor(Color.WHITE);
        add(usernameField);

        JLabel passLabel = new JLabel("Password:");
        passLabel.setBounds(20, 200, 300, 30);
        passLabel.setForeground(Color.WHITE);
        add(passLabel);

        passwordField.setBounds(20, 230, 300, 50);
        passwordField.setFont(new Font("SansSerif", Font.PLAIN, 16));
        passwordField.setBackground(new Color(70, 70, 70));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        add(passwordField);

        loginBtn.setBounds(20, 290, 300, 50);
        loginBtn.setFont(new Font("SansSerif", Font.BOLD, 16));
        loginBtn.setBackground(new Color(70, 70, 70));
        loginBtn.setForeground(Color.WHITE);
        add(loginBtn);

        loginBtn.addActionListener(e -> checkCredentials());
    }

    private void checkCredentials() {
        String id = employeeIDField.getText().trim();
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (id.equals("0000000000") && user.equals(parent.fileUsername) && pass.equals(parent.filePassword)) {
            parent.login(true);
        } else {
            JOptionPane.showMessageDialog(null, "Incorrect login credentials.");
        }
    }
}