package com.colourtrade.smartpaintai.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.colourtrade.smartpaintai.R;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SimpleChartView extends View {

    public static class BarEntry {
        public final String label;
        public final float value;
        public final int color;

        public BarEntry(String label, float value, int color) {
            this.label = label;
            this.value = value;
            this.color = color;
        }
    }

    private final List<BarEntry> entries = new ArrayList<>();
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();
    private String emptyMessage = "No chart data yet";
    private String valuePrefix = "₹";

    public SimpleChartView(Context context) {
        super(context);
        init(context);
    }

    public SimpleChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public SimpleChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        float density = context.getResources().getDisplayMetrics().density;
        labelPaint.setColor(ContextCompat.getColor(context, R.color.colorTextSecondary));
        labelPaint.setTextSize(10f * density);
        labelPaint.setTextAlign(Paint.Align.CENTER);

        valuePaint.setColor(ContextCompat.getColor(context, R.color.colorTextBody));
        valuePaint.setTextSize(9.5f * density);
        valuePaint.setTextAlign(Paint.Align.CENTER);
        valuePaint.setFakeBoldText(true);

        gridPaint.setColor(ContextCompat.getColor(context, R.color.colorStroke));
        gridPaint.setStrokeWidth(1f * density);
    }

    public void setData(List<BarEntry> newEntries, String valuePrefix, String emptyMessage) {
        this.entries.clear();
        if (newEntries != null) {
            this.entries.addAll(newEntries);
        }
        this.valuePrefix = valuePrefix != null ? valuePrefix : "";
        this.emptyMessage = emptyMessage != null ? emptyMessage : "No chart data yet";
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float density = getResources().getDisplayMetrics().density;

        if (entries.isEmpty()) {
            labelPaint.setTextSize(13f * density);
            canvas.drawText(emptyMessage, w / 2f, h / 2f, labelPaint);
            labelPaint.setTextSize(10f * density);
            return;
        }

        float topPad = 24f * density;
        float bottomPad = 32f * density;
        float sidePad = 12f * density;
        float chartH = h - topPad - bottomPad;
        float chartW = w - sidePad * 2f;

        float maxVal = 0f;
        for (BarEntry e : entries) {
            if (e.value > maxVal) maxVal = e.value;
        }
        if (maxVal <= 0f) maxVal = 1f;

        // Horizontal guide lines
        for (int i = 0; i <= 2; i++) {
            float y = topPad + (chartH * i / 2f);
            canvas.drawLine(sidePad, y, w - sidePad, y, gridPaint);
        }

        int count = entries.size();
        float slotW = chartW / count;
        float barW = Math.min(slotW * 0.58f, 40f * density);
        float radius = 6f * density;

        for (int i = 0; i < count; i++) {
            BarEntry e = entries.get(i);
            float centerX = sidePad + slotW * i + slotW / 2f;
            float ratio = Math.max(0f, Math.min(1f, e.value / maxVal));
            float barH = Math.max(e.value > 0 ? 4f * density : 0f, chartH * ratio);
            float top = topPad + chartH - barH;

            barPaint.setColor(e.color);
            barRect.set(centerX - barW / 2f, top, centerX + barW / 2f, topPad + chartH);
            canvas.drawRoundRect(barRect, radius, radius, barPaint);

            String valText = formatShort(e.value);
            canvas.drawText(valuePrefix + valText, centerX, Math.max(12f * density, top - 6f * density), valuePaint);

            String lbl = e.label.length() > 8 ? e.label.substring(0, 7) + "…" : e.label;
            canvas.drawText(lbl, centerX, h - 10f * density, labelPaint);
        }
    }

    private String formatShort(float v) {
        if (v >= 100000f) return String.format(Locale.getDefault(), "%.1fL", v / 100000f);
        if (v >= 1000f) return String.format(Locale.getDefault(), "%.1fk", v / 1000f);
        return String.format(Locale.getDefault(), "%.0f", v);
    }
}
