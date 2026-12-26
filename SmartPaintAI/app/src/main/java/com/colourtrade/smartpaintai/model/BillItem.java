package com.colourtrade.smartpaintai.model;

public class BillItem {
    private final int itemId;
    private final String itemName;
    private final String color;
    private final double unitPrice;
    private int quantity;
    private final int maxStock;

    public BillItem(int itemId, String itemName, String color, double unitPrice, int quantity, int maxStock) {
        this.itemId = itemId;
        this.itemName = itemName;
        this.color = color;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.maxStock = maxStock;
    }

    public int getItemId() { return itemId; }
    public String getItemName() { return itemName; }
    public String getColor() { return color; }
    public double getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public int getMaxStock() { return maxStock; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getLineTotal() { return unitPrice * quantity; }
    public String getDisplayName() { return itemName + (color != null && !color.isEmpty() ? " (" + color + ")" : ""); }
}
