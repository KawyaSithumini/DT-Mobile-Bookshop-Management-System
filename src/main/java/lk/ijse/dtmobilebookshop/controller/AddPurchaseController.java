package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.*;
import lk.ijse.dtmobilebookshop.model.*;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import java.util.function.Function;

public class AddPurchaseController implements Initializable {

    @FXML
    private Label purchaseFormTitleLabel;

    @FXML
    private ComboBox<Supplier> purchaseSupplierComboBox;

    @FXML
    private ComboBox<Employee> purchaseEmployeeComboBox;

    @FXML
    private ComboBox<Product> purchaseProductComboBox;

    @FXML
    private ComboBox<String> purchaseStatusComboBox;

    @FXML
    private TextField purchaseQuantityTextField;

    @FXML
    private TextField purchaseUnitCostTextField;

    @FXML
    private Button addPurchaseItemBtn;

    @FXML
    private Button savePurchaseBtn;

    @FXML
    private Button cancelPurchaseBtn;

    @FXML
    private TableView<PurchaseItemRow> purchaseItemsTable;

    @FXML
    private TableColumn<PurchaseItemRow, String> colPurchaseItemProduct;

    @FXML
    private TableColumn<PurchaseItemRow, BigDecimal> colPurchaseItemCost;

    @FXML
    private TableColumn<PurchaseItemRow, Integer> colPurchaseItemQuantity;

    @FXML
    private TableColumn<PurchaseItemRow, BigDecimal> colPurchaseItemSubtotal;

    @FXML
    private TableColumn<PurchaseItemRow, Void> colPurchaseItemAction;

    @FXML
    private Label purchaseTotalAmountLabel;

    private final ObservableList<PurchaseItemRow> purchaseItemList =
            FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureTable();

        purchaseItemsTable.setItems(purchaseItemList);

        purchaseStatusComboBox.setItems(
                FXCollections.observableArrayList(
                        "Pending",
                        "Ordered",
                        "Received",
                        "Cancelled"
                )
        );

        purchaseStatusComboBox.setValue("Pending");

        updateTotalAmount();

