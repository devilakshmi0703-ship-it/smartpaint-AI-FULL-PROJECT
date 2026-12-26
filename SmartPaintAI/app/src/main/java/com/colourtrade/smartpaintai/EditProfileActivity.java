package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.model.UserProfile;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etShopName, etOwnerName, etContactNo, etGSTNo, etLocation;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        Toolbar toolbar = findViewById(R.id.toolbarEditProfile);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> finish());

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getClient().create(ApiService.class);

        etShopName = findViewById(R.id.etShopName);
        etOwnerName = findViewById(R.id.etOwnerName);
        etContactNo = findViewById(R.id.etContactNo);
        etGSTNo = findViewById(R.id.etGSTNo);
        etLocation = findViewById(R.id.etLocation);

        loadCurrentProfile();

        MaterialButton btnSave = findViewById(R.id.btnSaveProfile);
        btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadCurrentProfile() {
        int userId = sessionManager.getUserId();
        if (userId <= 0) {
            return;
        }

        apiService.getProfile(userId).enqueue(new Callback<ApiResponse<UserProfile>>() {
            @Override
            public void onResponse(Call<ApiResponse<UserProfile>> call, Response<ApiResponse<UserProfile>> response) {
                if (response.isSuccessful() && response.body() != null
                        && "success".equals(response.body().getStatus())
                        && response.body().getData() != null) {
                    UserProfile user = response.body().getData();
                    if (user.getShopName() != null) etShopName.setText(user.getShopName());
                    if (user.getName() != null) etOwnerName.setText(user.getName());
                    if (user.getContactNo() != null) etContactNo.setText(user.getContactNo());
                    if (user.getGstNo() != null) etGSTNo.setText(user.getGstNo());
                    if (user.getLocation() != null) etLocation.setText(user.getLocation());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<UserProfile>> call, Throwable t) {
                // Keep existing field text if server unreachable
            }
        });
    }

    private void saveProfile() {
        int userId = sessionManager.getUserId();
        if (userId <= 0) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            return;
        }

        String shopName = etShopName.getText() != null ? etShopName.getText().toString().trim() : "";
        String ownerName = etOwnerName.getText() != null ? etOwnerName.getText().toString().trim() : "";
        String contactNo = etContactNo.getText() != null ? etContactNo.getText().toString().trim() : "";
        String gstNo = etGSTNo.getText() != null ? etGSTNo.getText().toString().trim() : "";
        String location = etLocation.getText() != null ? etLocation.getText().toString().trim() : "";

        if (TextUtils.isEmpty(ownerName)) {
            Toast.makeText(this, "Owner Name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        apiService.updateProfile(userId, ownerName, shopName, contactNo, gstNo, location)
                .enqueue(new Callback<ApiResponse<UserProfile>>() {
                    @Override
                    public void onResponse(Call<ApiResponse<UserProfile>> call, Response<ApiResponse<UserProfile>> response) {
                        if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                            sessionManager.saveSession(userId, ownerName, sessionManager.getEmail());
                            Toast.makeText(EditProfileActivity.this, "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            String msg = (response.body() != null) ? response.body().getMessage() : "Failed to update profile";
                            Toast.makeText(EditProfileActivity.this, msg, Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse<UserProfile>> call, Throwable t) {
                        Toast.makeText(EditProfileActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
