package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Supplier;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SupplierDAO {

    private final Connection connection;

    public SupplierDAO() throws SQLException {
        connection = DBConnection.getInstance().getConnection();
    }
    
    
    public boolean saveSupplier(Supplier supplier) throws SQLException {

        String sql = "INSERT INTO supplier "
                + "(supplier_name, contact_person, phone, email, address) "
                + "VALUES (?, ?, ?, ?, ?)";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, supplier.getSupplierName());
        ps.setString(2, supplier.getContactPerson());
        ps.setString(3, supplier.getPhone());
        ps.setString(4, supplier.getEmail());
        ps.setString(5, supplier.getAddress());

        return ps.executeUpdate() > 0;
    }


    public boolean updateSupplier(Supplier supplier) throws SQLException {

        String sql = "UPDATE supplier SET "
                + "supplier_name = ?, "
                + "contact_person = ?, "
                + "phone = ?, "
                + "email = ?, "
                + "address = ? "
                + "WHERE supplier_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setString(1, supplier.getSupplierName());
        ps.setString(2, supplier.getContactPerson());
        ps.setString(3, supplier.getPhone());
        ps.setString(4, supplier.getEmail());
        ps.setString(5, supplier.getAddress());
        ps.setInt(6, supplier.getSupplierId());

        return ps.executeUpdate() > 0;
    }


    public boolean deleteSupplier(int supplierId) throws SQLException {

        String sql = "DELETE FROM supplier WHERE supplier_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1, supplierId);

        return ps.executeUpdate() > 0;
    }


    public List<Supplier> getAllSuppliers() throws SQLException {

        List<Supplier> supplierList = new ArrayList<>();

        String sql = "SELECT * FROM supplier";

        PreparedStatement ps = connection.prepareStatement(sql);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {

            Supplier supplier = new Supplier();

            supplier.setSupplierId(rs.getInt("supplier_id"));
            supplier.setSupplierName(rs.getString("supplier_name"));
            supplier.setContactPerson(rs.getString("contact_person"));
            supplier.setPhone(rs.getString("phone"));
            supplier.setEmail(rs.getString("email"));
            supplier.setAddress(rs.getString("address"));

            supplierList.add(supplier);
        }

        return supplierList;
    }


    public Supplier searchSupplier(int supplierId) throws SQLException {

        String sql = "SELECT * FROM supplier WHERE supplier_id = ?";

        PreparedStatement ps = connection.prepareStatement(sql);

        ps.setInt(1, supplierId);

        ResultSet rs = ps.executeQuery();

        if (rs.next()) {

            Supplier supplier = new Supplier();

            supplier.setSupplierId(rs.getInt("supplier_id"));
            supplier.setSupplierName(rs.getString("supplier_name"));
            supplier.setContactPerson(rs.getString("contact_person"));
            supplier.setPhone(rs.getString("phone"));
            supplier.setEmail(rs.getString("email"));
            supplier.setAddress(rs.getString("address"));

            return supplier;
        }

        return null;
    }

}
