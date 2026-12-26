package com.colourtrade.smartpaintai.model;

public class Customer {
    private int id;
    private String name;
    private String phone;
    private int points;
    private String email = "";
    private String address = "";

    public Customer(int id, String name, String phone, int points) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.points = points;
    }

    public Customer(int id, String name, String phone, int points, String email, String address) {
        this(id, name, phone, points);
        this.email = email != null ? email : "";
        this.address = address != null ? address : "";
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public int getPoints() { return points; }
    public String getEmail() { return email != null ? email : ""; }
    public String getAddress() { return address != null ? address : ""; }

    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setPoints(int points) { this.points = points; }
    public void setEmail(String email) { this.email = email; }
    public void setAddress(String address) { this.address = address; }
}