        try {
            supplierDAO = new SupplierDAO();
            employeeDAO = new EmployeeDAO();
            productDAO = new ProductDAO();

            loadSuppliers();
            loadEmployees();
            loadProducts();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load purchase form data:\n" + e.getMessage()
            );
        }
    }
    
    private SupplierDAO supplierDAO;
    private EmployeeDAO employeeDAO;
    private ProductDAO productDAO;

    
    private void loadSuppliers() throws SQLException {
        List<Supplier> suppliers = supplierDAO.getAllSuppliers();

        purchaseSupplierComboBox.setItems(
                FXCollections.observableArrayList(suppliers)
        );

        setComboBoxDisplay(
                purchaseSupplierComboBox,
                Supplier::getSupplierName
        );
    }



    private void loadEmployees() throws SQLException {
        List<Employee> employees = employeeDAO.getAllEmployees();

        purchaseEmployeeComboBox.setItems(
                FXCollections.observableArrayList(employees)
        );

        setComboBoxDisplay(
                purchaseEmployeeComboBox,
                employee -> employee.getFirstName() + " "
                        + employee.getLastName()
        );
    }

    
    private void loadProducts() throws SQLException {
        List<Product> products = productDAO.getAllProducts();

        purchaseProductComboBox.setItems(
                FXCollections.observableArrayList(products)
        );

        setComboBoxDisplay(
                purchaseProductComboBox,
                Product::getProductName
        );
    }

   
    private <T> void setComboBoxDisplay(
            ComboBox<T> comboBox,
            Function<T, String> nameFunction) {

        comboBox.setCellFactory(listView -> new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(nameFunction.apply(item));
                }
            }
        });

        comboBox.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(nameFunction.apply(item));
                }
            }
        });
    }

   
    private void configureTable() {

        colPurchaseItemProduct.setCellValueFactory(
                cell -> cell.getValue().productNameProperty()
        );

        colPurchaseItemCost.setCellValueFactory(
                cell -> cell.getValue().unitCostProperty()
        );

        colPurchaseItemQuantity.setCellValueFactory(
                cell -> cell.getValue().quantityProperty()
        );

        colPurchaseItemSubtotal.setCellValueFactory(
                cell -> cell.getValue().subtotalProperty()
        );

       
        colPurchaseItemAction.setCellFactory(column ->
                new TableCell<PurchaseItemRow, Void>() {

                    private final Button removeButton =
                            new Button("Remove");

                    {
                        removeButton.setStyle(
                                "-fx-background-color: #E74C3C;" +
                                "-fx-text-fill: white;" +
                                "-fx-cursor: hand;"
                        );

                        removeButton.setOnAction(event -> {
                            PurchaseItemRow row =
                                    getTableView().getItems().get(getIndex());

                            purchaseItemList.remove(row);
                            updateTotalAmount();
                        });
                    }

                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);

                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(removeButton);
                        }
                    }
                }
        );
    }

    
    @FXML
    private void addPurchaseItem() {

        Product selectedProduct =
                purchaseProductComboBox.getValue();

        if (selectedProduct == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation",
                    "Please select a product."
            );
            return;
        }

        try {
            int quantity = Integer.parseInt(
                    purchaseQuantityTextField.getText().trim()
            );

            BigDecimal unitCost = new BigDecimal(
                    purchaseUnitCostTextField.getText().trim()
            );

            if (quantity <= 0) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation",
                        "Quantity must be greater than zero."
                );
                return;
            }

            if (unitCost.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation",
                        "Unit cost must be greater than zero."
                );
                return;
            }

            
            BigDecimal subtotal = unitCost.multiply(
                    BigDecimal.valueOf(quantity)
            );

            PurchaseItemRow row = new PurchaseItemRow(
                    selectedProduct.getProductId(),
                    selectedProduct.getProductName(),
                    unitCost,
                    quantity,
                    subtotal
            );

            purchaseItemList.add(row);

            updateTotalAmount();

            purchaseProductComboBox.getSelectionModel().clearSelection();
            purchaseQuantityTextField.clear();
            purchaseUnitCostTextField.clear();

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter a valid quantity and unit cost."
            );
        }
    }

   
    private BigDecimal calculateTotalAmount() {

        BigDecimal total = BigDecimal.ZERO;

        for (PurchaseItemRow item : purchaseItemList) {
            total = total.add(item.getSubtotal());
        }

        return total;
    }

    
    private void updateTotalAmount() {

        BigDecimal total = calculateTotalAmount();

        purchaseTotalAmountLabel.setText(
                "Rs. " + total.toPlainString()
        );
    }

    
    @FXML
    private void savePurchase() {

        Supplier supplier = purchaseSupplierComboBox.getValue();
        Employee employee = purchaseEmployeeComboBox.getValue();
        String status = purchaseStatusComboBox.getValue();

        if (supplier == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation",
                    "Please select a supplier."
            );
            return;
        }

        if (employee == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation",
                    "Please select an employee."
            );
            return;
        }

        if (status == null) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation",
                    "Please select a purchase status."
            );
            return;
        }

        if (purchaseItemList.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation",
                    "Please add at least one purchase item."
            );
            return;
        }

        try {

            BigDecimal totalAmount = calculateTotalAmount();

            Purchase purchase = new Purchase(
                    0,
                    supplier.getSupplierId(),
                    employee.getEmployeeId(),
                    LocalDateTime.now(),
                    totalAmount,
                    status
            );

            List<PurchaseItem> items = new ArrayList<>();

            for (PurchaseItemRow row : purchaseItemList) {

                PurchaseItem item = new PurchaseItem(
                        0,
                        0,
                        row.getProductId(),
                        row.getQuantity(),
                        row.getUnitCost(),
                        row.getSubtotal()
                );

                items.add(item);
            }

            boolean isSaved = PurchaseDAO.savePurchaseWithItems(
                    purchase,
                    items
            );

            if (isSaved) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Purchase saved successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Error",
                        "Unable to save purchase."
                );
            }

        } catch (Exception e) {

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Error saving purchase:\n" + e.getMessage()
            );

            e.printStackTrace();
        }
    }

    
    @FXML
    private void cancelPurchase() {
        closeForm();
    }


    private void closeForm() {

        Stage stage = (Stage) cancelPurchaseBtn
                .getScene()
                .getWindow();

        stage.close();
    }

 
    private void showAlert(
            Alert.AlertType type,
            String title,
            String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    
    public static class PurchaseItemRow {

        private final int productId;
        private final String productName;
        private final BigDecimal unitCost;
        private final int quantity;
        private final BigDecimal subtotal;

        public PurchaseItemRow(
                int productId,
                String productName,
                BigDecimal unitCost,
                int quantity,
                BigDecimal subtotal) {

            this.productId = productId;
            this.productName = productName;
            this.unitCost = unitCost;
            this.quantity = quantity;
            this.subtotal = subtotal;
        }

        public int getProductId() {
            return productId;
        }

        public String getProductName() {
            return productName;
        }

        public BigDecimal getUnitCost() {
            return unitCost;
        }

        public int getQuantity() {
            return quantity;
        }

        public BigDecimal getSubtotal() {
            return subtotal;
        }

        public javafx.beans.property.ReadOnlyStringWrapper
        productNameProperty() {
            return new javafx.beans.property.ReadOnlyStringWrapper(
                    productName
            );
        }

        public javafx.beans.property.ReadOnlyObjectWrapper<BigDecimal>
        unitCostProperty() {
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(
                    unitCost
            );
        }

        public javafx.beans.property.ReadOnlyObjectWrapper<Integer>
        quantityProperty() {
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(
                    quantity
            );
        }

        public javafx.beans.property.ReadOnlyObjectWrapper<BigDecimal>
        subtotalProperty() {
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(
                    subtotal
            );
        }
    }
}
