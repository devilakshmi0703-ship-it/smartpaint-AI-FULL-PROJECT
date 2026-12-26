package com.colourtrade.smartpaintai.model;

import java.util.List;

public class SearchResults {
    private List<Item> products;
    private List<Customer> customers;
    private List<Supplier> suppliers;
    private List<Employee> employees;

    public List<Item> getProducts() { return products; }
    public List<Customer> getCustomers() { return customers; }
    public List<Supplier> getSuppliers() { return suppliers; }
    public List<Employee> getEmployees() { return employees; }
}
