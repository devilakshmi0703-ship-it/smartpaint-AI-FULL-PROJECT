package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.PurchaseOrder;
import com.colourtrade.smartpaintai.model.Supplier;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PurchaseOrderActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<PurchaseOrder> orderList;
    private PurchaseOrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_purchase_order);

        Toolbar toolbar = findViewById(R.id.toolbarOrders);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        orderList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.ordersRecyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddOrder);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PurchaseOrderAdapter(orderList, new PurchaseOrderAdapter.OnOrderClickListener() {
            @Override
            public void onClick(PurchaseOrder order) {
                showOrderActionsDialog(order);
            }

            @Override
            public void onLongClick(PurchaseOrder order) {
                confirmDelete(order);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showCreateOrderDialog());
        loadOrders();
    }

    private void showCreateOrderDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 12);

        List<String> supplierNames = new ArrayList<>();
        for (Supplier s : dbHelper.getAllSuppliersList()) supplierNames.add(s.getName());
        AutoCompleteTextView actvSupplier = addDropdown(container, "Supplier Name *", supplierNames);

        List<String> itemNames = new ArrayList<>();
        for (Item it : dbHelper.getAllItemsList()) itemNames.add(it.getName());
        AutoCompleteTextView actvItem = addDropdown(container, "Product Name *", itemNames);

        TextInputEditText etQty = addField(container, "Quantity *", "10", InputType.TYPE_CLASS_NUMBER);
        TextInputEditText etUnitCost = addField(container, "Unit Cost (₹) *", "", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        new AlertDialog.Builder(this)
                .setTitle("Create Purchase Order")
                .setView(container)
                .setPositiveButton("Save Order", (d, w) -> {
                    String supplier = actvSupplier.getText().toString().trim();
                    String item = actvItem.getText().toString().trim();
                    String qStr = etQty.getText() != null ? etQty.getText().toString().trim() : "";
                    String uStr = etUnitCost.getText() != null ? etUnitCost.getText().toString().trim() : "";

                    if (TextUtils.isEmpty(supplier) || TextUtils.isEmpty(item) || TextUtils.isEmpty(qStr) || TextUtils.isEmpty(uStr)) {
                        Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        int qty = Integer.parseInt(qStr);
                        double unitCost = Double.parseDouble(uStr);
                        if (qty <= 0 || unitCost < 0) {
                            Toast.makeText(this, "Invalid quantity or cost", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        double totalCost = qty * unitCost;
                        dbHelper.insertPurchaseOrder(supplier, item, qty, totalCost, unitCost, "Pending");
                        apiService.addPurchaseOrder(supplier, item, qty, totalCost).enqueue(new Callback<ApiResponse<Void>>() {
                            @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                                Toast.makeText(PurchaseOrderActivity.this, "Purchase order created", Toast.LENGTH_SHORT).show();
                            }
                            @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                                Toast.makeText(PurchaseOrderActivity.this, "PO saved locally (offline)", Toast.LENGTH_SHORT).show();
                            }
                        });
                        loadLocalOrders();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Invalid numeric input", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showOrderActionsDialog(PurchaseOrder order) {
        boolean alreadyReceived = "Received".equalsIgnoreCase(order.getStatus()) || order.isStockUpdated();
        String msg = "Supplier: " + order.getSupplierName()
                + "\nItem: " + order.getItemName()
                + "\nQuantity: " + order.getQuantity()
                + String.format(Locale.getDefault(), "\nTotal Cost: ₹ %.2f", order.getTotalCost())
                + "\nDate: " + order.getOrderDate()
                + "\nStatus: " + order.getStatus();

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("PO #" + order.getId())
                .setMessage(msg)
                .setNegativeButton("Close", null)
                .setNeutralButton("Delete", (d, w) -> confirmDelete(order));

        if (!alreadyReceived) {
            b.setPositiveButton("Mark Received (+Stock)", (d, w) -> {
                boolean updated = dbHelper.markPurchaseOrderReceived(order.getId());
                if (updated) {
                    apiService.markPurchaseOrderReceived(order.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                        @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {}
                        @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {}
                    });
                    Toast.makeText(this, "Order marked Received & matching stock updated!", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Already received — duplicate stock update prevented.", Toast.LENGTH_SHORT).show();
                }
                loadLocalOrders();
            });
        }
        b.show();
    }

    private void confirmDelete(PurchaseOrder order) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Purchase Order")
                .setMessage("Delete PO #" + order.getId() + " for " + order.getItemName() + "?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deletePurchaseOrder(order.getId());
                    apiService.deletePurchaseOrder(order.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                        @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {}
                        @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {}
                    });
                    Toast.makeText(this, "Purchase order deleted", Toast.LENGTH_SHORT).show();
                    loadLocalOrders();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private AutoCompleteTextView addDropdown(LinearLayout parent, String hint, List<String> options) {
        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 8);
        til.setLayoutParams(lp);
        AutoCompleteTextView actv = new AutoCompleteTextView(this);
        actv.setThreshold(0);
        actv.setPadding(24, 28, 24, 28);
        actv.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, options));
        til.addView(actv);
        parent.addView(til);
        return actv;
    }

    private TextInputEditText addField(LinearLayout parent, String hint, String value, int inputType) {
        TextInputLayout til = new TextInputLayout(this, null, com.google.android.material.R.attr.textInputOutlinedStyle);
        til.setHint(hint);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 8, 0, 8);
        til.setLayoutParams(lp);
        TextInputEditText et = new TextInputEditText(this);
        et.setInputType(inputType);
        et.setText(value);
        til.addView(et);
        parent.addView(til);
        return et;
    }

    private void loadOrders() {
        loadLocalOrders();
        apiService.getPurchaseOrders().enqueue(new Callback<ApiResponse<List<PurchaseOrder>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<PurchaseOrder>>> call, @NonNull Response<ApiResponse<List<PurchaseOrder>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    orderList = response.body().getData();
                    adapter.updateData(new ArrayList<>(orderList));
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<PurchaseOrder>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadLocalOrders() {
        orderList = dbHelper.getAllPurchaseOrdersList();
        adapter.updateData(new ArrayList<>(orderList));
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
