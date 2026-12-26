package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class InventoryActivity extends AppCompatActivity {

    private TextView tvEmpty, tvSummary;
    private DBHelper dbHelper;
    private List<Item> itemList;
    private InventoryAdapter adapter;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inventory);

        Toolbar toolbar = findViewById(R.id.toolbarInventory);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerViewInventory);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddStock);
        TextInputEditText searchInput = findViewById(R.id.searchInput);
        ChipGroup chipGroup = findViewById(R.id.chipGroupFilter);
        tvEmpty = findViewById(R.id.tvEmptyInventory);
        tvSummary = findViewById(R.id.tvInventorySummary);

        dbHelper = new DBHelper(this);
        itemList = new ArrayList<>();
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new InventoryAdapter(itemList, new InventoryAdapter.OnItemClickListener() {
            @Override
            public void onClick(Item item) {
                showProductDetailsDialog(item);
            }

            @Override
            public void onLongClick(Item item) {
                confirmDeleteItem(item);
            }
        });
        recyclerView.setAdapter(adapter);

        String initialFilter = getIntent().getStringExtra("filter");
        if ("low".equalsIgnoreCase(initialFilter)) {
            chipGroup.check(R.id.chipLow);
            adapter.setFilterType("low");
        }

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) {
                adapter.setFilterType("all");
            } else {
                int id = checkedIds.get(0);
                if (id == R.id.chipLow) adapter.setFilterType("low");
                else if (id == R.id.chipOut) adapter.setFilterType("out");
                else if (id == R.id.chipInterior) adapter.setFilterType("interior");
                else if (id == R.id.chipExterior) adapter.setFilterType("exterior");
                else if (id == R.id.chipPrimer) adapter.setFilterType("primer");
                else adapter.setFilterType("all");
            }
            updateEmptyState();
        });

        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, AddItemActivity.class)));

        searchInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
                updateEmptyState();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void showProductDetailsDialog(Item item) {
        String margin = item.getPurchasePrice() > 0
                ? String.format(Locale.getDefault(), "\nPurchase Price: ₹ %.2f (Margin: ₹ %.2f)",
                item.getPurchasePrice(), item.getPrice() - item.getPurchasePrice())
                : "";
        String msg = "Product ID: #" + item.getId()
                + "\nBrand: " + (item.getBrand().isEmpty() ? "-" : item.getBrand())
                + "\nCategory: " + item.getCategory()
                + "\nColor: " + item.getColor() + " (" + item.getColorCode() + ")"
                + "\nSize: " + item.getPaintSize()
                + String.format(Locale.getDefault(), "\nSelling Price: ₹ %.2f", item.getPrice())
                + margin
                + "\nAvailable Stock: " + item.getQuantity() + " units"
                + "\nMin Stock Level: " + item.getMinStock() + " units";

        new AlertDialog.Builder(this)
                .setTitle(item.getName())
                .setMessage(msg)
                .setPositiveButton("Edit", (d, w) -> {
                    Intent intent = new Intent(InventoryActivity.this, AddItemActivity.class);
                    intent.putExtra("id", item.getId());
                    intent.putExtra("name", item.getName());
                    intent.putExtra("color", item.getColor());
                    intent.putExtra("price", item.getPrice());
                    intent.putExtra("qty", item.getQuantity());
                    intent.putExtra("brand", item.getBrand());
                    intent.putExtra("category", item.getCategory());
                    intent.putExtra("color_code", item.getColorCode());
                    intent.putExtra("paint_size", item.getPaintSize());
                    intent.putExtra("purchase_price", item.getPurchasePrice());
                    intent.putExtra("min_stock", item.getMinStock());
                    startActivity(intent);
                })
                .setNeutralButton("Delete", (d, w) -> confirmDeleteItem(item))
                .setNegativeButton("Close", null)
                .show();
    }

    private void confirmDeleteItem(Item item) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Delete \"" + item.getName() + "\" from inventory?")
                .setPositiveButton("Delete", (d, w) -> deleteItem(item))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteItem(Item item) {
        dbHelper.deleteItem(item.getId());
        apiService.deleteProduct(item.getId()).enqueue(new Callback<ApiResponse<Void>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                Toast.makeText(InventoryActivity.this, "Product deleted", Toast.LENGTH_SHORT).show();
                loadLocalData();
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                Toast.makeText(InventoryActivity.this, "Deleted locally (offline)", Toast.LENGTH_SHORT).show();
                loadLocalData();
            }
        });
    }

    private void refreshData() {
        loadLocalData();
        apiService.getProducts().enqueue(new Callback<ApiResponse<List<Item>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Item>>> call, @NonNull Response<ApiResponse<List<Item>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    List<Item> remote = response.body().getData();
                    for (Item it : remote) {
                        dbHelper.upsertItemFromApi(it);
                    }
                    itemList = dbHelper.getAllItemsList();
                    adapter.updateData(new ArrayList<>(itemList));
                    updateEmptyState();
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Item>>> call, @NonNull Throwable t) {
                // Local SQLite data already displayed
            }
        });
    }

    private void loadLocalData() {
        itemList = dbHelper.getAllItemsList();
        adapter.updateData(new ArrayList<>(itemList));
        updateEmptyState();
    }

    private void updateEmptyState() {
        int shown = adapter.getFilteredCount();
        int low = dbHelper.getLowStockCount();
        int out = dbHelper.getOutOfStockCount();
        tvSummary.setText(String.format(Locale.getDefault(),
                "Showing %d product(s) • %d low stock • %d out of stock", shown, low, out));
        tvEmpty.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshData();
    }
}
