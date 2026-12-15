package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Sale;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleDAO {

    
    public static boolean saveSale(Sale sale) throws SQLException {

        String sql = "INSERT INTO sale " +
                "(customer_id, employee_id, sale_date, total_amount, discount, payment_method) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            
            if (sale.getCustomerId() != null) {
                pstm.setInt(1, sale.getCustomerId());
            } else {
                pstm.setNull(1, Types.INTEGER);
            }

            pstm.setInt(2, sale.getEmployeeId());

            
            if (sale.getSaleDate() != null) {
                pstm.setTimestamp(3, Timestamp.valueOf(sale.getSaleDate()));
            } else {
                pstm.setNull(3, Types.TIMESTAMP);
            }

            pstm.setBigDecimal(4, sale.getTotalAmount());
            pstm.setBigDecimal(5, sale.getDiscount());
            pstm.setString(6, sale.getPaymentMethod());

            return pstm.executeUpdate() > 0;
        }
    }

   
    public static boolean updateSale(Sale sale) throws SQLException {

        String sql = "UPDATE sale SET customer_id = ?, employee_id = ?, " +
                "sale_date = ?, total_amount = ?, discount = ?, " +
                "payment_method = ? WHERE sale_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            if (sale.getCustomerId() != null) {
                pstm.setInt(1, sale.getCustomerId());
            } else {
                pstm.setNull(1, Types.INTEGER);
            }

            pstm.setInt(2, sale.getEmployeeId());

            if (sale.getSaleDate() != null) {
                pstm.setTimestamp(3, Timestamp.valueOf(sale.getSaleDate()));
            } else {
                pstm.setNull(3, Types.TIMESTAMP);
            }

            pstm.setBigDecimal(4, sale.getTotalAmount());
            pstm.setBigDecimal(5, sale.getDiscount());
            pstm.setString(6, sale.getPaymentMethod());
            pstm.setInt(7, sale.getSaleId());

            return pstm.executeUpdate() > 0;
        }
    }

  
    public static boolean deleteSale(int saleId) throws SQLException {

        String sql = "DELETE FROM sale WHERE sale_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, saleId);

            return pstm.executeUpdate() > 0;
        }
    }

  
    public static List<Sale> getAllSales() throws SQLException {

        String sql = "SELECT * FROM sale ORDER BY sale_id ASC";

        List<Sale> saleList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                saleList.add(mapResultSet(resultSet));
            }
        }

        return saleList;
    }

    
    public static List<Sale> searchSale(String searchText) throws SQLException {

        String sql = "SELECT * FROM sale WHERE " +
                "CAST(sale_id AS CHAR) LIKE ? OR " +
                "CAST(customer_id AS CHAR) LIKE ? OR " +
                "payment_method LIKE ? ORDER BY sale_id ASC";

        List<Sale> saleList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            pstm.setString(1, searchValue);
            pstm.setString(2, searchValue);
            pstm.setString(3, searchValue);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    saleList.add(mapResultSet(resultSet));
                }
            }
        }

        return saleList;
    }

  
    public static Sale getSaleById(int saleId) throws SQLException {

        String sql = "SELECT * FROM sale WHERE sale_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, saleId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSet(resultSet);
                }
            }
        }

        return null;
    }

    
    private static Sale mapResultSet(ResultSet resultSet) throws SQLException {

        Sale sale = new Sale();

        sale.setSaleId(resultSet.getInt("sale_id"));

        int customerId = resultSet.getInt("customer_id");

        if (resultSet.wasNull()) {
            sale.setCustomerId(null);
        } else {
            sale.setCustomerId(customerId);
        }

        sale.setEmployeeId(resultSet.getInt("employee_id"));

        Timestamp saleDate = resultSet.getTimestamp("sale_date");

        if (saleDate != null) {
            sale.setSaleDate(saleDate.toLocalDateTime());
        } else {
            sale.setSaleDate(null);
        }

        sale.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        sale.setDiscount(resultSet.getBigDecimal("discount"));
        sale.setPaymentMethod(resultSet.getString("payment_method"));

        return sale;
    }
}
