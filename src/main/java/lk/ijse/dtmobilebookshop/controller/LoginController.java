package lk.ijse.dtmobilebookshop.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.io.IOException;
import lk.ijse.dtmobilebookshop.dao.UserDAO;
import lk.ijse.dtmobilebookshop.model.User;

public class LoginController {

    @FXML
    private AnchorPane rootPane;

    @FXML
    private ImageView backgroundImageView;

    @FXML
    private TextField usernameTextField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private ComboBox<String> roleComboBox;

    @FXML
    private Button loginBtn;

    @FXML
    private Button exitBtn;

    @FXML
    public void initialize() {

        roleComboBox.getItems().addAll(
                "Admin",
                "Manager",
                "Cashier"
        );

        backgroundImageView.fitWidthProperty()
                .bind(rootPane.widthProperty());

        backgroundImageView.fitHeightProperty()
                .bind(rootPane.heightProperty());
    }

    @FXML
    private void clickLoginBtn() {

        String username = usernameTextField.getText().trim();
        String password = passwordField.getText();
        String role = roleComboBox.getValue();

        if (username.isEmpty() || password.isEmpty() || role == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Login Error",
                    "Please enter all login details!"
            );
            return;
        }

        try {

            UserDAO userDAO = new UserDAO();

            User user = userDAO.loginUser(
                    username,
                    password,
                    role
            );

            if (user != null) {

                openDashboard(user);

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Login Failed",
                        "Invalid Username, Password or Role!"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Login failed. Please check database connection!"
            );
        }
    }

        @FXML
        private void clickExitBtn() {

            Stage stage = (Stage) exitBtn.getScene().getWindow();
            stage.close();
        }


        private void openDashboard(User user) {

            try {
                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource("/views/Dashboard.fxml")
                );

                Parent root = loader.load();

                
                DashboardController controller = loader.getController();

               
                controller.setLoggedInUser(user);

                Stage stage = (Stage) loginBtn.getScene().getWindow();

                Scene scene = new Scene(root);

                stage.setScene(scene);
                stage.setTitle("DT Mobile & Bookshop - Dashboard");
                stage.setMaximized(true);
                stage.show();

            } catch (IOException e) {
                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Error",
                        "Dashboard could not be opened!"
                );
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
