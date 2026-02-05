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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification_pending);

        session = new SessionManager(this);
        startPolling();
    }

    private void startPolling() {
        handler.postDelayed(this::checkStatus, 4000);
    }

    private void checkStatus() {

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.checkClientStatus().enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call,
                                   Response<Map<String, String>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    startPolling();
                    return;
                }

                String status = response.body().get("status");

                if ("approved".equals(status)) {
                    session.setApproved(true);
                    go(MainActivity.class);
                    return;
                }

                if ("rejected".equals(status)) {
                    session.logout();
                    go(LoginActivity.class);
                    return;
                }

                startPolling(); // still pending
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                startPolling();
            }
        });
    }

    private void go(Class<?> c){
        Intent i = new Intent(this, c);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
