package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;

public class Expense {
    private int id;
    private String title;
    private String category;
    private double amount;
    private String date;
    @SerializedName("payment_method")
    private String paymentMethod = "Cash";
    private String description = "";

    public Expense(int id, String title, String category, double amount, String date) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.amount = amount;
        this.date = date;
    }

    public Expense(int id, String title, String category, double amount, String date,
                   String paymentMethod, String description) {
        this(id, title, category, amount, date);
        this.paymentMethod = paymentMethod != null && !paymentMethod.isEmpty() ? paymentMethod : "Cash";
        this.description = description != null ? description : "";
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public String getDate() { return date; }
    public String getPaymentMethod() { return paymentMethod != null ? paymentMethod : "Cash"; }
    public String getDescription() { return description != null ? description : ""; }
}
