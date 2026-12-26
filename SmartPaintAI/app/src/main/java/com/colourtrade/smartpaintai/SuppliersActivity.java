package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Supplier;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SuppliersActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Supplier> supplierList;
    private SupplierAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_suppliers);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Supplier Directory");
        }

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        supplierList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.supplierRecyclerView);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddSupplier);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SupplierAdapter(supplierList, new SupplierAdapter.OnSupplierClickListener() {
            @Override
            public void onClick(Supplier supplier) {
                showSupplierDialog(supplier);
            }

            @Override
            public void onLongClick(Supplier supplier) {
                confirmDelete(supplier);
            }
        });
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showSupplierDialog(null));
        loadSuppliers();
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
        if (value != null) et.setText(value);
        til.addView(et);
        parent.addView(til);
        return et;
    }

    private void showSupplierDialog(Supplier existing) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(48, 24, 48, 12);

        TextInputEditText etName = addField(container, "Supplier Name *", existing != null ? existing.getName() : "", android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        TextInputEditText etCompany = addField(container, "Company Name", existing != null ? existing.getCompany() : "", android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        TextInputEditText etPhone = addField(container, "Phone Number *", existing != null ? existing.getContact() : "", android.text.InputType.TYPE_CLASS_PHONE);
        TextInputEditText etCategory = addField(container, "Category (e.g., Interior/Exterior)", existing != null ? existing.getCategory() : "Interior", android.text.InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        TextInputEditText etEmail = addField(container, "Email", existing != null ? existing.getEmail() : "", android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        TextInputEditText etAddress = addField(container, "Address", existing != null ? existing.getAddress() : "", android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Supplier" : "Edit Supplier")
                .setView(container)
                .setPositiveButton(existing == null ? "Add" : "Update", (d, w) -> {
                    String name = str(etName);
                    String company = str(etCompany);
                    String contact = str(etPhone);
                    String category = str(etCategory).isEmpty() ? "General" : str(etCategory);
                    String email = str(etEmail);
                    String address = str(etAddress);

                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(contact)) {
                        Toast.makeText(this, "Name and Phone are required", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (existing == null) {
                        dbHelper.insertSupplier(name, contact, category, email, address, company);
                        apiService.addSupplier(name, contact, category).enqueue(noopCallback("Supplier added"));
                    } else {
                        dbHelper.updateSupplier(existing.getId(), name, contact, category, email, address, company);
                        apiService.updateSupplier(existing.getId(), name, contact, category).enqueue(noopCallback("Supplier updated"));
                    }
                    loadLocalSuppliers();
                })
                .setNegativeButton("Cancel", null);

        if (existing != null) {
            b.setNeutralButton("Delete", (d, w) -> confirmDelete(existing));
        }
        b.show();
    }

    private void confirmDelete(Supplier s) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Supplier")
                .setMessage("Delete \"" + s.getName() + "\"?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteSupplier(s.getId());
                    apiService.deleteSupplier(s.getId()).enqueue(noopCallback("Supplier deleted"));
                    loadLocalSuppliers();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private Callback<ApiResponse<Void>> noopCallback(String okMsg) {
        return new Callback<ApiResponse<Void>>() {
            @Override public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                Toast.makeText(SuppliersActivity.this, okMsg, Toast.LENGTH_SHORT).show();
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                Toast.makeText(SuppliersActivity.this, okMsg + " locally (offline)", Toast.LENGTH_SHORT).show();
            }
        };
    }

    private String str(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void loadSuppliers() {
        loadLocalSuppliers();
        apiService.getSuppliers().enqueue(new Callback<ApiResponse<List<Supplier>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Supplier>>> call, @NonNull Response<ApiResponse<List<Supplier>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    supplierList = response.body().getData();
                    adapter.updateData(new ArrayList<>(supplierList));
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Supplier>>> call, @NonNull Throwable t) {}
        });
    }

    private void loadLocalSuppliers() {
        supplierList = dbHelper.getAllSuppliersList();
        adapter.updateData(new ArrayList<>(supplierList));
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
