package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.model.Customer;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class CustomerController {

    @FXML
    private TableView<Customer> customerTable;

    @FXML
    private TableColumn<Customer, Integer> colCustomerId;

    @FXML
    private TableColumn<Customer, String> colCustomerName;

    @FXML
    private TableColumn<Customer, String> colPhone;

    @FXML
    private TableColumn<Customer, String> colEmail;

    @FXML
    private TableColumn<Customer, String> colAddress;

    @FXML
    private TableColumn<Customer, LocalDate> colMemberSince;

    @FXML
    private TextField customerSearchField;

    @FXML
    private Button addCustomerBtn;

    @FXML
    private Button searchCustomerBtn;

    @FXML
    private Button updateCustomerBtn;

    @FXML
    private Button deleteCustomerBtn;

    private CustomerDAO customerDAO;

    private ObservableList<Customer> customerList =
            FXCollections.observableArrayList();

    @FXML
    public void initialize() {

        try {

            customerDAO = new CustomerDAO();

            setTableColumns();
            loadCustomers();

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to connect to database:\n" + e.getMessage()
            );
        }

      
        customerTable.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (newValue != null) {
                        customerSearchField.setText(
                                String.valueOf(newValue.getCustomerId())
                        );
                    }
                });
    }

   
    private void setTableColumns() {

        colCustomerId.setCellValueFactory(
                new PropertyValueFactory<>("customerId")
        );

        colCustomerName.setCellValueFactory(
                new PropertyValueFactory<>("customerName")
        );

        colPhone.setCellValueFactory(
                new PropertyValueFactory<>("phone")
        );

        colEmail.setCellValueFactory(
                new PropertyValueFactory<>("email")
        );

        colAddress.setCellValueFactory(
                new PropertyValueFactory<>("address")
        );

        colMemberSince.setCellValueFactory(
                new PropertyValueFactory<>("memberSince")
        );
    }

   
    private void loadCustomers() {

        try {

            customerList.setAll(
                    customerDAO.getAllCustomers()
            );

            customerTable.setItems(customerList);

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Load Error",
                    "Unable to load customers:\n" + e.getMessage()
            );
        }
    }

   
    @FXML
    private void addCustomer() {

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddCustomer.fxml")
            );

            Parent root = loader.load();

            Stage stage = new Stage();

            stage.setTitle("Add Customer");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

            loadCustomers();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Loading Error",
                    "Unable to open Add Customer form:\n" + e.getMessage()
            );
        }
    }

    
    @FXML
    private void searchCustomer() {

        String searchText =
                customerSearchField.getText().trim();

        if (searchText.isEmpty()) {

            loadCustomers();
            return;
        }

        try {

            customerList.setAll(
                    customerDAO.searchCustomer(searchText)
            );

            customerTable.setItems(customerList);

            if (customerList.isEmpty()) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "No Results",
                        "No customers found."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Search Error",
                    "Unable to search customers:\n" + e.getMessage()
            );
        }
    }

  
    @FXML
    private void updateCustomer() {

        Customer selectedCustomer =
                customerTable.getSelectionModel().getSelectedItem();

        if (selectedCustomer == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select Customer",
                    "Please select a customer from the table."
            );

            return;
        }

        try {

            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddCustomer.fxml")
            );

            Parent root = loader.load();

            AddCustomerController controller = loader.getController();

            controller.setCustomerData(selectedCustomer);

            Stage stage = new Stage();

            stage.setTitle("Update Customer");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);

            stage.showAndWait();

            loadCustomers();

        } catch (IOException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Loading Error",
                    "Unable to open customer form:\n" + e.getMessage()
            );
        }
    }

    
    @FXML
    private void deleteCustomer() {

        Customer selectedCustomer =
                customerTable.getSelectionModel().getSelectedItem();

        if (selectedCustomer == null) {

            showAlert(
                    Alert.AlertType.WARNING,
                    "Select Customer",
                    "Please select a customer to delete."
            );

            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Customer");
        confirmation.setHeaderText("Confirm Delete");

        confirmation.setContentText(
                "Are you sure you want to delete customer: "
                        + selectedCustomer.getCustomerName() + "?"
        );

        Optional<ButtonType> result =
                confirmation.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {

                boolean isDeleted =
                        customerDAO.deleteCustomer(
                                selectedCustomer.getCustomerId()
                        );

                if (isDeleted) {

                    showAlert(
                            Alert.AlertType.INFORMATION,
                            "Success",
                            "Customer deleted successfully!"
                    );

                    loadCustomers();

                } else {

                    showAlert(
                            Alert.AlertType.ERROR,
                            "Delete Failed",
                            "Unable to delete customer."
                    );
                }

            } catch (SQLException e) {

                e.printStackTrace();

                showAlert(
                        Alert.AlertType.ERROR,
                        "Database Error",
                        "Unable to delete customer.\n"
                                + "This customer may be linked to existing sales."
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
