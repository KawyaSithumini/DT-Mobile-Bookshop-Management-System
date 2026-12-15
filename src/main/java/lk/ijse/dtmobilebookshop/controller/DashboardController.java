package lk.ijse.dtmobilebookshop.controller;

import lk.ijse.dtmobilebookshop.dao.*;
import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.*;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javafx.event.ActionEvent;
import javafx.scene.layout.Priority;

public class DashboardController {

    @FXML private TableColumn<RecentSaleRow, Integer> colOrderId;
    @FXML private TableColumn<RecentSaleRow, String> colCustomer;
    @FXML private TableColumn<RecentSaleRow, String> colDate;
    @FXML private TableColumn<RecentSaleRow, String> colTotal;
    @FXML private TableColumn<RecentSaleRow, String> colPaymentMethod;

    @FXML private TableColumn<LowStockRow, Integer> colProductId;
    @FXML private TableColumn<LowStockRow, String> colProductName;
    @FXML private TableColumn<LowStockRow, String> colCategory;
    @FXML private TableColumn<LowStockRow, Integer> colQuantity;
    @FXML private TableColumn<LowStockRow, String> colLowStockStatus;

    @FXML private VBox contentArea;
    @FXML private Button customerBtn;
    @FXML private Button dashboardBtn;
    @FXML private Label lblLowStock;
    @FXML private Label lblTodaySales;
    @FXML private Label lblTotalCustomers;
    @FXML private Label lblTotalProducts;
    @FXML private VBox lowStockContainer;
    @FXML private BorderPane mainDashboard;
    @FXML private Button notificationBtn;
    @FXML private HBox overviewArea;
    @FXML private Button productsBtn;
    @FXML private Button purchaseBtn;
    @FXML private VBox recentSalesContainer;
    @FXML private TableView<RecentSaleRow> recentSalesTable;
    @FXML private TableView<LowStockRow> lowStockTable;
    @FXML private Button salesBtn;
    @FXML private LineChart<String, Number> salesLineChart;
    @FXML private Button servicesBtn;
    @FXML private VBox sidebar;
    @FXML private Button stockBtn;
    @FXML private Button supplierBtn;
    @FXML private HBox topNavigation;
    @FXML private TextField searchTextField;
    @FXML
    private Label lblCurrentDate;

    private User loggedInUser;

    @FXML
    private Button userBtn;
    
    @FXML private Button employeeBtn;
    @FXML private Button reportsBtn;
    @FXML private Button backupRestoreBtn;

    @FXML private Label lblUsername;
    @FXML private Label lblUserRole;


    @FXML
    public void initialize() {

        setupRecentSalesTable();
        setupLowStockTable();

        lblCurrentDate.setText(
            LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd MMMM yyyy")
            )
        );

