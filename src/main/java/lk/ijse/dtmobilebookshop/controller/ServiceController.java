package lk.ijse.dtmobilebookshop.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.print.PrinterJob;
import javafx.stage.Stage;

import lk.ijse.dtmobilebookshop.dao.ServiceDAO;
import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.dao.EmployeeDAO;

import lk.ijse.dtmobilebookshop.model.Service;
import lk.ijse.dtmobilebookshop.model.Customer;
import lk.ijse.dtmobilebookshop.model.Employee;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.Paper;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.layout.Priority;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

public class ServiceController {

    @FXML
    private VBox servicesRoot;

    @FXML
    private TextField servicesSearchField;

    @FXML
    private DatePicker serviceDateFilter;

    @FXML
    private TableView<ServiceRow> servicesTable;

    @FXML
    private TableColumn<ServiceRow, String> colServiceId;

    @FXML
    private TableColumn<ServiceRow, String> colCustomer;

    @FXML
    private TableColumn<ServiceRow, String> colEmployee;

    @FXML
    private TableColumn<ServiceRow, String> colServiceType;

    @FXML
    private TableColumn<ServiceRow, String> colPagesQuantity;

    @FXML
    private TableColumn<ServiceRow, String> colTotalCost;

    @FXML
    private TableColumn<ServiceRow, String> colServiceDate;

    private final ObservableList<ServiceRow> serviceList =
            FXCollections.observableArrayList();

    private List<Service> allServices;

