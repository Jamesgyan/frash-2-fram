package com.example.client_app_20.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.client_app_20.R;
import com.example.client_app_20.fragments.OrdersFragment;
import com.example.client_app_20.fragments.ProfileFragment;
import com.example.client_app_20.fragments.ShopFragment;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private SessionManager session;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applySavedTheme();
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            go(LoginActivity.class);
            return;
        }

        verifyApprovalAndLoad();
    }

    // =======================================================
    // APPROVAL FLOW
    // =======================================================

    private void verifyApprovalAndLoad() {

        ApiService api = ApiClient.getClient(this)
                .create(ApiService.class);

        api.checkClientStatus().enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call,
                                   Response<Map<String, String>> response) {

                if (!response.isSuccessful() || response.body() == null) {
                    go(VerificationPendingActivity.class);
                    return;
                }

                Map<String, String> res = response.body();

                boolean profileDone = "1".equals(res.get("profile_completed"));
                boolean shopDone    = "1".equals(res.get("shop_completed"));
                boolean approved    = "1".equals(res.get("approved"));

                session.setProfileCompleted(profileDone);
                session.setShopCompleted(shopDone);
                session.setApproved(approved);

                if (!profileDone) {
                    go(ProfileDetailsActivity.class);
                } else if (!shopDone) {
                    go(ShopDetailsActivity.class);
                } else if (!approved) {
                    go(VerificationPendingActivity.class);
                } else {
                    loadMainUi();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                go(VerificationPendingActivity.class);
            }
        });
    }

    // =======================================================
    // MAIN UI
    // =======================================================

    private void loadMainUi() {
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Default fragment
        loadRootFragment(new ShopFragment());
        bottomNavigationView.setSelectedItemId(R.id.nav_shop);

        bottomNavigationView.setOnItemSelectedListener(item -> {

            Fragment fragment;

            if (item.getItemId() == R.id.nav_shop) {
                fragment = new ShopFragment();
            } else if (item.getItemId() == R.id.nav_orders) {
                fragment = new OrdersFragment();
            } else {
                fragment = new ProfileFragment();
            }

            loadRootFragment(fragment);
            return true;
        });

        setupBackHandler();
    }

    // =======================================================
    // FRAGMENT HANDLING
    // =======================================================

    private void loadRootFragment(Fragment fragment) {

        FragmentManager fm = getSupportFragmentManager();

        // 🔥 Clear back stack FIRST
        fm.popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);

        fm.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    // Used by PaymentFragment / Order success
    public void setSelectedTab(int menuId) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(menuId);
        }
    }

    public void showBottomNavigation(boolean show) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    // =======================================================
    // BACK HANDLING
    // =======================================================

    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {

                        FragmentManager fm = getSupportFragmentManager();

                        if (fm.getBackStackEntryCount() > 0) {
                            fm.popBackStack();
                            return;
                        }

                        if (bottomNavigationView == null) {
                            finish();
                            return;
                        }

                        int selected = bottomNavigationView.getSelectedItemId();

                        if (selected != R.id.nav_shop) {
                            bottomNavigationView.setSelectedItemId(R.id.nav_shop);
                            loadRootFragment(new ShopFragment());
                        } else {
                            finish();
                        }
                    }
                });
    }

    // =======================================================
    // THEME
    // =======================================================

    private void applySavedTheme() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean darkEnabled = prefs.getBoolean(KEY_DARK_MODE, false);

        AppCompatDelegate.setDefaultNightMode(
                darkEnabled
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    // =======================================================
    // NAVIGATION HELPER
    // =======================================================

    private void go(Class<?> cls) {
        Intent i = new Intent(this, cls);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
