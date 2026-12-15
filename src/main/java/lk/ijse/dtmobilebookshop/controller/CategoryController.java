package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import lk.ijse.dtmobilebookshop.dao.CategoryDAO;
import lk.ijse.dtmobilebookshop.model.Category;

import java.sql.SQLException;
import java.util.Optional;

public class CategoryController {

    @FXML
    private TableView<Category> categoryTable;

    @FXML
    private TableColumn<Category, Integer> colCategoryId;

    @FXML
    private TableColumn<Category, String> colCategoryName;

    @FXML
    private TableColumn<Category, String> colDescription;

    @FXML
    private TextField categorySearchField;

    @FXML
    private Button addCategoryBtn;

    @FXML
    private Button searchCategoryBtn;

    @FXML
    private Button updateCategoryBtn;

    @FXML
    private Button deleteCategoryBtn;

    private CategoryDAO categoryDAO;

    private ObservableList<Category> categoryList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        try {
            categoryDAO = new CategoryDAO();

            setTableColumns();
            loadCategories();

          
            categoryTable.getSelectionModel()
                    .selectedItemProperty()
                    .addListener((observable, oldValue, newValue) -> {

                        if (newValue != null) {
                            categorySearchField.setText(
                                    String.valueOf(newValue.getCategoryId())
                            );
                        }
                    });

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to connect to database:\n" + e.getMessage()
            );
        }
    }

    
    private void setTableColumns() {

        colCategoryId.setCellValueFactory(
                new PropertyValueFactory<>("categoryId")
        );

        colCategoryName.setCellValueFactory(
                new PropertyValueFactory<>("categoryName")
        );

        colDescription.setCellValueFactory(
                new PropertyValueFactory<>("description")
        );
    }

  
    private void loadCategories() {

        try {

            categoryList.setAll(
                    categoryDAO.getAllCategories()
            );

            categoryTable.setItems(categoryList);

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Load Error",
                    "Unable to load categories:\n" + e.getMessage()
            );
        }
    }

    @FXML
    private void addCategory() {

        TextField nameField = new TextField();
        nameField.setPromptText("Enter category name");

        TextField descriptionField = new TextField();
        descriptionField.setPromptText("Enter description");

        javafx.scene.layout.VBox content =
                new javafx.scene.layout.VBox(10);

        content.getChildren().addAll(
                nameField,
                descriptionField
        );

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Add Category");
        alert.setHeaderText("Enter Category Details");
        alert.getDialogPane().setContent(content);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            String categoryName =
                    nameField.getText().trim();

            String description =
                    descriptionField.getText().trim();

            if (categoryName.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please enter category name."
                );

                return;
            }

            try {

                Category category = new Category(
                        0,
                        categoryName,
                        description.isEmpty() ? null : description
                );

                boolean isSaved =
                        categoryDAO.saveCategory(category);

                if (isSaved) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Category added successfully!"
                    );

                    loadCategories();

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Error",
                            "Unable to add category."
                    );
                }

            } catch (SQLException e) {

                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to save category.\n"
                                + "Check whether category name already exists."
                );
            }
        }
    }

  
    @FXML
    private void searchCategory() {

        String searchText =
                categorySearchField.getText().trim();

        if (searchText.isEmpty()) {

            loadCategories();
            return;
        }

        try {

            int categoryId = Integer.parseInt(searchText);

            Category category =
                    categoryDAO.searchCategory(categoryId);

            if (category != null) {

                categoryTable.setItems(
                        FXCollections.observableArrayList(category)
                );

            } else {

                categoryTable.getItems().clear();

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Not Found",
                        "Category not found."
                );
            }

        } catch (NumberFormatException e) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Invalid Input",
                    "Please enter a valid Category ID."
            );

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Search Error",
                    "Unable to search category:\n" + e.getMessage()
            );
        }
    }

   
    @FXML
    private void updateCategory() {

        Category selectedCategory =
                categoryTable.getSelectionModel().getSelectedItem();

        if (selectedCategory == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select Category",
                    "Please select a category from the table."
            );

            return;
        }

        TextField nameField = new TextField(
                selectedCategory.getCategoryName()
        );

        TextField descriptionField = new TextField(
                selectedCategory.getDescription() == null
                        ? ""
                        : selectedCategory.getDescription()
        );

        javafx.scene.layout.VBox content =
                new javafx.scene.layout.VBox(10);

        content.getChildren().addAll(
                nameField,
                descriptionField
        );

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Update Category");
        alert.setHeaderText("Update Category Details");
        alert.getDialogPane().setContent(content);

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            String categoryName =
                    nameField.getText().trim();

            String description =
                    descriptionField.getText().trim();

            if (categoryName.isEmpty()) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Category name cannot be empty."
                );

                return;
            }

            try {

                selectedCategory.setCategoryName(categoryName);

                selectedCategory.setDescription(
                        description.isEmpty() ? null : description
                );

                boolean isUpdated =
                        categoryDAO.updateCategory(selectedCategory);

                if (isUpdated) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Category updated successfully!"
                    );

                    loadCategories();

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Update Failed",
                            "Unable to update category."
                    );
                }

            } catch (SQLException e) {

                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to update category:\n" + e.getMessage()
                );
            }
        }
    }

   
    @FXML
    private void deleteCategory() {

        Category selectedCategory =
                categoryTable.getSelectionModel().getSelectedItem();

        if (selectedCategory == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select Category",
                    "Please select a category to delete."
            );

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Category");
        confirmation.setHeaderText("Confirm Delete");
        confirmation.setContentText(
                "Are you sure you want to delete "
                        + selectedCategory.getCategoryName() + "?"
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                boolean isDeleted =
                        categoryDAO.deleteCategory(
                                selectedCategory.getCategoryId()
                        );

                if (isDeleted) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Category deleted successfully!"
                    );

                    loadCategories();

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Delete Failed",
                            "Unable to delete category."
                    );
                }

            } catch (SQLException e) {

                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Delete Error",
                        "Unable to delete category.\n"
                                + "This category may be used by existing products."
                );
            }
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
