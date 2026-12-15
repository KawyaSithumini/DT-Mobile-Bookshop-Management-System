package lk.ijse.dtmobilebookshop.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.model.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class AddEmployeeController {

    @FXML
    private TextField firstNameTextField;

    @FXML
    private TextField lastNameTextField;

    @FXML
    private ComboBox<String> positionComboBox;

    @FXML
    private TextField employeePhoneTextField;

    @FXML
    private DatePicker hireDatePicker;

    @FXML
    private TextField employeeSalaryTextField;

    @FXML
    private Button saveEmployeeBtn;

    @FXML
    private Button cancelEmployeeBtn;

    private EmployeeDAO employeeDAO;

    private Employee selectedEmployee;

    @FXML
    public void initialize() {

        try {
            employeeDAO = new EmployeeDAO();

            positionComboBox.getItems().addAll(
                    "Manager",
                    "Cashier",
                    "Sales Assistant",
                    "Stock Keeper",
                    "Technician"
            );

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Database connection failed!"
            );
        }
    }

   
    public void setEmployeeData(Employee employee) {

        selectedEmployee = employee;

        firstNameTextField.setText(employee.getFirstName());
        lastNameTextField.setText(employee.getLastName());
        positionComboBox.setValue(employee.getPosition());
        employeePhoneTextField.setText(employee.getPhone());
        hireDatePicker.setValue(employee.getHireDate());

        employeeSalaryTextField.setText(
                employee.getSalary() != null
                        ? employee.getSalary().toString()
                        : ""
        );

        saveEmployeeBtn.setText("Update Employee");
    }

    
    @FXML
    private void saveEmployee() {

        if (employeeDAO == null) {
            showAlert(Alert.AlertType.ERROR,
                    "Database Error",
                    "Database connection is not available!");
            return;
        }

        String firstName = firstNameTextField.getText().trim();
        String lastName = lastNameTextField.getText().trim();
        String position = positionComboBox.getValue();
        String phone = employeePhoneTextField.getText().trim();
        LocalDate hireDate = hireDatePicker.getValue();
        String salaryText = employeeSalaryTextField.getText().trim();

       
        if (firstName.isEmpty()
                || !Pattern.matches("[a-zA-Z ]+", firstName)) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid first name!");

            firstNameTextField.requestFocus();
            return;
        }

  
        if (lastName.isEmpty()
                || !Pattern.matches("[a-zA-Z ]+", lastName)) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid last name!");

            lastNameTextField.requestFocus();
            return;
        }

       
        if (position == null || position.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select employee position!");

            positionComboBox.requestFocus();
            return;
        }

       
        if (!phone.matches("^0[0-9]{9}$")) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid 10-digit phone number!");

            employeePhoneTextField.requestFocus();
            return;
        }

        
        if (hireDate == null) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please select hire date!");

            hireDatePicker.requestFocus();
            return;
        }

        if (hireDate.isAfter(LocalDate.now())) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Hire date cannot be a future date!");

            return;
        }

        
        if (salaryText.isEmpty()) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter monthly salary!");

            employeeSalaryTextField.requestFocus();
            return;
        }

        BigDecimal salary;

        try {
            salary = new BigDecimal(salaryText);

            if (salary.compareTo(BigDecimal.ZERO) <= 0) {

                showAlert(Alert.AlertType.WARNING,
                        "Validation Error",
                        "Salary must be greater than zero!");

                employeeSalaryTextField.requestFocus();
                return;
            }

        } catch (NumberFormatException e) {

            showAlert(Alert.AlertType.WARNING,
                    "Validation Error",
                    "Please enter a valid salary amount!");

            employeeSalaryTextField.requestFocus();
            return;
        }

        
        try {

            boolean result;

            if (selectedEmployee == null) {

                Employee employee = new Employee(
                        0,
                        0,
                        firstName,
                        lastName,
                        position,
                        phone,
                        hireDate,
                        salary
                );

                result = employeeDAO.saveEmployee(employee);

            } else {

                selectedEmployee.setFirstName(firstName);
                selectedEmployee.setLastName(lastName);
                selectedEmployee.setPosition(position);
                selectedEmployee.setPhone(phone);
                selectedEmployee.setHireDate(hireDate);
                selectedEmployee.setSalary(salary);

                result = employeeDAO.updateEmployee(selectedEmployee);
            }

            if (result) {

                showAlert(
                        Alert.AlertType.INFORMATION,
                        "Success",
                        selectedEmployee == null
                                ? "Employee added successfully!"
                                : "Employee updated successfully!"
                );

                closeForm();

            } else {

                showAlert(
                        Alert.AlertType.ERROR,
                        "Failed",
                        "Employee operation was unsuccessful!"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            showAlert(
                    Alert.AlertType.ERROR,
                    "Database Error",
                    "Error: " + e.getMessage()
            );
        }
    }

    
    @FXML
    private void cancelEmployee() {
        closeForm();
    }

   
    private void closeForm() {

        Stage stage = (Stage) cancelEmployeeBtn
                .getScene().getWindow();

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
