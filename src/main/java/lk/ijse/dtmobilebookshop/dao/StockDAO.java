package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.model.Stock;
import lk.ijse.dtmobilebookshop.db.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StockDAO {

   
    public static boolean saveStock(Stock stock) throws SQLException {

        String sql = "INSERT INTO stock " +
                "(product_id, quantity_on_hand, reorder_level, last_restocked, location) " +
                "VALUES (?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, stock.getProductId());
            pstm.setInt(2, stock.getQuantityOnHand());
            pstm.setInt(3, stock.getReorderLevel());

            if (stock.getLastRestocked() != null) {
                pstm.setDate(4, Date.valueOf(stock.getLastRestocked()));
            } else {
                pstm.setNull(4, Types.DATE);
            }

            pstm.setString(5, stock.getLocation());

            return pstm.executeUpdate() > 0;
        }
    }

 
    public static boolean updateStock(Stock stock) throws SQLException {

        String sql = "UPDATE stock SET product_id = ?, " +
                "quantity_on_hand = ?, reorder_level = ?, " +
                "last_restocked = ?, location = ? WHERE stock_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, stock.getProductId());
            pstm.setInt(2, stock.getQuantityOnHand());
            pstm.setInt(3, stock.getReorderLevel());

            if (stock.getLastRestocked() != null) {
                pstm.setDate(4, Date.valueOf(stock.getLastRestocked()));
            } else {
                pstm.setNull(4, Types.DATE);
            }

            pstm.setString(5, stock.getLocation());
            pstm.setInt(6, stock.getStockId());

            return pstm.executeUpdate() > 0;
        }
    }

 
    public static boolean deleteStock(int stockId) throws SQLException {

        String sql = "DELETE FROM stock WHERE stock_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, stockId);

            return pstm.executeUpdate() > 0;
        }
    }

   
    public static List<Stock> getAllStock() throws SQLException {

        String sql = "SELECT * FROM stock ORDER BY stock_id";

        List<Stock> stockList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                stockList.add(mapResultSet(resultSet));
            }
        }

        return stockList;
    }

   
    public static List<Stock> searchStock(String searchText) throws SQLException {

        String sql = "SELECT * FROM stock " +
                "WHERE CAST(product_id AS CHAR) LIKE ? " +
                "OR location LIKE ? ORDER BY stock_id";

        List<Stock> stockList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            pstm.setString(1, searchValue);
            pstm.setString(2, searchValue);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    stockList.add(mapResultSet(resultSet));
                }
            }
        }

        return stockList;
    }

   
    public static List<Stock> getLowStock() throws SQLException {

        String sql = "SELECT * FROM stock " +
                "WHERE quantity_on_hand <= reorder_level " +
                "ORDER BY quantity_on_hand";

        List<Stock> stockList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                stockList.add(mapResultSet(resultSet));
            }
        }

        return stockList;
    }

   
    private static Stock mapResultSet(ResultSet resultSet) throws SQLException {

        Stock stock = new Stock();

        stock.setStockId(resultSet.getInt("stock_id"));
        stock.setProductId(resultSet.getInt("product_id"));
        stock.setQuantityOnHand(resultSet.getInt("quantity_on_hand"));
        stock.setReorderLevel(resultSet.getInt("reorder_level"));

        Date lastRestocked = resultSet.getDate("last_restocked");

        if (lastRestocked != null) {
            stock.setLastRestocked(lastRestocked.toLocalDate());
        } else {
            stock.setLastRestocked(null);
        }

        stock.setLocation(resultSet.getString("location"));

        return stock;
    }
}
