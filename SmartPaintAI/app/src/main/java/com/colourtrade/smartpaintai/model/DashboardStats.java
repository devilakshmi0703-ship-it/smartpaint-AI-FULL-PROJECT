package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class DashboardStats {
    @SerializedName("total_products")
    private int totalProducts;

    @SerializedName("available_stock")
    private int availableStock;

    @SerializedName("low_stock_count")
    private int lowStockCount;

    @SerializedName("out_of_stock_count")
    private int outOfStockCount;

    @SerializedName("total_customers")
    private int totalCustomers;

    @SerializedName("sales_today")
    private double salesToday;

    @SerializedName("sales_monthly")
    private double salesMonthly;

    @SerializedName("sales_total")
    private double salesTotal;

    @SerializedName("pending_orders")
    private int pendingOrders;

    @SerializedName("total_expenses")
    private double totalExpenses;

    @SerializedName("recent_sales")
    private List<Sale> recentSales;

    public int getTotalProducts() { return totalProducts; }
    public int getAvailableStock() { return availableStock; }
    public int getLowStockCount() { return lowStockCount; }
    public int getOutOfStockCount() { return outOfStockCount; }
    public int getTotalCustomers() { return totalCustomers; }
    public double getSalesToday() { return salesToday; }
    public double getSalesMonthly() { return salesMonthly; }
    public double getSalesTotal() { return salesTotal; }
    public int getPendingOrders() { return pendingOrders; }
    public double getTotalExpenses() { return totalExpenses; }
    public List<Sale> getRecentSales() { return recentSales; }
}
