package lk.ijse.dtmobilebookshop.model;

import java.time.LocalDateTime;
import java.math.BigDecimal;

public class Service {
    private int serviceId;
    private Integer customerId;
    private int employeeId;
    private String serviceType;
    private int pagesQuantity;
    private BigDecimal pricePerUnit;
    private BigDecimal totalCost;
    private LocalDateTime serviceDate;
    private String status;

    public Service() {
    }

    public Service(int serviceId, Integer customerId, int employeeId,
                   String serviceType, int pagesQuantity,
                   BigDecimal pricePerUnit, BigDecimal totalCost,
                   LocalDateTime serviceDate, String status) {
        this.serviceId = serviceId;
        this.customerId = customerId;
        this.employeeId = employeeId;
        this.serviceType = serviceType;
        this.pagesQuantity = pagesQuantity;
        this.pricePerUnit = pricePerUnit;
        this.totalCost = totalCost;
        this.serviceDate = serviceDate;
        this.status = status;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(int employeeId) {
        this.employeeId = employeeId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public int getPagesQuantity() {
        return pagesQuantity;
    }

    public void setPagesQuantity(int pagesQuantity) {
        this.pagesQuantity = pagesQuantity;
    }

    public BigDecimal getPricePerUnit() {
        return pricePerUnit;
    }

    public void setPricePerUnit(BigDecimal pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public LocalDateTime getServiceDate() {
        return serviceDate;
    }

    public void setServiceDate(LocalDateTime serviceDate) {
        this.serviceDate = serviceDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    
}
