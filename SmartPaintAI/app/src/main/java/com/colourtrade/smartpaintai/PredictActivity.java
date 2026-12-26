package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.colourtrade.smartpaintai.ai.ColorHarmonyEngine;
import com.colourtrade.smartpaintai.model.ColorRecommendation;
import com.colourtrade.smartpaintai.model.Item;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class PredictActivity extends AppCompatActivity {

    private AutoCompleteTextView roomTypeSpinner, lightingSpinner;
    private TextInputEditText etBaseHex;
    private View viewSelectedBase;
    private LinearLayout suggestionsContainer, baseSwatches;
    private TextView tvResultsHeader;
    private DBHelper dbHelper;
    private int selectedBaseColor = Color.parseColor("#3949AB");

    private final String[] rooms = {"Living Room", "Bedroom", "Kitchen", "Office", "Bathroom", "Kids Room", "Exterior"};
    private final String[] lightingOptions = {"Natural", "Warm", "Cool"};
    private final String[] basePresets = {
            "#3949AB", "#008080", "#2E8B57", "#C86D51", "#F28B6B",
            "#D49B35", "#D7C9F2", "#7D5A7E", "#8EC5FC", "#EDE3D2", "#5B4033", "#363C44"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_predict);

        Toolbar toolbar = findViewById(R.id.toolbarPredict);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);

        roomTypeSpinner = findViewById(R.id.autoCompleteRoomType);
        lightingSpinner = findViewById(R.id.autoCompleteLighting);
        etBaseHex = findViewById(R.id.etBaseHex);
        viewSelectedBase = findViewById(R.id.viewSelectedBase);
        baseSwatches = findViewById(R.id.baseColorSwatches);
        suggestionsContainer = findViewById(R.id.suggestionsContainer);
        tvResultsHeader = findViewById(R.id.tvResultsHeader);

        roomTypeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, rooms));
        lightingSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, lightingOptions));

        buildBaseSwatches();

        etBaseHex.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                try {
                    selectedBaseColor = Color.parseColor(s.toString().trim());
                    viewSelectedBase.setBackgroundColor(selectedBaseColor);
                } catch (Exception ignored) {
                }
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        MaterialButton btnPredict = findViewById(R.id.btnPredict);
        MaterialButton btnHistory = findViewById(R.id.btnSavedPalettes);
        btnPredict.setOnClickListener(v -> generatePrediction());
        btnHistory.setOnClickListener(v -> showSavedHistoryDialog());

        generatePrediction();
    }

    private void buildBaseSwatches() {
        baseSwatches.removeAllViews();
        List<String> swatches = new ArrayList<>();
        for (String p : basePresets) swatches.add(p);
        // Include inventory colors if available
        for (Item item : dbHelper.getAllItemsList()) {
            String code = item.getColorCode();
            if (code.startsWith("#") && !swatches.contains(code)) {
                swatches.add(code);
            }
        }

        for (String hex : swatches) {
            try {
                int color = Color.parseColor(hex);
                View v = new View(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(92, 92);
                lp.setMargins(8, 0, 8, 0);
                v.setLayoutParams(lp);
                GradientDrawable bg = new GradientDrawable();
                bg.setShape(GradientDrawable.OVAL);
                bg.setColor(color);
                bg.setStroke(3, Color.LTGRAY);
                v.setBackground(bg);
                v.setOnClickListener(x -> {
                    selectedBaseColor = color;
                    etBaseHex.setText(hex);
                    viewSelectedBase.setBackgroundColor(color);
                });
                baseSwatches.addView(v);
            } catch (Exception ignored) {
            }
        }
    }

    private void generatePrediction() {
        String room = roomTypeSpinner.getText().toString().trim();
        String lighting = lightingSpinner.getText().toString().trim();
        if (room.isEmpty()) room = "Living Room";
        if (lighting.isEmpty()) lighting = "Natural";

        List<Item> inventory = dbHelper.getAllItemsList();
        List<ColorHarmonyEngine.Recommendation> recs =
                ColorHarmonyEngine.generatePalettes(selectedBaseColor, room, lighting, inventory);

        tvResultsHeader.setVisibility(View.VISIBLE);
        tvResultsHeader.setText("Harmonies for " + room + " (" + lighting + " Light)");
        suggestionsContainer.removeAllViews();

        final String finalRoom = room;
        final String baseHex = ColorHarmonyEngine.toHex(selectedBaseColor);
        for (ColorHarmonyEngine.Recommendation r : recs) {
            addRecommendationCard(finalRoom, baseHex, r);
        }
    }

    private void addRecommendationCard(String room, String baseHex, ColorHarmonyEngine.Recommendation r) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        cp.setMargins(0, 0, 0, 18);
        card.setLayoutParams(cp);
        card.setRadius(28f);
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.colorCardBg));
        card.setStrokeColor(ContextCompat.getColor(this, R.color.colorStroke));
        card.setStrokeWidth(2);

        LinearLayout inner = new LinearLayout(this);
        inner.setOrientation(LinearLayout.VERTICAL);
        inner.setPadding(32, 28, 32, 24);

        // Two-tone color bar
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 110));
        View c1 = new View(this);
        c1.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        c1.setBackgroundColor(Color.parseColor(r.hex1));
        View c2 = new View(this);
        c2.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f));
        c2.setBackgroundColor(Color.parseColor(r.hex2));
        bar.addView(c1);
        bar.addView(c2);
        inner.addView(bar);

        TextView title = new TextView(this);
        title.setText(r.title + "  •  " + r.harmonyType);
        title.setTextColor(ContextCompat.getColor(this, R.color.colorTextMain));
        title.setTextSize(15f);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 18, 0, 4);
        inner.addView(title);

        TextView names = new TextView(this);
        names.setText(r.colorNames);
        names.setTextColor(ContextCompat.getColor(this, R.color.colorTextBody));
        names.setTextSize(13f);
        inner.addView(names);

        TextView reason = new TextView(this);
        reason.setText(r.reasoning);
        reason.setTextColor(ContextCompat.getColor(this, R.color.colorTextSecondary));
        reason.setTextSize(12f);
        reason.setPadding(0, 6, 0, 6);
        inner.addView(reason);

        if (!r.inventoryMatch.isEmpty()) {
            TextView match = new TextView(this);
            match.setText(r.inventoryMatch);
            match.setTextColor(ContextCompat.getColor(this, R.color.colorSuccess));
            match.setTextSize(12f);
            match.setTypeface(null, android.graphics.Typeface.BOLD);
            inner.addView(match);
        }

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setPadding(0, 10, 0, 0);

        Button btnSave = new Button(this, null, android.R.attr.borderlessButtonStyle);
        btnSave.setText("SAVE PALETTE");
        btnSave.setOnClickListener(v -> {
            dbHelper.saveColorRecommendation(room, baseHex, r.title, r.harmonyType, r.hex1, r.hex2, r.colorNames);
            Toast.makeText(this, "Saved to color history", Toast.LENGTH_SHORT).show();
        });

        Button btnPreview = new Button(this, null, android.R.attr.borderlessButtonStyle);
        btnPreview.setText("TRY ON WALL");
        btnPreview.setOnClickListener(v -> {
            Intent i = new Intent(this, VisualizerActivity.class);
            i.putExtra("paint_hex", r.hex1);
            startActivity(i);
        });

        actions.addView(btnSave);
        actions.addView(btnPreview);
        inner.addView(actions);
        card.addView(inner);
        suggestionsContainer.addView(card);
    }

    private void showSavedHistoryDialog() {
        List<ColorRecommendation> saved = dbHelper.getSavedColorRecommendations();
        if (saved.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Saved Recommendations")
                    .setMessage("No palettes saved yet. Tap \"SAVE PALETTE\" on any recommendation.")
                    .setPositiveButton("Close", null)
                    .show();
            return;
        }
        String[] labels = new String[saved.size()];
        for (int i = 0; i < saved.size(); i++) {
            ColorRecommendation cr = saved.get(i);
            labels[i] = cr.getRoomType() + " • " + cr.getPaletteTitle() + "\n" + cr.getHex1() + " & " + cr.getHex2();
        }
        new AlertDialog.Builder(this)
                .setTitle("Saved Color Palettes")
                .setItems(labels, (d, which) -> {
                    ColorRecommendation cr = saved.get(which);
                    Intent i = new Intent(this, VisualizerActivity.class);
                    i.putExtra("paint_hex", cr.getHex1());
                    startActivity(i);
                })
                .setNegativeButton("Close", null)
                .show();
    }
}
