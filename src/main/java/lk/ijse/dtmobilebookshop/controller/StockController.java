package lk.ijse.dtmobilebookshop.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.StockDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;

import lk.ijse.dtmobilebookshop.model.Stock;
import lk.ijse.dtmobilebookshop.model.Product;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StockController {

    @FXML
    private TextField stockSearchField;

    @FXML
    private ComboBox<String> stockFilterComboBox;

    @FXML
    private TableView<StockRow> stockTable;

    @FXML
    private TableColumn<StockRow, String> colStockId;

    @FXML
    private TableColumn<StockRow, String> colProductName;

    @FXML
    private TableColumn<StockRow, String> colSku;

    @FXML
    private TableColumn<StockRow, String> colQuantity;

    @FXML
    private TableColumn<StockRow, String> colReorderLevel;

    @FXML
    private TableColumn<StockRow, String> colLastRestocked;

    @FXML
    private TableColumn<StockRow, String> colLocation;

    private final ObservableList<StockRow> stockList =
            FXCollections.observableArrayList();

    private List<Stock> allStock;

    private final Map<Integer, Product> productMap = new HashMap<>();

    private final Map<Integer, Stock> stockMap = new HashMap<>();

    @FXML
    public void initialize() {

        configureTable();

        stockFilterComboBox.setItems(
                FXCollections.observableArrayList(
                        "All Stock",
                        "Low Stock",
                        "Available Stock"
                )
        );

        stockFilterComboBox.setValue("All Stock");

        loadStock();
    }


    private void configureTable() {

        colStockId.setCellValueFactory(
                data -> data.getValue().stockIdProperty());

        colProductName.setCellValueFactory(
                data -> data.getValue().productNameProperty());

        colSku.setCellValueFactory(
                data -> data.getValue().skuProperty());

        colQuantity.setCellValueFactory(
                data -> data.getValue().quantityProperty());

        colReorderLevel.setCellValueFactory(
                data -> data.getValue().reorderLevelProperty());

        colLastRestocked.setCellValueFactory(
                data -> data.getValue().lastRestockedProperty());

        colLocation.setCellValueFactory(
                data -> data.getValue().locationProperty());

        stockTable.setItems(stockList);
    }


    private void loadStock() {

        try {
            ProductDAO productDAO = new ProductDAO();

            productMap.clear();
            stockMap.clear();

            List<Product> products = productDAO.getAllProducts();

            for (Product product : products) {
                productMap.put(product.getProductId(), product);
            }

            allStock = StockDAO.getAllStock();

            for (Stock stock : allStock) {
                stockMap.put(stock.getStockId(), stock);
            }

            applyFilters();

        } catch (SQLException e) {
            showError("Database Error",
                    "Unable to load stock: " + e.getMessage());
        }
    }

    
    private void displayStock(List<Stock> stocks) {

        stockList.clear();

        for (Stock stock : stocks) {

            Product product = productMap.get(stock.getProductId());

            String productName = product != null
                    ? product.getProductName()
                    : "Unknown Product";

            String sku = product != null
                    ? product.getSku()
                    : "-";

            String lastRestocked = stock.getLastRestocked() != null
                    ? stock.getLastRestocked().toString()
                    : "-";

            stockList.add(new StockRow(
                    String.valueOf(stock.getStockId()),
                    productName,
                    sku,
                    String.valueOf(stock.getQuantityOnHand()),
                    String.valueOf(stock.getReorderLevel()),
                    lastRestocked,
                    stock.getLocation() == null
                            ? "-"
                            : stock.getLocation()
            ));
        }
    }

   
   @FXML
    private void addStock() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddStock.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Stock");
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            loadStock();

        } catch (IOException e) {

            e.printStackTrace();

        }
    }

    
    @FXML
    private void updateStock(ActionEvent event) {

        StockRow selectedRow =
                stockTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showWarning("Please select a stock record first.");
            return;
        }

        int stockId = Integer.parseInt(
                selectedRow.stockIdProperty().get());

        Stock selectedStock = stockMap.get(stockId);

        if (selectedStock == null) {
            showWarning("Selected stock record was not found.");
            return;
        }

        openUpdateStockForm(selectedStock);
    }

    
    private void openStockForm(String fxmlPath, String title) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle(title);
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.setOnHidden(e -> loadStock());

            stage.show();

        } catch (IOException | IllegalStateException e) {
            showError("Form Error",
                    "Unable to open " + title + " form: " + e.getMessage());
        }
    }

    
    private void openUpdateStockForm(Stock stock) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/UpdateStock.fxml"));

            Parent root = loader.load();

            UpdateStockController controller = loader.getController();

            controller.setStockData(stock);

            Stage stage = new Stage();
            stage.setTitle("Update Stock");
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.setOnHidden(e -> loadStock());

            stage.show();

        } catch (IOException | IllegalStateException e) {
            showError("Form Error",
                    "Unable to open Update Stock form: " + e.getMessage());
        }
    }

    
    @FXML
    private void searchStock(ActionEvent event) {

        applyFilters();
    }

    
    @FXML
    private void filterStock(ActionEvent event) {

        applyFilters();
    }

    private void applyFilters() {

        if (allStock == null) {
            return;
        }

        String keyword = stockSearchField.getText() == null
                ? ""
                : stockSearchField.getText().trim().toLowerCase();

        String filter = stockFilterComboBox.getValue();

        List<Stock> filteredStock = allStock.stream()
                .filter(stock -> {

                    Product product = productMap.get(stock.getProductId());

                    String productName = product != null
                            ? product.getProductName().toLowerCase()
                            : "";

                    String sku = product != null
                            ? product.getSku().toLowerCase()
                            : "";

                    String location = stock.getLocation() == null
                            ? ""
                            : stock.getLocation().toLowerCase();

                    boolean matchesSearch =
                            keyword.isEmpty()
                            || String.valueOf(stock.getStockId()).contains(keyword)
                            || String.valueOf(stock.getProductId()).contains(keyword)
                            || productName.contains(keyword)
                            || sku.contains(keyword)
                            || location.contains(keyword);

                    boolean matchesFilter = true;

                    if ("Low Stock".equals(filter)) {
                        matchesFilter =
                                stock.getQuantityOnHand()
                                <= stock.getReorderLevel();

                    } else if ("Available Stock".equals(filter)) {
                        matchesFilter =
                                stock.getQuantityOnHand()
                                > stock.getReorderLevel();
                    }

                    return matchesSearch && matchesFilter;
                })
                .collect(Collectors.toList());

        displayStock(filteredStock);
    }

    
    @FXML
    private void viewLowStock(ActionEvent event) {

        stockFilterComboBox.setValue("Low Stock");
        applyFilters();
    }

    
    @FXML
    private void refreshStock(ActionEvent event) {

        stockSearchField.clear();
        stockFilterComboBox.setValue("All Stock");

        loadStock();
    }

    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Stock Management");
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

    
    public static class StockRow {

        private final SimpleStringProperty stockId;
        private final SimpleStringProperty productName;
        private final SimpleStringProperty sku;
        private final SimpleStringProperty quantity;
        private final SimpleStringProperty reorderLevel;
        private final SimpleStringProperty lastRestocked;
        private final SimpleStringProperty location;

        public StockRow(String stockId, String productName,
                        String sku, String quantity,
                        String reorderLevel, String lastRestocked,
                        String location) {

            this.stockId = new SimpleStringProperty(stockId);
            this.productName = new SimpleStringProperty(productName);
            this.sku = new SimpleStringProperty(sku);
            this.quantity = new SimpleStringProperty(quantity);
            this.reorderLevel = new SimpleStringProperty(reorderLevel);
            this.lastRestocked = new SimpleStringProperty(lastRestocked);
            this.location = new SimpleStringProperty(location);
        }

        public SimpleStringProperty stockIdProperty() {
            return stockId;
        }

        public SimpleStringProperty productNameProperty() {
            return productName;
        }

        public SimpleStringProperty skuProperty() {
            return sku;
        }

        public SimpleStringProperty quantityProperty() {
            return quantity;
        }

        public SimpleStringProperty reorderLevelProperty() {
            return reorderLevel;
        }

        public SimpleStringProperty lastRestockedProperty() {
            return lastRestocked;
        }

        public SimpleStringProperty locationProperty() {
            return location;
        }
    }
}
