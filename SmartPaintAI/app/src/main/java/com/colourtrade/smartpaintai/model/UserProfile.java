package com.colourtrade.smartpaintai.model;

import com.google.gson.annotations.SerializedName;

public class UserProfile {
    private int id;
    private String name;
    private String email;

    @SerializedName("shop_name")
    private String shopName;

    @SerializedName("contact_no")
    private String contactNo;

    @SerializedName("gst_no")
    private String gstNo;

    private String location;

    @SerializedName("created_at")
    private String createdAt;

    public int getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getShopName() { return shopName; }
    public String getContactNo() { return contactNo; }
    public String getGstNo() { return gstNo; }
    public String getLocation() { return location; }
    public String getCreatedAt() { return createdAt; }
}
