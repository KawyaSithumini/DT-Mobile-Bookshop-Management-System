package lk.ijse.dtmobilebookshop.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;
import lk.ijse.dtmobilebookshop.model.Employee;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EmployeeController {

    @FXML
    private TextField employeeSearchField;

    @FXML
    private ComboBox<String> employeePositionFilterComboBox;

    @FXML
    private TableView<Employee> employeeTable;

    @FXML
    private TableColumn<Employee, Integer> colEmployeeId;

    @FXML
    private TableColumn<Employee, String> colEmployeeName;

    @FXML
    private TableColumn<Employee, String> colPosition;

    @FXML
    private TableColumn<Employee, String> colPhone;

    @FXML
    private TableColumn<Employee, java.time.LocalDate> colHireDate;

    @FXML
    private TableColumn<Employee, java.math.BigDecimal> colSalary;

    @FXML
    private Button addEmployeeBtn;

    @FXML
    private Button searchEmployeeBtn;

    @FXML
    private Button updateEmployeeBtn;

    @FXML
    private Button deleteEmployeeBtn;

    private EmployeeDAO employeeDAO;

    private ObservableList<Employee> employeeList;
    private FilteredList<Employee> filteredEmployees;

    @FXML
    public void initialize() {

        try {
            employeeDAO = new EmployeeDAO();

            employeeList = FXCollections.observableArrayList();
            filteredEmployees = new FilteredList<>(employeeList, p -> true);

            employeeTable.setItems(filteredEmployees);

            configureTable();
            configurePositionFilter();
            loadEmployees();

        } catch (SQLException e) {
            showError("Database Error", e.getMessage());
        }
    }

   
    private void configureTable() {

        colEmployeeId.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("employeeId")
        );

        colEmployeeName.setCellValueFactory(cellData -> {

            Employee employee = cellData.getValue();

            String fullName = employee.getFirstName() + " "
                    + employee.getLastName();

            return new SimpleStringProperty(fullName);
        });

        colPosition.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("position")
        );

        colPhone.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("phone")
        );

        colHireDate.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("hireDate")
        );

        colSalary.setCellValueFactory(
                new javafx.scene.control.cell.PropertyValueFactory<>("salary")
        );
    }

   
    private void configurePositionFilter() {

        employeePositionFilterComboBox.setItems(
                FXCollections.observableArrayList(
                        "All Positions",
                        "Manager",
                        "Cashier",
                        "Sales Assistant",
                        "Stock Keeper",
                        "Technician"
                )
        );

        employeePositionFilterComboBox.setValue("All Positions");

        employeePositionFilterComboBox.setOnAction(event -> applyFilters());
    }

   
    private void loadEmployees() {

        try {
            List<Employee> employees = employeeDAO.getAllEmployees();

            employeeList.setAll(employees);

            applyFilters();

        } catch (SQLException e) {
            showError("Load Error", e.getMessage());
        }
    }

    
    @FXML
    private void searchEmployee(ActionEvent event) {
        applyFilters();
    }

    private void applyFilters() {

        String searchText = employeeSearchField.getText() == null
                ? ""
                : employeeSearchField.getText().trim().toLowerCase();

        String selectedPosition =
                employeePositionFilterComboBox.getValue();

        filteredEmployees.setPredicate(employee -> {

            boolean matchesSearch = searchText.isEmpty()
                    || String.valueOf(employee.getEmployeeId()).contains(searchText)
                    || employee.getFirstName().toLowerCase().contains(searchText)
                    || employee.getLastName().toLowerCase().contains(searchText)
                    || (employee.getPhone() != null
                    && employee.getPhone().toLowerCase().contains(searchText));

            boolean matchesPosition =
                    selectedPosition == null
                    || selectedPosition.equals("All Positions")
                    || selectedPosition.equals(employee.getPosition());

            return matchesSearch && matchesPosition;
        });
    }

   
    @FXML
    private void addEmployee(ActionEvent event) {
        openEmployeeForm(null);
    }

  
    @FXML
    private void updateEmployee(ActionEvent event) {

        Employee selectedEmployee =
                employeeTable.getSelectionModel().getSelectedItem();

        if (selectedEmployee == null) {
            showWarning("Please select an employee to update.");
            return;
        }

        openEmployeeForm(selectedEmployee);
    }

   
    private void openEmployeeForm(Employee employee) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddEmployee.fxml")
            );

            Parent root = loader.load();

            AddEmployeeController controller = loader.getController();

            if (employee != null) {
                controller.setEmployeeData(employee);
            }

            Stage stage = new Stage();

            stage.setTitle(employee == null
                    ? "Add Employee"
                    : "Update Employee");

            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(employeeTable.getScene().getWindow());
            stage.showAndWait();

            loadEmployees();

        } catch (IOException e) {
            showError("Form Error", e.getMessage());
        }
    }

    
    @FXML
    private void deleteEmployee(ActionEvent event) {

        Employee selectedEmployee =
                employeeTable.getSelectionModel().getSelectedItem();

        if (selectedEmployee == null) {
            showWarning("Please select an employee to delete.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

        alert.setTitle("Delete Employee");
        alert.setHeaderText("Delete Employee");
        alert.setContentText(
                "Are you sure you want to delete "
                + selectedEmployee.getFirstName() + " "
                + selectedEmployee.getLastName() + "?"
        );

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent()
                && result.get() == ButtonType.OK) {

            try {
                boolean deleted = employeeDAO.deleteEmployee(
                        selectedEmployee.getEmployeeId()
                );

                if (deleted) {
                    showInformation("Employee deleted successfully!");
                    loadEmployees();
                }

            } catch (SQLException e) {
                showError("Delete Error", e.getMessage());
            }
        }
    }

   
    private void showWarning(String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

 
    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

  
    private void showError(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
