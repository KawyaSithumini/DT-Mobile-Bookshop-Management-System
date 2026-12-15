
package lk.ijse.dtmobilebookshop.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Report {

    private int reportId;
    private String description;
    private LocalDate reportDate;
    private String category;
    private BigDecimal amount;

    public Report() {
    }

    public Report(int reportId, String description,
                  LocalDate reportDate, String category,
                  BigDecimal amount) {
        this.reportId = reportId;
        this.description = description;
        this.reportDate = reportDate;
        this.category = category;
        this.amount = amount;
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public void setReportDate(LocalDate reportDate) {
        this.reportDate = reportDate;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}
