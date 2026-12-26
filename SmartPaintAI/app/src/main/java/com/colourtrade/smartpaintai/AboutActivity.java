package com.colourtrade.smartpaintai;

import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.button.MaterialButton;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Toolbar toolbar = findViewById(R.id.toolbarAbout);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        TextView tvVersion = findViewById(R.id.tvAppVersion);
        try {
            PackageInfo pInfo = getPackageManager().getPackageInfo(getPackageName(), 0);
            tvVersion.setText("Version " + pInfo.versionName);
        } catch (Exception ignored) {
            tvVersion.setText("Version 1.0");
        }

        MaterialButton btnPrivacy = findViewById(R.id.btnPrivacyPolicy);
        btnPrivacy.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Privacy Policy")
                .setMessage("SmartPaint AI stores your business inventory, billing, customer, supplier, expense, and AI visualization data locally in SQLite on your device and syncs only with your configured PHP/MySQL server.\n\nNo personal data or room photos are shared with third-party advertisers, and no secret API keys are embedded inside the application.")
                .setPositiveButton("Close", null)
                .show());
    }
}
