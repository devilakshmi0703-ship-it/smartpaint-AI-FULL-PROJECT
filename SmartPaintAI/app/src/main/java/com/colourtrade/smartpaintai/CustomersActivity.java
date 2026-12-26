package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Customer;
import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CustomersActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Customer> customerList;
    private CustomerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);

        Toolbar toolbar = findViewById(R.id.toolbarCustomers);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        customerList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.recyclerViewCustomers);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddCustomer);
        TextInputEditText searchInput = findViewById(R.id.etSearchCustomer);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CustomerAdapter(customerList, new CustomerAdapter.OnCustomerClickListener() {
            @Override
            public void onClick(Customer customer) {
                showCustomerDetails(customer);
            }

            @Override
            public void onLongClick(Customer customer) {
                confirmDelete(customer);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddCustomerActivity.class)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showCustomerDetails(Customer customer) {
        double totalSpent = dbHelper.getCustomerTotalSpent(customer.getId(), customer.getName());
        List<Sale> history = dbHelper.getCustomerSalesHistory(customer.getId(), customer.getName());

        StringBuilder sb = new StringBuilder();
        sb.append("Phone: ").append(customer.getPhone()).append("\n");
        if (!customer.getEmail().isEmpty()) sb.append("Email: ").append(customer.getEmail()).append("\n");
        if (!customer.getAddress().isEmpty()) sb.append("Address: ").append(customer.getAddress()).append("\n");
        sb.append("Loyalty Points: ").append(customer.getPoints()).append("\n");
        sb.append(String.format(Locale.getDefault(), "Total Purchase Amount: ₹ %.2f\n\n", totalSpent));
        sb.append("Purchase History:\n");
        if (history.isEmpty()) {
            sb.append("• No purchases recorded yet.");
        } else {
            int max = Math.min(8, history.size());
            for (int i = 0; i < max; i++) {
                Sale s = history.get(i);
                sb.append(String.format(Locale.getDefault(), "• %s (×%d) — ₹%.2f\n",
                        s.getItemName(), s.getQuantity(), s.getTotalPrice()));
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(customer.getName())
                .setMessage(sb.toString())
                .setPositiveButton("Edit", (d, w) -> {
                    Intent intent = new Intent(CustomersActivity.this, AddCustomerActivity.class);
                    intent.putExtra("id", customer.getId());
                    intent.putExtra("name", customer.getName());
                    intent.putExtra("phone", customer.getPhone());
                    intent.putExtra("email", customer.getEmail());
                    intent.putExtra("address", customer.getAddress());
                    intent.putExtra("points", customer.getPoints());
                    startActivity(intent);
                })
                .setNeutralButton("Delete", (d, w) -> confirmDelete(customer))
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmDelete(Customer customer) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Customer")
                .setMessage("Delete \"" + customer.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteCustomer(customer.getId());
                    apiService.deleteCustomer(customer.getId()).enqueue(new Callback<ApiResponse<Void>>() {
                        @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                            Toast.makeText(CustomersActivity.this, "Customer deleted", Toast.LENGTH_SHORT).show();
                            loadLocalCustomers();
                        }
                        @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                            Toast.makeText(CustomersActivity.this, "Deleted locally (offline)", Toast.LENGTH_SHORT).show();
                            loadLocalCustomers();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadCustomers() {
        loadLocalCustomers();
        apiService.getCustomers().enqueue(new Callback<ApiResponse<List<Customer>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Customer>>> call, @NonNull Response<ApiResponse<List<Customer>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    for (Customer c : response.body().getData()) dbHelper.upsertCustomerFromApi(c);
                    loadLocalCustomers();
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Customer>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadLocalCustomers() {
        customerList = dbHelper.getAllCustomersList();
        adapter.updateData(new ArrayList<>(customerList));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCustomers();
    }
}
