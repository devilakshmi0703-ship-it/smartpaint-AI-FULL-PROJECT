package com.colourtrade.smartpaintai.network;

import com.colourtrade.smartpaintai.model.Customer;
import com.colourtrade.smartpaintai.model.DashboardStats;
import com.colourtrade.smartpaintai.model.Employee;
import com.colourtrade.smartpaintai.model.Expense;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.Palette;
import com.colourtrade.smartpaintai.model.PurchaseOrder;
import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.model.SearchResults;
import com.colourtrade.smartpaintai.model.Supplier;
import com.colourtrade.smartpaintai.model.UserProfile;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;

public interface ApiService {

    // --- AUTHENTICATION & PROFILE ---
    @FormUrlEncoded
    @POST("auth/login.php")
    Call<ApiResponse<UserProfile>> login(
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("auth/register.php")
    Call<ApiResponse<Void>> register(
            @Field("name") String name,
            @Field("email") String email,
            @Field("password") String password
    );

    @FormUrlEncoded
    @POST("auth/forgot_password.php")
    Call<ApiResponse<Void>> forgotPassword(@Field("email") String email);

    @GET("auth/get_profile.php")
    Call<ApiResponse<UserProfile>> getProfile(@Query("user_id") int userId);

    @FormUrlEncoded
    @POST("auth/update_profile.php")
    Call<ApiResponse<UserProfile>> updateProfile(
            @Field("user_id") int userId,
            @Field("name") String name,
            @Field("shop_name") String shopName,
            @Field("contact_no") String contactNo,
            @Field("gst_no") String gstNo,
            @Field("location") String location
    );

    // --- PRODUCTS ---
    @GET("products/get_products.php")
    Call<ApiResponse<List<Item>>> getProducts();

    @FormUrlEncoded
    @POST("products/add_product.php")
    Call<ApiResponse<Void>> addProduct(
            @Field("name") String name,
            @Field("color") String color,
            @Field("price") double price,
            @Field("quantity") int quantity
    );

    @FormUrlEncoded
    @POST("products/update_product.php")
    Call<ApiResponse<Void>> updateProduct(
            @Field("id") int id,
            @Field("name") String name,
            @Field("color") String color,
            @Field("price") double price,
            @Field("quantity") int quantity
    );

    @FormUrlEncoded
    @POST("products/delete_product.php")
    Call<ApiResponse<Void>> deleteProduct(@Field("id") int id);

    // --- CUSTOMERS ---
    @GET("customers/get_customers.php")
    Call<ApiResponse<List<Customer>>> getCustomers();

    @FormUrlEncoded
    @POST("customers/add_customer.php")
    Call<ApiResponse<Void>> addCustomer(
            @Field("name") String name,
            @Field("phone") String phone,
            @Field("points") int points
    );

    @FormUrlEncoded
    @POST("customers/update_customer.php")
    Call<ApiResponse<Void>> updateCustomer(
            @Field("id") int id,
            @Field("name") String name,
            @Field("phone") String phone,
            @Field("points") int points
    );

    @FormUrlEncoded
    @POST("customers/delete_customer.php")
    Call<ApiResponse<Void>> deleteCustomer(@Field("id") int id);

    // --- EMPLOYEES ---
    @GET("employees/get_employees.php")
    Call<ApiResponse<List<Employee>>> getEmployees();

    @FormUrlEncoded
    @POST("employees/add_employee.php")
    Call<ApiResponse<Void>> addEmployee(
            @Field("name") String name,
            @Field("role") String role,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("employees/update_employee.php")
    Call<ApiResponse<Void>> updateEmployee(
            @Field("id") int id,
            @Field("name") String name,
            @Field("role") String role,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("employees/delete_employee.php")
    Call<ApiResponse<Void>> deleteEmployee(@Field("id") int id);

    // --- SUPPLIERS ---
    @GET("suppliers/get_suppliers.php")
    Call<ApiResponse<List<Supplier>>> getSuppliers();

    @FormUrlEncoded
    @POST("suppliers/add_supplier.php")
    Call<ApiResponse<Void>> addSupplier(
            @Field("name") String name,
            @Field("contact") String contact,
            @Field("category") String category
    );

    @FormUrlEncoded
    @POST("suppliers/update_supplier.php")
    Call<ApiResponse<Void>> updateSupplier(
            @Field("id") int id,
            @Field("name") String name,
            @Field("contact") String contact,
            @Field("category") String category
    );

    @FormUrlEncoded
    @POST("suppliers/delete_supplier.php")
    Call<ApiResponse<Void>> deleteSupplier(@Field("id") int id);

    // --- EXPENSES ---
    @GET("expenses/get_expenses.php")
    Call<ApiResponse<List<Expense>>> getExpenses();

    @FormUrlEncoded
    @POST("expenses/add_expense.php")
    Call<ApiResponse<Void>> addExpense(
            @Field("title") String title,
            @Field("category") String category,
            @Field("amount") double amount
    );

    @FormUrlEncoded
    @POST("expenses/update_expense.php")
    Call<ApiResponse<Void>> updateExpense(
            @Field("id") int id,
            @Field("title") String title,
            @Field("category") String category,
            @Field("amount") double amount,
            @Field("date") String date
    );

    @FormUrlEncoded
    @POST("expenses/delete_expense.php")
    Call<ApiResponse<Void>> deleteExpense(@Field("id") int id);

    // --- PURCHASE ORDERS ---
    @GET("purchase_orders/get_orders.php")
    Call<ApiResponse<List<PurchaseOrder>>> getPurchaseOrders();

    @FormUrlEncoded
    @POST("purchase_orders/add_order.php")
    Call<ApiResponse<Void>> addPurchaseOrder(
            @Field("supplier_name") String supplierName,
            @Field("item_name") String itemName,
            @Field("quantity") int quantity,
            @Field("total_cost") double totalCost
    );

    @FormUrlEncoded
    @POST("purchase_orders/update_order.php")
    Call<ApiResponse<Void>> updatePurchaseOrder(
            @Field("id") int id,
            @Field("supplier_name") String supplierName,
            @Field("item_name") String itemName,
            @Field("quantity") int quantity,
            @Field("total_cost") double totalCost,
            @Field("order_date") String orderDate,
            @Field("status") String status
    );

    @FormUrlEncoded
    @POST("purchase_orders/mark_received.php")
    Call<ApiResponse<Void>> markPurchaseOrderReceived(@Field("id") int id);

    @FormUrlEncoded
    @POST("purchase_orders/delete_order.php")
    Call<ApiResponse<Void>> deletePurchaseOrder(@Field("id") int id);

    // --- BILLING ---
    @FormUrlEncoded
    @POST("billing/create_bill.php")
    Call<ApiResponse<Void>> createBill(
            @Field("item_id") int itemId,
            @Field("item_name") String itemName,
            @Field("quantity") int quantity,
            @Field("total_price") double totalPrice
    );

    @GET("billing/get_orders.php")
    Call<ApiResponse<List<Sale>>> getOrders();

    // --- DASHBOARD ---
    @GET("dashboard/get_stats.php")
    Call<ApiResponse<DashboardStats>> getDashboardStats();

    // --- PREDICTION ---
    @GET("prediction/color_predict.php")
    Call<ApiResponse<List<Palette>>> getPredictions(@Query("room") String room);

    // --- SEARCH ---
    @GET("search/search.php")
    Call<ApiResponse<SearchResults>> globalSearch(@Query("q") String query);

    // --- HELP & FEEDBACK ---
    @FormUrlEncoded
    @POST("feedback/submit_feedback.php")
    Call<ApiResponse<Void>> submitFeedback(
            @Field("user_id") Integer userId,
            @Field("message") String message
    );
}
