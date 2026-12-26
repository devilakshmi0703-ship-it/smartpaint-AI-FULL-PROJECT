package com.colourtrade.smartpaintai;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.colourtrade.smartpaintai.model.UserProfile;
import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) {
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_main);

        Button btnLogin = findViewById(R.id.btnLogin);
        TextView tvForgot = findViewById(R.id.tvForgotPassword);
        TextView tvSignup = findViewById(R.id.tvSignupLink);

        TextInputEditText etEmail = findViewById(R.id.etLoginEmail);
        TextInputEditText etPassword = findViewById(R.id.etLoginPassword);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
                return;
            }

            btnLogin.setEnabled(false);
            ApiService apiService = RetrofitClient.getClient(this).create(ApiService.class);
            apiService.login(email, password).enqueue(new Callback<ApiResponse<UserProfile>>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse<UserProfile>> call, @NonNull Response<ApiResponse<UserProfile>> response) {
                    btnLogin.setEnabled(true);
                    if (response.isSuccessful() && response.body() != null
                            && "success".equals(response.body().getStatus())
                            && response.body().getData() != null) {
                        UserProfile user = response.body().getData();
                        session.saveSession(user.getId(), user.getName(), email, "Admin");
                        Toast.makeText(MainActivity.this, "Welcome " + user.getName(), Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                        finish();
                    } else {
                        String msg = (response.body() != null) ? response.body().getMessage() : "Login failed";
                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse<UserProfile>> call, @NonNull Throwable t) {
                    btnLogin.setEnabled(true);
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Server Unreachable")
                            .setMessage("Could not connect to " + RetrofitClient.getBaseUrl(MainActivity.this) +
                                    "\n\nYou can check the server URL in Settings or continue in Offline Mode using the local SQLite database.")
                            .setPositiveButton("Continue Offline", (d, w) -> {
                                String fallbackName = email.contains("@") ? email.substring(0, email.indexOf('@')) : email;
                                session.saveSession(0, fallbackName, email, "Admin");
                                startActivity(new Intent(MainActivity.this, DashboardActivity.class));
                                finish();
                            })
                            .setNegativeButton("Retry", null)
                            .show();
                }
            });
        });

        tvForgot.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ForgotPasswordActivity.class)));
        tvSignup.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, SignupActivity.class)));
    }
}
