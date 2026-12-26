package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;

public class SettingsActivity extends AppCompatActivity {

    private MaterialSwitch switchDark, switchNotifications;
    private TextInputEditText etGST, etShopName, etShopAddress, etShopPhone, etShopEmail, etGstNumber, etInvoicePrefix, etServerUrl;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        Toolbar toolbar = findViewById(R.id.toolbarSettings);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        sharedPreferences = getSharedPreferences(SmartPaintApp.PREF_SETTINGS, MODE_PRIVATE);

        switchDark = findViewById(R.id.switchDark);
        switchNotifications = findViewById(R.id.switchNotifications);
        etGST = findViewById(R.id.etGST);
        etShopName = findViewById(R.id.etShopName);
        etShopAddress = findViewById(R.id.etShopAddress);
        etShopPhone = findViewById(R.id.etShopPhone);
        etShopEmail = findViewById(R.id.etShopEmail);
        etGstNumber = findViewById(R.id.etGstNumber);
        etInvoicePrefix = findViewById(R.id.etInvoicePrefix);
        etServerUrl = findViewById(R.id.etServerUrl);

        MaterialButton btnSave = findViewById(R.id.btnSave);
        MaterialButton btnEmulator = findViewById(R.id.btnUseEmulatorUrl);
        MaterialButton btnLan = findViewById(R.id.btnUseLanUrl);
        MaterialButton btnLogout = findViewById(R.id.btnSettingsLogout);

        loadSettings();

        switchDark.setOnCheckedChangeListener((buttonView, isChecked) -> {
            sharedPreferences.edit().putBoolean("isDarkMode", isChecked).apply();
            AppCompatDelegate.setDefaultNightMode(
                    isChecked ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO);
        });

        btnEmulator.setOnClickListener(v -> etServerUrl.setText(RetrofitClient.EMULATOR_BASE_URL));
        btnLan.setOnClickListener(v -> etServerUrl.setText(RetrofitClient.DEFAULT_BASE_URL));
        btnSave.setOnClickListener(v -> saveSettings());

        btnLogout.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to log out?")
                .setPositiveButton("Logout", (d, w) -> {
                    new SessionManager(this).clearSession();
                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show());
    }

    private void loadSettings() {
        switchDark.setChecked(sharedPreferences.getBoolean("isDarkMode", false));
        switchNotifications.setChecked(sharedPreferences.getBoolean("low_stock_alerts", true));
        etGST.setText(sharedPreferences.getString("gst_percentage", "18"));
        etShopName.setText(sharedPreferences.getString("shop_name", "SmartPaint AI Store"));
        etShopAddress.setText(sharedPreferences.getString("shop_address", ""));
        etShopPhone.setText(sharedPreferences.getString("shop_phone", ""));
        etShopEmail.setText(sharedPreferences.getString("shop_email", ""));
        etGstNumber.setText(sharedPreferences.getString("gst_number", ""));
        etInvoicePrefix.setText(sharedPreferences.getString("invoice_prefix", "SPA"));
        etServerUrl.setText(RetrofitClient.getBaseUrl(this));
    }

    private String str(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void saveSettings() {
        String gst = str(etGST);
        try {
            double g = Double.parseDouble(gst.isEmpty() ? "18" : gst);
            if (g < 0 || g > 100) {
                Toast.makeText(this, "GST must be between 0% and 100%", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid GST percentage", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("low_stock_alerts", switchNotifications.isChecked());
        editor.putString("gst_percentage", gst.isEmpty() ? "18" : gst);
        editor.putString("shop_name", str(etShopName).isEmpty() ? "SmartPaint AI Store" : str(etShopName));
        editor.putString("shop_address", str(etShopAddress));
        editor.putString("shop_phone", str(etShopPhone));
        editor.putString("shop_email", str(etShopEmail));
        editor.putString("gst_number", str(etGstNumber));
        editor.putString("invoice_prefix", str(etInvoicePrefix).isEmpty() ? "SPA" : str(etInvoicePrefix));
        editor.apply();

        RetrofitClient.setBaseUrl(this, str(etServerUrl));

        Toast.makeText(this, "Settings saved successfully", Toast.LENGTH_SHORT).show();
        finish();
    }
}
