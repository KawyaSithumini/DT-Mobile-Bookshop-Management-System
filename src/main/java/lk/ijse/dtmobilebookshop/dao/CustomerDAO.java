package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    private final Connection connection;

    public CustomerDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }

   
    public boolean saveCustomer(Customer customer) throws SQLException {

        String sql = "INSERT INTO customer "
                + "(customer_name, phone, email, address, member_since) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, customer.getCustomerName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());

            if (customer.getMemberSince() != null) {
                ps.setDate(5, Date.valueOf(customer.getMemberSince()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            return ps.executeUpdate() > 0;
        }
    }

    
    public boolean updateCustomer(Customer customer) throws SQLException {

        String sql = "UPDATE customer SET "
                + "customer_name = ?, phone = ?, email = ?, "
                + "address = ?, member_since = ? "
                + "WHERE customer_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, customer.getCustomerName());
            ps.setString(2, customer.getPhone());
            ps.setString(3, customer.getEmail());
            ps.setString(4, customer.getAddress());

            if (customer.getMemberSince() != null) {
                ps.setDate(5, Date.valueOf(customer.getMemberSince()));
            } else {
                ps.setNull(5, java.sql.Types.DATE);
            }

            ps.setInt(6, customer.getCustomerId());

            return ps.executeUpdate() > 0;
        }
    }


    public boolean deleteCustomer(int customerId) throws SQLException {

        String sql = "DELETE FROM customer WHERE customer_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, customerId);

            return ps.executeUpdate() > 0;
        }
    }

  
    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customer";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Customer customer = new Customer(
                        rs.getInt("customer_id"),
                        rs.getString("customer_name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getDate("member_since") != null
                                ? rs.getDate("member_since").toLocalDate()
                                : null
                );

                customerList.add(customer);
            }
        }

        return customerList;
    }

   
    public List<Customer> searchCustomer(String searchText)
            throws SQLException {

        List<Customer> customerList = new ArrayList<>();

        String sql = "SELECT * FROM customer "
                + "WHERE customer_name LIKE ? "
                + "OR phone LIKE ? "
                + "OR email LIKE ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            String search = "%" + searchText + "%";

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Customer customer = new Customer(
                            rs.getInt("customer_id"),
                            rs.getString("customer_name"),
                            rs.getString("phone"),
                            rs.getString("email"),
                            rs.getString("address"),
                            rs.getDate("member_since") != null
                                    ? rs.getDate("member_since").toLocalDate()
                                    : null
                    );

                    customerList.add(customer);
                }
            }
        }

        return customerList;
    }
}
