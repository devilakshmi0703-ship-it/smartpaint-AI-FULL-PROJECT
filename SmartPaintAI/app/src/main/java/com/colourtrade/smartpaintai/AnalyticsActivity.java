package com.colourtrade.smartpaintai;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.ui.SimpleChartView;
import com.colourtrade.smartpaintai.util.PdfExportHelper;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyticsActivity extends AppCompatActivity {

    private TextView tvTotalRevenue, tvTotalOrders, tvNetProfit, tvPeriodLabel, tvBreakdown;
    private SimpleChartView chartView;
    private DBHelper dbHelper;
    private ApiService apiService;

    private final List<Sale> salesList = new ArrayList<>();
    private final List<Sale> filteredSales = new ArrayList<>();
    private SalesAdapter adapter;
    private String currentPeriodTitle = "All Time";
    private double currentRevenue = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_analytics);

        Toolbar toolbar = findViewById(R.id.toolbarAnalytics);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        tvTotalRevenue = findViewById(R.id.tvTotalRevenue);
        tvTotalOrders = findViewById(R.id.tvTotalOrders);
        tvNetProfit = findViewById(R.id.tvNetProfit);
        tvPeriodLabel = findViewById(R.id.tvPeriodLabel);
        tvBreakdown = findViewById(R.id.tvBreakdownSummary);
        chartView = findViewById(R.id.salesChartView);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewSales);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SalesAdapter(filteredSales);
        recyclerView.setAdapter(adapter);

        ChipGroup chipGroup = findViewById(R.id.chipGroupPeriod);
        Chip chipCustom = findViewById(R.id.chipCustomRange);
        MaterialButton btnPdf = findViewById(R.id.btnExportPdf);
        MaterialButton btnCsv = findViewById(R.id.btnExportCsv);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
            if (id == R.id.chipToday) {
                applyDateFilter(today, today, "Today");
            } else if (id == R.id.chipWeek) {
                applyDateFilter(DBHelper.getDateDaysAgo(6), today, "Last 7 Days");
            } else if (id == R.id.chipMonth) {
                applyDateFilter(DBHelper.getDateDaysAgo(29), today, "Last 30 Days");
            } else if (id == R.id.chipYear) {
                String yearStart = today.substring(0, 4) + "-01-01";
                applyDateFilter(yearStart, today, "This Year");
            } else if (id == R.id.chipAllTime) {
                applyDateFilter(null, null, "All Time");
            }
        });

        chipCustom.setOnClickListener(v -> showDateRangePicker());
        btnPdf.setOnClickListener(v -> exportPdf());
        btnCsv.setOnClickListener(v -> exportCsv());

        loadSales();
    }

    private void showDateRangePicker() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            String from = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d);
            new DatePickerDialog(this, (view2, y2, m2, d2) -> {
                String to = String.format(Locale.US, "%04d-%02d-%02d", y2, m2 + 1, d2);
                applyDateFilter(from, to, from + " to " + to);
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void loadSales() {
        salesList.clear();
        salesList.addAll(dbHelper.getAllSalesList());
        applyDateFilter(null, null, "All Time");

        apiService.getOrders().enqueue(new Callback<ApiResponse<List<Sale>>>() {
            @Override
            public void onResponse(@NonNull Call<ApiResponse<List<Sale>>> call, @NonNull Response<ApiResponse<List<Sale>>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null
                        && !response.body().getData().isEmpty()) {
                    salesList.clear();
                    salesList.addAll(response.body().getData());
                    applyDateFilter(null, null, "All Time");
                }
            }
            @Override public void onFailure(@NonNull Call<ApiResponse<List<Sale>>> call, @NonNull Throwable t) {}
        });
    }

    private void applyDateFilter(String fromDate, String toDate, String title) {
        currentPeriodTitle = title;
        filteredSales.clear();
        for (Sale s : salesList) {
            if (fromDate == null || toDate == null) {
                filteredSales.add(s);
            } else {
                String d = (s.getDate() != null && s.getDate().length() >= 10) ? s.getDate().substring(0, 10) : "";
                if (d.compareTo(fromDate) >= 0 && d.compareTo(toDate) <= 0) {
                    filteredSales.add(s);
                }
            }
        }
        renderReport();
    }

    private void renderReport() {
        currentRevenue = 0;
        Map<String, Double> productRev = new LinkedHashMap<>();
        Map<String, Integer> productQty = new LinkedHashMap<>();
        Map<String, Double> customerRev = new LinkedHashMap<>();

        for (Sale s : filteredSales) {
            currentRevenue += s.getTotalPrice();
            String item = s.getItemName() != null ? s.getItemName() : "Item";
            productRev.put(item, productRev.getOrDefault(item, 0.0) + s.getTotalPrice());
            productQty.put(item, productQty.getOrDefault(item, 0) + s.getQuantity());
            String cust = s.getCustomerName();
            customerRev.put(cust, customerRev.getOrDefault(cust, 0.0) + s.getTotalPrice());
        }

        double expenses = dbHelper.getTotalExpenses();
        tvPeriodLabel.setText("Total Revenue (" + currentPeriodTitle + ")");
        tvTotalRevenue.setText(String.format(Locale.getDefault(), "₹ %.2f", currentRevenue));
        tvTotalOrders.setText("Bills: " + filteredSales.size());
        tvNetProfit.setText(String.format(Locale.getDefault(), "Net (Rev-Exp): ₹ %.0f", currentRevenue - expenses));

        // Chart: top 6 products
        List<Map.Entry<String, Double>> sortedProd = new ArrayList<>(productRev.entrySet());
        Collections.sort(sortedProd, (a, b) -> Double.compare(b.getValue(), a.getValue()));

        int[] palette = {
                ContextCompat.getColor(this, R.color.colorPrimary),
                ContextCompat.getColor(this, R.color.colorTeal),
                ContextCompat.getColor(this, R.color.colorSuccess),
                ContextCompat.getColor(this, R.color.colorWarning),
                ContextCompat.getColor(this, R.color.colorPurple),
                ContextCompat.getColor(this, R.color.colorAccent)
        };
        List<SimpleChartView.BarEntry> bars = new ArrayList<>();
        int maxBars = Math.min(6, sortedProd.size());
        for (int i = 0; i < maxBars; i++) {
            Map.Entry<String, Double> e = sortedProd.get(i);
            bars.add(new SimpleChartView.BarEntry(e.getKey(), e.getValue().floatValue(), palette[i % palette.length]));
        }
        chartView.setData(bars, "₹", "Record sales in Quick Bill to view chart");

        // Breakdown text
        if (sortedProd.isEmpty()) {
            tvBreakdown.setText("No sales recorded for this period.");
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Best-Selling Products:\n");
            for (int i = 0; i < Math.min(5, sortedProd.size()); i++) {
                Map.Entry<String, Double> e = sortedProd.get(i);
                int q = productQty.getOrDefault(e.getKey(), 0);
                sb.append(String.format(Locale.getDefault(), "• %s — %d sold (₹ %.2f)\n", e.getKey(), q, e.getValue()));
            }
            List<Map.Entry<String, Double>> sortedCust = new ArrayList<>(customerRev.entrySet());
            Collections.sort(sortedCust, (a, b) -> Double.compare(b.getValue(), a.getValue()));
            sb.append("\nTop Customers:\n");
            for (int i = 0; i < Math.min(5, sortedCust.size()); i++) {
                Map.Entry<String, Double> e = sortedCust.get(i);
                sb.append(String.format(Locale.getDefault(), "• %s — ₹ %.2f\n", e.getKey(), e.getValue()));
            }
            tvBreakdown.setText(sb.toString().trim());
        }

        adapter.notifyDataSetChanged();
    }

    private void exportPdf() {
        if (filteredSales.isEmpty()) {
            Toast.makeText(this, "No sales data to export", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File pdf = PdfExportHelper.generateSalesReportPdf(this, currentPeriodTitle,
                    filteredSales, currentRevenue, dbHelper.getTotalExpenses());
            PdfExportHelper.shareFile(this, pdf, "application/pdf", "Share Sales Report PDF");
        } catch (Exception e) {
            Toast.makeText(this, "PDF export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void exportCsv() {
        if (filteredSales.isEmpty()) {
            Toast.makeText(this, "No sales data to export", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            File csv = PdfExportHelper.generateSalesCsv(this, filteredSales);
            PdfExportHelper.shareFile(this, csv, "text/csv", "Share Sales Report CSV");
        } catch (Exception e) {
            Toast.makeText(this, "CSV export failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}
