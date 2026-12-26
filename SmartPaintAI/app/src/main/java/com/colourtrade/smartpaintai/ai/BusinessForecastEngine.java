package com.colourtrade.smartpaintai.ai;

import com.colourtrade.smartpaintai.model.Item;
import com.colourtrade.smartpaintai.model.Sale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Statistical AI business forecasting engine operating on real historical sales & inventory data.
 * Uses Ordinary Least Squares (OLS) linear regression blended with Exponential Weighted Moving Average (EWMA).
 * Refuses to invent fake forecasts when insufficient history exists.
 */
public class BusinessForecastEngine {

    public static class ProductInsight {
        public final String name;
        public final int soldQty;
        public final int currentStock;
        public final double dailyRate;
        public final int daysLeft;
        public final int suggestedReorder;
        public final double estCost;
        public final String category; // "Fast-Moving", "Slow-Moving", "Dead Stock"

        public ProductInsight(String name, int soldQty, int currentStock, double dailyRate,
                              int daysLeft, int suggestedReorder, double estCost, String category) {
            this.name = name;
            this.soldQty = soldQty;
            this.currentStock = currentStock;
            this.dailyRate = dailyRate;
            this.daysLeft = daysLeft;
            this.suggestedReorder = suggestedReorder;
            this.estCost = estCost;
            this.category = category;
        }
    }

    public static class ForecastReport {
        public final boolean hasSufficientData;
        public final String explanation;
        public final int totalBills;
        public final int distinctDays;
        public final double forecast7d;
        public final double forecast30d;
        public final double dailyAverage;
        public final double confidencePct;
        public final String trendLabel;
        public final List<Map.Entry<String, Double>> dailySeries;
        public final List<ProductInsight> fastMoving;
        public final List<ProductInsight> slowMoving;
        public final List<ProductInsight> reorderSuggestions;

        public ForecastReport(boolean hasSufficientData, String explanation, int totalBills, int distinctDays,
                              double forecast7d, double forecast30d, double dailyAverage, double confidencePct,
                              String trendLabel, List<Map.Entry<String, Double>> dailySeries,
                              List<ProductInsight> fastMoving, List<ProductInsight> slowMoving,
                              List<ProductInsight> reorderSuggestions) {
            this.hasSufficientData = hasSufficientData;
            this.explanation = explanation;
            this.totalBills = totalBills;
            this.distinctDays = distinctDays;
            this.forecast7d = forecast7d;
            this.forecast30d = forecast30d;
            this.dailyAverage = dailyAverage;
            this.confidencePct = confidencePct;
            this.trendLabel = trendLabel;
            this.dailySeries = dailySeries;
            this.fastMoving = fastMoving;
            this.slowMoving = slowMoving;
            this.reorderSuggestions = reorderSuggestions;
        }
    }

