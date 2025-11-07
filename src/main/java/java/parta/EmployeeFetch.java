
package parta;

import java.sql.*;



public class EmployeeFetch {

    private static final String URL  = "jdbc:mysql://localhost:3306/nimbusdb?useSSL=false&serverTimezone=UTC";

    private static final String USER = "root";        // <-- your MySQL user

    private static final String PASS = "root123"; // <-- change 



    public static void main(String[] args) {

        String sql = "SELECT EmpID, Name, Salary FROM Employee";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);

             Statement stmt = conn.createStatement();

             ResultSet rs   = stmt.executeQuery(sql)) {



            System.out.println("EmpID\tName\tSalary");

            while (rs.next()) {

                System.out.printf("%d\t%s\t%.2f%n",

                    rs.getInt("EmpID"),

                    rs.getString("Name"),

                    rs.getDouble("Salary"));

            }

        } catch (SQLException e) {

            e.printStackTrace();

        }

    }

}

