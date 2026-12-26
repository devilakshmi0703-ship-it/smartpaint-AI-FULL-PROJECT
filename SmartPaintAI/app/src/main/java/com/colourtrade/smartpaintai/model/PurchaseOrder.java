package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;

public class PurchaseOrder {
    private int id;

    @SerializedName("supplier_name")
    private String supplierName;

    @SerializedName("item_name")
    private String itemName;

    private int quantity;

    @SerializedName("total_cost")
    private double totalCost;

    @SerializedName("order_date")
    private String orderDate;

    private String status;

    @SerializedName("unit_cost")
    private double unitCost;

    @SerializedName("stock_updated")
    private int stockUpdated;

    public PurchaseOrder(int id, String supplierName, String itemName, int quantity,
                         double totalCost, String orderDate, String status) {
        this.id = id;
        this.supplierName = supplierName;
        this.itemName = itemName;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.orderDate = orderDate;
        this.status = status;
        this.unitCost = quantity > 0 ? totalCost / quantity : 0;
        this.stockUpdated = "Received".equalsIgnoreCase(status) ? 1 : 0;
    }

    public PurchaseOrder(int id, String supplierName, String itemName, int quantity,
                         double totalCost, String orderDate, String status,
                         double unitCost, int stockUpdated) {
        this(id, supplierName, itemName, quantity, totalCost, orderDate, status);
        this.unitCost = unitCost;
        this.stockUpdated = stockUpdated;
    }

    public int getId() { return id; }
    public String getSupplierName() { return supplierName; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public double getTotalCost() { return totalCost; }
    public String getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public double getUnitCost() { return unitCost; }
    public boolean isStockUpdated() { return stockUpdated != 0; }
}
