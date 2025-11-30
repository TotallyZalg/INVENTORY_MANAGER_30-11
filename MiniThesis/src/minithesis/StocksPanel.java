package minithesis;

import javax.swing.*;
import java.awt.*;
import java.util.*;

public class StocksPanel extends JPanel {

    JTable table;
    JScrollPane scroll;
    JLabel title;
    JButton updateBtn;
    JButton deleteBtn;
    JButton refreshBtn;
    boolean editable;

    public StocksPanel(boolean editable) {
        this.editable = editable;

        setLayout(new BorderLayout());
        setBackground(new Color(50, 50, 50));

        title = new JLabel("Stocks", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        add(title, BorderLayout.NORTH);

        loadTable();

        scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(new Color(50, 50, 50));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        south.setBackground(new Color(50, 50, 50));

        if (editable) {
            updateBtn = new JButton("Update");
            updateBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            updateBtn.setBackground(new Color(70, 70, 70));
            updateBtn.setForeground(Color.WHITE);
            updateBtn.addActionListener(e -> updateStock());
            south.add(updateBtn);

            deleteBtn = new JButton("Delete");
            deleteBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
            deleteBtn.setBackground(new Color(70, 70, 70));
            deleteBtn.setForeground(Color.WHITE);
            deleteBtn.addActionListener(e -> deleteStock());
            south.add(deleteBtn);
        }

        refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        refreshBtn.setBackground(new Color(70, 70, 70));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> refreshPanel());
        south.add(refreshBtn);

        add(south, BorderLayout.SOUTH);
    }

    private void loadTable() {
        java.util.List<String> productLines = InventoryFile.readSection("PRODUCTS");
        Map<String, String[]> productInfo = new HashMap<>();
        for (String line : productLines) {
            String[] split = line.split(",");
            String id = split.length > 0 ? split[0] : "";
            String name = split.length > 1 ? split[1] : "";
            String price = split.length > 3 ? split[3] : "0";
            productInfo.put(id, new String[]{name, price});
        }

        java.util.List<String> stockLines = InventoryFile.readSection("STOCKS");
        Map<String, String> stockQty = new HashMap<>();
        for (String line : stockLines) {
            String[] split = line.split(",");
            if (split.length >= 2) {
                String id = split[0];
                String qty = split[split.length - 1];
                stockQty.put(id, qty);
            }
        }

        String[] columns = {"ID", "Name", "Price", "Quantity"};
        Object[][] data = new Object[productLines.size()][4];
        int index = 0;
        for (String line : productLines) {
            String[] split = line.split(",");
            String id = split.length > 0 ? split[0] : "";
            String[] info = productInfo.getOrDefault(id, new String[]{"", "0"});
            String name = info[0];
            String price = info[1];
            String qty = stockQty.getOrDefault(id, "0");

            int qtyInt = Integer.parseInt(qty);
            if (qtyInt <= 15) {
                id = "!! " + id + " !!";
                name = "!! " + name + " !!";
            }

            data[index][0] = id;
            data[index][1] = name;
            data[index][2] = price;
            data[index][3] = qty;
            index++;
        }

        table = new JTable(data, columns);
        table.setRowHeight(20);
        table.setBackground(new Color(50, 50, 50));
        table.setForeground(Color.WHITE);
        table.getTableHeader().setBackground(new Color(70, 70, 70));
        table.getTableHeader().setForeground(Color.WHITE);
    }

    private void updateStock() {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "No products available.");
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Select a stock to update.");
            return;
        }

        String id = (String) table.getValueAt(row, 0);
        // Remove !! if present
        id = id.replace("!! ", "").replace(" !!", "");

        String currentQty = (String) table.getValueAt(row, 3);
        String qty = JOptionPane.showInputDialog("New Quantity for ID " + id + " (current: " + currentQty + "):");

        if (qty == null) return;

        InventoryFile.updateStock(id, qty);

        refreshPanel();
    }

    private void deleteStock() {
        if (table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(null, "No stocks available.");
            return;
        }

        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(null, "Select a stock to delete.");
            return;
        }

        String id = (String) table.getValueAt(row, 0);
        // Remove !! if present
        id = id.replace("!! ", "").replace(" !!", "");

        int confirm = JOptionPane.showConfirmDialog(null, "Delete stock for ID: " + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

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