package minithesis;

import java.io.*;
import java.util.*;
import javax.swing.JOptionPane;

public class InventoryFile {

    private static final String FILE_PATH = "inventory.txt";

    // --------------------------------------------------------- 
    // Ensure the inventory file exists 
    // --------------------------------------------------------- 
    public static void initializeFile() {
        File f = new File(FILE_PATH);
        try {
            if (!f.exists()) {
                f.createNewFile();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // --------------------------------------------------------- 
    // READ A SECTION 
    // Reads lines within [SECTION] blocks and also prefixed SECTION: lines
    // --------------------------------------------------------- 
    public static List<String> readSection(String sectionName) {
        initializeFile();
        List<String> out = new ArrayList<>();
        boolean inSection = false;

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            while ((line = br.readLine()) != null) {
                String trimmed = line.trim();

                if (trimmed.equals("[" + sectionName + "]")) {
                    inSection = true;
                    continue;
                }

                if (inSection && trimmed.startsWith("[")) {
                    inSection = false;
                    continue;
                }

                if (inSection && !trimmed.isEmpty()) {
                    out.add(trimmed);
                } else if (trimmed.startsWith(sectionName + ":")) {
                    String data = trimmed.substring((sectionName + ":").length());
                    out.add(data);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return out;
    }

    // --------------------------------------------------------- 
    // APPEND TO A SECTION (inserts into the [SECTION] block without prefix)
    // --------------------------------------------------------- 
    public static void addToSection(String sectionName, String text) {
        initializeFile();

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        int start = -1;
        int end = lines.size();

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).trim().equals("[" + sectionName + "]")) {
                start = i;
                for (int j = i + 1; j < lines.size(); j++) {
                    if (lines.get(j).trim().startsWith("[")) {
                        end = j;
                        break;
                    }
                }
                break;
            }
        }

        if (start == -1) {
            if (!lines.isEmpty() && !lines.get(lines.size() - 1).isEmpty()) {
                lines.add("");
            }
            lines.add("[" + sectionName + "]");
            lines.add(text);
        } else {
            lines.add(end, text);
        }

        writeLines(lines);
    }

    // --------------------------------------------------------- 
    // DELETE FROM A SECTION by ID (from [SECTION] or prefixed lines)
    // --------------------------------------------------------- 
    public static void deleteFromSection(String sectionName, String id) {
        initializeFile();

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        int start = -1;
        int end = lines.size();

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).trim().equals("[" + sectionName + "]")) {
                start = i;
                for (int j = i + 1; j < lines.size(); j++) {
                    if (lines.get(j).trim().startsWith("[")) {
                        end = j;
                        break;
                    }
                }
                break;
            }
        }

        if (start != -1) {
            for (int i = start + 1; i < end; ) {
                String trimmed = lines.get(i).trim();
                if (!trimmed.isEmpty()) {
                    String[] split = trimmed.split(",");
                    if (split.length > 0 && split[0].equals(id)) {
                        lines.remove(i);
                        end--;
                        continue;
                    }
                }
                i++;
            }
        }

        // Also delete prefixed lines
        for (int i = 0; i < lines.size(); ) {
            String trimmed = lines.get(i).trim();
            if (trimmed.startsWith(sectionName + ":")) {
                String data = trimmed.substring((sectionName + ":").length());
                String[] split = data.split(",");
                if (split.length > 0 && split[0].equals(id)) {
                    lines.remove(i);
                    continue;
                }
            }
            i++;
        }

