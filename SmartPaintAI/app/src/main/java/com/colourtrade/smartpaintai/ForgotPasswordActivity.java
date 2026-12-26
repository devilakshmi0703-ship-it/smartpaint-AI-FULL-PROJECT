package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnReset;
    private TextView tvBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etForgotEmail);
        btnReset = findViewById(R.id.btnResetPassword);
        tvBack = findViewById(R.id.tvBackToLoginForgot);

        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Please enter your email", Toast.LENGTH_SHORT).show();
                return;
            }

            com.colourtrade.smartpaintai.network.ApiService apiService = com.colourtrade.smartpaintai.network.RetrofitClient.getClient().create(com.colourtrade.smartpaintai.network.ApiService.class);
            apiService.forgotPassword(email).enqueue(new retrofit2.Callback<com.colourtrade.smartpaintai.network.ApiResponse<Void>>() {
                @Override
                public void onResponse(retrofit2.Call<com.colourtrade.smartpaintai.network.ApiResponse<Void>> call, retrofit2.Response<com.colourtrade.smartpaintai.network.ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                        Toast.makeText(ForgotPasswordActivity.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        String msg = (response.body() != null) ? response.body().getMessage() : "Request failed";
                        Toast.makeText(ForgotPasswordActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.colourtrade.smartpaintai.network.ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(ForgotPasswordActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        });

        tvBack.setOnClickListener(v -> finish());
    }
}