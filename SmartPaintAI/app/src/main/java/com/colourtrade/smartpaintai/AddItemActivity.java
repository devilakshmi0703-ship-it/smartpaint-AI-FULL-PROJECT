package com.colourtrade.smartpaintai;

import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddItemActivity extends AppCompatActivity {

    private TextInputEditText etName, etBrand, etColor, etColorCode, etPurchasePrice, etPrice, etQty, etMinStock;
    private AutoCompleteTextView actvCategory, actvPaintSize;
    private View viewColorSwatch;
    private DBHelper db;
    private ApiService apiService;
    private int itemId = -1;

    private final String[] categories = {"Interior", "Exterior", "Primer", "Enamel", "Wood Finish", "Waterproofing"};
    private final String[] sizes = {"500ml", "1L", "4L", "10L", "20L"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        Toolbar toolbar = findViewById(R.id.toolbarAddItem);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tvTitle);
        etName = findViewById(R.id.etName);
        etBrand = findViewById(R.id.etBrand);
        actvCategory = findViewById(R.id.actvCategory);
        actvPaintSize = findViewById(R.id.actvPaintSize);
        etColor = findViewById(R.id.etColor);
        etColorCode = findViewById(R.id.etColorCode);
        viewColorSwatch = findViewById(R.id.viewColorSwatch);
        etPurchasePrice = findViewById(R.id.etPurchasePrice);
        etPrice = findViewById(R.id.etPrice);
        etQty = findViewById(R.id.etQty);
        etMinStock = findViewById(R.id.etMinStock);
        Button btnSave = findViewById(R.id.btnSave);

        actvCategory.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, categories));
        actvPaintSize.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, sizes));

        db = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        etColorCode.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    viewColorSwatch.setBackgroundColor(Color.parseColor(s.toString().trim()));
                } catch (Exception ignored) {
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        if (getIntent().hasExtra("id")) {
            itemId = getIntent().getIntExtra("id", -1);
            tvTitle.setText("Edit Paint Product");
            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Product");
            etName.setText(getIntent().getStringExtra("name"));
            etBrand.setText(getIntent().getStringExtra("brand"));
            actvCategory.setText(nonEmpty(getIntent().getStringExtra("category"), "Interior"), false);
            actvPaintSize.setText(nonEmpty(getIntent().getStringExtra("paint_size"), "1L"), false);
            etColor.setText(getIntent().getStringExtra("color"));
            String hex = nonEmpty(getIntent().getStringExtra("color_code"), "#1A237E");
            etColorCode.setText(hex);
            double pp = getIntent().getDoubleExtra("purchase_price", 0);
            if (pp > 0) etPurchasePrice.setText(String.valueOf(pp));
            etPrice.setText(String.valueOf(getIntent().getDoubleExtra("price", 0)));
            etQty.setText(String.valueOf(getIntent().getIntExtra("qty", 0)));
            etMinStock.setText(String.valueOf(getIntent().getIntExtra("min_stock", 5)));
            btnSave.setText("UPDATE PRODUCT");
        }

        btnSave.setOnClickListener(v -> saveStock());
    }

    private String nonEmpty(String s, String def) {
        return (s == null || s.trim().isEmpty()) ? def : s;
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void saveStock() {
        String name = textOf(etName);
        String brand = textOf(etBrand);
        String category = nonEmpty(actvCategory.getText().toString().trim(), "Interior");
        String size = nonEmpty(actvPaintSize.getText().toString().trim(), "1L");
        String color = textOf(etColor);
        String colorCode = nonEmpty(textOf(etColorCode), "#1A237E");
        String purchaseStr = textOf(etPurchasePrice);
        String priceStr = textOf(etPrice);
        String qtyStr = textOf(etQty);
        String minStr = textOf(etMinStock);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(color) || TextUtils.isEmpty(priceStr) || TextUtils.isEmpty(qtyStr)) {
            Toast.makeText(this, "Please fill all required (*) fields", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double purchasePrice = TextUtils.isEmpty(purchaseStr) ? 0 : Double.parseDouble(purchaseStr);
            double price = Double.parseDouble(priceStr);
            int qty = Integer.parseInt(qtyStr);
            int minStock = TextUtils.isEmpty(minStr) ? 5 : Integer.parseInt(minStr);

            if (price < 0 || qty < 0) {
                Toast.makeText(this, "Price and quantity cannot be negative", Toast.LENGTH_SHORT).show();
                return;
            }

            // Always persist immediately in SQLite so offline works reliably
            if (itemId == -1) {
                db.insertItem(name, color, price, qty, brand, category, colorCode, size, purchasePrice, minStock);
                apiService.addProduct(name, color, price, qty).enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                        Toast.makeText(AddItemActivity.this, "Product saved & synced", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                        Toast.makeText(AddItemActivity.this, "Saved locally (offline mode)", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            } else {
                db.updateItemFull(itemId, name, color, price, qty, brand, category, colorCode, size, purchasePrice, minStock);
                apiService.updateProduct(itemId, name, color, price, qty).enqueue(new Callback<ApiResponse<Void>>() {
                    @Override
                    public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                        Toast.makeText(AddItemActivity.this, "Product updated & synced", Toast.LENGTH_SHORT).show();
                        finish();
                    }

                    @Override
                    public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                        Toast.makeText(AddItemActivity.this, "Updated locally (offline mode)", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                });
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid numeric value entered", Toast.LENGTH_SHORT).show();
        }
    }
}