    public static ForecastReport analyze(List<Sale> sales, List<Item> inventory) {
        if (sales == null || sales.size() < 3) {
            int count = sales == null ? 0 : sales.size();
            return new ForecastReport(false,
                    "Insufficient sales history for reliable AI forecasting.\n" +
                            "Current records: " + count + " bill(s). Record at least 3 sales across 2+ different days in Quick Bill to unlock trend regression, demand forecasting, and replenishment recommendations.",
                    count, 0, 0, 0, 0, 0, "Insufficient Data",
                    Collections.emptyList(), Collections.emptyList(),
                    Collections.emptyList(), Collections.emptyList());
        }

        // Aggregate revenue by date (yyyy-MM-dd)
        TreeMap<String, Double> dailyMap = new TreeMap<>();
        Map<String, Integer> qtyByProduct = new HashMap<>();

        for (Sale s : sales) {
            String dateKey = (s.getDate() != null && s.getDate().length() >= 10)
                    ? s.getDate().substring(0, 10) : "unknown";
            dailyMap.put(dateKey, dailyMap.getOrDefault(dateKey, 0.0) + s.getTotalPrice());

            String rawName = s.getItemName() != null ? s.getItemName() : "";
            String baseName = rawName.contains(" (") ? rawName.substring(0, rawName.indexOf(" (")).trim() : rawName.trim();
            String key = baseName.toLowerCase(Locale.ROOT);
            qtyByProduct.put(key, qtyByProduct.getOrDefault(key, 0) + s.getQuantity());
        }

        List<Map.Entry<String, Double>> series = new ArrayList<>(dailyMap.entrySet());
        int n = series.size();
        if (n < 2) {
            return new ForecastReport(false,
                    "All " + sales.size() + " sales occurred on a single day (" + series.get(0).getKey() + ").\n" +
                            "Sales spanning at least 2 distinct days are required to compute a meaningful trend slope and avoid fake predictions.",
                    sales.size(), n, 0, 0, series.get(0).getValue(), 0, "Single-Day Data Only",
                    series, Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
        }

        // Ordinary Least Squares Linear Regression
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (int i = 0; i < n; i++) {
            double y = series.get(i).getValue();
            sumX += i;
            sumY += y;
            sumXY += i * y;
            sumXX += i * i;
        }
        double denom = n * sumXX - sumX * sumX;
        double slope = denom != 0 ? (n * sumXY - sumX * sumY) / denom : 0;
        double intercept = (sumY - slope * sumX) / n;
        double meanY = sumY / n;

        // R² confidence
        double ssTot = 0, ssRes = 0;
        for (int i = 0; i < n; i++) {
            double y = series.get(i).getValue();
            double pred = intercept + slope * i;
            ssTot += (y - meanY) * (y - meanY);
            ssRes += (y - pred) * (y - pred);
        }
        double r2 = ssTot > 0 ? Math.max(0, Math.min(1, 1.0 - ssRes / ssTot)) : 0.25;
        double confidencePct = Math.min(95, Math.max(15, r2 * 70 + Math.min(25, n * 3)));

        // Exponential Weighted Moving Average (alpha = 0.4)
        double ewma = series.get(0).getValue();
        for (int i = 1; i < n; i++) {
            ewma = 0.4 * series.get(i).getValue() + 0.6 * ewma;
        }

        // Blended 7-day & 30-day revenue forecast
        double f7 = 0;
        for (int k = 1; k <= 7; k++) {
            double lin = Math.max(0, intercept + slope * (n - 1 + k));
            f7 += 0.55 * lin + 0.45 * ewma;
        }
        double f30 = 0;
        for (int k = 1; k <= 30; k++) {
            double lin = Math.max(0, intercept + slope * (n - 1 + Math.min(k, 14)));
            f30 += 0.45 * lin + 0.55 * ewma;
        }

        double slopePct = meanY > 0 ? (slope / meanY) * 100.0 : 0;
        String trend;
        if (slopePct > 3.0) trend = "Growing (+" + String.format(Locale.getDefault(), "%.1f", slopePct) + "%/day)";
        else if (slopePct < -3.0) trend = "Declining (" + String.format(Locale.getDefault(), "%.1f", slopePct) + "%/day)";
        else trend = "Stable";

        // Product velocity & stock replenishment insights
        List<ProductInsight> fast = new ArrayList<>();
        List<ProductInsight> slow = new ArrayList<>();
        List<ProductInsight> reorder = new ArrayList<>();

        int periodDays = Math.max(1, n);
        if (inventory != null) {
            for (Item it : inventory) {
                String key = it.getName().trim().toLowerCase(Locale.ROOT);
                int sold = qtyByProduct.getOrDefault(key, 0);
                double rate = (double) sold / periodDays;
                int daysLeft = rate > 0 ? (int) Math.floor(it.getQuantity() / rate) : 999;
                int targetStock = (int) Math.ceil(Math.max(it.getMinStock() * 2, rate * 30));
                int needed = Math.max(0, targetStock - it.getQuantity());
                double unitCost = it.getPurchasePrice() > 0 ? it.getPurchasePrice() : it.getPrice() * 0.72;

                String cat;
                if (sold == 0) cat = "Dead Stock";
                else if (rate >= 1.0 || sold >= 5) cat = "Fast-Moving";
                else cat = "Slow-Moving";

                ProductInsight insight = new ProductInsight(it.getName(), sold, it.getQuantity(),
                        rate, daysLeft, needed, needed * unitCost, cat);

                if ("Fast-Moving".equals(cat)) fast.add(insight);
                else slow.add(insight);

                if (needed > 0 && (it.getQuantity() <= it.getMinStock() || daysLeft <= 14)) {
                    reorder.add(insight);
                }
            }
        }

        fast.sort((a, b) -> Integer.compare(b.soldQty, a.soldQty));
        slow.sort((a, b) -> Integer.compare(a.soldQty, b.soldQty));
        reorder.sort((a, b) -> Integer.compare(a.daysLeft, b.daysLeft));

        String exp = String.format(Locale.getDefault(),
                "Analyzed %d sales entries across %d distinct day(s) using OLS Linear Regression blended with EWMA (α=0.4). Daily average: ₹ %.2f.",
                sales.size(), n, meanY);

        return new ForecastReport(true, exp, sales.size(), n, f7, f30, meanY, confidencePct, trend,
                series, fast, slow, reorder);
    }
}
