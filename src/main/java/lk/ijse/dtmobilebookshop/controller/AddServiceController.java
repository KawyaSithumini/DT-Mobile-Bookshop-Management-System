package lk.ijse.dtmobilebookshop.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.dao.ServiceDAO;

import lk.ijse.dtmobilebookshop.model.Customer;
import lk.ijse.dtmobilebookshop.model.Employee;
import lk.ijse.dtmobilebookshop.model.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class AddServiceController {

    @FXML
    private ComboBox<Customer> serviceCustomerComboBox;

    @FXML
    private ComboBox<Employee> serviceEmployeeComboBox;

    @FXML
    private ComboBox<String> serviceTypeComboBox;

    @FXML
    private TextField pagesQuantityTextField;

    @FXML
    private TextField pricePerUnitTextField;

    @FXML
    private ComboBox<String> serviceStatusComboBox;

    @FXML
    private Label serviceTotalCostLabel;

    @FXML
    private Button saveServiceBtn;

    @FXML
    private Button cancelServiceBtn;

    private CustomerDAO customerDAO;
    private EmployeeDAO employeeDAO;

    @FXML
    public void initialize() {

        serviceTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Printing",
                        "Photocopy",
                        "Binding",
                        "Lamination",
                        "Other"
                )
        );

        serviceStatusComboBox.setItems(
                FXCollections.observableArrayList(
                        "Pending",
                        "In Progress",
                        "Completed",
                        "Cancelled"
                )
        );

        serviceStatusComboBox.setValue("Pending");

        configureCustomerComboBox();
        configureEmployeeComboBox();


        pagesQuantityTextField.textProperty().addListener(
                (observable, oldValue, newValue) -> calculateTotal()
        );

        pricePerUnitTextField.textProperty().addListener(
                (observable, oldValue, newValue) -> calculateTotal()
        );

        try {
            customerDAO = new CustomerDAO();
            employeeDAO = new EmployeeDAO();

            loadCustomers();
            loadEmployees();

        } catch (SQLException e) {
            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Unable to load customers and employees:\n"
                            + e.getMessage()
            );
        }
    }

  
    private void configureCustomerComboBox() {

        serviceCustomerComboBox.setConverter(
                new StringConverter<Customer>() {

                    @Override
                    public String toString(Customer customer) {
                        return customer == null
                                ? ""
                                : customer.getCustomerName();
                    }

                    @Override
                    public Customer fromString(String string) {
                        return null;
                    }
                }
        );

        serviceCustomerComboBox.setCellFactory(listView ->
                new ListCell<Customer>() {
                    @Override
                    protected void updateItem(
                            Customer customer, boolean empty) {

                        super.updateItem(customer, empty);

                        setText(empty || customer == null
                                ? null
                                : customer.getCustomerName());
                    }
                }
        );
    }

    
    private void configureEmployeeComboBox() {

        serviceEmployeeComboBox.setConverter(
                new StringConverter<Employee>() {

                    @Override
                    public String toString(Employee employee) {
                        return employee == null
                                ? ""
                                : employee.getFirstName() + " "
                                + employee.getLastName();
                    }

                    @Override
                    public Employee fromString(String string) {
                        return null;
                    }
                }
        );

        serviceEmployeeComboBox.setCellFactory(listView ->
                new ListCell<Employee>() {
                    @Override
                    protected void updateItem(
                            Employee employee, boolean empty) {

                        super.updateItem(employee, empty);

                        setText(empty || employee == null
                                ? null
                                : employee.getFirstName() + " "
                                + employee.getLastName());
                    }
                }
        );
    }

   
    private void loadCustomers() throws SQLException {

        List<Customer> customers = customerDAO.getAllCustomers();

        serviceCustomerComboBox.setItems(
                FXCollections.observableArrayList(customers)
        );
    }

    
    private void loadEmployees() throws SQLException {

        List<Employee> employees = employeeDAO.getAllEmployees();

        serviceEmployeeComboBox.setItems(
                FXCollections.observableArrayList(employees)
        );
    }

    
    private void calculateTotal() {

        try {
            String quantityText = pagesQuantityTextField.getText().trim();
            String priceText = pricePerUnitTextField.getText().trim();

            if (quantityText.isEmpty() || priceText.isEmpty()) {
                serviceTotalCostLabel.setText("Rs. 0.00");
                return;
            }

            int quantity = Integer.parseInt(quantityText);
            BigDecimal price = new BigDecimal(priceText);

            if (quantity < 0 || price.compareTo(BigDecimal.ZERO) < 0) {
                serviceTotalCostLabel.setText("Rs. 0.00");
                return;
            }

            BigDecimal total = price.multiply(
                    BigDecimal.valueOf(quantity)
            );

            serviceTotalCostLabel.setText(
                    "Rs. " + total.toPlainString()
            );

        } catch (NumberFormatException e) {

            serviceTotalCostLabel.setText("Rs. 0.00");
        }
    }

    
    @FXML
    private void saveService() {

        try {
            Customer selectedCustomer =
                    serviceCustomerComboBox.getValue();

            Employee selectedEmployee =
                    serviceEmployeeComboBox.getValue();

            String serviceType =
                    serviceTypeComboBox.getValue();

            String status =
                    serviceStatusComboBox.getValue();

            String quantityText =
                    pagesQuantityTextField.getText().trim();

            String priceText =
                    pricePerUnitTextField.getText().trim();

            
            if (selectedEmployee == null) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please select an employee."
                );
                return;
            }

            
            if (serviceType == null || serviceType.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please select a service type."
                );
                return;
            }

           
            if (quantityText.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please enter pages quantity."
                );
                return;
            }

            int quantity;

            try {
                quantity = Integer.parseInt(quantityText);
            } catch (NumberFormatException e) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Pages quantity must be a whole number."
                );
                return;
            }

            if (quantity <= 0) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Pages quantity must be greater than zero."
                );
                return;
            }

           
            if (priceText.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please enter price per unit."
                );
                return;
            }

            BigDecimal price;

            try {
                price = new BigDecimal(priceText);
            } catch (NumberFormatException e) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please enter a valid price."
                );
                return;
            }

            if (price.compareTo(BigDecimal.ZERO) <= 0) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Price per unit must be greater than zero."
                );
                return;
            }

            if (status == null || status.isEmpty()) {
                showAlert(
                        Alert.AlertType.WARNING,
                        "Validation Error",
                        "Please select service status."
                );
                return;
            }

            
            BigDecimal totalCost = price.multiply(
                    BigDecimal.valueOf(quantity)
            );

            
            Service service = new Service(
                    0,
                    selectedCustomer == null
                            ? null
                            : selectedCustomer.getCustomerId(),
                    selectedEmployee.getEmployeeId(),
                    serviceType,
                    quantity,
                    price,
                    totalCost,
                    LocalDateTime.now(),
                    status
            );

            
            boolean isSaved = ServiceDAO.saveService(service);

            if (isSaved) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        "Service saved successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Save Failed",
                        "Unable to save service."
                );
            }

        } catch (SQLException e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Error saving service:\n" + e.getMessage()
            );
        }
    }

    
    @FXML
    private void cancelService() {
        closeForm();
    }

    
    private void closeForm() {

        Stage stage = (Stage) cancelServiceBtn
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
