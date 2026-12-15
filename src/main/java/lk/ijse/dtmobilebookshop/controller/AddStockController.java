package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import lk.ijse.dtmobilebookshop.dao.ProductDAO;
import lk.ijse.dtmobilebookshop.dao.StockDAO;

import lk.ijse.dtmobilebookshop.model.Product;
import lk.ijse.dtmobilebookshop.model.Stock;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class AddStockController {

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

            productComboBox.setConverter(new StringConverter<Product>() {

                @Override
                public String toString(Product product) {

                    if (product == null) {
                        return "";
                    }

                    return product.getProductName()
                            + " (" + product.getSku() + ")";
                }

                @Override
                public Product fromString(String string) {
                    return null;
                }
            });

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR,
                    "Error loading products: " + e.getMessage());
        }
    }


    @FXML
    private void saveStock() {

        Product selectedProduct = productComboBox.getValue();

        String quantityText = quantityTextField.getText().trim();
        String reorderText = reorderLevelTextField.getText().trim();
        String location = locationTextField.getText().trim();

    
        if (selectedProduct == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select a product.");

            return;
        }

      
        if (quantityText.isEmpty()
                || reorderText.isEmpty()
                || location.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Please fill in all fields.");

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

         
            Stock stock = new Stock();

            stock.setProductId(selectedProduct.getProductId());
            stock.setQuantityOnHand(quantity);
            stock.setReorderLevel(reorderLevel);
            stock.setLastRestocked(LocalDate.now());
            stock.setLocation(location);

          
            boolean saved = StockDAO.saveStock(stock);

            if (saved) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Stock added successfully!");

                closeWindow();

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Unable to save stock details.");
            }

        } catch (NumberFormatException e) {

            showAlert(Alert.AlertType.WARNING,
                    "Please enter valid whole numbers.");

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

        Stage stage = (Stage) cancelStockBtn.getScene().getWindow();

        stage.close();
    }

  
    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);

        alert.setTitle("Stock Management");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }
}
