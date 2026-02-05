package com.example.client_app_20.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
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
import com.example.client_app_20.utils.OrderSyncManager;
import com.example.client_app_20.utils.SessionManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import org.json.JSONObject;

import io.socket.client.IO;
import io.socket.client.Socket;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private static Socket socket;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    private SessionManager session;

    public static Socket getSocket() {
        return socket;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        applySavedTheme();
        super.onCreate(savedInstanceState);

        session = new SessionManager(this);

        // Final safety gate (Splash already handled flow)
        if (!session.isLoggedIn() || session.getToken() == null) {
            goToLogin();
            return;
        }

        if (!session.isProfileCompleted()) {
            startActivity(new Intent(this, ProfileDetailsActivity.class));
            finish();
            return;
        }

        if (!session.isShopCompleted()) {
            startActivity(new Intent(this, ShopDetailsActivity.class));
            finish();
            return;
        }

        if (!session.isApproved()) {
            startActivity(new Intent(this, VerificationPendingActivity.class));
            finish();
            return;
        }

        loadMainUi();
    }

    private void loadMainUi() {
        setContentView(R.layout.activity_main);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        loadRootFragment(new ShopFragment());
        bottomNavigationView.setSelectedItemId(R.id.nav_shop);

        bottomNavigationView.setOnItemSelectedListener(item -> {
            Fragment fragment;

            if (item.getItemId() == R.id.nav_shop) {
                fragment = new ShopFragment();
            } else if (item.getItemId() == R.id.nav_orders) {
                fragment = new OrdersFragment();
            } else if (item.getItemId() == R.id.nav_profile) {
                fragment = new ProfileFragment();
            } else {
                return false;
            }

            loadRootFragment(fragment);
            return true;
        });

        setupBackHandler();
    }

    /**
     * Root fragments must NOT be in back stack
     */
    private void loadRootFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();

        getSupportFragmentManager()
                .popBackStack(null, FragmentManager.POP_BACK_STACK_INCLUSIVE);
    }

    public void setSelectedTab(int menuId) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(menuId);
        }
    }

    private void setupBackHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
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

    @Override
    protected void onStart() {
        super.onStart();

        initSocket();
        connectSocket();

        OrderSyncManager.listenForSyncConfirmation(
                socket
        );
    }

    private void applySavedTheme() {
        SharedPreferences prefs =
                getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        boolean darkEnabled = prefs.getBoolean(KEY_DARK_MODE, false);

        AppCompatDelegate.setDefaultNightMode(
                darkEnabled
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    private void initSocket() {
        if (socket != null) return;

        try {
            socket = IO.socket("http://10.0.2.2:3000");
        } catch (Exception ignored) {}
    }

    private void connectSocket() {
        if (socket == null || socket.connected()) return;

        socket.connect();

        socket.on("receive_message", args -> {
            if (args.length > 0) {
                JSONObject data = (JSONObject) args[0];
                Log.d("MainActivity", "Message: " + data);
            }
        });
    }

    public void showBottomNavigation(boolean show) {
        if (bottomNavigationView != null) {
            bottomNavigationView.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    private void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
