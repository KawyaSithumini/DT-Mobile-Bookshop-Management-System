package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    
    public static boolean saveService(Service service) throws SQLException {

        String sql = "INSERT INTO service " +
                "(customer_id, employee_id, service_type, pages_quantity, " +
                "price_per_unit, total_cost, service_date, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            
            if (service.getCustomerId() != null) {
                pstm.setInt(1, service.getCustomerId());
            } else {
                pstm.setNull(1, Types.INTEGER);
            }

            pstm.setInt(2, service.getEmployeeId());
            pstm.setString(3, service.getServiceType());
            pstm.setInt(4, service.getPagesQuantity());
            pstm.setBigDecimal(5, service.getPricePerUnit());
            pstm.setBigDecimal(6, service.getTotalCost());

            if (service.getServiceDate() != null) {
                pstm.setTimestamp(7, Timestamp.valueOf(service.getServiceDate()));
            } else {
                pstm.setNull(7, Types.TIMESTAMP);
            }

            pstm.setString(8, service.getStatus());

            return pstm.executeUpdate() > 0;
        }
    }

    
    public static boolean updateService(Service service) throws SQLException {

        String sql = "UPDATE service SET customer_id = ?, employee_id = ?, " +
                "service_type = ?, pages_quantity = ?, price_per_unit = ?, " +
                "total_cost = ?, service_date = ?, status = ? " +
                "WHERE service_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            if (service.getCustomerId() != null) {
                pstm.setInt(1, service.getCustomerId());
            } else {
                pstm.setNull(1, Types.INTEGER);
            }

            pstm.setInt(2, service.getEmployeeId());
            pstm.setString(3, service.getServiceType());
            pstm.setInt(4, service.getPagesQuantity());
            pstm.setBigDecimal(5, service.getPricePerUnit());
            pstm.setBigDecimal(6, service.getTotalCost());

            if (service.getServiceDate() != null) {
                pstm.setTimestamp(7, Timestamp.valueOf(service.getServiceDate()));
            } else {
                pstm.setNull(7, Types.TIMESTAMP);
            }

            pstm.setString(8, service.getStatus());
            pstm.setInt(9, service.getServiceId());

            return pstm.executeUpdate() > 0;
        }
    }

    
    public static boolean deleteService(int serviceId) throws SQLException {

        String sql = "DELETE FROM service WHERE service_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, serviceId);

            return pstm.executeUpdate() > 0;
        }
    }

    
    public static List<Service> getAllServices() throws SQLException {

        String sql = "SELECT * FROM service ORDER BY service_id ASC";

        List<Service> serviceList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql);
             ResultSet resultSet = pstm.executeQuery()) {

            while (resultSet.next()) {
                serviceList.add(mapResultSet(resultSet));
            }
        }

        return serviceList;
    }

  
    public static List<Service> searchService(String searchText) throws SQLException {

        String sql = "SELECT * FROM service WHERE " +
                "CAST(service_id AS CHAR) LIKE ? OR " +
                "service_type LIKE ? OR status LIKE ? " +
                "ORDER BY service_id ASC";

        List<Service> serviceList = new ArrayList<>();

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            String searchValue = "%" + searchText + "%";

            pstm.setString(1, searchValue);
            pstm.setString(2, searchValue);
            pstm.setString(3, searchValue);

            try (ResultSet resultSet = pstm.executeQuery()) {

                while (resultSet.next()) {
                    serviceList.add(mapResultSet(resultSet));
                }
            }
        }

        return serviceList;
    }

    
    public static Service getServiceById(int serviceId) throws SQLException {

        String sql = "SELECT * FROM service WHERE service_id = ?";

        Connection connection = DBConnection.getInstance().getConnection();

        try (PreparedStatement pstm = connection.prepareStatement(sql)) {

            pstm.setInt(1, serviceId);

            try (ResultSet resultSet = pstm.executeQuery()) {

                if (resultSet.next()) {
                    return mapResultSet(resultSet);
                }
            }
        }

        return null;
    }

   
    private static Service mapResultSet(ResultSet resultSet) throws SQLException {

        Service service = new Service();

        service.setServiceId(resultSet.getInt("service_id"));

        int customerId = resultSet.getInt("customer_id");

        if (resultSet.wasNull()) {
            service.setCustomerId(null);
        } else {
            service.setCustomerId(customerId);
        }

        service.setEmployeeId(resultSet.getInt("employee_id"));
        service.setServiceType(resultSet.getString("service_type"));
        service.setPagesQuantity(resultSet.getInt("pages_quantity"));
        service.setPricePerUnit(resultSet.getBigDecimal("price_per_unit"));
        service.setTotalCost(resultSet.getBigDecimal("total_cost"));

        Timestamp serviceDate = resultSet.getTimestamp("service_date");

        if (serviceDate != null) {
            service.setServiceDate(serviceDate.toLocalDateTime());
        } else {
            service.setServiceDate(null);
        }

        service.setStatus(resultSet.getString("status"));

        return service;
    }
}
