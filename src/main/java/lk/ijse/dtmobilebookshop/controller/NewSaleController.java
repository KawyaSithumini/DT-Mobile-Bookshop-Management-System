package lk.ijse.dtmobilebookshop.controller;

import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;
import lk.ijse.dtmobilebookshop.db.DBConnection;
import lk.ijse.dtmobilebookshop.model.Customer;
import lk.ijse.dtmobilebookshop.model.Employee;
import lk.ijse.dtmobilebookshop.model.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.sql.*;
import java.util.List;

public class NewSaleController {

    @FXML private VBox newSaleRoot;

    @FXML private ComboBox<Customer> saleCustomerComboBox;
    @FXML private ComboBox<Employee> saleEmployeeComboBox;
    @FXML private ComboBox<Product> saleProductComboBox;

    @FXML private TextField saleQuantityTextField;
    @FXML private TextField discountTextField;

    @FXML private ComboBox<String> paymentMethodComboBox;

    @FXML private TableView<CartItem> saleItemsTable;
    @FXML private TableColumn<CartItem, String> colItemProduct;
    @FXML private TableColumn<CartItem, BigDecimal> colItemPrice;
    @FXML private TableColumn<CartItem, Integer> colItemQuantity;
    @FXML private TableColumn<CartItem, BigDecimal> colItemSubtotal;
    @FXML private TableColumn<CartItem, Void> colItemAction;

    @FXML private Label totalAmountLabel;

    @FXML private Button addToCartBtn;
    @FXML private Button completeSaleBtn;
    @FXML private Button cancelSaleBtn;

    private CustomerDAO customerDAO;
    private EmployeeDAO employeeDAO;
    private ProductDAO productDAO;

    private final ObservableList<CartItem> cart =
            FXCollections.observableArrayList();

    private BigDecimal subTotal = BigDecimal.ZERO;

    @FXML
    public void initialize() {

        try {
            customerDAO = new CustomerDAO();
            employeeDAO = new EmployeeDAO();
            productDAO = new ProductDAO();

            loadCustomers();
            loadEmployees();
            loadProducts();

            setupComboBoxes();
            setupTable();

            paymentMethodComboBox.setItems(
                    FXCollections.observableArrayList(
                            "Cash",
                            "Card",
                            "Bank Transfer"
                    )
            );

            discountTextField.setText("0");
            saleItemsTable.setItems(cart);

            updateTotal();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Unable to load sale form: " + e.getMessage());
        }
    }

    
    private void loadCustomers() throws SQLException {

        List<Customer> customers = customerDAO.getAllCustomers();

        saleCustomerComboBox.setItems(
                FXCollections.observableArrayList(customers)
        );
    }

   
    private void loadEmployees() throws SQLException {

        List<Employee> employees = employeeDAO.getAllEmployees();

        saleEmployeeComboBox.setItems(
                FXCollections.observableArrayList(employees)
        );
    }

    
    private void loadProducts() throws SQLException {

        List<Product> products = productDAO.getAllProducts();

        saleProductComboBox.setItems(
                FXCollections.observableArrayList(products)
        );
    }

    
    private void setupComboBoxes() {

        saleCustomerComboBox.setConverter(new StringConverter<Customer>() {
            @Override
            public String toString(Customer customer) {
                return customer == null ? "" : customer.getCustomerName();
            }

            @Override
            public Customer fromString(String value) {
                return null;
            }
        });

        saleEmployeeComboBox.setConverter(new StringConverter<Employee>() {
            @Override
            public String toString(Employee employee) {
                if (employee == null) return "";

                return employee.getFirstName() + " "
                        + employee.getLastName();
            }

            @Override
            public Employee fromString(String value) {
                return null;
            }
        });

        saleProductComboBox.setConverter(new StringConverter<Product>() {
            @Override
            public String toString(Product product) {
                if (product == null) return "";

                return product.getProductName()
                        + " - Rs. "
                        + String.format("%.2f", product.getSellingPrice());
            }

            @Override
            public Product fromString(String value) {
                return null;
            }
        });
    }

   
    private void setupTable() {

        colItemProduct.setCellValueFactory(
                cell -> cell.getValue().productNameProperty()
        );

        colItemPrice.setCellValueFactory(
                cell -> cell.getValue().unitPriceProperty()
        );

        colItemQuantity.setCellValueFactory(
                cell -> cell.getValue().quantityProperty().asObject()
        );

        colItemSubtotal.setCellValueFactory(
                cell -> cell.getValue().subtotalProperty()
        );

        colItemAction.setCellFactory(column -> new TableCell<>() {

            private final Button removeButton = new Button("Remove");

            {
                removeButton.setStyle(
                        "-fx-background-color: #DC2626;"
                        + "-fx-text-fill: white;"
                        + "-fx-background-radius: 5;"
                );

                removeButton.setOnAction(event -> {

                    CartItem item = getTableView()
                            .getItems()
                            .get(getIndex());

                    cart.remove(item);
                    updateTotal();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                setGraphic(empty ? null : removeButton);
            }
        });
    }

   
    @FXML
    private void addToCart() {

        Product product = saleProductComboBox.getValue();

        if (product == null) {
            showWarning("Please select a product.");
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    saleQuantityTextField.getText().trim()
            );

            if (quantity <= 0) {
                showWarning("Quantity must be greater than zero.");
                return;
            }

            int availableStock = getAvailableStock(product.getProductId());

            if (availableStock < quantity) {
                showWarning(
                        "Insufficient stock. Available quantity: "
                        + availableStock
                );
                return;
            }

            CartItem existingItem = findCartItem(product.getProductId());

            if (existingItem != null) {

                int newQuantity = existingItem.getQuantity() + quantity;

                if (newQuantity > availableStock) {
                    showWarning(
                            "Insufficient stock. Available quantity: "
                            + availableStock
                    );
                    return;
                }

                existingItem.setQuantity(newQuantity);

            } else {

                BigDecimal price = BigDecimal.valueOf(
                        product.getSellingPrice()
                ).setScale(2, java.math.RoundingMode.HALF_UP);

                cart.add(new CartItem(
                        product.getProductId(),
                        product.getProductName(),
                        price,
                        quantity
                ));
            }

            saleQuantityTextField.clear();
            saleProductComboBox.getSelectionModel().clearSelection();

            saleItemsTable.refresh();
            updateTotal();

        } catch (NumberFormatException e) {
            showWarning("Please enter a valid quantity.");
        } catch (SQLException e) {
            e.printStackTrace();
            showError("Unable to check stock: " + e.getMessage());
        }
    }

    
    private CartItem findCartItem(int productId) {

        for (CartItem item : cart) {
            if (item.getProductId() == productId) {
                return item;
            }
        }

        return null;
    }


    private int getAvailableStock(int productId) throws SQLException {

        String sql = "SELECT quantity_on_hand FROM stock "
                + "WHERE product_id = ?";

        Connection connection =
                DBConnection.getInstance().getConnection();

        try (PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("quantity_on_hand");
                }
            }
        }

