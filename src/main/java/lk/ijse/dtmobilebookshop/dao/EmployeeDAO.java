package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Employee;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Types;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {

    private final Connection connection;

    public EmployeeDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }

    
    public boolean saveEmployee(Employee employee) throws SQLException {

        String sql = "INSERT INTO employee "
                + "(user_id, first_name, last_name, position, "
                + "phone, hire_date, salary) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            if (employee.getUserId() > 0) {
                ps.setInt(1, employee.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setString(2, employee.getFirstName());
            ps.setString(3, employee.getLastName());
            ps.setString(4, employee.getPosition());
            ps.setString(5, employee.getPhone());

            if (employee.getHireDate() != null) {
                ps.setDate(6, Date.valueOf(employee.getHireDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            if (employee.getSalary() != null) {
                ps.setBigDecimal(7, employee.getSalary());
            } else {
                ps.setNull(7, Types.DECIMAL);
            }

            return ps.executeUpdate() > 0;
        }
    }

   
    public boolean updateEmployee(Employee employee) throws SQLException {

        String sql = "UPDATE employee SET "
                + "user_id = ?, first_name = ?, last_name = ?, "
                + "position = ?, phone = ?, hire_date = ?, salary = ? "
                + "WHERE employee_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            if (employee.getUserId() > 0) {
                ps.setInt(1, employee.getUserId());
            } else {
                ps.setNull(1, Types.INTEGER);
            }

            ps.setString(2, employee.getFirstName());
            ps.setString(3, employee.getLastName());
            ps.setString(4, employee.getPosition());
            ps.setString(5, employee.getPhone());

            if (employee.getHireDate() != null) {
                ps.setDate(6, Date.valueOf(employee.getHireDate()));
            } else {
                ps.setNull(6, Types.DATE);
            }

            if (employee.getSalary() != null) {
                ps.setBigDecimal(7, employee.getSalary());
            } else {
                ps.setNull(7, Types.DECIMAL);
            }

            ps.setInt(8, employee.getEmployeeId());

            return ps.executeUpdate() > 0;
        }
    }

   
    public boolean deleteEmployee(int employeeId) throws SQLException {

        String sql = "DELETE FROM employee WHERE employee_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, employeeId);

            return ps.executeUpdate() > 0;
        }
    }

  
    public List<Employee> getAllEmployees() throws SQLException {

        List<Employee> employeeList = new ArrayList<>();

        String sql = "SELECT * FROM employee";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Employee employee = new Employee(
                        rs.getInt("employee_id"),
                        rs.getInt("user_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("position"),
                        rs.getString("phone"),
                        rs.getDate("hire_date") != null
                                ? rs.getDate("hire_date").toLocalDate()
                                : null,
                        rs.getBigDecimal("salary")
                );

                employeeList.add(employee);
            }
        }

        return employeeList;
    }

  
    public List<Employee> searchEmployee(String searchText)
            throws SQLException {

        List<Employee> employeeList = new ArrayList<>();

        String sql = "SELECT * FROM employee "
                + "WHERE first_name LIKE ? "
                + "OR last_name LIKE ? "
                + "OR phone LIKE ? "
                + "OR position LIKE ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            String search = "%" + searchText + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);
            ps.setString(4, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Employee employee = new Employee(
                            rs.getInt("employee_id"),
                            rs.getInt("user_id"),
                            rs.getString("first_name"),
                            rs.getString("last_name"),
                            rs.getString("position"),
                            rs.getString("phone"),
                            rs.getDate("hire_date") != null
                                    ? rs.getDate("hire_date").toLocalDate()
                                    : null,
                            rs.getBigDecimal("salary")
                    );

                    employeeList.add(employee);
                }
            }
        }

        return employeeList;
    }
}

