package lk.ijse.dtmobilebookshop.dao;

import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Report;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReportDAO {

    public ObservableList<Report> getReport(
            String reportType, LocalDate fromDate, LocalDate toDate)
            throws SQLException {

        ObservableList<Report> reportList =
                FXCollections.observableArrayList();

        String sql;

        switch (reportType) {

            case "Sales Report":
                sql = "SELECT s.sale_id AS report_id, " +
                      "COALESCE(c.customer_name, 'Walk-in Customer') AS description, " +
                      "s.sale_date AS report_date, " +
                      "COALESCE(s.payment_method, 'N/A') AS category, " +
                      "s.total_amount AS report_amount " +
                      "FROM sale s " +
                      "LEFT JOIN customer c ON s.customer_id = c.customer_id " +
                      "WHERE 1=1";

                if (fromDate != null && toDate != null) {
                    sql += " AND DATE(s.sale_date) BETWEEN ? AND ?";
                }

                sql += " ORDER BY s.sale_date ASC";
                break;

            case "Purchase Report":
                sql = "SELECT p.purchase_id AS report_id, " +
                      "sp.supplier_name AS description, " +
                      "p.purchase_date AS report_date, " +
                      "p.status AS category, " +
                      "p.total_amount AS report_amount " +
                      "FROM purchase p " +
                      "INNER JOIN supplier sp ON p.supplier_id = sp.supplier_id " +
                      "WHERE 1=1";

                if (fromDate != null && toDate != null) {
                    sql += " AND DATE(p.purchase_date) BETWEEN ? AND ?";
                }

                sql += " ORDER BY p.purchase_date ASC";
                break;

            case "Stock Report":
                sql = "SELECT st.stock_id AS report_id, " +
                      "pr.product_name AS description, " +
                      "st.last_restocked AS report_date, " +
                      "pr.product_type AS category, " +
                      "st.quantity_on_hand AS report_amount " +
                      "FROM stock st " +
                      "INNER JOIN product pr ON st.product_id = pr.product_id " +
                      "ORDER BY pr.product_name";
                break;

            case "Low Stock Report":
                sql = "SELECT st.stock_id AS report_id, " +
                      "pr.product_name AS description, " +
                      "st.last_restocked AS report_date, " +
                      "'Low Stock' AS category, " +
                      "st.quantity_on_hand AS report_amount " +
                      "FROM stock st " +
                      "INNER JOIN product pr ON st.product_id = pr.product_id " +
                      "WHERE st.quantity_on_hand <= st.reorder_level " +
                      "ORDER BY st.quantity_on_hand";
                break;

            case "Service Report":
                sql = "SELECT sv.service_id AS report_id, " +
                      "sv.service_type AS description, " +
                      "sv.service_date AS report_date, " +
                      "sv.status AS category, " +
                      "sv.total_cost AS report_amount " +
                      "FROM service sv " +
                      "WHERE 1=1";

                if (fromDate != null && toDate != null) {
                    sql += " AND DATE(sv.service_date) BETWEEN ? AND ?";
                }

                sql += " ORDER BY sv.service_date ASC";
                break;

            default:
                throw new IllegalArgumentException("Invalid report type");
        }

        try (Connection connection =
                     DBConnection.getInstance().getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            
            if (fromDate != null && toDate != null &&
                    (reportType.equals("Sales Report") ||
                     reportType.equals("Purchase Report") ||
                     reportType.equals("Service Report"))) {

                statement.setDate(1, java.sql.Date.valueOf(fromDate));
                statement.setDate(2, java.sql.Date.valueOf(toDate));
            }

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    java.sql.Date sqlDate =
                            resultSet.getDate("report_date");

                    LocalDate reportDate = null;

                    if (sqlDate != null) {
                        reportDate = sqlDate.toLocalDate();
                    }

                    BigDecimal amount =
                            resultSet.getBigDecimal("report_amount");

                    if (amount == null) {
                        amount = BigDecimal.ZERO;
                    }

                    Report report = new Report(
                            resultSet.getInt("report_id"),
                            resultSet.getString("description"),
                            reportDate,
                            resultSet.getString("category"),
                            amount
                    );

                    reportList.add(report);
                }
            }
        }

        return reportList;
    }
}
