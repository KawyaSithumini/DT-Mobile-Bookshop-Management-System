package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    private final Connection connection;

    public CategoryDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }
    
    
    public boolean saveCategory(Category category) throws SQLException {

        String sql = "INSERT INTO category (category_name, description) VALUES (?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, category.getCategoryName());
        ps.setString(2, category.getDescription());

        return ps.executeUpdate() > 0;
    }
    
    
    public boolean updateCategory(Category category) throws SQLException {

        String sql = "UPDATE category SET category_name = ?, description = ? WHERE category_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, category.getCategoryName());
        ps.setString(2, category.getDescription());
        ps.setInt(3, category.getCategoryId());

        return ps.executeUpdate() > 0;
    }
    
    
    public boolean deleteCategory(int categoryId) throws SQLException {

        String sql = "DELETE FROM category WHERE category_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1, categoryId);

        return ps.executeUpdate() > 0;
    }
    
    
    public List<Category> getAllCategories() throws SQLException {

        List<Category> categoryList = new ArrayList<>();

        String sql = "SELECT * FROM category";

        PreparedStatement ps = connection.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Category category = new Category();

            category.setCategoryId(rs.getInt("category_id"));
            category.setCategoryName(rs.getString("category_name"));
            category.setDescription(rs.getString("description"));

            categoryList.add(category);
        }

        return categoryList;
    }
    
    
    public Category searchCategory(int categoryId) throws SQLException {

        String sql = "SELECT * FROM category WHERE category_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1, categoryId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            Category category = new Category();

            category.setCategoryId(rs.getInt("category_id"));
            category.setCategoryName(rs.getString("category_name"));
            category.setDescription(rs.getString("description"));

            return category;
        }

        return null;
    }

}