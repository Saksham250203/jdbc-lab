package controller;

import dao.StudentDAO;
import model.Student;

import java.sql.SQLException;
import java.util.List;

public class StudentController {
    private final StudentDAO dao = new StudentDAO();

    // matches: controller.addStudent(new Student(...));
    public int addStudent(Student s) throws SQLException {
        return dao.addStudent(s);
    }

    // matches: controller.viewAll();
    public void viewAll() throws SQLException {
        List<Student> list = dao.getAll();
        if (list.isEmpty()) {
            System.out.println("(no students yet)");
            return;
        }
        System.out.println("\nID\tName\tDepartment\tMarks");
        for (Student s : list) {
            System.out.printf("%d\t%s\t%s\t\t%d%n",
                    s.getStudentID(), s.getName(), s.getDepartment(), s.getMarks());
        }
    }

    // matches: controller.updateStudent(new Student(...));
    public boolean updateStudent(Student s) throws SQLException {
        return dao.updateStudent(s);
    }

    // matches: controller.deleteStudent(id);
    public boolean deleteStudent(int id) throws SQLException {
        return dao.deleteStudent(id);
    }
}
