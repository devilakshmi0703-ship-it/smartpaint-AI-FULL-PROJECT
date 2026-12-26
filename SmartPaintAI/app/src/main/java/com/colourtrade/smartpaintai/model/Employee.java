package com.colourtrade.smartpaintai.model;

public class Employee {
    private int id;
    private String name;
    private String role;
    private String status;
    private String phone = "";
    private String email = "";
    private int active = 1;

    public Employee(int id, String name, String role, String status) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.status = status;
    }

    public Employee(int id, String name, String role, String status,
                    String phone, String email, int active) {
        this(id, name, role, status);
        this.phone = phone != null ? phone : "";
        this.email = email != null ? email : "";
        this.active = active;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getStatus() { return status; }
    public String getPhone() { return phone != null ? phone : ""; }
    public String getEmail() { return email != null ? email : ""; }
    public boolean isActive() { return active != 0; }
}
