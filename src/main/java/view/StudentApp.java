package view;

import controller.StudentController;
import model.Student;

import java.sql.SQLException;
import java.util.Scanner;

public class StudentApp {
    private static final Scanner sc = new Scanner(System.in);
    private static final StudentController controller = new StudentController();

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== Student Management (MVC) ===");
            System.out.println("1. Add Student");
            System.out.println("2. View All");
            System.out.println("3. Update Student");
            System.out.println("4. Delete Student");
            System.out.println("5. Exit");
            int choice = readInt("Choose: ");

            try {
                switch (choice) {
                    case 1 -> add();
                    case 2 -> controller.viewAll();
                    case 3 -> update();
                    case 4 -> delete();
                    case 5 -> { System.out.println("Bye!"); return; }
                    default -> System.out.println("Invalid choice.");
                }
            } catch (SQLException e) {
                System.out.println("DB error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // ---------- robust input helpers (accept "Label: value" or just "value") ----------
    private static String readText(String prompt) {
        System.out.print(prompt);
        String s = sc.nextLine().trim();
        int idx = s.indexOf(':');
        if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim();
        return s;
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine().trim();
            int idx = s.indexOf(':');
            if (idx >= 0 && idx + 1 < s.length()) s = s.substring(idx + 1).trim();
            s = s.replaceAll("[^0-9+-]", "");
            try { return Integer.parseInt(s); }
            catch (NumberFormatException e) { System.out.println("Enter a whole number."); }
        }
    }

    // ---------------------------------- actions ----------------------------------
    private static void add() throws SQLException {
        String name = readText("Name: ");
        String dept = readText("Department: ");
        int marks   = readInt("Marks: ");
        int id = controller.addStudent(new Student(name, dept, marks));
        System.out.println("Inserted StudentID = " + id);
    }

    private static void update() throws SQLException {
        int id      = readInt("StudentID to update: ");
        String name = readText("New Name: ");
        String dept = readText("New Department: ");
        int marks   = readInt("New Marks: ");
        boolean ok = controller.updateStudent(new Student(id, name, dept, marks));
        System.out.println(ok ? "Updated." : "No such student.");
    }

    private static void delete() throws SQLException {
        int id = readInt("StudentID to delete: ");
        boolean ok = controller.deleteStudent(id);
        System.out.println(ok ? "Deleted." : "No such student.");
    }
}
