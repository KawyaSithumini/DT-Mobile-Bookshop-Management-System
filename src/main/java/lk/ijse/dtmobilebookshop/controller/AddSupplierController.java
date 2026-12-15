package lk.ijse.dtmobilebookshop.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.SupplierDAO;
import lk.ijse.dtmobilebookshop.model.Supplier;

import java.sql.SQLException;

public class AddSupplierController {

    @FXML
    private TextField supplierNameTextField;

    @FXML
    private TextField contactPersonTextField;

    @FXML
    private TextField phoneTextField;

    @FXML
    private TextField emailTextField;

    @FXML
    private TextArea addressTextArea;

    @FXML
    private Button saveSupplierBtn;

    @FXML
    private Button cancelSupplierBtn;

    @FXML
    private void saveSupplier(ActionEvent event) {

        String supplierName = supplierNameTextField.getText().trim();
        String contactPerson = contactPersonTextField.getText().trim();
        String phone = phoneTextField.getText().trim();
        String email = emailTextField.getText().trim();
        String address = addressTextArea.getText().trim();

        if (supplierName.isEmpty() ||
                contactPerson.isEmpty() ||
                phone.isEmpty() ||
                email.isEmpty() ||
                address.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please fill all supplier details.");

            return;
        }

        if (!phone.matches("[0-9+\\- ]{7,15}")) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Phone",
                    "Please enter a valid phone number.");
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            showAlert(Alert.AlertType.WARNING,
                    "Invalid Email",
                    "Please enter a valid email address.");
            return;
        }

        try {

            Supplier supplier = new Supplier();

            supplier.setSupplierName(supplierName);
            supplier.setContactPerson(contactPerson);
            supplier.setPhone(phone);
            supplier.setEmail(email);
            supplier.setAddress(address);

            SupplierDAO supplierDAO = new SupplierDAO();

            boolean isSaved = supplierDAO.saveSupplier(supplier);

            if (isSaved) {

                showAlert(Alert.AlertType.INFORMATION,
                        "Success",
                        "Supplier saved successfully!");

                closeWindow();

            } else {

                showAlert(Alert.AlertType.ERROR,
                        "Failed",
                        "Supplier could not be saved.");
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Error saving supplier: " + e.getMessage());
        }
    }

    @FXML
    private void cancelSupplier(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {

        Stage stage = (Stage) cancelSupplierBtn.getScene().getWindow();
        stage.close();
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
