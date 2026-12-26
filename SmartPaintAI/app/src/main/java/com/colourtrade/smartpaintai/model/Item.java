package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;

public class Item {
    private int id;
    private String name;
    private String color;
    private double price;
    private int quantity;
    private String brand = "";
    private String category = "Interior";
    @SerializedName("color_code")
    private String colorCode = "#1A237E";
    @SerializedName("paint_size")
    private String paintSize = "1L";
    @SerializedName("purchase_price")
    private double purchasePrice = 0;
    @SerializedName("min_stock")
    private int minStock = 5;

    public Item(int id, String name, String color, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.price = price;
        this.quantity = quantity;
    }

    public Item(String name, String color, double price, int quantity) {
        this.name = name;
        this.color = color;
        this.price = price;
        this.quantity = quantity;
    }

    public Item(int id, String name, String color, double price, int quantity,
                String brand, String category, String colorCode, String paintSize,
                double purchasePrice, int minStock) {
        this(id, name, color, price, quantity);
        this.brand = brand != null ? brand : "";
        this.category = category != null && !category.isEmpty() ? category : "Interior";
        this.colorCode = colorCode != null && !colorCode.isEmpty() ? colorCode : "#1A237E";
        this.paintSize = paintSize != null && !paintSize.isEmpty() ? paintSize : "1L";
        this.purchasePrice = purchasePrice;
        this.minStock = minStock > 0 ? minStock : 5;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getColor() { return color; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public String getBrand() { return brand != null ? brand : ""; }
    public String getCategory() { return category != null && !category.isEmpty() ? category : "Interior"; }
    public String getColorCode() { return colorCode != null && !colorCode.isEmpty() ? colorCode : "#1A237E"; }
    public String getPaintSize() { return paintSize != null && !paintSize.isEmpty() ? paintSize : "1L"; }
    public double getPurchasePrice() { return purchasePrice; }
    public int getMinStock() { return minStock > 0 ? minStock : 5; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setColor(String color) { this.color = color; }
    public void setPrice(double price) { this.price = price; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setBrand(String brand) { this.brand = brand; }
    public void setCategory(String category) { this.category = category; }
    public void setColorCode(String colorCode) { this.colorCode = colorCode; }
    public void setPaintSize(String paintSize) { this.paintSize = paintSize; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public void setMinStock(int minStock) { this.minStock = minStock; }

    public boolean isLowStock() { return quantity > 0 && quantity <= getMinStock(); }
    public boolean isOutOfStock() { return quantity <= 0; }
}