        writeLines(lines);
    }

    // --------------------------------------------------------- 
    // REMOVE FROM A SECTION by index of data line
    // --------------------------------------------------------- 
    public static void removeFromSectionByIndex(String sectionName, int index) {
        initializeFile();

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        boolean inSection = false;
        int dataCount = 0;

        for (int i = 0; i < lines.size(); ) {
            String trimmed = lines.get(i).trim();

            if (trimmed.equals("[" + sectionName + "]")) {
                inSection = true;
                i++;
                continue;
            }

            if (inSection && trimmed.startsWith("[")) {
                inSection = false;
                i++;
                continue;
            }

            if (inSection && !trimmed.isEmpty()) {
                if (dataCount == index) {
                    lines.remove(i);
                    writeLines(lines);
                    return;
                }
                dataCount++;
            }

            i++;
        }

        // Handle prefixed lines for compatibility
        dataCount = 0;
        for (int i = 0; i < lines.size(); ) {
            String trimmed = lines.get(i).trim();
            if (trimmed.startsWith(sectionName + ":")) {
                if (dataCount == index) {
                    lines.remove(i);
                    writeLines(lines);
                    return;
                }
                dataCount++;
            }
            i++;
        }
    }

    // --------------------------------------------------------- 
    // UPDATE STOCK (id,qty) - adds if new, updates if exists
    // --------------------------------------------------------- 
    public static void updateStock(String id, String qty) {
        initializeFile();

        List<String> lines = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        int start = -1;
        int end = lines.size();

        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).trim().equals("[STOCKS]")) {
                start = i;
                for (int j = i + 1; j < lines.size(); j++) {
                    if (lines.get(j).trim().startsWith("[")) {
                        end = j;
                        break;
                    }
                }
                break;
            }
        }

        String oldQty = null;
        boolean updated = false;

        if (start != -1) {
            for (int i = start + 1; i < end; i++) {
                String trimmed = lines.get(i).trim();
                if (!trimmed.isEmpty()) {
                    String[] split = trimmed.split(",");
                    if (split.length > 0 && split[0].equals(id)) {
                        oldQty = split[1];
                        lines.set(i, id + "," + qty);
                        updated = true;
                        break;
                    }
                }
            }
        }

        if (!updated) {
            if (start == -1) {
                if (!lines.isEmpty() && !lines.get(lines.size() - 1).isEmpty()) {
                    lines.add("");
                }
                lines.add("[STOCKS]");
                start = lines.size() - 1;
                end = lines.size();
            }
            lines.add(end, id + "," + qty);
        }

        writeLines(lines);

        // Check for low stock alert
        int newQtyInt = Integer.parseInt(qty);
        String productName = getProductName(id);
        if (oldQty != null) {
            int oldQtyInt = Integer.parseInt(oldQty);
            if (newQtyInt <= 15 && oldQtyInt > 15) {
                JOptionPane.showMessageDialog(null, "Alert: Stock for " + productName + " (ID: " + id + ") has reached low quantity (" + newQtyInt + ").");
            }
        } else if (newQtyInt <= 15) {
            JOptionPane.showMessageDialog(null, "Alert: New stock for " + productName + " (ID: " + id + ") is low (" + newQtyInt + ").");
        }
    }

    private static String getProductName(String id) {
        List<String> productLines = readSection("PRODUCTS");
        for (String line : productLines) {
            String[] split = line.split(",");
            if (split.length >= 2 && split[0].equals(id)) {
                return split[1];
            }
        }
        return "Unknown";
    }

    // --------------------------------------------------------- 
    // NEW SYSTEM: loadProducts() (name;price;qty;supplier) 
    // --------------------------------------------------------- 
    public static List<String[]> loadProducts() {
        initializeFile();

        List<String[]> list = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            while ((line = br.readLine()) != null) {

                // OLD-LINE? Skip because it uses ":" 
                if (line.contains(":")) continue;

                String[] d = line.split(";");

                if (d.length < 4) {
                    d = fixCorruptedLine(d);
                }

                list.add(d);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Always return 4 fields 
    private static String[] fixCorruptedLine(String[] d) {
        String name = d.length > 0 ? d[0] : "Unknown";
        String price = d.length > 1 ? d[1] : "0";
        String qty = d.length > 2 ? d[2] : "0";
        String supplier = d.length > 3 ? d[3] : "Unknown";

        return new String[]{name, price, qty, supplier};
    }

    // --------------------------------------------------------- 
    // Save new/updated product 
    // --------------------------------------------------------- 
    public static void saveProduct(String name, String price, String qty, String supplier) {

        initializeFile();

        List<String[]> products = loadProducts();
        List<String> output = new ArrayList<>();

        // Keep old ":SECTION" lines untouched 
        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            while ((line = br.readLine()) != null) {

                if (line.contains(":")) {
                    output.add(line);
                    continue;
                }

                String[] p = line.split(";");

                if (p.length >= 1 && p[0].equalsIgnoreCase(name)) {
                    continue; // replace it later 
                }

                output.add(line);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        // ADD updated/new product 
        output.add(name + ";" + price + ";" + qty + ";" + supplier);

        writeLines(output);
    }

    // --------------------------------------------------------- 
    // Delete a product (new system) 
    // --------------------------------------------------------- 
    public static void deleteProduct(String name) {

        initializeFile();

        List<String> output = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;

            while ((line = br.readLine()) != null) {

                if (line.contains(":")) {
                    output.add(line);
                    continue;
                }

                String[] p = line.split(";");

                if (p.length >= 1 && p[0].equalsIgnoreCase(name)) {
                    continue; // skip delete 
                }

                output.add(line);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        writeLines(output);
    }

    // --------------------------------------------------------- 
    // Write entire file 
    // --------------------------------------------------------- 
    private static void writeLines(List<String> lines) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_PATH))) {
            for (String s : lines) {
                pw.println(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}