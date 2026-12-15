package lk.ijse.dtmobilebookshop.controller;

import lk.ijse.dtmobilebookshop.dao.ProductDAO;
import lk.ijse.dtmobilebookshop.dao.CategoryDAO;
import lk.ijse.dtmobilebookshop.dao.SupplierDAO;
import lk.ijse.dtmobilebookshop.dao.StockDAO;

import lk.ijse.dtmobilebookshop.model.Product;
import lk.ijse.dtmobilebookshop.model.Category;
import lk.ijse.dtmobilebookshop.model.Supplier;
import lk.ijse.dtmobilebookshop.model.Stock;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ProductController {

    @FXML private TextField productSearchField;
    @FXML private ComboBox<Category> categoryFilterComboBox;

    @FXML private TableView<Product> productTable;

    @FXML private TableColumn<Product, Integer> colProductId;
    @FXML private TableColumn<Product, String> colSku;
    @FXML private TableColumn<Product, String> colProductName;
    @FXML private TableColumn<Product, String> colCategory;
    @FXML private TableColumn<Product, String> colSupplier;
    @FXML private TableColumn<Product, Double> colBuyingPrice;
    @FXML private TableColumn<Product, Double> colSellingPrice;
    @FXML private TableColumn<Product, Integer> colStock;

    @FXML private Button addProductBtn;
    @FXML private Button searchProductBtn;
    @FXML private Button updateProductBtn;
    @FXML private Button deleteProductBtn;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private SupplierDAO supplierDAO;

    private final ObservableList<Product> productList =
            FXCollections.observableArrayList();

    private FilteredList<Product> filteredProducts;

    private final Map<Integer, String> categoryNames = new HashMap<>();
    private final Map<Integer, String> supplierNames = new HashMap<>();
    private final Map<Integer, Integer> stockQuantities = new HashMap<>();

    @FXML
    public void initialize() {

        try {
            productDAO = new ProductDAO();
            categoryDAO = new CategoryDAO();
            supplierDAO = new SupplierDAO();

            setupTable();
            loadCategories();
            loadProducts();

            filteredProducts = new FilteredList<>(
                    productList, product -> true
            );

            productTable.setItems(filteredProducts);

            productSearchField.textProperty().addListener(
                    (observable, oldValue, newValue) -> applyFilters()
            );

            categoryFilterComboBox.valueProperty().addListener(
                    (observable, oldValue, newValue) -> applyFilters()
            );

        } catch (Exception e) {
            e.printStackTrace();
            showError("Unable to initialize Product Management: "
                    + e.getMessage());
        }
    }

    
    private void setupTable() {

        colProductId.setCellValueFactory(
                new PropertyValueFactory<>("productId")
        );

        colSku.setCellValueFactory(
                new PropertyValueFactory<>("sku")
        );

        colProductName.setCellValueFactory(
                new PropertyValueFactory<>("productName")
        );

        colBuyingPrice.setCellValueFactory(
                new PropertyValueFactory<>("buyingPrice")
        );

        colSellingPrice.setCellValueFactory(
                new PropertyValueFactory<>("sellingPrice")
        );

        colCategory.setCellValueFactory(cell -> {
            int id = cell.getValue().getCategoryId();

            return new javafx.beans.property.SimpleStringProperty(
                    categoryNames.getOrDefault(id, "Unknown")
            );
        });

        colSupplier.setCellValueFactory(cell -> {
            int id = cell.getValue().getSupplierId();

            return new javafx.beans.property.SimpleStringProperty(
                    supplierNames.getOrDefault(id, "Unknown")
            );
        });

        colStock.setCellValueFactory(cell -> {
            int id = cell.getValue().getProductId();

            return new javafx.beans.property.SimpleObjectProperty<>(
                    stockQuantities.getOrDefault(id, 0)
            );
        });
    }

   
    private void loadCategories() throws SQLException {

        List<Category> categories = categoryDAO.getAllCategories();

        categoryNames.clear();

        categoryFilterComboBox.getItems().clear();
        categoryFilterComboBox.getItems().add(null);
        categoryFilterComboBox.getItems().addAll(categories);

        categoryFilterComboBox.setConverter(
                new StringConverter<Category>() {

                    @Override
                    public String toString(Category category) {
                        return category == null
                                ? "All Categories"
                                : category.getCategoryName();
                    }

                    @Override
                    public Category fromString(String value) {
                        return null;
                    }
                }
        );

        for (Category category : categories) {
            categoryNames.put(
                    category.getCategoryId(),
                    category.getCategoryName()
            );
        }

        List<Supplier> suppliers = supplierDAO.getAllSuppliers();

        supplierNames.clear();

        for (Supplier supplier : suppliers) {
            supplierNames.put(
                    supplier.getSupplierId(),
                    supplier.getSupplierName()
            );
        }
    }

   
    private void loadProducts() throws SQLException {

        productList.clear();

        productList.addAll(productDAO.getAllProducts());

        stockQuantities.clear();

        List<Stock> stocks = StockDAO.getAllStock();

        for (Stock stock : stocks) {
            stockQuantities.put(
                    stock.getProductId(),
                    stock.getQuantityOnHand()
            );
        }

        productTable.refresh();
    }

    
    private void applyFilters() {

        if (filteredProducts == null) {
            return;
        }

        String searchText = productSearchField.getText() == null
                ? ""
                : productSearchField.getText().trim().toLowerCase();

        Category selectedCategory =
                categoryFilterComboBox.getValue();

        filteredProducts.setPredicate(product -> {

            boolean matchesSearch =
                    searchText.isEmpty()
                    || product.getSku().toLowerCase().contains(searchText)
                    || product.getProductName().toLowerCase()
                            .contains(searchText);

            boolean matchesCategory =
                    selectedCategory == null
                    || product.getCategoryId()
                            == selectedCategory.getCategoryId();

            return matchesSearch && matchesCategory;
        });
    }

    
    @FXML
    private void addProduct() {
        openProductForm();
    }

   
    @FXML
    private void searchProduct() {
        applyFilters();
    }

    
    @FXML
    private void updateProduct() {

        Product selectedProduct =
                productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showWarning("Please select a product to update.");
            return;
        }

        openProductForm(selectedProduct);
    }

    
    @FXML
    private void deleteProduct() {

        Product selectedProduct =
                productTable.getSelectionModel().getSelectedItem();

        if (selectedProduct == null) {
            showWarning("Please select a product to delete.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Product");
        confirmation.setHeaderText("Delete selected product?");
        confirmation.setContentText(
                "Product: " + selectedProduct.getProductName()
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {
                boolean deleted = productDAO.deleteProduct(
                        selectedProduct.getProductId()
                );

                if (deleted) {
                    showInformation("Product deleted successfully.");
                    refreshProducts();
                } else {
                    showWarning("Product could not be deleted.");
                }

            } catch (SQLException e) {
                e.printStackTrace();
                showError(
                        "Unable to delete product. "
                        + "It may be linked to sales, purchases or stock."
                );
            }
        }
    }

   
    private void openProductForm() {
        openProductForm(null);
    }

    private void openProductForm(Product product) {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddProduct.fxml")
            );

            Parent root = loader.load();

            AddProductController controller =
                    loader.getController();

            if (product != null) {
                controller.setProductData(product);
            }

            Stage stage = new Stage();

            stage.setTitle(
                    product == null ? "Add Product" : "Update Product"
            );

            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            if (productTable.getScene() != null) {
                stage.initOwner(productTable.getScene().getWindow());
            }

            stage.showAndWait();

            refreshProducts();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Unable to open product form: " + e.getMessage());
        }
    }

    
    private void refreshProducts() {

        try {
            loadCategories();
            loadProducts();

            if (filteredProducts != null) {
                applyFilters();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showError("Unable to refresh products: " + e.getMessage());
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
        alert.setHeaderText("Product Management Error");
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
}
