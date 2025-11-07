package partb;

import java.sql.*;
import java.util.Scanner;

public class ProductCRUD {
    private static final String URL  = "jdbc:mysql://localhost:3306/nimbusdb?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";              // change if needed
    private static final String PASS = "root123";     // <-- change

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Product CRUD ===");
                System.out.println("1. Create (Insert)");
                System.out.println("2. Read (List All)");
                System.out.println("3. Update (By ID)");
                System.out.println("4. Delete (By ID)");
                System.out.println("5. Exit");
                System.out.print("Choose: ");
                String input = sc.nextLine().trim();
                switch (input) {
                    case "1" -> create(sc);
                    case "2" -> readAll();
                    case "3" -> update(sc);
                    case "4" -> delete(sc);
                    case "5" -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }

    // ---- input helpers: accept either "Label: value" or just "value" ----
    private static String readText(Scanner sc, String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        int idx = s.indexOf(':');
        if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim(); // after colon
        return s;
    }
    private static double readDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            int idx = s.indexOf(':');
            if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim();
            s = s.replaceAll("[^0-9.+-]", ""); // strip non-number chars
            try { return Double.parseDouble(s); }
            catch (NumberFormatException e) { System.out.println("Enter a number like 1499.99"); }
        }
    }
    private static int readInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            int idx = s.indexOf(':');
            if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim();
            s = s.replaceAll("[^0-9+-]", "");
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number like 10"); }
        }
    }

    private static void create(Scanner sc) {
        String name = readText(sc,    "ProductName: ");
        double price = readDouble(sc, "Price: ");
        int qty = readInt(sc,         "Quantity: ");

        String sql = "INSERT INTO Product (ProductName, Price, Quantity) VALUES (?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setInt(3, qty);
                ps.executeUpdate();
                conn.commit();
                System.out.println("Inserted.");
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Insert failed. Rolled back.");
                e.printStackTrace();
            } finally { conn.setAutoCommit(true); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void readAll() {
        String sql = "SELECT ProductID, ProductName, Price, Quantity FROM Product ORDER BY ProductID";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            System.out.println("\nID\tName\t\tPrice\tQty");
            while (rs.next()) {
                System.out.printf("%d\t%-12s\t%.2f\t%d%n",
                        rs.getInt("ProductID"),
                        rs.getString("ProductName"),
                        rs.getDouble("Price"),
                        rs.getInt("Quantity"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void update(Scanner sc) {
        int id = readInt(sc, "ProductID to update: ");
        String name = readText(sc, "New Name: ");
        double price = readDouble(sc, "New Price: ");
        int qty = readInt(sc, "New Quantity: ");

        String sql = "UPDATE Product SET ProductName=?, Price=?, Quantity=? WHERE ProductID=?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, name);
                ps.setDouble(2, price);
                ps.setInt(3, qty);
                ps.setInt(4, id);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    System.out.println("No product found with that ID.");
                    conn.rollback();
                } else {
                    conn.commit();
                    System.out.println("Updated.");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Update failed. Rolled back.");
                e.printStackTrace();
            } finally { conn.setAutoCommit(true); }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private static void delete(Scanner sc) {
        int id = readInt(sc, "ProductID to delete: ");

        String sql = "DELETE FROM Product WHERE ProductID=?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    System.out.println("No product found with that ID.");
                    conn.rollback();
                } else {
                    conn.commit();
                    System.out.println("Deleted.");
                }
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Delete failed. Rolled back.");
                e.printStackTrace();
            } finally { conn.setAutoCommit(true); }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}
