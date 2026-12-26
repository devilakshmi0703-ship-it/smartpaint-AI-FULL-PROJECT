package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Sale> saleList;
    private OrderAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Transaction History");
        }

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);
        saleList = new ArrayList<>();

        RecyclerView recyclerView = findViewById(R.id.orderRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderAdapter(saleList);
        recyclerView.setAdapter(adapter);

        loadOrderHistory();
    }

    private void loadOrderHistory() {
        loadLocalOrderHistory();
        apiService.getOrders().enqueue(new Callback<ApiResponse<List<Sale>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Sale>>> call, @NonNull Response<ApiResponse<List<Sale>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    saleList = response.body().getData();
                    adapter.updateData(new ArrayList<>(saleList));
                }
            }

            @Override
            public void onFailure(@NonNull Call<ApiResponse<List<Sale>>> call, @NonNull Throwable t) {
                if (saleList.isEmpty()) {
                    Toast.makeText(OrderHistoryActivity.this, "Offline Mode: No local bills yet", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void loadLocalOrderHistory() {
        saleList = dbHelper.getAllSalesList();
        adapter.updateData(new ArrayList<>(saleList));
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
