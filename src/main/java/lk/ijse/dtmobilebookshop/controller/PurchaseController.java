package lk.ijse.dtmobilebookshop.controller;

import lk.ijse.dtmobilebookshop.dao.PurchaseDAO;
import lk.ijse.dtmobilebookshop.dao.PurchaseItemDAO;
import lk.ijse.dtmobilebookshop.dao.SupplierDAO;
import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;

import lk.ijse.dtmobilebookshop.model.Purchase;
import lk.ijse.dtmobilebookshop.model.PurchaseItem;
import lk.ijse.dtmobilebookshop.model.Supplier;
import lk.ijse.dtmobilebookshop.model.Employee;
import lk.ijse.dtmobilebookshop.model.Product;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.Node;

import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.Stage;
import javafx.print.PrinterJob;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.transformation.FilteredList;

import javafx.event.ActionEvent;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class PurchaseController {

    @FXML
    private VBox purchaseRoot;

    @FXML
    private TextField purchaseSearchField;

    @FXML
    private DatePicker purchaseDateFilter;

    @FXML
    private TableView<Purchase> purchaseTable;

    @FXML
    private TableColumn<Purchase, Integer> colPurchaseId;

    @FXML
    private TableColumn<Purchase, String> colSupplier;

    @FXML
    private TableColumn<Purchase, String> colEmployee;

    @FXML
    private TableColumn<Purchase, String> colPurchaseDate;

    @FXML
    private TableColumn<Purchase, BigDecimal> colTotalAmount;

    @FXML
    private TableColumn<Purchase, String> colStatus;

    @FXML
    private Button addPurchaseBtn;

    @FXML
    private Button searchPurchaseBtn;

    @FXML
    private Button viewPurchaseDetailsBtn;

    @FXML
    private Button printPurchaseReportBtn;

    private SupplierDAO supplierDAO;
    private EmployeeDAO employeeDAO;
    private ProductDAO productDAO;

    private final ObservableList<Purchase> purchaseList =
            FXCollections.observableArrayList();

    private FilteredList<Purchase> filteredPurchases;

    private final Map<Integer, String> supplierMap = new HashMap<>();
    private final Map<Integer, String> employeeMap = new HashMap<>();
    private final Map<Integer, String> productMap = new HashMap<>();

    private final DateTimeFormatter dateFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {

        try {

            supplierDAO = new SupplierDAO();
            employeeDAO = new EmployeeDAO();
            productDAO = new ProductDAO();

            loadSuppliers();
            loadEmployees();
            loadProducts();

            configureTable();

            filteredPurchases = new FilteredList<>(purchaseList, p -> true);

            purchaseTable.setItems(filteredPurchases);

            loadPurchases();

            
            purchaseSearchField.setOnAction(event -> applyFilters());

            
            purchaseDateFilter.valueProperty().addListener(
                    (observable, oldValue, newValue) -> applyFilters()
            );

        } catch (SQLException e) {

            showError("Database Error",
                    "Unable to initialize Purchase Management.",
                    e.getMessage());
        }
    }

   
    private void configureTable() {

        colPurchaseId.setCellValueFactory(
                new PropertyValueFactory<>("purchaseId")
        );

        colSupplier.setCellValueFactory(cellData -> {

            int supplierId = cellData.getValue().getSupplierId();

            return new SimpleStringProperty(
                    supplierMap.getOrDefault(supplierId, "Unknown")
            );
        });

        colEmployee.setCellValueFactory(cellData -> {

            int employeeId = cellData.getValue().getEmployeeId();

            return new SimpleStringProperty(
                    employeeMap.getOrDefault(employeeId, "Unknown")
            );
        });

        colPurchaseDate.setCellValueFactory(cellData -> {

            if (cellData.getValue().getPurchaseDate() == null) {
                return new SimpleStringProperty("-");
            }

            return new SimpleStringProperty(
                    cellData.getValue()
                            .getPurchaseDate()
                            .format(dateFormatter)
            );
        });

        colTotalAmount.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount")
        );

        colTotalAmount.setCellFactory(column ->
                new TableCell<Purchase, BigDecimal>() {

                    @Override
                    protected void updateItem(BigDecimal amount, boolean empty) {

                        super.updateItem(amount, empty);

                        if (empty || amount == null) {
                            setText(null);
                        } else {
                            setText("Rs. " + amount.toPlainString());
                        }
                    }
                }
        );

        colStatus.setCellValueFactory(
                new PropertyValueFactory<>("status")
        );
    }

   
    private void loadSuppliers() throws SQLException {

        supplierMap.clear();

        List<Supplier> suppliers = supplierDAO.getAllSuppliers();

        for (Supplier supplier : suppliers) {

            supplierMap.put(
                    supplier.getSupplierId(),
                    supplier.getSupplierName()
            );
        }
    }

   
    private void loadEmployees() throws SQLException {

        employeeMap.clear();

        List<Employee> employees = employeeDAO.getAllEmployees();

        for (Employee employee : employees) {

            String fullName = employee.getFirstName() + " "
                    + employee.getLastName();

            employeeMap.put(employee.getEmployeeId(), fullName);
        }
    }

  
    private void loadProducts() throws SQLException {

        productMap.clear();

        List<Product> products = productDAO.getAllProducts();

        for (Product product : products) {

            productMap.put(
                    product.getProductId(),
                    product.getProductName()
            );
        }
    }

    
    private void loadPurchases() {

        try {

            purchaseList.setAll(PurchaseDAO.getAllPurchases());

            applyFilters();

        } catch (SQLException e) {

            showError("Load Error",
                    "Unable to load purchase records.",
                    e.getMessage());
        }
    }

  
    @FXML
    private void searchPurchase(ActionEvent event) {

        applyFilters();
    }

    private void applyFilters() {

        if (filteredPurchases == null) {
            return;
        }

        String searchText = purchaseSearchField.getText();

        if (searchText == null) {
            searchText = "";
        }

        final String search = searchText.trim().toLowerCase();

        LocalDate selectedDate = purchaseDateFilter.getValue();

        filteredPurchases.setPredicate(purchase -> {

            boolean matchesSearch = true;

            if (!search.isEmpty()) {

                String purchaseId =
                        String.valueOf(purchase.getPurchaseId());

                String supplierName = supplierMap.getOrDefault(
                        purchase.getSupplierId(), ""
                );

                String employeeName = employeeMap.getOrDefault(
                        purchase.getEmployeeId(), ""
                );

                String status = purchase.getStatus() == null
                        ? ""
                        : purchase.getStatus();

                matchesSearch =
                        purchaseId.contains(search)
                        || supplierName.toLowerCase().contains(search)
                        || employeeName.toLowerCase().contains(search)
                        || status.toLowerCase().contains(search);
            }

            boolean matchesDate = true;

            if (selectedDate != null) {

                matchesDate =
                        purchase.getPurchaseDate() != null
                        && purchase.getPurchaseDate()
                                .toLocalDate()
                                .equals(selectedDate);
            }

            return matchesSearch && matchesDate;
        });
    }


    @FXML
    private void addPurchase(ActionEvent event) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddPurchase.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Add Purchase");
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.setOnHidden(e -> loadPurchases());

            stage.show();

        } catch (IOException e) {

            showError("Form Error",
                    "Unable to open Add Purchase form.",
                    e.getMessage());
        }
    }

    
    @FXML
    private void viewPurchaseDetails(ActionEvent event) {

        Purchase selectedPurchase =
                purchaseTable.getSelectionModel().getSelectedItem();

        if (selectedPurchase == null) {

            showWarning("Please select a purchase first.");

            return;
        }

        try {

            List<PurchaseItem> items =
                    PurchaseItemDAO.getItemsByPurchaseId(
                            selectedPurchase.getPurchaseId()
                    );

            StringBuilder details = new StringBuilder();

            details.append("Purchase ID: ")
                    .append(selectedPurchase.getPurchaseId())
                    .append("\n\n");

            details.append("Supplier: ")
                    .append(supplierMap.getOrDefault(
                            selectedPurchase.getSupplierId(), "Unknown"
                    ))
                    .append("\n");

            details.append("Employee: ")
                    .append(employeeMap.getOrDefault(
                            selectedPurchase.getEmployeeId(), "Unknown"
                    ))
                    .append("\n");

            details.append("Purchase Date: ")
                    .append(selectedPurchase.getPurchaseDate() == null
                            ? "-"
                            : selectedPurchase.getPurchaseDate()
                                    .format(dateFormatter))
                    .append("\n");

            details.append("Status: ")
                    .append(selectedPurchase.getStatus())
                    .append("\n\n");

            details.append("PURCHASE ITEMS\n");
            details.append("--------------------------------\n");

            if (items.isEmpty()) {

                details.append("No purchase items found.\n");

            } else {

                for (PurchaseItem item : items) {

                    String productName = productMap.getOrDefault(
                            item.getProductId(), "Unknown Product"
                    );

                    details.append("Product: ")
                            .append(productName)
                            .append("\n");

                    details.append("Quantity: ")
                            .append(item.getQuantity())
                            .append("\n");

                    details.append("Unit Cost: Rs. ")
                            .append(item.getUnitCost())
                            .append("\n");

                    details.append("Subtotal: Rs. ")
                            .append(item.getSubtotal())
                            .append("\n");

                    details.append("--------------------------------\n");
                }
            }

            details.append("\nTotal Amount: Rs. ")
                    .append(selectedPurchase.getTotalAmount());

            Alert alert = new Alert(Alert.AlertType.INFORMATION);

            alert.setTitle("Purchase Details");
            alert.setHeaderText(
                    "Purchase #" + selectedPurchase.getPurchaseId()
            );
            alert.setContentText(details.toString());

            alert.getDialogPane().setMinWidth(450);

            alert.showAndWait();

        } catch (SQLException e) {

            showError("Details Error",
                    "Unable to load purchase details.",
                    e.getMessage());
        }
    }

    
    
    @FXML
    private void printPurchaseReport(ActionEvent event) {

        if (purchaseTable.getItems().isEmpty()) {
            showWarning("No purchase records available to print.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Print Purchase Report");
        confirmation.setHeaderText("Print Purchase Report?");
        confirmation.setContentText(
                "Do you want to print the currently displayed purchase records?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        PrinterJob job = PrinterJob.createPrinterJob();

        if (job == null) {
            showError("Printer Error",
                    "No printer is available.",
                    "Please check your printer connection.");
            return;
        }

        boolean proceed = job.showPrintDialog(
                purchaseRoot.getScene().getWindow()
        );

        if (!proceed) {
            job.cancelJob();
            return;
        }

        try {

            
            PageLayout pageLayout = job.getPrinter().createPageLayout(
                Paper.A4,
                PageOrientation.PORTRAIT,
                20,
                20,
                20,
                20
            );

            job.getJobSettings().setPageLayout(pageLayout);

           
            Label title = new Label("DT MOBILE & BOOKSHOP");
            title.setFont(Font.font("System", FontWeight.BOLD, 20));

            Label subtitle = new Label("PURCHASE REPORT");
            subtitle.setFont(Font.font("System", FontWeight.BOLD, 16));

            Label date = new Label(
                    "Generated Date: " +
                    LocalDate.now().format(
                            DateTimeFormatter.ofPattern("dd MMMM yyyy")
                    )
            );

            date.setFont(Font.font("System", 10));

            VBox heading = new VBox(5, title, subtitle, date);
            heading.setAlignment(Pos.CENTER);
            heading.setPadding(new Insets(10, 0, 15, 0));

            
            TableView<Purchase> printTable = new TableView<>();

            printTable.getColumns().addAll(
                    createPrintColumn("Purchase ID", 80,
                            p -> String.valueOf(p.getPurchaseId())),

                    createPrintColumn("Supplier", 150,
                            p -> supplierMap.getOrDefault(
                                    p.getSupplierId(), "Unknown")),

                    createPrintColumn("Employee", 140,
                            p -> employeeMap.getOrDefault(
                                    p.getEmployeeId(), "Unknown")),

                    createPrintColumn("Purchase Date", 140,
                            p -> p.getPurchaseDate() == null
                                    ? "-"
                                    : p.getPurchaseDate().format(dateFormatter)),

                    createPrintColumn("Total Amount", 120,
                            p -> "Rs. " + p.getTotalAmount()),

                    createPrintColumn("Status", 90,
                            p -> p.getStatus() == null
                                    ? "-"
                                    : p.getStatus())
            );

          
            printTable.setItems(
                    FXCollections.observableArrayList(purchaseTable.getItems())
            );

            printTable.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY
            );

            printTable.setFixedCellSize(28);

           
            BigDecimal total = purchaseTable.getItems().stream()
                    .map(Purchase::getTotalAmount)
                    .filter(amount -> amount != null)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Label summary = new Label(
                    "Total Purchases: " + purchaseTable.getItems().size()
                    + "                         Total Amount: Rs. " + total
            );

            summary.setFont(Font.font("System", FontWeight.BOLD, 12));
            summary.setPadding(new Insets(15, 0, 5, 0));

            VBox report = new VBox(heading, printTable, summary);
            report.setPadding(new Insets(15));
            report.setPrefWidth(pageLayout.getPrintableWidth());
            report.setPrefHeight(pageLayout.getPrintableHeight());

           
            VBox.setVgrow(printTable, Priority.ALWAYS);

            boolean printed = job.printPage(pageLayout, report);

            if (printed) {
                job.endJob();
                showInformation(
                        "Purchase report sent to printer successfully."
                );
            } else {
                job.cancelJob();
                showError("Print Error",
                        "Unable to print purchase report.",
                        "Please try again.");
            }

        } catch (Exception e) {

            job.cancelJob();

            showError("Print Error",
                    "Unable to prepare purchase report.",
                    e.getMessage());
        }
    }

    private TableColumn<Purchase, String> createPrintColumn(
            String heading,
            double width,
            java.util.function.Function<Purchase, String> valueFactory) {

        TableColumn<Purchase, String> column =
                new TableColumn<>(heading);

        column.setPrefWidth(width);

        column.setCellValueFactory(data ->
                new SimpleStringProperty(
                        valueFactory.apply(data.getValue())
                )
        );

        return column;
    }


  
    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);

        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

  
    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    
    private void showError(String title, String header, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
