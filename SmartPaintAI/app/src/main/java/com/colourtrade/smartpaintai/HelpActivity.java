package com.colourtrade.smartpaintai;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.colourtrade.smartpaintai.network.ApiResponse;
import com.colourtrade.smartpaintai.network.ApiService;
import com.colourtrade.smartpaintai.network.RetrofitClient;
import com.colourtrade.smartpaintai.network.SessionManager;
import com.google.android.material.textfield.TextInputEditText;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HelpActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);

        Toolbar toolbar = findViewById(R.id.toolbarHelp);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Help & Support");
        }

        TextInputEditText etFeedback = findViewById(R.id.etFeedback);
        Button btnSubmit = findViewById(R.id.btnSubmitFeedback);
        ApiService apiService = RetrofitClient.getClient().create(ApiService.class);
        SessionManager sessionManager = new SessionManager(this);

        btnSubmit.setOnClickListener(v -> {
            String message = etFeedback.getText() != null ? etFeedback.getText().toString().trim() : "";
            if (TextUtils.isEmpty(message)) {
                Toast.makeText(this, "Please type your issue or feedback", Toast.LENGTH_SHORT).show();
                return;
            }

            int uid = sessionManager.getUserId();
            Integer userId = (uid > 0) ? uid : null;

            apiService.submitFeedback(userId, message).enqueue(new Callback<ApiResponse<Void>>() {
                @Override
                public void onResponse(Call<ApiResponse<Void>> call, Response<ApiResponse<Void>> response) {
                    if (response.isSuccessful() && response.body() != null && "success".equals(response.body().getStatus())) {
                        Toast.makeText(HelpActivity.this, response.body().getMessage(), Toast.LENGTH_LONG).show();
                        finish();
                    } else {
                        String msg = (response.body() != null) ? response.body().getMessage() : "Failed to submit feedback";
                        Toast.makeText(HelpActivity.this, msg, Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(Call<ApiResponse<Void>> call, Throwable t) {
                    Toast.makeText(HelpActivity.this, "Failed to connect to server", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
