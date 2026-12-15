package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.UserDAO;
import lk.ijse.dtmobilebookshop.model.User;

import java.sql.SQLException;
import java.util.regex.Pattern;

public class AddUserController {

    @FXML
    private TextField usernameTextField;

    @FXML
    private TextField emailTextField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private ComboBox<String> userRoleComboBox;

    @FXML
    private Button saveUserBtn;

    @FXML
    private Button cancelUserBtn;

    private UserDAO userDAO;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
            );

    @FXML
    public void initialize() {

        userRoleComboBox.setItems(
                FXCollections.observableArrayList(
                        "Admin",
                        "Manager",
                        "Cashier"
                )
        );

        try {
            userDAO = new UserDAO();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to connect to database:\n" + e.getMessage()
            );
        }
    }


    @FXML
    private void saveUser() {

        if (userDAO == null) {
            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Database connection is not available."
            );
            return;
        }

        String username =
                usernameTextField.getText().trim();

        String email =
                emailTextField.getText().trim();

        String password =
                passwordField.getText();

        String confirmPassword =
                confirmPasswordField.getText();

        String role =
                userRoleComboBox.getValue();

      
        if (username.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter username."
            );
            usernameTextField.requestFocus();
            return;
        }

        if (!username.matches("[A-Za-z0-9_]{3,30}")) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Username must contain 3-30 characters.\n"
                            + "Only letters, numbers and underscores are allowed."
            );
            usernameTextField.requestFocus();
            return;
        }

    
        if (email.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter email address."
            );
            emailTextField.requestFocus();
            return;
        }

        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid email address."
            );
            emailTextField.requestFocus();
            return;
        }

      
        if (password.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter password."
            );
            passwordField.requestFocus();
            return;
        }

        if (password.length() < 8) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Password must contain at least 8 characters."
            );
            passwordField.requestFocus();
            return;
        }

        
        if (!password.equals(confirmPassword)) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Passwords do not match."
            );
            confirmPasswordField.requestFocus();
            return;
        }

       
        if (role == null || role.isEmpty()) {
            showAlert(
                    Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select user role."
            );
            userRoleComboBox.requestFocus();
            return;
        }

        try {

            User user = new User(
                    0,
                    username,
                    null,
                    role,
                    email,
                    null
            );

            boolean isSaved =
                    userDAO.saveUser(user, password);

            if (isSaved) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "User created successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Save Failed",
                        "Unable to save user."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            String message = e.getMessage() == null
                    ? ""
                    : e.getMessage().toLowerCase();

            if (message.contains("duplicate")
                    || message.contains("unique")) {

                showAlert(
                        Alert.AlertType.WARNING,
                        "Duplicate Username",
                        "This username already exists."
                );

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Error saving user:\n" + e.getMessage()
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Error",
                    "Unable to create user:\n" + e.getMessage()
            );
        }
    }

    
    @FXML
    private void cancelUser() {
        closeForm();
    }

  
    private void closeForm() {

        Stage stage = (Stage) cancelUserBtn
                .getScene()
                .getWindow();

        stage.close();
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
