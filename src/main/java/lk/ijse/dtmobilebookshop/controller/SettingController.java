package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class SettingController {

    @FXML
    private TextField storeNameTextField;

    @FXML
    private TextField storePhoneTextField;

    @FXML
    private TextField storeEmailTextField;

    @FXML
    private TextArea storeAddressTextArea;

    @FXML
    private ComboBox<String> currencyComboBox;

    @FXML
    private ComboBox<String> dateFormatComboBox;

    private final Properties properties = new Properties();

    private final Path settingsFile = Paths.get(
            System.getProperty("user.home"),
            ".dtmobilebookshop",
            "settings.properties"
    );

    @FXML
    public void initialize() {

        currencyComboBox.setItems(
                FXCollections.observableArrayList(
                        "LKR - Sri Lankan Rupee",
                        "USD - US Dollar",
                        "EUR - Euro",
                        "GBP - British Pound",
                        "INR - Indian Rupee"
                )
        );

        dateFormatComboBox.setItems(
                FXCollections.observableArrayList(
                        "yyyy-MM-dd",
                        "dd-MM-yyyy",
                        "MM-dd-yyyy",
                        "dd/MM/yyyy"
                )
        );

        loadSettings();
    }

    
    private void loadSettings() {

        if (Files.exists(settingsFile)) {

            try (InputStream input =
                         Files.newInputStream(settingsFile)) {

                properties.load(input);

                storeNameTextField.setText(
                        properties.getProperty("storeName", "")
                );

                storePhoneTextField.setText(
                        properties.getProperty("storePhone", "")
                );

                storeEmailTextField.setText(
                        properties.getProperty("storeEmail", "")
                );

                storeAddressTextArea.setText(
                        properties.getProperty("storeAddress", "")
                );

                currencyComboBox.setValue(
                        properties.getProperty(
                                "currency",
                                "LKR - Sri Lankan Rupee"
                        )
                );

                dateFormatComboBox.setValue(
                        properties.getProperty(
                                "dateFormat",
                                "yyyy-MM-dd"
                        )
                );

            } catch (IOException e) {
                showAlert(Alert.AlertType.ERROR,
                        "Unable to load settings: " + e.getMessage());
            }

        } else {
            resetFields();
        }
    }

    
    @FXML
    private void saveSettings() {

        String storeName = storeNameTextField.getText().trim();
        String phone = storePhoneTextField.getText().trim();
        String email = storeEmailTextField.getText().trim();
        String address = storeAddressTextArea.getText().trim();

        if (storeName.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Please enter store name.");
            return;
        }

        if (phone.isEmpty()) {
            showAlert(Alert.AlertType.WARNING,
                    "Please enter store phone number.");
            return;
        }

        if (!email.isEmpty() &&
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            showAlert(Alert.AlertType.WARNING,
                    "Please enter a valid email address.");
            return;
        }

        if (currencyComboBox.getValue() == null ||
                dateFormatComboBox.getValue() == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Please select currency and date format.");
            return;
        }

        properties.setProperty("storeName", storeName);
        properties.setProperty("storePhone", phone);
        properties.setProperty("storeEmail", email);
        properties.setProperty("storeAddress", address);

        properties.setProperty(
                "currency", currencyComboBox.getValue()
        );

        properties.setProperty(
                "dateFormat", dateFormatComboBox.getValue()
        );

        try {
            Files.createDirectories(settingsFile.getParent());

            try (OutputStream output =
                         Files.newOutputStream(settingsFile)) {

                properties.store(output,
                        "DT Mobile Bookshop Application Settings");
            }

            showAlert(Alert.AlertType.INFORMATION,
                    "Settings saved successfully!");

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Unable to save settings: " + e.getMessage());
        }
    }

  
    @FXML
    private void resetSettings() {

        resetFields();

        try {
            Files.deleteIfExists(settingsFile);
            properties.clear();

            showAlert(Alert.AlertType.INFORMATION,
                    "Settings reset successfully!");

        } catch (IOException e) {
            showAlert(Alert.AlertType.ERROR,
                    "Unable to reset settings: " + e.getMessage());
        }
    }

  
    private void resetFields() {

        storeNameTextField.clear();
        storePhoneTextField.clear();
        storeEmailTextField.clear();
        storeAddressTextArea.clear();

        currencyComboBox.setValue("LKR - Sri Lankan Rupee");
        dateFormatComboBox.setValue("yyyy-MM-dd");
    }

    
    private void showAlert(Alert.AlertType type, String message) {

        Alert alert = new Alert(type);
        alert.setTitle("Settings");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
