package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private final Connection connection;

    public ProductDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }

    public boolean saveProduct(Product product) throws SQLException {

        String sql = "INSERT INTO product "
                + "(sku, product_name, category_id, supplier_id, "
                + "product_type, buying_price, selling_price) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getProductName());
            ps.setInt(3, product.getCategoryId());
            ps.setInt(4, product.getSupplierId());
            ps.setString(5, product.getProductType());
            ps.setDouble(6, product.getBuyingPrice());
            ps.setDouble(7, product.getSellingPrice());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateProduct(Product product) throws SQLException {

        String sql = "UPDATE product SET "
                + "sku = ?, product_name = ?, category_id = ?, "
                + "supplier_id = ?, product_type = ?, "
                + "buying_price = ?, selling_price = ? "
                + "WHERE product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, product.getSku());
            ps.setString(2, product.getProductName());
            ps.setInt(3, product.getCategoryId());
            ps.setInt(4, product.getSupplierId());
            ps.setString(5, product.getProductType());
            ps.setDouble(6, product.getBuyingPrice());
            ps.setDouble(7, product.getSellingPrice());
            ps.setInt(8, product.getProductId());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteProduct(int productId) throws SQLException {

        String sql = "DELETE FROM product WHERE product_id = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;
        }
    }

    public List<Product> getAllProducts() throws SQLException {

        List<Product> productList = new ArrayList<>();

        String sql = "SELECT * FROM product";

        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Product product = new Product(
                        rs.getInt("product_id"),
                        rs.getString("sku"),
                        rs.getString("product_name"),
                        rs.getInt("category_id"),
                        rs.getInt("supplier_id"),
                        rs.getString("product_type"),
                        rs.getDouble("buying_price"),
                        rs.getDouble("selling_price")
                );

                productList.add(product);
            }
        }

        return productList;
    }

    public List<Product> searchProduct(String searchText)
            throws SQLException {

        List<Product> productList = new ArrayList<>();

        String sql = "SELECT * FROM product "
                + "WHERE sku LIKE ? OR product_name LIKE ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, "%" + searchText + "%");
            ps.setString(2, "%" + searchText + "%");

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product product = new Product(
                            rs.getInt("product_id"),
                            rs.getString("sku"),
                            rs.getString("product_name"),
                            rs.getInt("category_id"),
                            rs.getInt("supplier_id"),
                            rs.getString("product_type"),
                            rs.getDouble("buying_price"),
                            rs.getDouble("selling_price")
                    );

                    productList.add(product);
                }
            }
        }

        return productList;
    }
}
