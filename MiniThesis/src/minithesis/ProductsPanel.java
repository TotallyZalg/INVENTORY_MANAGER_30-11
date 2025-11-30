package minithesis;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class ProductsPanel extends JPanel {

    JTable table;
    JScrollPane scroll;
    JLabel title;
    JButton addBtn;
    JButton deleteBtn;
    JButton refreshBtn;

    public ProductsPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(50, 50, 50));

        title = new JLabel("Products", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        loadTable();

        scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(50, 50, 50));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        south.setBackground(new Color(50, 50, 50));
        addBtn = new JButton("Add");
        addBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        addBtn.setBackground(new Color(70, 70, 70));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> addProduct());
        south.add(addBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        deleteBtn.setBackground(new Color(70, 70, 70));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteProduct());
        south.add(deleteBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        refreshBtn.setBackground(new Color(70, 70, 70));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> refreshPanel());
        south.add(refreshBtn);

        add(south, BorderLayout.SOUTH);
    }

    private void loadTable() {
        java.util.List<String> list = InventoryFile.readSection("PRODUCTS");

        String[] columns = {"ID", "Name", "Category", "Price", "Supplier"};
        Object[][] data = new Object[list.size()][5];

        for (int i = 0; i < list.size(); i++) {
            String[] split = list.get(i).split(",");
            data[i][0] = split.length > 0 ? split[0] : "";
            data[i][1] = split.length > 1 ? split[1] : "";
            data[i][2] = split.length > 2 ? split[2] : "";
            data[i][3] = split.length > 3 ? split[3] : "0";
            data[i][4] = split.length > 4 ? split[4] : "Unknown";
        }

        table = new JTable(data, columns);
        table.setRowHeight(20);
        table.setBackground(new Color(50, 50, 50));
        table.setForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(70, 70, 70));
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private void addProduct() {
        String id = JOptionPane.showInputDialog("Product ID:");
        String name = JOptionPane.showInputDialog("Product Name:");
        String cat = JOptionPane.showInputDialog("Category:");
        String price = JOptionPane.showInputDialog("Price:");
        String supplier = JOptionPane.showInputDialog("Supplier:");

        if (id == null || name == null || cat == null || price == null || supplier == null) return;

        InventoryFile.addToSection("PRODUCTS", id + "," + name + "," + cat + "," + price + "," + supplier);

        refreshPanel();
    }

    private void deleteProduct() {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "No products to delete.");
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Please select a product to delete.");
            return;
        }

        String id = (String) table.getValueAt(row, 0);

        int confirm = JOptionPane.showConfirmDialog(null, "Delete ID: " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        InventoryFile.deleteFromSection("PRODUCTS", id);
        InventoryFile.deleteFromSection("STOCKS", id);

        refreshPanel();
    }

    private void refreshPanel() {
        remove(scroll);
        loadTable();
        scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(50, 50, 50));
        add(scroll, BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}