package minithesis;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SalesPanel extends JPanel {

    JTable table;
    JScrollPane scroll;
    JLabel title;
    JButton addBtn;
    JButton deleteBtn;
    JButton refreshBtn;

    public SalesPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(50, 50, 50));

        title = new JLabel("Sales", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        loadTable();

        scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(50, 50, 50));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        south.setBackground(new Color(50, 50, 50));

        addBtn = new JButton("Add");
        addBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        addBtn.setBackground(new Color(70, 70, 70));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> addSale());
        south.add(addBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        deleteBtn.setBackground(new Color(70, 70, 70));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.addActionListener(e -> deleteSale());
        south.add(deleteBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        refreshBtn.setBackground(new Color(70, 70, 70));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> refreshPanel());
        south.add(refreshBtn);

        add(south, BorderLayout.SOUTH);
    }

    private void loadTable() {
        // Load products for name and price
        java.util.List<String> productLines = InventoryFile.readSection("PRODUCTS");
        Map<String, String[]> productInfo = new HashMap<>();
        for (String line : productLines) {
            String[] split = line.split(",");
            if (split.length >= 5) {
                String id = split[0];
                String name = split[1];
                String price = split[3];
                productInfo.put(id, new String[]{name, price});
            }
        }

        // Load sales
        java.util.List<String> salesLines = InventoryFile.readSection("SALES");

        String[] columns = {"Product", "Quantity Sold", "Total", "Date"};
        Object[][] data = new Object[salesLines.size()][4];
        for (int i = 0; i < salesLines.size(); i++) {
            String[] split = salesLines.get(i).split(",");
            if (split.length >= 3) {
                String id = split[0];
                String qtySold = split[1];
                String total = split[2];
                String date = split.length >= 4 ? split[3] : "N/A";
                String[] info = productInfo.getOrDefault(id, new String[]{"Unknown", "0"});
                String name = info[0];

                data[i][0] = name;
                data[i][1] = qtySold;
                data[i][2] = total;
                data[i][3] = date;
            }
        }

        table = new JTable(data, columns);
        table.setRowHeight(20);
        table.setBackground(new Color(50, 50, 50));
        table.setForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(70, 70, 70));
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private void addSale() {
        String id = JOptionPane.showInputDialog("Product ID:");
        if (id == null) return;

        String qtySoldStr = JOptionPane.showInputDialog("Quantity Sold:");
        if (qtySoldStr == null) return;

        int qtySold;
        try {
            qtySold = Integer.parseInt(qtySoldStr);
            if (qtySold <= 0) throw new Exception();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Invalid quantity.");
            return;
        }

        // Get price from products
        java.util.List<String> productLines = InventoryFile.readSection("PRODUCTS");
        String priceStr = null;
        for (String line : productLines) {
            String[] split = line.split(",");
            if (split.length >= 5 && split[0].equals(id)) {
                priceStr = split[3];
                break;
            }
        }

        if (priceStr == null) {
            JOptionPane.showMessageDialog(null, "Product not found.");
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "Invalid product price.");
            return;
        }

        double total = qtySold * price;

        // Check and update stock
        java.util.List<String> stockLines = InventoryFile.readSection("STOCKS");
        String currentQtyStr = "0";
        for (String line : stockLines) {
            String[] split = line.split(",");
            if (split.length >= 2 && split[0].equals(id)) {
                currentQtyStr = split[1];
                break;
            }
        }

        int currentQty = Integer.parseInt(currentQtyStr);
        if (qtySold > currentQty) {
            JOptionPane.showMessageDialog(null, "Insufficient stock.");
            return;
        }

        int newQty = currentQty - qtySold;
        InventoryFile.updateStock(id, String.valueOf(newQty));

        // Get current date and time in DD/MM h:mm a format
        String dateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM h:mm a"));

        // Add to sales
        InventoryFile.addToSection("SALES", id + "," + qtySold + "," + total + "," + dateTime);

        refreshPanel();
    }

    private void deleteSale() {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "No sales to delete.");
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Please select a sale to delete.");
            return;
        }

        String productName = (String) table.getValueAt(row, 0);
        String qtySoldStr = (String) table.getValueAt(row, 1);

        int confirm = JOptionPane.showConfirmDialog(null, "Delete sale for " + productName + " (Qty: " + qtySoldStr + ")?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        java.util.List<String> salesLines = InventoryFile.readSection("SALES");
        String saleLine = salesLines.get(row);
        String[] split = saleLine.split(",");
        String id = split[0];
        int qtySold = Integer.parseInt(qtySoldStr);

        // Add back to stock
        java.util.List<String> stockLines = InventoryFile.readSection("STOCKS");
        String currentQtyStr = "0";
        for (String line : stockLines) {
            String[] stockSplit = line.split(",");
            if (stockSplit.length >= 2 && stockSplit[0].equals(id)) {
                currentQtyStr = stockSplit[1];
                break;
            }
        }
        int currentQty = Integer.parseInt(currentQtyStr);
        int newQty = currentQty + qtySold;
        InventoryFile.updateStock(id, String.valueOf(newQty));

        // Remove the specific entry by index
        InventoryFile.removeFromSectionByIndex("SALES", row);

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