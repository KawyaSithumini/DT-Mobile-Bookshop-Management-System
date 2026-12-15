package lk.ijse.dtmobilebookshop.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Purchase {
    private int purchaseId;
    private int supplierId;
    private int employeeId;
    private LocalDateTime purchaseDate;
    private BigDecimal totalAmount;
    private String status;

    public Purchase() {
    }

    public Purchase(int purchaseId, int supplierId, int employeeId,
                    LocalDateTime purchaseDate,
                    BigDecimal totalAmount, String status) {
        this.purchaseId = purchaseId;
        this.supplierId = supplierId;
        this.employeeId = employeeId;
        this.purchaseDate = purchaseDate;
        this.totalAmount = totalAmount;
        this.status = status;
    }

    public int getPurchaseId() {
        return purchaseId;
    }

    public void setPurchaseId(int purchaseId) {
        this.purchaseId = purchaseId;
    }

    public int getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(int supplierId) {
        this.supplierId = supplierId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public LocalDateTime getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDateTime purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    
}
