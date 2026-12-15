package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.StockDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;

import lk.ijse.dtmobilebookshop.model.Stock;
import lk.ijse.dtmobilebookshop.model.Product;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class UpdateStockController {

    @FXML
    private ComboBox<Product> productComboBox;

    @FXML
    private TextField quantityTextField;

    @FXML
    private TextField reorderLevelTextField;

    @FXML
    private TextField locationTextField;

    @FXML
    private Button saveStockBtn;

    @FXML
    private Button cancelStockBtn;

    private Stock selectedStock;

    @FXML
    public void initialize() {
        loadProducts();
    }

    
    private void loadProducts() {

        try {
            ProductDAO productDAO = new ProductDAO();

            List<Product> products = productDAO.getAllProducts();

            productComboBox.setItems(
                    FXCollections.observableArrayList(products)
            );

            productComboBox.setConverter(
                    new javafx.util.StringConverter<Product>() {

                        @Override
                        public String toString(Product product) {
                            return product == null
                                    ? ""
                                    : product.getProductName()
                                    + " (" + product.getSku() + ")";
                        }

                        @Override
                        public Product fromString(String string) {
                            return null;
                        }
                    }
            );

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Unable to load products: " + e.getMessage());
        }
    }

  
    public void setStockData(Stock stock) {

        this.selectedStock = stock;

        if (stock == null) {
            return;
        }

        quantityTextField.setText(
                String.valueOf(stock.getQuantityOnHand())
        );

        reorderLevelTextField.setText(
                String.valueOf(stock.getReorderLevel())
        );

        locationTextField.setText(
                stock.getLocation() == null ? "" : stock.getLocation()
        );

        for (Product product : productComboBox.getItems()) {

            if (product.getProductId() == stock.getProductId()) {
                productComboBox.setValue(product);
                break;
            }
        }
    }

    
    @FXML
    private void saveStock() {

        if (selectedStock == null) {
            showAlert(Alert.AlertType.ERROR,
                    "No stock record selected.");
            return;
        }

        Product selectedProduct = productComboBox.getValue();

        if (selectedProduct == null) {
            showAlert(Alert.AlertType.WARNING,
                    "Please select a product.");
            return;
        }

        String quantityText = quantityTextField.getText().trim();
        String reorderText = reorderLevelTextField.getText().trim();
        String location = locationTextField.getText().trim();

        if (quantityText.isEmpty() || reorderText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Please fill in quantity and reorder level.");
            return;
        }

        try {

            int quantity = Integer.parseInt(quantityText);
            int reorderLevel = Integer.parseInt(reorderText);

            if (quantity < 0 || reorderLevel < 0) {
                showAlert(Alert.AlertType.WARNING,
                        "Quantity and reorder level cannot be negative.");
                return;
            }

            selectedStock.setProductId(
                    selectedProduct.getProductId()
            );

            selectedStock.setQuantityOnHand(quantity);
            selectedStock.setReorderLevel(reorderLevel);
            selectedStock.setLocation(location);
            selectedStock.setLastRestocked(LocalDate.now());

            boolean updated = StockDAO.updateStock(selectedStock);

            if (updated) {
                showAlert(Alert.AlertType.INFORMATION,
                        "Stock updated successfully!");
                closeWindow();
            } else {
                showAlert(Alert.AlertType.ERROR,
                        "Stock update failed.");
            }

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING,
                    "Please enter valid whole numbers for quantity and reorder level.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error: " + e.getMessage());
        }
    }

    
    @FXML
    private void cancelStock() {
        closeWindow();
    }

    private void closeWindow() {

        Stage stage = (Stage) saveStockBtn.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Update Stock");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
