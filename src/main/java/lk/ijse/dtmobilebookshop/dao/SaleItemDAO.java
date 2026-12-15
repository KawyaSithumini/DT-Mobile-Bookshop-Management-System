package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SaleItemDAO {

    
    public static boolean saveSaleItem(SaleItem item) throws SQLException {

        String sql = "INSERT INTO sale_item " +
                "(sale_id, product_id, quantity, unit_price, subtotal) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, item.getSaleId());
            pstm.setInt(2, item.getProductId());
            pstm.setInt(3, item.getQuantity());
            pstm.setBigDecimal(4, item.getUnitPrice());
            pstm.setBigDecimal(5, item.getSubtotal());

            return pstm.executeUpdate() > 0;
        }
    }

   
    public static boolean updateSaleItem(SaleItem item) throws SQLException {

        String sql = "UPDATE sale_item SET sale_id = ?, product_id = ?, " +
                "quantity = ?, unit_price = ?, subtotal = ? " +
                "WHERE sale_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, item.getSaleId());
            pstm.setInt(2, item.getProductId());
            pstm.setInt(3, item.getQuantity());
            pstm.setBigDecimal(4, item.getUnitPrice());
            pstm.setBigDecimal(5, item.getSubtotal());
            pstm.setInt(6, item.getSaleItemId());

            return pstm.executeUpdate() > 0;
        }
    }

  
    public static boolean deleteSaleItem(int saleItemId) throws SQLException {

        String sql = "DELETE FROM sale_item WHERE sale_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, saleItemId);

            return pstm.executeUpdate() > 0;
        }
    }

   
    public static List<SaleItem> getAllSaleItems() throws SQLException {

        String sql = "SELECT * FROM sale_item ORDER BY sale_item_id";

        List<SaleItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                itemList.add(mapResultSet(resultSet));
            }
        }

        return itemList;
    }

  
    public static List<SaleItem> getItemsBySaleId(int saleId) throws SQLException {

        String sql = "SELECT * FROM sale_item WHERE sale_id = ?";

        List<SaleItem> itemList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, saleId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    itemList.add(mapResultSet(resultSet));
                }
            }
        }

        return itemList;
    }

    
    public static SaleItem getSaleItemById(int saleItemId) throws SQLException {

        String sql = "SELECT * FROM sale_item WHERE sale_item_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, saleItemId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSet(resultSet);
                }
            }
        }

        return null;
    }

  
    private static SaleItem mapResultSet(ResultSet resultSet) throws SQLException {

        SaleItem item = new SaleItem();

        item.setSaleItemId(resultSet.getInt("sale_item_id"));
        item.setSaleId(resultSet.getInt("sale_id"));
        item.setProductId(resultSet.getInt("product_id"));
        item.setQuantity(resultSet.getInt("quantity"));
        item.setUnitPrice(resultSet.getBigDecimal("unit_price"));
        item.setSubtotal(resultSet.getBigDecimal("subtotal"));

        return item;
    }
}