        loadDashboardData();
    }
    
    
    public void setLoggedInUser(User user) {

        this.loggedInUser = user;

        if (user == null) {
            return;
        }

        lblUsername.setText(user.getUsername());
        lblUserRole.setText(user.getRole());

        applyRolePermissions();
    }

    private void applyRolePermissions() {

    String role = loggedInUser.getRole();

    boolean isAdmin = "Admin".equalsIgnoreCase(role);
    boolean isManager = "Manager".equalsIgnoreCase(role);
    boolean isCashier = "Cashier".equalsIgnoreCase(role);

    setButtonAccess(productsBtn, isAdmin || isManager);

    setButtonAccess(stockBtn, isAdmin || isManager);

    setButtonAccess(supplierBtn, isAdmin || isManager);

    setButtonAccess(customerBtn, isAdmin || isManager || isCashier);

    setButtonAccess(purchaseBtn, isAdmin || isManager);

    setButtonAccess(salesBtn, isAdmin || isManager || isCashier);

    setButtonAccess(servicesBtn, isAdmin || isManager);

    setButtonAccess(employeeBtn, isAdmin || isManager);

    setButtonAccess(userBtn, isAdmin);
   
    setButtonAccess(reportsBtn, isAdmin || isManager);


    setButtonAccess(backupRestoreBtn, isAdmin);
    }

    private void setButtonAccess(Button button, boolean allowed) {

        button.setVisible(allowed);
        button.setManaged(allowed);
    }


    private void setupRecentSalesTable() {

        colOrderId.setCellValueFactory(
                new PropertyValueFactory<>("orderId"));

        colCustomer.setCellValueFactory(
                new PropertyValueFactory<>("customer"));

        colDate.setCellValueFactory(
                new PropertyValueFactory<>("date"));

        colTotal.setCellValueFactory(
                new PropertyValueFactory<>("total"));

        colPaymentMethod.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod"));
    }

    private void setupLowStockTable() {

        colProductId.setCellValueFactory(
                new PropertyValueFactory<>("productId"));

        colProductName.setCellValueFactory(
                new PropertyValueFactory<>("productName"));

        colCategory.setCellValueFactory(
                new PropertyValueFactory<>("category"));

        colQuantity.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colLowStockStatus.setCellValueFactory(
                new PropertyValueFactory<>("status"));
    }

    private void loadDashboardData() {

        try {

            loadTodaySales();
            loadTotalProducts();
            loadTotalCustomers();
            loadLowStock();
            loadSalesChart();
            loadRecentSales();
            loadLowStockTable();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    "Database Error",
                    "Unable to load dashboard data.\n" + e.getMessage()
            );
        }
    }

    private void loadTodaySales() throws SQLException {

        String sql = "SELECT COALESCE(SUM(total_amount), 0) "
                + "FROM sale WHERE DATE(sale_date) = CURDATE()";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement ps =
                     connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                BigDecimal amount = rs.getBigDecimal(1);

                if (amount == null) {
                    amount = BigDecimal.ZERO;
                }

                lblTodaySales.setText(
                        "Rs. " + String.format("%,.2f", amount)
                );
            }
        }
    }

    private void loadTotalProducts() throws SQLException {

        ProductDAO productDAO = new ProductDAO();

        int count = productDAO.getAllProducts().size();

        lblTotalProducts.setText(String.valueOf(count));
    }

    private void loadTotalCustomers() throws SQLException {

        CustomerDAO customerDAO = new CustomerDAO();

        int count = customerDAO.getAllCustomers().size();

        lblTotalCustomers.setText(String.valueOf(count));
    }

    private void loadLowStock() throws SQLException {

        List<Stock> lowStockList = StockDAO.getLowStock();

        lblLowStock.setText(
                String.valueOf(lowStockList.size())
        );
    }

    private void loadSalesChart() throws SQLException {

        String[] months = {
                "January", "February", "March",
                "April", "May", "June",
                "July", "August", "September",
                "October", "November", "December"
        };

        double[] monthlySales = new double[12];

        String sql = "SELECT MONTH(sale_date) AS month_number, "
                + "SUM(total_amount) AS total_sales "
                + "FROM sale "
                + "WHERE YEAR(sale_date) = YEAR(CURDATE()) "
                + "GROUP BY MONTH(sale_date) "
                + "ORDER BY MONTH(sale_date)";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement ps =
                     connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                int month = rs.getInt("month_number");

                double total = rs.getDouble("total_sales");

                if (month >= 1 && month <= 12) {
                    monthlySales[month - 1] = total;
                }
            }
        }

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Monthly Sales");

        for (int i = 0; i < 12; i++) {

            series.getData().add(
                    new XYChart.Data<>(
                            months[i],
                            monthlySales[i]
                    )
            );
        }

        salesLineChart.getData().clear();

        salesLineChart.getData().add(series);
    }

    private void loadRecentSales() throws SQLException {

        List<Sale> sales = SaleDAO.getAllSales();

        List<Customer> customers =
                new CustomerDAO().getAllCustomers();

        Map<Integer, String> customerMap = new HashMap<>();

        for (Customer customer : customers) {

            customerMap.put(
                    customer.getCustomerId(),
                    customer.getCustomerName()
            );
        }

        List<RecentSaleRow> recentList = new ArrayList<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd MMM yyyy");

        for (int i = 0; i < Math.min(10, sales.size()); i++) {

            Sale sale = sales.get(i);

            String customerName = "Walk-in Customer";

            if (sale.getCustomerId() != null) {

                customerName = customerMap.getOrDefault(
                        sale.getCustomerId(),
                        "Unknown Customer"
                );
            }

            LocalDateTime saleDate = sale.getSaleDate();

            String date = saleDate != null
                    ? saleDate.format(formatter)
                    : "-";

            BigDecimal amount = sale.getTotalAmount();

            String total = amount != null
                    ? String.format("%,.2f", amount)
                    : "0.00";

            String paymentMethod =
                    sale.getPaymentMethod() != null
                            ? sale.getPaymentMethod()
                            : "-";

            recentList.add(
                    new RecentSaleRow(
                            sale.getSaleId(),
                            customerName,
                            date,
                            total,
                            paymentMethod
                    )
            );
        }

        recentSalesTable.setItems(
                FXCollections.observableArrayList(recentList)
        );
    }

    private void loadLowStockTable() throws SQLException {

        List<Stock> stocks = StockDAO.getLowStock();

        List<Product> products =
                new ProductDAO().getAllProducts();

        List<Category> categories =
                new CategoryDAO().getAllCategories();

        Map<Integer, Product> productMap = new HashMap<>();

        for (Product product : products) {

            productMap.put(
                    product.getProductId(),
                    product
            );
        }

        Map<Integer, String> categoryMap = new HashMap<>();

        for (Category category : categories) {

            categoryMap.put(
                    category.getCategoryId(),
                    category.getCategoryName()
            );
        }

        List<LowStockRow> lowStockRows = new ArrayList<>();

        for (Stock stock : stocks) {

            Product product = productMap.get(
                    stock.getProductId()
            );

            if (product == null) {
                continue;
            }

            String categoryName = categoryMap.getOrDefault(
                    product.getCategoryId(),
                    "Unknown"
            );

            String status;

            if (stock.getQuantityOnHand() == 0) {
                status = "Out of Stock";
            } else {
                status = "Low Stock";
            }

            lowStockRows.add(
                    new LowStockRow(
                            product.getProductId(),
                            product.getProductName(),
                            categoryName,
                            stock.getQuantityOnHand(),
                            status
                    )
            );
        }

        lowStockTable.setItems(
                FXCollections.observableArrayList(lowStockRows)
        );
    }
    
    @FXML
    private void showDashboard() {
        loadDashboardData();
    }

    @FXML
    private void showProducts() {
        loadView("Product.fxml");
    }

    @FXML
    private void showStock() {
        loadView("Stock.fxml");
    }

    @FXML
    private void showSupplier() {
        loadView("Supplier.fxml");
    }

    @FXML
    private void showCustomer() {
        loadView("Customer.fxml");
    }

    @FXML
    private void showPurchase() {
        loadView("Purchase.fxml");
    }

    @FXML
    private void showSales() {
        loadView("Sale.fxml");
    }

    @FXML
    private void showServices() {
        loadView("Service.fxml");
    }
    
    @FXML
    private void showEmployee(ActionEvent event) {
        loadView("Employee.fxml");
    }
    
    @FXML
    private void showUsers() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/User.fxml")
            );

            Parent root = loader.load();

            UserController controller = loader.getController();

            controller.setLoggedInUser(loggedInUser);

            if (!controller.checkAdminAccess()) {
                return;
            }

            
            if (root instanceof javafx.scene.layout.Region region) {
                region.setMaxSize(
                        Double.MAX_VALUE,
                        Double.MAX_VALUE
                );
            }

            contentArea.getChildren().setAll(root);

            VBox.setVgrow(root, Priority.ALWAYS);

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    "Loading Error",
                    "Unable to open User Management."
            );
        }
    }

    @FXML
    private void showReports(ActionEvent event) {
        loadView("Report.fxml");
    }
    
    @FXML
    private void showBackupRestore() {
        loadView("BackupRestore.fxml");
    }

    @FXML
    private void logout() {

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Logout");
        confirmation.setHeaderText("Confirm Logout");
        confirmation.setContentText(
                "Are you sure you want to logout?");

        Optional<ButtonType> result = confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                Parent loginRoot = FXMLLoader.load(
                        getClass().getResource("/views/Login.fxml")
                );

                contentArea.getScene().setRoot(loginRoot);

            } catch (IOException | RuntimeException e) {

                e.printStackTrace();

                showAlert(
                        "Logout Error",
                        "Unable to open Login page."
                );
            }
        }
    }

    @FXML
    private void showNotifications() {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Notifications");
        alert.setHeaderText("Dashboard Notifications");
        alert.setContentText(
                "Low stock products: " + lblLowStock.getText()
        );

        alert.showAndWait();
    }
    
    @FXML
    private void handleGlobalSearch() {

        String keyword = searchTextField.getText().trim();

        if (keyword.isEmpty()) {
            showAlert("Search", "Please enter something to search.");
            return;
        }

        String sql =
                "SELECT 'Product' AS type, product_id AS id, " +
                "product_name AS name, sku AS details " +
                "FROM product WHERE product_name LIKE ? OR sku LIKE ? " +

                "UNION ALL " +

                "SELECT 'Customer', customer_id, customer_name, phone " +
                "FROM customer WHERE customer_name LIKE ? OR phone LIKE ? " +

                "UNION ALL " +

                "SELECT 'Supplier', supplier_id, supplier_name, phone " +
                "FROM supplier WHERE supplier_name LIKE ? " +
                "OR contact_person LIKE ? OR phone LIKE ? " +

                "UNION ALL " +

                "SELECT 'Employee', employee_id, " +
                "CONCAT(first_name, ' ', last_name), phone " +
                "FROM employee WHERE first_name LIKE ? " +
                "OR last_name LIKE ? OR phone LIKE ?";

        StringBuilder results = new StringBuilder();

        try {

            Connection connection =
                    DBConnection.getInstance().getConnection();

            try (PreparedStatement ps =
                         connection.prepareStatement(sql)) {

                String searchValue = "%" + keyword + "%";

                for (int i = 1; i <= 10; i++) {
                    ps.setString(i, searchValue);
                }

                try (ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {

                        results.append("Type: ")
                                .append(rs.getString("type"))
                                .append("\nID: ")
                                .append(rs.getInt("id"))
                                .append("\nName: ")
                                .append(rs.getString("name"))
                                .append("\nDetails: ")
                                .append(rs.getString("details"))
                                .append("\n----------------------\n");
                    }
                }
            }

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Global Search");
            alert.setHeaderText("Search Results");

            if (results.length() == 0) {
                alert.setContentText(
                        "No matching records found for: " + keyword
                );
            } else {
                alert.setContentText(results.toString());
            }

            alert.getDialogPane().setPrefWidth(450);
            alert.showAndWait();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    "Search Error",
                    "Unable to search records.\n" + e.getMessage()
            );
        }
    }

    private void loadView(String fxmlFile) {

    try {

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/" + fxmlFile)
        );

        Parent root = loader.load();

       
        if (root instanceof javafx.scene.layout.Region region) {
            region.setMaxSize(
                    Double.MAX_VALUE,
                    Double.MAX_VALUE
            );
        }

       
        contentArea.getChildren().setAll(root);

        
        VBox.setVgrow(root, Priority.ALWAYS);

    } catch (IOException e) {

        e.printStackTrace();

        showAlert(
                "Loading Error",
                "Unable to load " + fxmlFile
        );
    }
}
    private void showAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    
    public static class RecentSaleRow {

        private final int orderId;
        private final String customer;
        private final String date;
        private final String total;
        private final String paymentMethod;

        public RecentSaleRow(
                int orderId,
                String customer,
                String date,
                String total,
                String paymentMethod) {

            this.orderId = orderId;
            this.customer = customer;
            this.date = date;
            this.total = total;
            this.paymentMethod = paymentMethod;
        }

        public int getOrderId() {
            return orderId;
        }

        public String getCustomer() {
            return customer;
        }

        public String getDate() {
            return date;
        }

        public String getTotal() {
            return total;
        }

        public String getPaymentMethod() {
            return paymentMethod;
        }
    }

  
    public static class LowStockRow {

        private final int productId;
        private final String productName;
        private final String category;
        private final int quantity;
        private final String status;

        public LowStockRow(
                int productId,
                String productName,
                String category,
                int quantity,
                String status) {

            this.productId = productId;
            this.productName = productName;
            this.category = category;
            this.quantity = quantity;
            this.status = status;
        }

        public int getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public String getCategory() {
            return category;
        }

        public int getQuantity() {
            return quantity;
        }

        public String getStatus() {
            return status;
        }
    }
}
