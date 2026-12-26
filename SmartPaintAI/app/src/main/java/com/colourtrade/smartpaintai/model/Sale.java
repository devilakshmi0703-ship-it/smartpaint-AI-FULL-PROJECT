package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;

public class Sale {
    private int id;

    @SerializedName("item_name")
    private String itemName;

    private int quantity;

    @SerializedName("total_price")
    private double totalPrice;

    @SerializedName("sale_date")
    private String date;

    @SerializedName("customer_name")
    private String customerName = "Walk-in";

    @SerializedName("payment_method")
    private String paymentMethod = "Cash";

    @SerializedName("invoice_no")
    private String invoiceNo = "";

    public Sale(int id, String itemName, int quantity, double totalPrice, String date) {
        this.id = id;
        this.itemName = itemName;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.date = date;
    }

    public Sale(int id, String itemName, int quantity, double totalPrice, String date,
                String customerName, String paymentMethod, String invoiceNo) {
        this(id, itemName, quantity, totalPrice, date);
        this.customerName = customerName != null && !customerName.isEmpty() ? customerName : "Walk-in";
        this.paymentMethod = paymentMethod != null && !paymentMethod.isEmpty() ? paymentMethod : "Cash";
        this.invoiceNo = invoiceNo != null ? invoiceNo : "";
    }

    public int getId() { return id; }
    public String getItemName() { return itemName; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
    public String getDate() { return date; }
    public String getCustomerName() { return customerName != null ? customerName : "Walk-in"; }
    public String getPaymentMethod() { return paymentMethod != null ? paymentMethod : "Cash"; }
    public String getInvoiceNo() { return invoiceNo != null ? invoiceNo : ""; }
}
