package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.PurchaseItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PurchaseItemDAO {

   
    public static boolean savePurchaseItem(PurchaseItem item) throws SQLException {

        String sql = "INSERT INTO purchase_item " +
                "(purchase_id, product_id, quantity, unit_cost, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, item.getPurchaseId());
            pstm.setInt(2, item.getProductId());
            pstm.setInt(3, item.getQuantity());
            pstm.setBigDecimal(4, item.getUnitCost());
            pstm.setBigDecimal(5, item.getSubtotal());

            return pstm.executeUpdate() > 0;
        }
    }

    
    public static boolean updatePurchaseItem(PurchaseItem item) throws SQLException {

        String sql = "UPDATE purchase_item SET purchase_id = ?, " +
                "product_id = ?, quantity = ?, unit_cost = ?, subtotal = ? " +
                "WHERE purchase_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, item.getPurchaseId());
            pstm.setInt(2, item.getProductId());
            pstm.setInt(3, item.getQuantity());
            pstm.setBigDecimal(4, item.getUnitCost());
            pstm.setBigDecimal(5, item.getSubtotal());
            pstm.setInt(6, item.getPurchaseItemId());

            return pstm.executeUpdate() > 0;
        }
    }

  
    public static boolean deletePurchaseItem(int purchaseItemId) throws SQLException {

        String sql = "DELETE FROM purchase_item WHERE purchase_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchaseItemId);

            return pstm.executeUpdate() > 0;
        }
    }

   
    public static List<PurchaseItem> getAllPurchaseItems() throws SQLException {

        String sql = "SELECT * FROM purchase_item ORDER BY purchase_item_id";

        List<PurchaseItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                itemList.add(mapResultSet(resultSet));
            }
        }

        return itemList;
    }


    public static List<PurchaseItem> getItemsByPurchaseId(int purchaseId) throws SQLException {

        String sql = "SELECT * FROM purchase_item WHERE purchase_id = ?";

        List<PurchaseItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchaseId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    itemList.add(mapResultSet(resultSet));
                }
            }
        }

        return itemList;
    }

    
    public static PurchaseItem getPurchaseItemById(int purchaseItemId) throws SQLException {

        String sql = "SELECT * FROM purchase_item WHERE purchase_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, purchaseItemId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSet(resultSet);
                }
            }
        }

        return null;
    }

    
    private static PurchaseItem mapResultSet(ResultSet resultSet) throws SQLException {

        PurchaseItem item = new PurchaseItem();

        item.setPurchaseItemId(resultSet.getInt("purchase_item_id"));
        item.setPurchaseId(resultSet.getInt("purchase_id"));
        item.setProductId(resultSet.getInt("product_id"));
        item.setQuantity(resultSet.getInt("quantity"));
        item.setUnitCost(resultSet.getBigDecimal("unit_cost"));
        item.setSubtotal(resultSet.getBigDecimal("subtotal"));

        return item;
    }
}
