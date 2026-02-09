package com.example.client_app_20.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.client_app_20.R;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etMobile;
    private boolean isLoading = false;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        // ✅ If already logged in, go to splash to decide flow
        if (session.isLoggedIn()) {
            startActivity(new Intent(this, SplashActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_login);

        etMobile = findViewById(R.id.etMobile);

        findViewById(R.id.btnGetOtp).setOnClickListener(v -> requestOtp());
    }

    private void requestOtp() {

        if (isLoading) return;

        String mobile = etMobile.getText().toString().trim();

        if (!mobile.matches("^[6-9]\\d{9}$")) {
            etMobile.setError("Enter valid 10-digit mobile");
            return;
        }

        isLoading = true;

        Map<String, String> body = new HashMap<>();
        body.put("phone", mobile);
        body.put("role", "client");

        // ✅ Updated ApiClient usage
        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.sendOtp(body).enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                isLoading = false;

                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(LoginActivity.this,
                            "Server error. Try again.",
                            Toast.LENGTH_LONG).show();
                    return;
                }

                Map<String, Object> res = response.body();

                boolean success = Boolean.TRUE.equals(res.get("success"));
                String message = res.get("message") != null
                        ? res.get("message").toString()
                        : "OTP not sent";

                if (success) {
                    Intent i = new Intent(LoginActivity.this, OtpActivity.class);
                    i.putExtra("MOBILE_NUMBER", mobile);
                    i.putExtra("ROLE", "client");   // 🔥 VERY IMPORTANT
                    startActivity(i);
                }
                else {
                    Toast.makeText(LoginActivity.this,
                            message,
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                isLoading = false;

                Toast.makeText(LoginActivity.this,
                        "Network error. Check connection.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}
