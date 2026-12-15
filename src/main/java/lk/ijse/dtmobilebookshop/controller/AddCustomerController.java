package lk.ijse.dtmobilebookshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.model.Customer;

import java.time.LocalDate;
import java.util.regex.Pattern;

public class AddCustomerController {

    @FXML
    private TextField customerNameTextField;

    @FXML
    private TextField customerPhoneTextField;

    @FXML
    private TextField customerEmailTextField;

    @FXML
    private TextArea customerAddressTextArea;

    @FXML
    private Button saveCustomerBtn;

    @FXML
    private Button cancelCustomerBtn;

    private CustomerDAO customerDAO;

    private Customer selectedCustomer;

    @FXML
    public void initialize() {

        try {

            customerDAO = new CustomerDAO();

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Database connection failed!"
            );
        }
    }

 
    public void setCustomerData(Customer customer) {

        selectedCustomer = customer;

        customerNameTextField.setText(
                customer.getCustomerName()
        );

        customerPhoneTextField.setText(
                customer.getPhone() == null ? "" : customer.getPhone()
        );

        customerEmailTextField.setText(
                customer.getEmail() == null ? "" : customer.getEmail()
        );

        customerAddressTextArea.setText(
                customer.getAddress() == null ? "" : customer.getAddress()
        );

        saveCustomerBtn.setText("Update Customer");
    }

   
    @FXML
    private void saveCustomer() {

        if (customerDAO == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Database connection is not available."
            );
            return;
        }

        String name = customerNameTextField.getText().trim();
        String phone = customerPhoneTextField.getText().trim();
        String email = customerEmailTextField.getText().trim();
        String address = customerAddressTextArea.getText().trim();

       
        if (name.isEmpty()) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter customer name!"
            );

            customerNameTextField.requestFocus();
            return;
        }

        if (!Pattern.matches("[a-zA-Z ]+", name)) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Customer name should contain only letters!"
            );

            customerNameTextField.requestFocus();
            return;
        }

     
        if (!phone.isEmpty()
                && !phone.matches("^[0-9]{10}$")) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid 10-digit phone number!"
            );

            customerPhoneTextField.requestFocus();
            return;
        }

     
        if (!email.isEmpty()
                && !email.matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid email address!"
            );

            customerEmailTextField.requestFocus();
            return;
        }

        try {

            boolean result;

            if (selectedCustomer == null) {

               
                Customer customer = new Customer(
                        0,
                        name,
                        phone.isEmpty() ? null : phone,
                        email.isEmpty() ? null : email,
                        address.isEmpty() ? null : address,
                        LocalDate.now()
                );

                result = customerDAO.saveCustomer(customer);

            } else {

                
                selectedCustomer.setCustomerName(name);

                selectedCustomer.setPhone(
                        phone.isEmpty() ? null : phone
                );

                selectedCustomer.setEmail(
                        email.isEmpty() ? null : email
                );

                selectedCustomer.setAddress(
                        address.isEmpty() ? null : address
                );

                
                result = customerDAO.updateCustomer(selectedCustomer);
            }

            if (result) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        selectedCustomer == null
                                ? "Customer added successfully!"
                                : "Customer updated successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Failed",
                        "Customer operation failed!"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Error while saving customer:\n" + e.getMessage()
            );
        }
    }

   
    @FXML
    private void cancelCustomer() {
        closeForm();
    }

   
    private void closeForm() {

        if (cancelCustomerBtn.getScene() != null) {

            Stage stage = (Stage) cancelCustomerBtn
                    .getScene()
                    .getWindow();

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
