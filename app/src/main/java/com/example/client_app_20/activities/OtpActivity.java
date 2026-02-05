package com.example.client_app_20.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Base64;
import android.view.KeyEvent;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.client_app_20.R;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.User;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpActivity extends AppCompatActivity {

    private EditText[] otp;
    private LinearLayout otpContainer;
    private TextView tvResend;

    private String mobile;
    private SessionManager session;
    private boolean isVerifying = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_otp);

        mobile = getIntent().getStringExtra("MOBILE_NUMBER");
        if (mobile == null) {
            finish();
            return;
        }

        session = new SessionManager(this);

        otpContainer = findViewById(R.id.otpContainer);
        tvResend = findViewById(R.id.tvResend);

        otp = new EditText[]{
                findViewById(R.id.otp1),
                findViewById(R.id.otp2),
                findViewById(R.id.otp3),
                findViewById(R.id.otp4),
                findViewById(R.id.otp5),
                findViewById(R.id.otp6)
        };

        setupOtpInputs();
        startResendTimer();

        findViewById(R.id.btnVerifyOtp).setOnClickListener(v -> verifyOtp());
    }

    private void verifyOtp() {

        if (isVerifying) return;

        StringBuilder enteredOtp = new StringBuilder();
        for (EditText e : otp) enteredOtp.append(e.getText().toString());

        if (enteredOtp.length() != 6) {
            Toast.makeText(this, "Enter 6-digit OTP", Toast.LENGTH_SHORT).show();
            return;
        }

        isVerifying = true;

        Map<String, String> body = new HashMap<>();
        body.put("phone", mobile);
        body.put("otp", enteredOtp.toString());

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.verifyOtp(body).enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                isVerifying = false;

                if (!response.isSuccessful() || response.body() == null) {
                    showOtpError();
                    return;
                }

                Map<String, Object> res = response.body();

                if (!"verified".equals(String.valueOf(res.get("status")))) {
                    showOtpError();
                    return;
                }

                // ✅ TOKEN FROM SERVER
                String tokenFromServer = String.valueOf(res.get("token"));

                // decode token: userId|mobile
                String decoded = new String(Base64.decode(tokenFromServer, Base64.DEFAULT));
                String[] parts = decoded.split("\\|");
                int userId = Integer.parseInt(parts[0]);

                // ✅ READ REAL SERVER FLAGS
                boolean profileDone =
                        "1".equals(String.valueOf(res.get("profile_completed")));
                boolean shopDone =
                        "1".equals(String.valueOf(res.get("shop_completed")));
                boolean approved =
                        "1".equals(String.valueOf(res.get("approved")));

                // ✅ SESSION
                session.createSession(
                        String.valueOf(userId),
                        tokenFromServer,
                        "client",
                        mobile
                );

                session.setProfileCompleted(profileDone);
                session.setShopCompleted(shopDone);
                session.setApproved(approved);

                // ✅ SAVE USER IN ROOM
                AppDatabase.getExecutor().execute(() -> {

                    AppDatabase db = AppDatabase.getInstance(OtpActivity.this);
                    db.userDao().logoutAll();

                    User u = new User();
                    u.id = userId;
                    u.mobileNumber = mobile;
                    u.isLoggedIn = true;
                    u.profileCompleted = profileDone;
                    u.shopCompleted = shopDone;
                    u.isApproved = approved;

                    db.userDao().insert(u);

                    runOnUiThread(() ->
                            navigateNext(approved, profileDone, shopDone)
                    );
                });
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                isVerifying = false;
                Toast.makeText(OtpActivity.this,
                        "Network error. Try again.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateNext(boolean approved,
                              boolean profileDone,
                              boolean shopDone) {

        Intent i;

        if (approved) {
            i = new Intent(this, MainActivity.class);
        } else if (!profileDone) {
            i = new Intent(this, ProfileDetailsActivity.class);
        } else if (!shopDone) {
            i = new Intent(this, ShopDetailsActivity.class);
        } else {
            i = new Intent(this, VerificationPendingActivity.class);
        }

        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void showOtpError() {
        otpContainer.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.shake));
        Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show();
        for (EditText e : otp) e.setText("");
        otp[0].requestFocus();
    }

    private void setupOtpInputs() {
        for (int i = 0; i < otp.length; i++) {
            final int index = i;

            otp[i].addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) {}
                @Override public void afterTextChanged(Editable s) {
                    if (s.length() == 1 && index < otp.length - 1) {
                        otp[index + 1].requestFocus();
                    }
                }
            });

            otp[i].setOnKeyListener((v, keyCode, event) -> {
                if (keyCode == KeyEvent.KEYCODE_DEL &&
                        event.getAction() == KeyEvent.ACTION_DOWN &&
                        otp[index].getText().toString().isEmpty() &&
                        index > 0) {
                    otp[index - 1].requestFocus();
                }
                return false;
            });
        }
    }

    private void startResendTimer() {
        tvResend.setEnabled(false);
        new CountDownTimer(30000, 1000) {
            public void onTick(long ms) {
                tvResend.setText("Resend OTP in " + ms / 1000 + "s");
            }
            public void onFinish() {
                tvResend.setText("Resend OTP");
                tvResend.setEnabled(true);
            }
        }.start();
    }
}
