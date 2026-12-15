package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.model.Purchase;
import lk.ijse.dtmobilebookshop.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseDAO {

    
    public static int savePurchase(Purchase purchase) throws SQLException {

        String sql = "INSERT INTO purchase " +
                "(supplier_id, employee_id, purchase_date, total_amount, status) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            pstm.setInt(1, purchase.getSupplierId());
            pstm.setInt(2, purchase.getEmployeeId());

            if (purchase.getPurchaseDate() != null) {
                pstm.setTimestamp(3,
                        Timestamp.valueOf(purchase.getPurchaseDate()));
            } else {
                pstm.setTimestamp(3,
                        Timestamp.valueOf(java.time.LocalDateTime.now()));
            }

            pstm.setBigDecimal(4, purchase.getTotalAmount());
            pstm.setString(5, purchase.getStatus());

            int affectedRows = pstm.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Saving purchase failed.");
            }

            try (ResultSet keys = pstm.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

            throw new SQLException("Purchase ID could not be generated.");
        }
    }

    
    public static boolean updatePurchase(Purchase purchase) throws SQLException {

        String sql = "UPDATE purchase SET supplier_id = ?, " +
                "employee_id = ?, purchase_date = ?, " +
                "total_amount = ?, status = ? WHERE purchase_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchase.getSupplierId());
            pstm.setInt(2, purchase.getEmployeeId());

            if (purchase.getPurchaseDate() != null) {
                pstm.setTimestamp(3, Timestamp.valueOf(purchase.getPurchaseDate()));
            } else {
                pstm.setNull(3, Types.TIMESTAMP);
            }

            pstm.setBigDecimal(4, purchase.getTotalAmount());
            pstm.setString(5, purchase.getStatus());
            pstm.setInt(6, purchase.getPurchaseId());

            return pstm.executeUpdate() > 0;
        }
    }

 
    public static boolean deletePurchase(int purchaseId) throws SQLException {

        String sql = "DELETE FROM purchase WHERE purchase_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchaseId);

            return pstm.executeUpdate() > 0;
        }
    }

    
    public static List<Purchase> getAllPurchases() throws SQLException {

        String sql = "SELECT * FROM purchase ORDER BY purchase_id ASC";

        List<Purchase> purchaseList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                purchaseList.add(mapResultSet(resultSet));
            }
        }

        return purchaseList;
    }

  
    public static List<Purchase> searchPurchase(String searchText) throws SQLException {

        String sql = "SELECT * FROM purchase WHERE " +
                "CAST(purchase_id AS CHAR) LIKE ? OR " +
                "CAST(supplier_id AS CHAR) LIKE ? OR " +
                "status LIKE ? ORDER BY purchase_id ASC";

        List<Purchase> purchaseList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            pstm.setString(1, searchValue);
            pstm.setString(2, searchValue);
            pstm.setString(3, searchValue);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    purchaseList.add(mapResultSet(resultSet));
                }
            }
        }

        return purchaseList;
    }

    
    public static Purchase getPurchaseById(int purchaseId) throws SQLException {

        String sql = "SELECT * FROM purchase WHERE purchase_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchaseId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSet(resultSet);
                }
            }
        }

        return null;
    }

   
    private static Purchase mapResultSet(ResultSet resultSet) throws SQLException {

        Purchase purchase = new Purchase();

        purchase.setPurchaseId(resultSet.getInt("purchase_id"));
        purchase.setSupplierId(resultSet.getInt("supplier_id"));
        purchase.setEmployeeId(resultSet.getInt("employee_id"));

        Timestamp purchaseDate = resultSet.getTimestamp("purchase_date");

        if (purchaseDate != null) {
            purchase.setPurchaseDate(purchaseDate.toLocalDateTime());
        } else {
            purchase.setPurchaseDate(null);
        }

        purchase.setTotalAmount(resultSet.getBigDecimal("total_amount"));
        purchase.setStatus(resultSet.getString("status"));

        return purchase;
    }
    
    public static boolean savePurchaseWithItems(
        Purchase purchase,
        List<lk.ijse.dtmobilebookshop.model.PurchaseItem> items
        
        ) throws SQLException {

        Connection connection = DBConnection.getInstance().getConnection();

        boolean originalAutoCommit = connection.getAutoCommit();

        try {
            connection.setAutoCommit(false);

           
            int purchaseId = savePurchase(purchase);

            
            String sql = "INSERT INTO purchase_item " +
                    "(purchase_id, product_id, quantity, unit_cost, subtotal) " +
                    "VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement pstm = connection.prepareStatement(sql)) {

                for (lk.ijse.dtmobilebookshop.model.PurchaseItem item : items) {

                    pstm.setInt(1, purchaseId);
                    pstm.setInt(2, item.getProductId());
                    pstm.setInt(3, item.getQuantity());
                    pstm.setBigDecimal(4, item.getUnitCost());
                    pstm.setBigDecimal(5, item.getSubtotal());

                    pstm.addBatch();
                }

                pstm.executeBatch();
            }

            connection.commit();
            return true;

        } catch (SQLException e) {

            connection.rollback();
            throw e;

        } finally {
            connection.setAutoCommit(originalAutoCommit);
        }
    }
}
