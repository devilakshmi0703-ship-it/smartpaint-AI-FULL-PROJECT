package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Customer;
import com.colourtrade.smartpaintai.model.Employee;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.SearchResults;
import com.colourtrade.smartpaintai.model.Supplier;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private TextInputEditText etSearch;
    private TextView tvStatus;
    private RecyclerView recyclerView;
    private ApiService apiService;
    private final List<String> resultLines = new ArrayList<>();
    private SearchSimpleAdapter adapter;
    private Call<ApiResponse<SearchResults>> currentCall;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Quick Search");
        }

        apiService = RetrofitClient.getClient().create(ApiService.class);

        etSearch = findViewById(R.id.etGlobalSearch);
        tvStatus = findViewById(R.id.tvSearchStatus);
        recyclerView = findViewById(R.id.searchRecyclerView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchSimpleAdapter(resultLines);
        recyclerView.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString().trim());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void performSearch(String query) {
        if (currentCall != null) {
            currentCall.cancel();
        }

        if (query.isEmpty()) {
            resultLines.clear();
            adapter.notifyDataSetChanged();
            tvStatus.setText("Type to search inventory, customers, suppliers, or staff");
            return;
        }

        tvStatus.setText("Searching...");
        currentCall = apiService.globalSearch(query);
        currentCall.enqueue(new Callback<ApiResponse<SearchResults>>() {
            @Override
            public void onResponse(Call<ApiResponse<SearchResults>> call, Response<ApiResponse<SearchResults>> response) {
                resultLines.clear();
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    SearchResults data = response.body().getData();

                    if (data.getProducts() != null) {
                        for (Item item : data.getProducts()) {
                            resultLines.add("[Product] " + item.getName() + " (" + item.getColor() + ") - ₹" + item.getPrice() + " | Qty: " + item.getQuantity());
                        }
                    }
                    if (data.getCustomers() != null) {
                        for (Customer c : data.getCustomers()) {
                            resultLines.add("[Customer] " + c.getName() + " - " + c.getPhone() + " | Pts: " + c.getPoints());
                        }
                    }
                    if (data.getSuppliers() != null) {
                        for (Supplier s : data.getSuppliers()) {
                            resultLines.add("[Supplier] " + s.getName() + " (" + s.getCategory() + ") - " + s.getContact());
                        }
                    }
                    if (data.getEmployees() != null) {
                        for (Employee e : data.getEmployees()) {
                            resultLines.add("[Staff] " + e.getName() + " - " + e.getRole() + " (" + e.getStatus() + ")");
                        }
                    }

                    tvStatus.setText(resultLines.isEmpty() ? "No matches found" : resultLines.size() + " result(s) found");
                } else {
                    tvStatus.setText("Search failed");
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(Call<ApiResponse<SearchResults>> call, Throwable t) {
                if (!call.isCanceled()) {
                    tvStatus.setText("Could not connect to server");
                }
            }
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private static class SearchSimpleAdapter extends RecyclerView.Adapter<SearchSimpleAdapter.ViewHolder> {
        private final List<String> items;

        SearchSimpleAdapter(List<String> items) {
            this.items = items;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_1, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            holder.tv.setText(items.get(position));
        }

        @Override
        public int getItemCount() {
            return items.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView tv;
            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tv = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}
