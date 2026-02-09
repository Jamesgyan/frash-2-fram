package com.example.client_app_20.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import com.example.client_app_20.R;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class VerificationPendingActivity extends AppCompatActivity {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SessionManager session;
    private boolean polling = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification_pending);

        session = new SessionManager(this);

        // Safety only — NEVER redirect to profile/shop from here
        if (!session.isLoggedIn()) {
            go(LoginActivity.class);
            return;
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        polling = true;
        poll();
    }

    @Override
    protected void onStop() {
        super.onStop();
        polling = false;
        handler.removeCallbacksAndMessages(null);
    }

    // ======================================================

    private void poll() {

        if (!polling) return;

        ApiService api = ApiClient.getClient(this)
                .create(ApiService.class);

        api.checkClientStatus().enqueue(new Callback<Map<String, String>>() {

            @Override
            public void onResponse(Call<Map<String, String>> call,
                                   Response<Map<String, String>> response) {

                if (!polling) return;

                if (!response.isSuccessful() || response.body() == null) {
                    retry();
                    return;
                }

                Map<String, String> res = response.body();

                boolean approved =
                        "1".equals(res.get("approved"));

                // 🔥 Only thing that matters here
                session.setApproved(approved);

                if (approved) {
                    go(MainActivity.class);
                } else {
                    retry();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                retry();
            }
        });
    }

    private void retry() {
        handler.postDelayed(this::poll, 5000);
    }

    private void go(Class<?> c) {
        Intent i = new Intent(this, c);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
