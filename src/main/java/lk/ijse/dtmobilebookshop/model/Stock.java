package lk.ijse.dtmobilebookshop.model;

import java.time.LocalDate;

public class Stock {

    private int stockId;
    private int productId;
    private int quantityOnHand;
    private int reorderLevel;
    private LocalDate lastRestocked;
    private String location;

    public Stock() {
    }

    public Stock(int stockId, int productId,
                 int quantityOnHand, int reorderLevel,
                 LocalDate lastRestocked, String location) {

        this.stockId = stockId;
        this.productId = productId;
        this.quantityOnHand = quantityOnHand;
        this.reorderLevel = reorderLevel;
        this.lastRestocked = lastRestocked;
        this.location = location;
    }

    public int getStockId() {
        return stockId;
    }

    public void setStockId(int stockId) {
        this.stockId = stockId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantityOnHand() {
        return quantityOnHand;
    }

    public void setQuantityOnHand(int quantityOnHand) {
        this.quantityOnHand = quantityOnHand;
    }

    public int getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public LocalDate getLastRestocked() {
        return lastRestocked;
    }

    public void setLastRestocked(LocalDate lastRestocked) {
        this.lastRestocked = lastRestocked;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }
    
    
}
