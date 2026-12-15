package lk.ijse.dtmobilebookshop.controller;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import javafx.print.PrinterJob;

import lk.ijse.dtmobilebookshop.dao.SaleDAO;
import lk.ijse.dtmobilebookshop.dao.PurchaseDAO;
import lk.ijse.dtmobilebookshop.dao.ProductDAO;
import lk.ijse.dtmobilebookshop.dao.CustomerDAO;
import lk.ijse.dtmobilebookshop.dao.StockDAO;

import lk.ijse.dtmobilebookshop.model.Sale;
import lk.ijse.dtmobilebookshop.model.Purchase;
import lk.ijse.dtmobilebookshop.model.Product;
import lk.ijse.dtmobilebookshop.model.Customer;
import lk.ijse.dtmobilebookshop.model.Stock;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class ReportController implements Initializable {

    @FXML
    private ComboBox<String> reportTypeComboBox;

    @FXML
    private DatePicker fromDatePicker;

    @FXML
    private DatePicker toDatePicker;

    @FXML
    private Label totalRecordsValueLabel;

    @FXML
    private Label totalAmountValueLabel;

    @FXML
    private Label reportStatusValueLabel;

    @FXML
    private TableView<ReportRow> reportTable;

    @FXML
    private TableColumn<ReportRow, String> colReportId;

    @FXML
    private TableColumn<ReportRow, String> colReportName;

    @FXML
    private TableColumn<ReportRow, String> colReportDate;

    @FXML
    private TableColumn<ReportRow, String> colReportCategory;

    @FXML
    private TableColumn<ReportRow, String> colReportAmount;

    private final ObservableList<ReportRow> reportList =
            FXCollections.observableArrayList();

    private ProductDAO productDAO;
    private CustomerDAO customerDAO;

    private BigDecimal reportTotal = BigDecimal.ZERO;

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        reportTypeComboBox.setItems(
                FXCollections.observableArrayList(
                        "Sales Report",
                        "Purchase Report",
                        "Product Report",
                        "Customer Report",
                        "Stock Report"
                )
        );

        reportTypeComboBox.setValue("Sales Report");

        configureTable();

        try {
            productDAO = new ProductDAO();
            customerDAO = new CustomerDAO();

            generateReport();

        } catch (SQLException e) {
            showError("Database connection error", e.getMessage());
        }
    }

    
    private void configureTable() {

        colReportId.setCellValueFactory(
                new PropertyValueFactory<>("reportId"));

        colReportName.setCellValueFactory(
                new PropertyValueFactory<>("reportName"));

        colReportDate.setCellValueFactory(
                new PropertyValueFactory<>("reportDate"));

        colReportCategory.setCellValueFactory(
                new PropertyValueFactory<>("reportCategory"));

        colReportAmount.setCellValueFactory(
                new PropertyValueFactory<>("reportAmount"));

        reportTable.setItems(reportList);
    }

    
    @FXML
    private void generateReport() {

        if (reportTypeComboBox.getValue() == null) {
            showWarning("Please select a report type.");
            return;
        }

        LocalDate fromDate = fromDatePicker.getValue();
        LocalDate toDate = toDatePicker.getValue();

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {

            showWarning("From date cannot be after the To date.");
            return;
        }

        reportList.clear();
        reportTotal = BigDecimal.ZERO;

        String reportType = reportTypeComboBox.getValue();

        try {

            switch (reportType) {

                case "Sales Report":
                    loadSalesReport(fromDate, toDate);
                    break;

                case "Purchase Report":
                    loadPurchaseReport(fromDate, toDate);
                    break;

                case "Product Report":
                    loadProductReport();
                    break;

                case "Customer Report":
                    loadCustomerReport(fromDate, toDate);
                    break;

                case "Stock Report":
                    loadStockReport(fromDate, toDate);
                    break;

                default:
                    showWarning("Invalid report type.");
                    return;
            }

            updateSummary();

        } catch (SQLException e) {
            showError("Report generation failed", e.getMessage());
        }
    }

   
    private void loadSalesReport(
            LocalDate fromDate, LocalDate toDate) throws SQLException {

        List<Sale> sales = SaleDAO.getAllSales();

        for (Sale sale : sales) {

            LocalDateTime saleDate = sale.getSaleDate();

            if (saleDate == null) {
                continue;
            }

            LocalDate date = saleDate.toLocalDate();

            if (!isDateAllowed(date, fromDate, toDate)) {
                continue;
            }

            BigDecimal amount = sale.getTotalAmount() == null
                    ? BigDecimal.ZERO : sale.getTotalAmount();

            reportList.add(new ReportRow(
                    String.valueOf(sale.getSaleId()),
                    "Sale #" + sale.getSaleId(),
                    date.toString(),
                    sale.getPaymentMethod() == null
                            ? "-" : sale.getPaymentMethod(),
                    formatMoney(amount)
            ));

            reportTotal = reportTotal.add(amount);
        }
    }


    private void loadPurchaseReport(
            LocalDate fromDate, LocalDate toDate) throws SQLException {

        List<Purchase> purchases = PurchaseDAO.getAllPurchases();

        for (Purchase purchase : purchases) {

            LocalDateTime purchaseDate = purchase.getPurchaseDate();

            if (purchaseDate == null) {
                continue;
            }

            LocalDate date = purchaseDate.toLocalDate();

            if (!isDateAllowed(date, fromDate, toDate)) {
                continue;
            }

            BigDecimal amount = purchase.getTotalAmount() == null
                    ? BigDecimal.ZERO : purchase.getTotalAmount();

            reportList.add(new ReportRow(
                    String.valueOf(purchase.getPurchaseId()),
                    "Purchase #" + purchase.getPurchaseId(),
                    date.toString(),
                    purchase.getStatus() == null
                            ? "-" : purchase.getStatus(),
                    formatMoney(amount)
            ));

            reportTotal = reportTotal.add(amount);
        }
    }

    
    private void loadProductReport() throws SQLException {

        List<Product> products = productDAO.getAllProducts();

        for (Product product : products) {

            BigDecimal sellingPrice =
                    BigDecimal.valueOf(product.getSellingPrice());

            reportList.add(new ReportRow(
                    String.valueOf(product.getProductId()),
                    product.getProductName(),
                    product.getSku(),
                    product.getProductType() == null
                            ? "-" : product.getProductType(),
                    formatMoney(sellingPrice)
            ));

            reportTotal = reportTotal.add(sellingPrice);
        }
    }

    
    private void loadCustomerReport(
            LocalDate fromDate, LocalDate toDate) throws SQLException {

        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {

            LocalDate memberSince = customer.getMemberSince();

            if (memberSince != null
                    && !isDateAllowed(memberSince, fromDate, toDate)) {
                continue;
            }

            if (memberSince == null
                    && (fromDate != null || toDate != null)) {
                continue;
            }

            reportList.add(new ReportRow(
                    String.valueOf(customer.getCustomerId()),
                    customer.getCustomerName(),
                    memberSince == null ? "-" : memberSince.toString(),
                    customer.getPhone() == null
                            ? "-" : customer.getPhone(),
                    "-"
            ));
        }
    }

    
    private void loadStockReport(
            LocalDate fromDate, LocalDate toDate) throws SQLException {

        List<Stock> stocks = StockDAO.getAllStock();
        List<Product> products = productDAO.getAllProducts();

        Map<Integer, Product> productMap = new HashMap<>();

        for (Product product : products) {
            productMap.put(product.getProductId(), product);
        }

        for (Stock stock : stocks) {

            LocalDate restockedDate = stock.getLastRestocked();

            if (restockedDate != null
                    && !isDateAllowed(restockedDate, fromDate, toDate)) {
                continue;
            }

            if (restockedDate == null
                    && (fromDate != null || toDate != null)) {
                continue;
            }

            Product product = productMap.get(stock.getProductId());

            String productName = product == null
                    ? "Product #" + stock.getProductId()
                    : product.getProductName();

            BigDecimal buyingPrice = product == null
                    ? BigDecimal.ZERO
                    : BigDecimal.valueOf(product.getBuyingPrice());

            BigDecimal stockValue = buyingPrice.multiply(
                    BigDecimal.valueOf(stock.getQuantityOnHand())
            );

            reportList.add(new ReportRow(
                    String.valueOf(stock.getStockId()),
                    productName,
                    restockedDate == null ? "-" : restockedDate.toString(),
                    "Qty: " + stock.getQuantityOnHand()
                            + " | Reorder: " + stock.getReorderLevel(),
                    formatMoney(stockValue)
            ));

            reportTotal = reportTotal.add(stockValue);
        }
    }


    private boolean isDateAllowed(
            LocalDate date, LocalDate fromDate, LocalDate toDate) {

        if (fromDate != null && date.isBefore(fromDate)) {
            return false;
        }

        if (toDate != null && date.isAfter(toDate)) {
            return false;
        }

        return true;
    }

   
    private void updateSummary() {

        totalRecordsValueLabel.setText(
                String.valueOf(reportList.size())
        );

        totalAmountValueLabel.setText(
                formatMoney(reportTotal)
        );

        reportStatusValueLabel.setText("Generated");
    }

    private String formatMoney(BigDecimal amount) {
        return "Rs. " + amount.setScale(
                2, java.math.RoundingMode.HALF_UP);
    }

    
    @FXML
    private void exportPdf() {

        if (!checkReportAvailable()) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save PDF Report");
        fileChooser.setInitialFileName("Report.pdf");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "PDF Files", "*.pdf"));

        File file = fileChooser.showSaveDialog(getWindow());

        if (file == null) {
            return;
        }

        Document document = new Document();

        try {

            PdfWriter.getInstance(
                    document, new FileOutputStream(file));

            document.open();

            Font titleFont = new Font(
                    Font.HELVETICA, 18, Font.BOLD);

            document.add(new Paragraph(
                    "DT Mobile Bookshop Management System",
                    titleFont
            ));

            document.add(new Paragraph(" "));
            document.add(new Paragraph(
                    reportTypeComboBox.getValue()));
            document.add(new Paragraph(
                    "Generated Date: " + LocalDate.now()));
            document.add(new Paragraph(
                    "Total Records: " + reportList.size()));
            document.add(new Paragraph(
                    "Total Amount: " + formatMoney(reportTotal)));

            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            table.addCell(new Phrase("ID"));
            table.addCell(new Phrase("Name"));
            table.addCell(new Phrase("Date"));
            table.addCell(new Phrase("Category"));
            table.addCell(new Phrase("Amount"));

            for (ReportRow row : reportList) {

                table.addCell(row.getReportId());
                table.addCell(row.getReportName());
                table.addCell(row.getReportDate());
                table.addCell(row.getReportCategory());
                table.addCell(row.getReportAmount());
            }

            document.add(table);
            document.close();

            showInformation("PDF report exported successfully.");

        } catch (DocumentException | IOException e) {

            if (document.isOpen()) {
                document.close();
            }

            showError("PDF export failed", e.getMessage());
        }
    }

    
    @FXML
    private void exportExcel() {

        if (!checkReportAvailable()) {
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Excel Report");
        fileChooser.setInitialFileName("Report.xlsx");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "Excel Files", "*.xlsx"));

        File file = fileChooser.showSaveDialog(getWindow());

        if (file == null) {
            return;
        }

        try (Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Report");

            Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue(
                    "DT Mobile Bookshop Management System");

            Row typeRow = sheet.createRow(1);
            typeRow.createCell(0).setCellValue(
                    reportTypeComboBox.getValue());

            Row summaryRow = sheet.createRow(2);
            summaryRow.createCell(0).setCellValue(
                    "Total Records: " + reportList.size());
            summaryRow.createCell(1).setCellValue(
                    "Total Amount: " + formatMoney(reportTotal));

            Row headerRow = sheet.createRow(4);

            String[] headers = {
                    "ID", "Name", "Date", "Category", "Amount"
            };

            for (int i = 0; i < headers.length; i++) {
                headerRow.createCell(i).setCellValue(headers[i]);
            }

            CellStyle headerStyle = workbook.createCellStyle();

            org.apache.poi.ss.usermodel.Font font =
                    workbook.createFont();

            font.setBold(true);
            headerStyle.setFont(font);

            for (int i = 0; i < headers.length; i++) {
                headerRow.getCell(i).setCellStyle(headerStyle);
            }

            int rowNumber = 5;

            for (ReportRow reportRow : reportList) {

                Row row = sheet.createRow(rowNumber++);

                row.createCell(0).setCellValue(
                        reportRow.getReportId());

                row.createCell(1).setCellValue(
                        reportRow.getReportName());

                row.createCell(2).setCellValue(
                        reportRow.getReportDate());

                row.createCell(3).setCellValue(
                        reportRow.getReportCategory());

                row.createCell(4).setCellValue(
                        reportRow.getReportAmount());
            }

            for (int i = 0; i < 5; i++) {
                sheet.autoSizeColumn(i);
            }

            try (FileOutputStream outputStream =
                         new FileOutputStream(file)) {

                workbook.write(outputStream);
            }

            showInformation("Excel report exported successfully.");

        } catch (IOException e) {
            showError("Excel export failed", e.getMessage());
        }
    }

    
    @FXML
    private void printReport() {

        if (!checkReportAvailable()) {
            return;
        }

        PrinterJob printerJob = PrinterJob.createPrinterJob();

        if (printerJob == null) {
            showWarning("No printer is available.");
            return;
        }

        boolean proceed = printerJob.showPrintDialog(getWindow());
                if (proceed) {

            boolean printed = printerJob.printPage(reportTable);

            if (printed) {
                printerJob.endJob();
                showInformation("Report sent to printer.");
            } else {
                showError("Print failed",
                        "Unable to print the report.");
                printerJob.cancelJob();
            }
        }
    }

    private boolean checkReportAvailable() {

        if (reportList.isEmpty()) {
            showWarning("There is no report data to export.");
            return false;
        }

        return true;
    }

    private Window getWindow() {

        return reportTable.getScene().getWindow();
    }

    
    private void showInformation(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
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

    
    public static class ReportRow {

        private final javafx.beans.property.SimpleStringProperty reportId;
        private final javafx.beans.property.SimpleStringProperty reportName;
        private final javafx.beans.property.SimpleStringProperty reportDate;
        private final javafx.beans.property.SimpleStringProperty reportCategory;
        private final javafx.beans.property.SimpleStringProperty reportAmount;

        public ReportRow(
                String reportId,
                String reportName,
                String reportDate,
                String reportCategory,
                String reportAmount) {

            this.reportId =
                    new javafx.beans.property.SimpleStringProperty(reportId);

            this.reportName =
                    new javafx.beans.property.SimpleStringProperty(reportName);

            this.reportDate =
                    new javafx.beans.property.SimpleStringProperty(reportDate);

            this.reportCategory =
                    new javafx.beans.property.SimpleStringProperty(reportCategory);

            this.reportAmount =
                    new javafx.beans.property.SimpleStringProperty(reportAmount);
        }

        public javafx.beans.property.StringProperty reportIdProperty() {
            return reportId;
        }

        public javafx.beans.property.StringProperty reportNameProperty() {
            return reportName;
        }

        public javafx.beans.property.StringProperty reportDateProperty() {
            return reportDate;
        }

        public javafx.beans.property.StringProperty reportCategoryProperty() {
            return reportCategory;
        }

        public javafx.beans.property.StringProperty reportAmountProperty() {
            return reportAmount;
        }

        public String getReportId() {
            return reportId.get();
        }

        public String getReportName() {
            return reportName.get();
        }

        public String getReportDate() {
            return reportDate.get();
        }

        public String getReportCategory() {
            return reportCategory.get();
        }

        public String getReportAmount() {
            return reportAmount.get();
        }
    }
}
