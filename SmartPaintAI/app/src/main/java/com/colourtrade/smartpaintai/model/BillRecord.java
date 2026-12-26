package com.colourtrade.smartpaintai.model;

public class BillRecord {
    private final int id;
    private final String invoiceNo;
    private final String customerName;
    private final double subtotal;
    private final double discount;
    private final double gstAmount;
    private final double grandTotal;
    private final String paymentMethod;
    private final String billDate;

    public BillRecord(int id, String invoiceNo, String customerName, double subtotal,
                      double discount, double gstAmount, double grandTotal,
                      String paymentMethod, String billDate) {
        this.id = id;
        this.invoiceNo = invoiceNo;
        this.customerName = customerName;
        this.subtotal = subtotal;
        this.discount = discount;
        this.gstAmount = gstAmount;
        this.grandTotal = grandTotal;
        this.paymentMethod = paymentMethod;
        this.billDate = billDate;
    }

    public int getId() { return id; }
    public String getInvoiceNo() { return invoiceNo; }
    public String getCustomerName() { return customerName; }
    public double getSubtotal() { return subtotal; }
    public double getDiscount() { return discount; }
    public double getGstAmount() { return gstAmount; }
    public double getGrandTotal() { return grandTotal; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getBillDate() { return billDate; }
}