    private final Map<Integer, String> customerNames = new HashMap<>();
    private final Map<Integer, String> employeeNames = new HashMap<>();

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        configureTable();
        loadServices();
    }


    private void configureTable() {

        colServiceId.setCellValueFactory(
                data -> data.getValue().serviceIdProperty());

        colCustomer.setCellValueFactory(
                data -> data.getValue().customerProperty());

        colEmployee.setCellValueFactory(
                data -> data.getValue().employeeProperty());

        colServiceType.setCellValueFactory(
                data -> data.getValue().serviceTypeProperty());

        colPagesQuantity.setCellValueFactory(
                data -> data.getValue().pagesQuantityProperty());

        colTotalCost.setCellValueFactory(
                data -> data.getValue().totalCostProperty());

        colServiceDate.setCellValueFactory(
                data -> data.getValue().serviceDateProperty());

        servicesTable.setItems(serviceList);
    }

   
    private void loadServices() {

        try {
            customerNames.clear();
            employeeNames.clear();

            CustomerDAO customerDAO = new CustomerDAO();
            EmployeeDAO employeeDAO = new EmployeeDAO();

            List<Customer> customers = customerDAO.getAllCustomers();
            List<Employee> employees = employeeDAO.getAllEmployees();

            for (Customer customer : customers) {
                customerNames.put(
                        customer.getCustomerId(),
                        customer.getCustomerName()
                );
            }

            for (Employee employee : employees) {
                employeeNames.put(
                        employee.getEmployeeId(),
                        employee.getFirstName() + " " +
                                employee.getLastName()
                );
            }

            allServices = ServiceDAO.getAllServices();

            displayServices(allServices);

        } catch (SQLException e) {
            showError("Database Error",
                    "Unable to load services: " + e.getMessage());
        }
    }

    
    private void displayServices(List<Service> services) {

        serviceList.clear();

        for (Service service : services) {

            String customerName = service.getCustomerId() == null
                    ? "Walk-in Customer"
                    : customerNames.getOrDefault(
                            service.getCustomerId(), "Unknown Customer");

            String employeeName = employeeNames.getOrDefault(
                    service.getEmployeeId(), "Unknown Employee");

            String serviceDate = service.getServiceDate() == null
                    ? "-"
                    : service.getServiceDate().format(DATE_FORMAT);

            BigDecimal totalCost = service.getTotalCost() == null
                    ? BigDecimal.ZERO
                    : service.getTotalCost();

            serviceList.add(new ServiceRow(
                    String.valueOf(service.getServiceId()),
                    customerName,
                    employeeName,
                    service.getServiceType(),
                    String.valueOf(service.getPagesQuantity()),
                    "Rs. " + totalCost.toPlainString(),
                    serviceDate
            ));
        }
    }

    
    @FXML
    private void addService(ActionEvent event) {

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/AddService.fxml"));

            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Add New Service");
            stage.setScene(new Scene(root));
            stage.setResizable(false);

            stage.setOnHidden(e -> loadServices());

            stage.show();

        } catch (IOException e) {
            showError("Error",
                    "Unable to open Add Service form: " + e.getMessage());
        }
    }

   
    @FXML
    private void searchServices(ActionEvent event) {

        String searchText = servicesSearchField.getText();

        if (searchText == null || searchText.trim().isEmpty()) {
            displayServices(allServices);
            return;
        }

        String keyword = searchText.trim().toLowerCase();

        List<Service> filteredServices = allServices.stream()
                .filter(service -> {

                    String customerName = service.getCustomerId() == null
                            ? "walk-in customer"
                            : customerNames.getOrDefault(
                                    service.getCustomerId(), "");

                    String employeeName = employeeNames.getOrDefault(
                            service.getEmployeeId(), "");

                    return String.valueOf(service.getServiceId())
                            .contains(keyword)
                            || safe(service.getServiceType()).contains(keyword)
                            || safe(service.getStatus()).contains(keyword)
                            || customerName.toLowerCase().contains(keyword)
                            || employeeName.toLowerCase().contains(keyword);
                })
                .collect(Collectors.toList());

        displayServices(filteredServices);
    }

    
    @FXML
    private void filterByDate(ActionEvent event) {

        if (allServices == null) {
            return;
        }

        LocalDate selectedDate = serviceDateFilter.getValue();

        if (selectedDate == null) {
            displayServices(allServices);
            return;
        }

        List<Service> filteredServices = allServices.stream()
                .filter(service ->
                        service.getServiceDate() != null
                        && service.getServiceDate().toLocalDate()
                                .equals(selectedDate))
                .collect(Collectors.toList());

        displayServices(filteredServices);
    }

    
    @FXML
    private void viewServiceDetails(ActionEvent event) {

        ServiceRow selectedRow =
                servicesTable.getSelectionModel().getSelectedItem();

        if (selectedRow == null) {
            showWarning("Please select a service first.");
            return;
        }

        try {
            int serviceId = Integer.parseInt(
                    selectedRow.serviceIdProperty().get());

            Service service = ServiceDAO.getServiceById(serviceId);

            if (service == null) {
                showWarning("Service not found.");
                return;
            }

            String customerName = service.getCustomerId() == null
                    ? "Walk-in Customer"
                    : customerNames.getOrDefault(
                            service.getCustomerId(), "Unknown Customer");

            String employeeName = employeeNames.getOrDefault(
                    service.getEmployeeId(), "Unknown Employee");

            String details =
                    "Service ID: " + service.getServiceId() + "\n\n" +
                    "Customer: " + customerName + "\n" +
                    "Employee: " + employeeName + "\n" +
                    "Service Type: " + service.getServiceType() + "\n" +
                    "Pages Quantity: " + service.getPagesQuantity() + "\n" +
                    "Price Per Unit: Rs. " + service.getPricePerUnit() + "\n" +
                    "Total Cost: Rs. " + service.getTotalCost() + "\n" +
                    "Service Date: " + service.getServiceDate() + "\n" +
                    "Status: " + service.getStatus();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Service Details");
            alert.setHeaderText("Service Information");
            alert.setContentText(details);
            alert.showAndWait();

        } catch (SQLException e) {
            showError("Database Error", e.getMessage());
        }
    }

    
    
    @FXML
    private void printServiceReport(ActionEvent event) {

        if (serviceList.isEmpty()) {
            showWarning("There are no services to print.");
            return;
        }

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Print Service Report");
        confirmation.setHeaderText("Print Service Report?");
        confirmation.setContentText(
                "Do you want to print the currently displayed service records?"
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                != ButtonType.OK) {
            return;
        }

        PrinterJob printerJob = PrinterJob.createPrinterJob();

        if (printerJob == null) {
            showError("Print Error", "No printer is available.");
            return;
        }

        if (!printerJob.showPrintDialog(
                servicesRoot.getScene().getWindow())) {
            printerJob.cancelJob();
            return;
        }

        try {

 
            PageLayout pageLayout = printerJob.getPrinter().createPageLayout(
                    Paper.A4,
                    PageOrientation.LANDSCAPE,
                    20, 20, 20, 20
            );

            printerJob.getJobSettings().setPageLayout(pageLayout);

            
            Label title = new Label("DT MOBILE & BOOKSHOP");
            title.setFont(Font.font("System", FontWeight.BOLD, 20));

            Label subtitle = new Label("SERVICE MANAGEMENT REPORT");
            subtitle.setFont(Font.font("System", FontWeight.BOLD, 15));

            Label dateLabel = new Label(
                    "Generated Date: " +
                    LocalDate.now().format(
                            DateTimeFormatter.ofPattern("dd MMMM yyyy")
                    )
            );

            VBox heading = new VBox(5, title, subtitle, dateLabel);
            heading.setAlignment(Pos.CENTER);
            heading.setPadding(new Insets(10, 0, 15, 0));

        
            TableView<ServiceRow> printTable = new TableView<>();

            printTable.getColumns().addAll(

                    createServicePrintColumn(
                            "Service ID", 70,
                            ServiceRow::serviceIdProperty
                    ),

                    createServicePrintColumn(
                            "Customer", 130,
                            ServiceRow::customerProperty
                    ),

                    createServicePrintColumn(
                            "Employee", 130,
                            ServiceRow::employeeProperty
                    ),

                    createServicePrintColumn(
                            "Service Type", 120,
                            ServiceRow::serviceTypeProperty
                    ),

                    createServicePrintColumn(
                            "Quantity", 75,
                            ServiceRow::pagesQuantityProperty
                    ),

                    createServicePrintColumn(
                            "Total Cost", 100,
                            ServiceRow::totalCostProperty
                    ),

                    createServicePrintColumn(
                            "Service Date", 130,
                            ServiceRow::serviceDateProperty
                    )
            );

          
            printTable.setItems(
                    FXCollections.observableArrayList(serviceList)
            );

            printTable.setColumnResizePolicy(
                    TableView.CONSTRAINED_RESIZE_POLICY
            );

            printTable.setFixedCellSize(28);

        
            BigDecimal totalIncome = allServices.stream()
                    .filter(service -> serviceList.stream().anyMatch(row ->
                            row.serviceIdProperty().get().equals(
                                    String.valueOf(service.getServiceId())
                            )
                    ))
                    .map(service -> service.getTotalCost() == null
                            ? BigDecimal.ZERO
                            : service.getTotalCost())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Label summary = new Label(
                    "Total Services: " + serviceList.size()
                    + "                    Total Service Income: Rs. "
                    + totalIncome.toPlainString()
            );

            summary.setFont(Font.font("System", FontWeight.BOLD, 12));
            summary.setPadding(new Insets(15, 0, 5, 0));

            VBox printContent = new VBox(
                    heading, printTable, summary
            );

            printContent.setPadding(new Insets(15));
            printContent.setPrefWidth(pageLayout.getPrintableWidth());
            printContent.setPrefHeight(pageLayout.getPrintableHeight());

            VBox.setVgrow(printTable, Priority.ALWAYS);

            boolean success = printerJob.printPage(
                    pageLayout, printContent
            );

            if (success) {
                printerJob.endJob();
                showInformation("Service report sent to printer successfully.");
            } else {
                printerJob.cancelJob();
                showError("Print Error", "Unable to print service report.");
            }

        } catch (Exception e) {

            printerJob.cancelJob();
            showError("Print Error",
                    "Unable to prepare service report: " + e.getMessage());
        }
    }

    private TableColumn<ServiceRow, String> createServicePrintColumn(
            String heading,
            double width,
            java.util.function.Function<ServiceRow,
                    SimpleStringProperty> valueFactory) {

        TableColumn<ServiceRow, String> column =
                new TableColumn<>(heading);

        column.setPrefWidth(width);

        column.setCellValueFactory(data ->
                valueFactory.apply(data.getValue())
        );

        return column;
    }


  
    private void resetFilters() {
        servicesSearchField.clear();
        serviceDateFilter.setValue(null);
        displayServices(allServices);
    }

    private String safe(String value) {
        return value == null ? "" : value.toLowerCase();
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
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


    public static class ServiceRow {

        private final SimpleStringProperty serviceId;
        private final SimpleStringProperty customer;
        private final SimpleStringProperty employee;
        private final SimpleStringProperty serviceType;
        private final SimpleStringProperty pagesQuantity;
        private final SimpleStringProperty totalCost;
        private final SimpleStringProperty serviceDate;

        public ServiceRow(String serviceId, String customer,
                          String employee, String serviceType,
                          String pagesQuantity, String totalCost,
                          String serviceDate) {

            this.serviceId = new SimpleStringProperty(serviceId);
            this.customer = new SimpleStringProperty(customer);
            this.employee = new SimpleStringProperty(employee);
            this.serviceType = new SimpleStringProperty(serviceType);
            this.pagesQuantity = new SimpleStringProperty(pagesQuantity);
            this.totalCost = new SimpleStringProperty(totalCost);
            this.serviceDate = new SimpleStringProperty(serviceDate);
        }

        public SimpleStringProperty serviceIdProperty() {
            return serviceId;
        }

        public SimpleStringProperty customerProperty() {
            return customer;
        }

        public SimpleStringProperty employeeProperty() {
            return employee;
        }

        public SimpleStringProperty serviceTypeProperty() {
            return serviceType;
        }

        public SimpleStringProperty pagesQuantityProperty() {
            return pagesQuantity;
        }

        public SimpleStringProperty totalCostProperty() {
            return totalCost;
        }

        public SimpleStringProperty serviceDateProperty() {
            return serviceDate;
        }
    }
}
