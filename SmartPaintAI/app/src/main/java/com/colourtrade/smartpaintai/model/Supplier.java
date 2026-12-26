package com.colourtrade.smartpaintai.model;

public class Supplier {
    private int id;
    private String name;
    private String contact;
    private String category;
    private String email = "";
    private String address = "";
    private String company = "";

    public Supplier(int id, String name, String contact, String category) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.category = category;
    }

    public Supplier(int id, String name, String contact, String category,
                    String email, String address, String company) {
        this(id, name, contact, category);
        this.email = email != null ? email : "";
        this.address = address != null ? address : "";
        this.company = company != null ? company : "";
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getContact() { return contact; }
    public String getCategory() { return category; }
    public String getEmail() { return email != null ? email : ""; }
    public String getAddress() { return address != null ? address : ""; }
    public String getCompany() { return company != null ? company : ""; }
}