        return 0;
    }

    
    private void updateTotal() {

        subTotal = BigDecimal.ZERO;

        for (CartItem item : cart) {
            subTotal = subTotal.add(item.getSubtotal());
        }

        try {
            BigDecimal discount = getDiscount();

            BigDecimal total = subTotal.subtract(discount);

            totalAmountLabel.setText(
                    "Rs. " + total.setScale(
                            2, java.math.RoundingMode.HALF_UP
                    ).toPlainString()
            );

        } catch (NumberFormatException e) {

            totalAmountLabel.setText("Invalid discount");
        }
    }

 
    private BigDecimal getDiscount() {

        String value = discountTextField.getText().trim();

        if (value.isEmpty()) {
            return BigDecimal.ZERO;
        }

        return new BigDecimal(value);
    }

   
    @FXML
    private void completeSale() {

        if (cart.isEmpty()) {
            showWarning("Please add at least one product.");
            return;
        }

        Employee employee = saleEmployeeComboBox.getValue();

        if (employee == null) {
            showWarning("Please select an employee.");
            return;
        }

        String paymentMethod = paymentMethodComboBox.getValue();

        if (paymentMethod == null) {
            showWarning("Please select a payment method.");
            return;
        }

        BigDecimal discount;

        try {
            discount = getDiscount();

            if (discount.compareTo(BigDecimal.ZERO) < 0) {
                showWarning("Discount cannot be negative.");
                return;
            }

            if (discount.compareTo(subTotal) > 0) {
                showWarning("Discount cannot exceed subtotal.");
                return;
            }

        } catch (NumberFormatException e) {
            showWarning("Please enter a valid discount amount.");
            return;
        }

        BigDecimal total = subTotal.subtract(discount);

        Connection connection = null;
        boolean previousAutoCommit = true;

        try {

            connection = DBConnection.getInstance().getConnection();

            previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            Customer customer = saleCustomerComboBox.getValue();

            
            String saleSql = "INSERT INTO sale "
                    + "(customer_id, employee_id, total_amount, "
                    + "discount, payment_method) "
                    + "VALUES (?, ?, ?, ?, ?)";

            int saleId;

            try (PreparedStatement ps = connection.prepareStatement(
                    saleSql, Statement.RETURN_GENERATED_KEYS)) {

                if (customer == null) {
                    ps.setNull(1, Types.INTEGER);
                } else {
                    ps.setInt(1, customer.getCustomerId());
                }

                ps.setInt(2, employee.getEmployeeId());
                ps.setBigDecimal(3, total);
                ps.setBigDecimal(4, discount);
                ps.setString(5, paymentMethod);

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (!keys.next()) {
                        throw new SQLException(
                                "Unable to get generated sale ID."
                        );
                    }

                    saleId = keys.getInt(1);
                }
            }

            
            String stockCheckSql = "SELECT quantity_on_hand FROM stock "
                    + "WHERE product_id = ? FOR UPDATE";

            String itemSql = "INSERT INTO sale_item "
                    + "(sale_id, product_id, quantity, unit_price, subtotal) "
                    + "VALUES (?, ?, ?, ?, ?)";

            String stockUpdateSql = "UPDATE stock "
                    + "SET quantity_on_hand = quantity_on_hand - ? "
                    + "WHERE product_id = ? AND quantity_on_hand >= ?";

            try (PreparedStatement stockCheck =
                         connection.prepareStatement(stockCheckSql);
                 PreparedStatement itemStatement =
                         connection.prepareStatement(itemSql);
                 PreparedStatement stockUpdate =
                         connection.prepareStatement(stockUpdateSql)) {

                for (CartItem item : cart) {

                    
                    stockCheck.setInt(1, item.getProductId());

                    int availableStock;

                    try (ResultSet rs = stockCheck.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Stock record not found for "
                                    + item.getProductName()
                            );
                        }

                        availableStock = rs.getInt("quantity_on_hand");
                    }

                    if (availableStock < item.getQuantity()) {
                        throw new SQLException(
                                "Insufficient stock for "
                                + item.getProductName()
                        );
                    }

                  
                    itemStatement.setInt(1, saleId);
                    itemStatement.setInt(2, item.getProductId());
                    itemStatement.setInt(3, item.getQuantity());
                    itemStatement.setBigDecimal(4, item.getUnitPrice());
                    itemStatement.setBigDecimal(5, item.getSubtotal());

                    itemStatement.executeUpdate();

                    
                    stockUpdate.setInt(1, item.getQuantity());
                    stockUpdate.setInt(2, item.getProductId());
                    stockUpdate.setInt(3, item.getQuantity());

                    if (stockUpdate.executeUpdate() == 0) {
                        throw new SQLException(
                                "Stock update failed for "
                                + item.getProductName()
                        );
                    }
                }
            }

           
            connection.commit();

            showInformation(
                    "Sale completed successfully!\n"
                    + "Sale ID: " + saleId
                    + "\nTotal: Rs. " + total
            );

            cart.clear();
            saleItemsTable.refresh();
            discountTextField.setText("0");
            saleQuantityTextField.clear();

            updateTotal();

            closeWindow();

        } catch (Exception e) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    rollbackError.printStackTrace();
                }
            }

            e.printStackTrace();
            showError("Sale failed: " + e.getMessage());

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(previousAutoCommit);
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    
    @FXML
    private void cancelSale() {
        closeWindow();
    }

    private void closeWindow() {

        if (newSaleRoot.getScene() != null
                && newSaleRoot.getScene().getWindow() != null) {

            Stage stage = (Stage) newSaleRoot.getScene().getWindow();
            stage.close();
        }
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Something went wrong");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    
    public static class CartItem {

        private final javafx.beans.property.IntegerProperty productId;
        private final javafx.beans.property.StringProperty productName;
        private final javafx.beans.property.ObjectProperty<BigDecimal> unitPrice;
        private final javafx.beans.property.IntegerProperty quantity;
        private final javafx.beans.property.ObjectProperty<BigDecimal> subtotal;

        public CartItem(
                int productId,
                String productName,
                BigDecimal unitPrice,
                int quantity) {

            this.productId =
                    new javafx.beans.property.SimpleIntegerProperty(productId);

            this.productName =
                    new javafx.beans.property.SimpleStringProperty(productName);

            this.unitPrice =
                    new javafx.beans.property.SimpleObjectProperty<>(unitPrice);

            this.quantity =
                    new javafx.beans.property.SimpleIntegerProperty(quantity);

            this.subtotal =
                    new javafx.beans.property.SimpleObjectProperty<>(
                            unitPrice.multiply(BigDecimal.valueOf(quantity))
                    );
        }

        public int getProductId() {
            return productId.get();
        }

        public String getProductName() {
            return productName.get();
        }

        public BigDecimal getUnitPrice() {
            return unitPrice.get();
        }

        public int getQuantity() {
            return quantity.get();
        }

        public BigDecimal getSubtotal() {
            return subtotal.get();
        }

        public void setQuantity(int quantity) {

            this.quantity.set(quantity);

            this.subtotal.set(
                    unitPrice.get().multiply(
                            BigDecimal.valueOf(quantity)
                    )
            );
        }

        public javafx.beans.property.StringProperty productNameProperty() {
            return productName;
        }

        public javafx.beans.property.ObjectProperty<BigDecimal> unitPriceProperty() {
            return unitPrice;
        }

        public javafx.beans.property.IntegerProperty quantityProperty() {
            return quantity;
        }

        public javafx.beans.property.ObjectProperty<BigDecimal> subtotalProperty() {
            return subtotal;
        }
    }
}
