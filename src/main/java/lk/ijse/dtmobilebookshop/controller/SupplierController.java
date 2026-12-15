package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.SupplierDAO;
import lk.ijse.dtmobilebookshop.model.Supplier;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SupplierController {

    @FXML
    private TableView<Supplier> supplierTable;

    @FXML
    private TableColumn<Supplier, Integer> colSupplierId;

    @FXML
    private TableColumn<Supplier, String> colSupplierName;

    @FXML
    private TableColumn<Supplier, String> colContactPerson;

    @FXML
    private TableColumn<Supplier, String> colPhone;

    @FXML
    private TableColumn<Supplier, String> colEmail;

    @FXML
    private TableColumn<Supplier, String> colAddress;

    @FXML
    private TextField supplierSearchField;

    private SupplierDAO supplierDAO;

    private ObservableList<Supplier> supplierList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        try {
            supplierDAO = new SupplierDAO();

            colSupplierId.setCellValueFactory(
                    new PropertyValueFactory<>("supplierId"));

            colSupplierName.setCellValueFactory(
                    new PropertyValueFactory<>("supplierName"));

            colContactPerson.setCellValueFactory(
                    new PropertyValueFactory<>("contactPerson"));

            colPhone.setCellValueFactory(
                    new PropertyValueFactory<>("phone"));

            colEmail.setCellValueFactory(
                    new PropertyValueFactory<>("email"));

            colAddress.setCellValueFactory(
                    new PropertyValueFactory<>("address"));

            loadSuppliers();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error", e.getMessage());
        }
    }

    
    private void loadSuppliers() {

        try {
            List<Supplier> suppliers =
                    supplierDAO.getAllSuppliers();

            supplierList.setAll(suppliers);
            supplierTable.setItems(supplierList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Error", e.getMessage());
        }
    }

    
    @FXML
    private void addSupplier() {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddSupplier.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add Supplier");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            if (supplierTable.getScene() != null) {
                stage.initOwner(supplierTable.getScene().getWindow());
            }

            stage.showAndWait();

            loadSuppliers();

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Error", "Unable to open Add Supplier window.\n"
                            + e.getMessage());
        }
    }

    
    @FXML
    private void searchSupplier() {

        String keyword = supplierSearchField.getText()
                .trim().toLowerCase();

        if (keyword.isEmpty()) {
            loadSuppliers();
            return;
        }

        try {
            List<Supplier> suppliers =
                    supplierDAO.getAllSuppliers();

            ObservableList<Supplier> filteredList =
                    FXCollections.observableArrayList();

            for (Supplier supplier : suppliers) {

                if (String.valueOf(supplier.getSupplierId())
                        .contains(keyword)
                        || supplier.getSupplierName().toLowerCase()
                        .contains(keyword)
                        || (supplier.getContactPerson() != null
                        && supplier.getContactPerson().toLowerCase()
                        .contains(keyword))
                        || (supplier.getPhone() != null
                        && supplier.getPhone().toLowerCase()
                        .contains(keyword))
                        || (supplier.getEmail() != null
                        && supplier.getEmail().toLowerCase()
                        .contains(keyword))) {

                    filteredList.add(supplier);
                }
            }

            supplierTable.setItems(filteredList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Search Error", e.getMessage());
        }
    }

    
    @FXML
    private void updateSupplier() {

        Supplier selectedSupplier =
                supplierTable.getSelectionModel().getSelectedItem();

        if (selectedSupplier == null) {
            showAlert(Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a supplier to update.");
            return;
        }

        TextField nameField =
                new TextField(selectedSupplier.getSupplierName());

        TextField contactField =
                new TextField(selectedSupplier.getContactPerson());

        TextField phoneField =
                new TextField(selectedSupplier.getPhone());

        TextField emailField =
                new TextField(selectedSupplier.getEmail());

        TextField addressField =
                new TextField(selectedSupplier.getAddress());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        grid.addRow(0, new Label("Supplier Name:"), nameField);
        grid.addRow(1, new Label("Contact Person:"), contactField);
        grid.addRow(2, new Label("Phone:"), phoneField);
        grid.addRow(3, new Label("Email:"), emailField);
        grid.addRow(4, new Label("Address:"), addressField);

        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Update Supplier");
        dialog.setHeaderText("Edit Supplier Details");
        dialog.getDialogPane().setContent(grid);

        dialog.getDialogPane().getButtonTypes().addAll(
                ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            if (nameField.getText().trim().isEmpty()) {
                showAlert(Alert.AlertType.WARNING,
                        "Validation Error",
                        "Supplier name is required.");
                return;
            }

            selectedSupplier.setSupplierName(
                    nameField.getText().trim());

            selectedSupplier.setContactPerson(
                    contactField.getText().trim());

            selectedSupplier.setPhone(
                    phoneField.getText().trim());

            selectedSupplier.setEmail(
                    emailField.getText().trim());

            selectedSupplier.setAddress(
                    addressField.getText().trim());

            try {
                boolean updated =
                        supplierDAO.updateSupplier(selectedSupplier);

                if (updated) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Supplier updated successfully.");

                    loadSuppliers();
                }

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR,
                        "Update Error", e.getMessage());
            }
        }
    }

    
    @FXML
    private void deleteSupplier() {

        Supplier selectedSupplier =
                supplierTable.getSelectionModel().getSelectedItem();

        if (selectedSupplier == null) {
            showAlert(Alert.AlertType.WARNING,
                    "No Selection",
                    "Please select a supplier to delete.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION);

        confirmation.setTitle("Delete Supplier");
        confirmation.setHeaderText("Delete Supplier?");
        confirmation.setContentText(
                "Are you sure you want to delete "
                        + selectedSupplier.getSupplierName() + "?");

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {
                boolean deleted = supplierDAO.deleteSupplier(
                        selectedSupplier.getSupplierId());

                if (deleted) {
                    showAlert(Alert.AlertType.INFORMATION,
                            "Success",
                            "Supplier deleted successfully.");

                    loadSuppliers();
                }

            } catch (SQLException e) {
                showAlert(Alert.AlertType.ERROR,
                        "Delete Error",
                        e.getMessage());
            }
        }
    }

    
    private void showAlert(Alert.AlertType type,
                           String title,
                           String message) {

        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
