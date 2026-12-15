package lk.ijse.dtmobilebookshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.control.ListCell;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.ProductDAO;
import lk.ijse.dtmobilebookshop.dao.CategoryDAO;
import lk.ijse.dtmobilebookshop.dao.SupplierDAO;

import lk.ijse.dtmobilebookshop.model.Product;
import lk.ijse.dtmobilebookshop.model.Category;
import lk.ijse.dtmobilebookshop.model.Supplier;

import java.util.List;

public class AddProductController {

    @FXML
    private TextField skuTextField;

    @FXML
    private TextField productNameTextField;

    @FXML
    private ComboBox<Category> categoryComboBox;

    @FXML
    private ComboBox<Supplier> supplierComboBox;

    @FXML
    private ComboBox<String> productTypeComboBox;

    @FXML
    private TextField buyingPriceTextField;

    @FXML
    private TextField sellingPriceTextField;

    @FXML
    private Button saveProductBtn;

    @FXML
    private Button cancelBtn;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private SupplierDAO supplierDAO;

   
    private Product selectedProduct;

    @FXML
    public void initialize() {

        try {

            productDAO = new ProductDAO();
            categoryDAO = new CategoryDAO();
            supplierDAO = new SupplierDAO();

            loadCategories();
            loadSuppliers();
            loadProductTypes();

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load product form data: "
                    + e.getMessage()
            );
        }
    }

   
    private void loadCategories() throws Exception {

        List<Category> categories =
                categoryDAO.getAllCategories();

        categoryComboBox.getItems().setAll(categories);

        categoryComboBox.setCellFactory(list ->
                new ListCell<>() {

            @Override
            protected void updateItem(
                    Category category, boolean empty) {

                super.updateItem(category, empty);

                if (empty || category == null) {
                    setText(null);
                } else {
                    setText(category.getCategoryName());
                }
            }
        });

        categoryComboBox.setButtonCell(new ListCell<>() {

            @Override
            protected void updateItem(
                    Category category, boolean empty) {

                super.updateItem(category, empty);

                if (empty || category == null) {
                    setText(null);
                } else {
                    setText(category.getCategoryName());
                }
            }
        });
    }

  
    private void loadSuppliers() throws Exception {

        List<Supplier> suppliers =
                supplierDAO.getAllSuppliers();

        supplierComboBox.getItems().setAll(suppliers);

        supplierComboBox.setCellFactory(list ->
                new ListCell<>() {

            @Override
            protected void updateItem(
                    Supplier supplier, boolean empty) {

                super.updateItem(supplier, empty);

                if (empty || supplier == null) {
                    setText(null);
                } else {
                    setText(supplier.getSupplierName());
                }
            }
        });

        supplierComboBox.setButtonCell(new ListCell<>() {

            @Override
            protected void updateItem(
                    Supplier supplier, boolean empty) {

                super.updateItem(supplier, empty);

                if (empty || supplier == null) {
                    setText(null);
                } else {
                    setText(supplier.getSupplierName());
                }
            }
        });
    }

   
    private void loadProductTypes() {

        productTypeComboBox.getItems().setAll(
                "Mobile Phone",
                "Mobile Accessory",
                "Book",
                "Stationery",
                "Other"
        );
    }

    
    public void setProductData(Product product) {

        selectedProduct = product;

        skuTextField.setText(product.getSku());

        productNameTextField.setText(
                product.getProductName()
        );

        buyingPriceTextField.setText(
                String.valueOf(product.getBuyingPrice())
        );

        sellingPriceTextField.setText(
                String.valueOf(product.getSellingPrice())
        );

       
        for (Category category : categoryComboBox.getItems()) {

            if (category.getCategoryId()
                    == product.getCategoryId()) {

                categoryComboBox.setValue(category);
                break;
            }
        }

        
        for (Supplier supplier : supplierComboBox.getItems()) {

            if (supplier.getSupplierId()
                    == product.getSupplierId()) {

                supplierComboBox.setValue(supplier);
                break;
            }
        }

        productTypeComboBox.setValue(
                product.getProductType()
        );

        saveProductBtn.setText("Update Product");
    }

    
    @FXML
    private void saveProduct() {

        String sku = skuTextField.getText().trim();

        String productName =
                productNameTextField.getText().trim();

        Category selectedCategory =
                categoryComboBox.getValue();

        Supplier selectedSupplier =
                supplierComboBox.getValue();

        String productType =
                productTypeComboBox.getValue();

        String buyingText =
                buyingPriceTextField.getText().trim();

        String sellingText =
                sellingPriceTextField.getText().trim();

        
        if (sku.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter SKU!"
            );

            skuTextField.requestFocus();
            return;
        }

        
        if (productName.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter product name!"
            );

            productNameTextField.requestFocus();
            return;
        }

        
        if (selectedCategory == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select category!"
            );

            return;
        }

        
        if (selectedSupplier == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select supplier!"
            );

            return;
        }

        
        if (productType == null || productType.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select product type!"
            );

            return;
        }

        
        if (buyingText.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter buying price!"
            );

            buyingPriceTextField.requestFocus();
            return;
        }

        
        if (sellingText.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter selling price!"
            );

            sellingPriceTextField.requestFocus();
            return;
        }

        double buyingPrice;
        double sellingPrice;

        try {

            buyingPrice = Double.parseDouble(buyingText);
            sellingPrice = Double.parseDouble(sellingText);

            if (!Double.isFinite(buyingPrice)
                    || !Double.isFinite(sellingPrice)
                    || buyingPrice <= 0
                    || sellingPrice <= 0) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Prices must be valid positive amounts!"
                );

                return;
            }

            if (sellingPrice < buyingPrice) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Selling price should not be less than buying price!"
                );

                return;
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter valid numeric prices!"
            );

            return;
        }

        
        try {

           
            for (Product existing : productDAO.getAllProducts()) {

                if (existing.getSku().equalsIgnoreCase(sku)
                        && (selectedProduct == null
                        || existing.getProductId()
                        != selectedProduct.getProductId())) {

                    showAlert(
                            Alert.AlertType.WARNING,
                            "Duplicate SKU",
                            "This SKU already exists!"
                    );

                    return;
                }
            }

            Product product = new Product(

                    selectedProduct == null
                            ? 0
                            : selectedProduct.getProductId(),

                    sku,
                    productName,

                    selectedCategory.getCategoryId(),
                    selectedSupplier.getSupplierId(),

                    productType,
                    buyingPrice,
                    sellingPrice
            );

            boolean saved;

            if (selectedProduct == null) {

                saved = productDAO.saveProduct(product);

            } else {

                saved = productDAO.updateProduct(product);
            }

            if (saved) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        selectedProduct == null
                                ? "Product added successfully!"
                                : "Product updated successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Failed",
                        "Product could not be saved!"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Error while saving product: "
                    + e.getMessage()
            );
        }
    }

    
    @FXML
    private void cancelProduct() {

        closeForm();
    }

    
    private void closeForm() {

        if (cancelBtn.getScene() != null) {

            Stage stage = (Stage) cancelBtn
                    .getScene().getWindow();

            stage.close();
        }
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
}
