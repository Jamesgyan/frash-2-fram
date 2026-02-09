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

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 1500;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        session = new SessionManager(this);

        new Handler(Looper.getMainLooper())
                .postDelayed(this::decideNextScreen, SPLASH_DELAY);
    }

    private void decideNextScreen() {

        if (!session.isLoggedIn()) {
            go(LoginActivity.class);
            return;
        }

        // 🔥 Always ask server first
        checkStatusFromServer();
    }

    // ======================================================

    private void checkStatusFromServer() {

        ApiService api =
                ApiClient.getClient(this).create(ApiService.class);

        api.checkClientStatus().enqueue(new Callback<Map<String, String>>() {

            @Override
            public void onResponse(Call<Map<String, String>> call,
                                   Response<Map<String, String>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    go(VerificationPendingActivity.class);
                    return;
                }

                Map<String, String> res = response.body();

                boolean profileDone =
                        "1".equals(res.get("profile_completed"));
                boolean shopDone =
                        "1".equals(res.get("shop_completed"));
                boolean approved =
                        "1".equals(res.get("approved"));

                // 🔥 Sync session
                session.setProfileCompleted(profileDone);
                session.setShopCompleted(shopDone);
                session.setApproved(approved);

                if (approved) {
                    go(MainActivity.class);
                } else if (!profileDone) {
                    go(ProfileDetailsActivity.class);
                } else if (!shopDone) {
                    go(ShopDetailsActivity.class);
                } else {
                    go(VerificationPendingActivity.class);
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                go(VerificationPendingActivity.class);
            }
        });
    }



    // ======================================================

    private void go(Class<?> cls) {
        Intent i = new Intent(this, cls);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
