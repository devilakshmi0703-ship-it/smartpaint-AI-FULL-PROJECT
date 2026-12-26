package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.colourtrade.smartpaintai.ai.BusinessForecastEngine;
import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.Sale;
import com.colourtrade.smartpaintai.ui.SimpleChartView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class BusinessPredictionsActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tv30d, tv7d, tvConfidence, tvTrend, tvExplanation, tvReorder, tvVelocity;
    private SimpleChartView chartView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_business_predictions);

        Toolbar toolbar = findViewById(R.id.toolbarBusinessPredict);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);

        tv30d = findViewById(R.id.tvForecast30d);
        tv7d = findViewById(R.id.tvForecast7d);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvTrend = findViewById(R.id.tvTrendLabel);
        tvExplanation = findViewById(R.id.tvForecastExplanation);
        tvReorder = findViewById(R.id.tvReorderList);
        tvVelocity = findViewById(R.id.tvVelocityList);
        chartView = findViewById(R.id.forecastChartView);

        MaterialButton btnRefresh = findViewById(R.id.btnRefreshForecast);
        MaterialButton btnColorAI = findViewById(R.id.btnOpenColorAI);

        btnRefresh.setOnClickListener(v -> runForecast());
        btnColorAI.setOnClickListener(v -> startActivity(new Intent(this, PredictActivity.class)));

        runForecast();
    }

    private void runForecast() {
        List<Sale> sales = dbHelper.getAllSalesList();
        List<Item> inventory = dbHelper.getAllItemsList();

        BusinessForecastEngine.ForecastReport r = BusinessForecastEngine.analyze(sales, inventory);
        tvExplanation.setText(r.explanation);

        if (!r.hasSufficientData) {
            tv30d.setText("Need more data");
            tv7d.setText("7-Day: N/A");
            tvConfidence.setText("Confidence: N/A");
            tvTrend.setText("Status: " + r.trendLabel);
            tvReorder.setText("Add inventory & record bills across 2+ days for replenishment recommendations.");
            tvVelocity.setText("Fast/slow-moving classification unlocks once sufficient sales history exists.");
            chartView.setData(new ArrayList<>(), "₹", "Not enough historical days yet");
            return;
        }

        tv30d.setText(String.format(Locale.getDefault(), "₹ %.2f", r.forecast30d));
        tv7d.setText(String.format(Locale.getDefault(), "7-Day: ₹ %.0f", r.forecast7d));
        tvConfidence.setText(String.format(Locale.getDefault(), "Confidence: %.0f%%", r.confidencePct));
        tvTrend.setText("Trend: " + r.trendLabel);

        dbHelper.saveAiPrediction(r.trendLabel, r.forecast30d, r.confidencePct);

        // Chart last up to 5 actual days + Next 7d daily avg forecast bar
        List<SimpleChartView.BarEntry> bars = new ArrayList<>();
        int primary = ContextCompat.getColor(this, R.color.colorPrimary);
        int accent = ContextCompat.getColor(this, R.color.colorSuccess);
        int start = Math.max(0, r.dailySeries.size() - 5);
        for (int i = start; i < r.dailySeries.size(); i++) {
            Map.Entry<String, Double> e = r.dailySeries.get(i);
            String lbl = e.getKey().length() >= 10 ? e.getKey().substring(5) : e.getKey();
            bars.add(new SimpleChartView.BarEntry(lbl, e.getValue().floatValue(), primary));
        }
        bars.add(new SimpleChartView.BarEntry("Fcst/d", (float) (r.forecast7d / 7.0), accent));
        chartView.setData(bars, "₹", "No sales series available");

        if (r.reorderSuggestions.isEmpty()) {
            tvReorder.setText("All tracked products currently have sufficient stock for the next 14+ days.");
        } else {
            StringBuilder sb = new StringBuilder();
            for (BusinessForecastEngine.ProductInsight p : r.reorderSuggestions) {
                String urgency = p.daysLeft <= 5 ? "[URGENT] " : "";
                sb.append(String.format(Locale.getDefault(),
                        "%s%s — %d left (~%d days). Order %d units (est. ₹ %.0f)\n",
                        urgency, p.name, p.currentStock, Math.min(99, p.daysLeft), p.suggestedReorder, p.estCost));
            }
            tvReorder.setText(sb.toString().trim());
        }

        StringBuilder vb = new StringBuilder();
        vb.append("Fast-Moving:\n");
        if (r.fastMoving.isEmpty()) {
            vb.append("• None identified yet\n");
        } else {
            for (int i = 0; i < Math.min(5, r.fastMoving.size()); i++) {
                BusinessForecastEngine.ProductInsight p = r.fastMoving.get(i);
                vb.append(String.format(Locale.getDefault(), "• %s — %d sold (%.1f/day)\n", p.name, p.soldQty, p.dailyRate));
            }
        }
        vb.append("\nSlow-Moving / Dead Stock:\n");
        if (r.slowMoving.isEmpty()) {
            vb.append("• None");
        } else {
            for (int i = 0; i < Math.min(5, r.slowMoving.size()); i++) {
                BusinessForecastEngine.ProductInsight p = r.slowMoving.get(i);
                vb.append(String.format(Locale.getDefault(), "• %s — %d sold (%s)\n", p.name, p.soldQty, p.category));
            }
        }
        tvVelocity.setText(vb.toString().trim());
    }
}
