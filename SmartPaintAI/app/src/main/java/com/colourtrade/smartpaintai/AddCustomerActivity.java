package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddCustomerActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone, etEmail, etAddress, etPoints;
    private DBHelper db;
    private ApiService apiService;
    private int customerId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_customer);

        Toolbar toolbar = findViewById(R.id.toolbarAddCustomer);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        db = new DBHelper(this);
        apiService = RetrofitClient.getClient(this).create(ApiService.class);

        TextView tvTitle = findViewById(R.id.tvCustomerTitle);
        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etCustomerEmail);
        etAddress = findViewById(R.id.etCustomerAddress);
        etPoints = findViewById(R.id.etPoints);
        MaterialButton btnSave = findViewById(R.id.btnSave);

        if (getIntent().hasExtra("id")) {
            customerId = getIntent().getIntExtra("id", -1);
            tvTitle.setText("Edit Customer");
            etName.setText(getIntent().getStringExtra("name"));
            etPhone.setText(getIntent().getStringExtra("phone"));
            etEmail.setText(getIntent().getStringExtra("email"));
            etAddress.setText(getIntent().getStringExtra("address"));
            etPoints.setText(String.valueOf(getIntent().getIntExtra("points", 0)));
            btnSave.setText("UPDATE CUSTOMER");
        }

        btnSave.setOnClickListener(v -> saveCustomer());
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void saveCustomer() {
        String name = textOf(etName);
        String phone = textOf(etPhone);
        String email = textOf(etEmail);
        String address = textOf(etAddress);
        String pointsStr = textOf(etPoints);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Name and Phone are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int points;
        try {
            points = TextUtils.isEmpty(pointsStr) ? 0 : Integer.parseInt(pointsStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid points value", Toast.LENGTH_SHORT).show();
            return;
        }

        if (customerId == -1) {
            db.insertCustomer(name, phone, points, email, address);
            apiService.addCustomer(name, phone, points).enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                    Toast.makeText(AddCustomerActivity.this, "Customer added & synced", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                    Toast.makeText(AddCustomerActivity.this, "Saved locally (offline mode)", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            db.updateCustomer(customerId, name, phone, points, email, address);
            apiService.updateCustomer(customerId, name, phone, points).enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<Void>> call, @NonNull Response<ApiResponse<Void>> response) {
                    Toast.makeText(AddCustomerActivity.this, "Customer updated & synced", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<Void>> call, @NonNull Throwable t) {
                    Toast.makeText(AddCustomerActivity.this, "Updated locally (offline mode)", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        }
    }
}
