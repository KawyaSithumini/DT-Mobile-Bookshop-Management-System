package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.print.PrinterJob;

import lk.ijse.dtmobilebookshop.dao.SaleDAO;
import lk.ijse.dtmobilebookshop.dao.SaleItemDAO;
import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;

import lk.ijse.dtmobilebookshop.model.Sale;
import lk.ijse.dtmobilebookshop.model.SaleItem;
import lk.ijse.dtmobilebookshop.model.Customer;
import lk.ijse.dtmobilebookshop.model.Employee;
import lk.ijse.dtmobilebookshop.model.Product;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class SaleController implements Initializable {

    @FXML
    private VBox salesRoot;

    @FXML
    private TextField salesSearchField;

    @FXML
    private DatePicker salesDateFilter;

    @FXML
    private TableView<SaleRow> salesTable;

    @FXML
    private TableColumn<SaleRow, Integer> colSaleId;

    @FXML
    private TableColumn<SaleRow, String> colCustomer;

    @FXML
    private TableColumn<SaleRow, String> colEmployee;

    @FXML
    private TableColumn<SaleRow, String> colSaleDate;

    @FXML
    private TableColumn<SaleRow, String> colTotalAmount;

    @FXML
    private TableColumn<SaleRow, String> colPaymentMethod;

    private final ObservableList<SaleRow> saleList =
            FXCollections.observableArrayList();

    private FilteredList<SaleRow> filteredList;

    private final Map<Integer, String> customerMap =
            new HashMap<>();

    private final Map<Integer, String> employeeMap =
            new HashMap<>();

    private final Map<Integer, Product> productMap =
            new HashMap<>();

    private CustomerDAO customerDAO;
    private EmployeeDAO employeeDAO;
    private ProductDAO productDAO;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        configureTable();

        try {

            customerDAO = new CustomerDAO();
            employeeDAO = new EmployeeDAO();
            productDAO = new ProductDAO();

            loadCustomers();
            loadEmployees();
            loadProducts();

            loadSales();

            
            salesSearchField.textProperty().addListener(
                    (observable, oldValue, newValue) ->
                            applyFilters()
            );

            
            salesDateFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) ->
                            applyFilters()
            );

        } catch (SQLException e) {

            showError(
                    "Database Error",
                    e.getMessage()
            );
        }
    }

    
    private void configureTable() {

        colSaleId.setCellValueFactory(
                new PropertyValueFactory<>("saleId"));

        colCustomer.setCellValueFactory(
                new PropertyValueFactory<>("customerName"));

        colEmployee.setCellValueFactory(
                new PropertyValueFactory<>("employeeName"));

        colSaleDate.setCellValueFactory(
                new PropertyValueFactory<>("saleDate"));

        colTotalAmount.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount"));

        colPaymentMethod.setCellValueFactory(
                new PropertyValueFactory<>("paymentMethod"));

        filteredList = new FilteredList<>(saleList, p -> true);

        salesTable.setItems(filteredList);
    }

   
    private void loadCustomers() throws SQLException {

        customerMap.clear();

        List<Customer> customers =
                customerDAO.getAllCustomers();

        for (Customer customer : customers) {

            customerMap.put(
                    customer.getCustomerId(),
                    customer.getCustomerName()
            );
        }
    }

    
    private void loadEmployees() throws SQLException {

        employeeMap.clear();

        List<Employee> employees =
                employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            String name = employee.getFirstName()
                    + " " + employee.getLastName();

            employeeMap.put(
                    employee.getEmployeeId(),
                    name
            );
        }
    }

    
    private void loadProducts() throws SQLException {

        productMap.clear();

        List<Product> products =
                productDAO.getAllProducts();

        for (Product product : products) {

            productMap.put(
                    product.getProductId(),
                    product
            );
        }
    }

  
    private void loadSales() throws SQLException {

        saleList.clear();

        List<Sale> sales = SaleDAO.getAllSales();

        for (Sale sale : sales) {

            String customerName = sale.getCustomerId() == null
                    ? "Walk-in Customer"
                    : customerMap.getOrDefault(
                            sale.getCustomerId(),
                            "Customer #" + sale.getCustomerId()
                    );

            String employeeName = employeeMap.getOrDefault(
                    sale.getEmployeeId(),
                    "Employee #" + sale.getEmployeeId()
            );

            LocalDateTime dateTime = sale.getSaleDate();

            String date = dateTime == null
                    ? "-"
                    : dateTime.format(DATE_FORMAT);

            BigDecimal amount = sale.getTotalAmount() == null
                    ? BigDecimal.ZERO
                    : sale.getTotalAmount();

            saleList.add(new SaleRow(
                    sale.getSaleId(),
                    customerName,
                    employeeName,
                    date,
                    "Rs. " + amount.toPlainString(),
                    sale.getPaymentMethod() == null
                            ? "-" : sale.getPaymentMethod()
            ));
        }
    }

    
    @FXML
    private void searchSales() {

        applyFilters();
    }

    
    private void applyFilters() {

        String searchText = salesSearchField.getText();

        if (searchText == null) {
            searchText = "";
        }

        final String search = searchText.trim().toLowerCase();

        LocalDate selectedDate = salesDateFilter.getValue();

        filteredList.setPredicate(row -> {

            boolean matchesSearch =
                    search.isEmpty()
                    || String.valueOf(row.getSaleId())
                            .contains(search)
                    || row.getCustomerName().toLowerCase()
                            .contains(search)
                    || row.getEmployeeName().toLowerCase()
                            .contains(search);

            boolean matchesDate = true;

            if (selectedDate != null) {

                matchesDate = row.getSaleDate().startsWith(
                        selectedDate.toString()
                );
            }

            return matchesSearch && matchesDate;
        });
    }

  
    @FXML
    private void newSale() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/NewSale.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("New Sale");
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.showAndWait();

           
            loadSales();

            salesSearchField.clear();
            salesDateFilter.setValue(null);

        } catch (Exception e) {

            showError(
                    "Open New Sale Error",
                    e.getMessage()
            );
        }
    }

    
    @FXML
    private void viewSaleDetails() {

        SaleRow selectedRow =
                salesTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {

            showWarning("Please select a sale first.");
            return;
        }

        try {

            Sale sale = SaleDAO.getSaleById(
                    selectedRow.getSaleId()
            );

            if (sale == null) {
                showWarning("Sale details not found.");
                return;
            }

            List<SaleItem> items =
                    SaleItemDAO.getItemsBySaleId(sale.getSaleId());

            StringBuilder details = new StringBuilder();

            details.append("Sale ID: ")
                    .append(sale.getSaleId())
                    .append("\n");

            details.append("Customer: ")
                    .append(selectedRow.getCustomerName())
                    .append("\n");

            details.append("Employee: ")
                    .append(selectedRow.getEmployeeName())
                    .append("\n");

            details.append("Date: ")
                    .append(selectedRow.getSaleDate())
                    .append("\n");

            details.append("Payment Method: ")
                    .append(selectedRow.getPaymentMethod())
                    .append("\n\n");

            details.append("SALE ITEMS\n");
            details.append("--------------------------------\n");

            for (SaleItem item : items) {

                Product product =
                        productMap.get(item.getProductId());

                String productName = product == null
                        ? "Product #" + item.getProductId()
                        : product.getProductName();

                details.append(productName)
                        .append("\n");

                details.append("Quantity: ")
                        .append(item.getQuantity())
                        .append("\n");

                details.append("Unit Price: Rs. ")
                        .append(item.getUnitPrice())
                        .append("\n");

                details.append("Subtotal: Rs. ")
                        .append(item.getSubtotal())
                        .append("\n\n");
            }

            details.append("--------------------------------\n");

            details.append("Total Amount: ")
                    .append(selectedRow.getTotalAmount());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Sale Details");
            alert.setHeaderText(
                    "Sale #" + sale.getSaleId()
            );
            alert.setContentText(details.toString());

            alert.getDialogPane().setPrefWidth(450);
            alert.showAndWait();

        } catch (SQLException e) {

            showError(
                    "Sale Details Error",
                    e.getMessage()
            );
        }
    }

  
    @FXML
    private void printInvoice() {

        SaleRow selectedRow =
                salesTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {

            showWarning("Please select a sale first.");
            return;
        }

        try {

            Sale sale = SaleDAO.getSaleById(
                    selectedRow.getSaleId()
            );

            if (sale == null) {
                showWarning("Sale not found.");
                return;
            }

            List<SaleItem> items =
                    SaleItemDAO.getItemsBySaleId(sale.getSaleId());

            VBox invoice = new VBox(10);

            invoice.setStyle(
                    "-fx-padding: 30; -fx-background-color: white;"
            );

            invoice.setPrefWidth(550);

            Label title = new Label(
                    "DT MOBILE & BOOKSHOP"
            );

            title.setStyle(
                    "-fx-font-size: 22px; -fx-font-weight: bold;"
            );

            Label subtitle = new Label("SALES INVOICE");

            subtitle.setStyle(
                    "-fx-font-size: 16px; -fx-font-weight: bold;"
            );

            Label saleId = new Label(
                    "Sale ID: " + sale.getSaleId()
            );

            Label customer = new Label(
                    "Customer: " + selectedRow.getCustomerName()
            );

            Label employee = new Label(
                    "Employee: " + selectedRow.getEmployeeName()
            );

            Label date = new Label(
                    "Date: " + selectedRow.getSaleDate()
            );

            Label payment = new Label(
                    "Payment: " + selectedRow.getPaymentMethod()
            );

            invoice.getChildren().addAll(
                    title,
                    subtitle,
                    saleId,
                    customer,
                    employee,
                    date,
                    payment,
                    new Label("---------------------------------------------"),
                    new Label("PRODUCT DETAILS")
            );

            for (SaleItem item : items) {

                Product product =
                        productMap.get(item.getProductId());

                String productName = product == null
                        ? "Product #" + item.getProductId()
                        : product.getProductName();

                Label itemLabel = new Label(
                        productName
                        + " | Qty: " + item.getQuantity()
                        + " | Unit Price: Rs. " + item.getUnitPrice()
                        + " | Subtotal: Rs. " + item.getSubtotal()
                );

                itemLabel.setWrapText(true);

                invoice.getChildren().add(itemLabel);
            }

            invoice.getChildren().addAll(
                    new Label("---------------------------------------------"),
                    new Label(
                            "TOTAL: " + selectedRow.getTotalAmount()
                    ),
                    new Label("Thank you for shopping with us!")
            );

            PrinterJob printerJob =
                    PrinterJob.createPrinterJob();

            if (printerJob == null) {

                showWarning("No printer is available.");
                return;
            }

            boolean proceed =
                    printerJob.showPrintDialog(getWindow());

            if (proceed) {

                boolean printed = printerJob.printPage(invoice);

                if (printed) {

                    printerJob.endJob();

                    showInformation(
                            "Invoice sent to printer."
                    );

                } else {

                    printerJob.cancelJob();

                    showError(
                            "Print Error",
                            "Unable to print invoice."
                    );
                }
            }

        } catch (SQLException e) {

            showError(
                    "Invoice Error",
                    e.getMessage()
            );
        }
    }

    private javafx.stage.Window getWindow() {
        return salesTable.getScene().getWindow();
    }

  
    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

  
    public static class SaleRow {

        private final javafx.beans.property.SimpleIntegerProperty saleId;
        private final javafx.beans.property.SimpleStringProperty customerName;
        private final javafx.beans.property.SimpleStringProperty employeeName;
        private final javafx.beans.property.SimpleStringProperty saleDate;
        private final javafx.beans.property.SimpleStringProperty totalAmount;
        private final javafx.beans.property.SimpleStringProperty paymentMethod;

        public SaleRow(
                int saleId,
                String customerName,
                String employeeName,
                String saleDate,
                String totalAmount,
                String paymentMethod) {

            this.saleId =
                    new javafx.beans.property.SimpleIntegerProperty(saleId);

            this.customerName =
                    new javafx.beans.property.SimpleStringProperty(customerName);

            this.employeeName =
                    new javafx.beans.property.SimpleStringProperty(employeeName);

            this.saleDate =
                    new javafx.beans.property.SimpleStringProperty(saleDate);

            this.totalAmount =
                    new javafx.beans.property.SimpleStringProperty(totalAmount);

            this.paymentMethod =
                    new javafx.beans.property.SimpleStringProperty(paymentMethod);
        }

        public javafx.beans.property.IntegerProperty saleIdProperty() {
            return saleId;
        }

        public javafx.beans.property.StringProperty customerNameProperty() {
            return customerName;
        }

        public javafx.beans.property.StringProperty employeeNameProperty() {
            return employeeName;
        }

        public javafx.beans.property.StringProperty saleDateProperty() {
            return saleDate;
        }

        public javafx.beans.property.StringProperty totalAmountProperty() {
            return totalAmount;
        }

        public javafx.beans.property.StringProperty paymentMethodProperty() {
            return paymentMethod;
        }

        public int getSaleId() {
            return saleId.get();
        }

        public String getCustomerName() {
            return customerName.get();
        }

        public String getEmployeeName() {
            return employeeName.get();
        }

        public String getSaleDate() {
            return saleDate.get();
        }

        public String getTotalAmount() {
            return totalAmount.get();
        }

        public String getPaymentMethod() {
            return paymentMethod.get();
        }
    }
}
