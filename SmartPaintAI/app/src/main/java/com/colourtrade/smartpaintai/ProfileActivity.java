package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.model.UserProfile;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.button.MaterialButton;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvOwnerName, tvShopName, tvContactNo, tvGSTNo, tvLocation;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.toolbarProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);

        tvOwnerName = findViewById(R.id.tvProfileOwnerName);
        tvShopName = findViewById(R.id.tvProfileShopName);
        tvContactNo = findViewById(R.id.tvProfileContactNo);
        tvGSTNo = findViewById(R.id.tvProfileGSTNo);
        tvLocation = findViewById(R.id.tvProfileLocation);

        MaterialButton btnEdit = findViewById(R.id.btnEditProfile);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(ProfileActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        btnLogout.setOnClickListener(v -> {
            sessionManager.clearSession();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(ProfileActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        loadProfile();
    }

    private void loadProfile() {
        int userId = sessionManager.getUserId();
        if (userId <= 0) {
            if (!sessionManager.getName().isEmpty()) {
                tvOwnerName.setText(sessionManager.getName());
            }
            return;
        }

        apiService.getProfile(userId).enqueue(new Callback<ApiResponse<UserProfile>>() {
            @Override
            public void onResponse(Call<ApiResponse<UserProfile>> call, Response<ApiResponse<UserProfile>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    UserProfile user = response.body().getData();
                    tvOwnerName.setText(nonEmpty(user.getName(), "Shop Owner"));
                    tvShopName.setText(nonEmpty(user.getShopName(), "-"));
                    tvContactNo.setText(nonEmpty(user.getContactNo(), "-"));
                    tvGSTNo.setText(nonEmpty(user.getGstNo(), "-"));
                    tvLocation.setText(nonEmpty(user.getLocation(), "-"));
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<UserProfile>> call, Throwable t) {
                Toast.makeText(ProfileActivity.this, "Could not load profile from server", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String nonEmpty(String value, String fallback) {
        return (value == null || value.trim().isEmpty()) ? fallback : value;
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProfile();
    }
}
