package minithesis;

import javax.swing.*;
import java.awt.*;

public class SuppliersPanel extends JPanel {

    JTable table;
    JScrollPane scroll;
    JLabel title;
    JButton addBtn;

    public SuppliersPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(50, 50, 50));

        title = new JLabel("Suppliers", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        String[] columns = {"Name", "Product", "Price"};
        Object[][] data = {
            {"TechSupplier Inc.", "Mouse", "₱200"},
            {"KeyMaster Corp.", "Keyboard", "₱350"}
        };

        table = new JTable(data, columns);
        table.setRowHeight(20);
        table.setBackground(new Color(50, 50, 50));
        table.setForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(70, 70, 70));
        table.getTableHeader().setForeground(Color.WHITE);

        scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(50, 50, 50));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        south.setBackground(new Color(50, 50, 50));
        addBtn = new JButton("Add");
        addBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        addBtn.setBackground(new Color(70, 70, 70));
        addBtn.setForeground(Color.WHITE);
        south.add(addBtn);

        add(south, BorderLayout.SOUTH);
    }
}