package com.example.client_app_20.fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.example.client_app_20.R;
import com.example.client_app_20.activities.LoginActivity;
import com.example.client_app_20.activities.MainActivity;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.Constants;
import com.example.client_app_20.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileFragment extends Fragment {

    private ImageView ivProfilePhoto;
    private FloatingActionButton btnEditProfile;
    private TextView tvName, tvMobile, tvShopName;
    private SwitchCompat switchDarkMode;
    private View btnLogout;

    private SessionManager session;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        ivProfilePhoto = view.findViewById(R.id.ivProfilePhoto);
        btnEditProfile = view.findViewById(R.id.btnEditProfile);
        tvName = view.findViewById(R.id.tvName);
        tvMobile = view.findViewById(R.id.tvMobile);
        tvShopName = view.findViewById(R.id.tvShopName);
        switchDarkMode = view.findViewById(R.id.switchDarkMode);
        btnLogout = view.findViewById(R.id.btnLogout);

        session = new SessionManager(requireContext());

        loadProfile();
        loadSettings();
        setupClicks();

        return view;
    }

    /* ================= LOAD PROFILE ================= */

    private void loadProfile() {
        tvName.setText(
                session.getName() != null ? session.getName() : "Customer"
        );

        tvMobile.setText(
                session.getMobileNumber() != null
                        ? session.getMobileNumber()
                        : "Unknown"
        );

        tvShopName.setText("My Shop");

        String photoPath = session.getProfileImage();

        if (photoPath != null && !photoPath.isEmpty()) {

            // SERVER IMAGE
            if (photoPath.startsWith("uploads/")) {
                Glide.with(this)
                        .load(Constants.IMAGE_BASE_URL + photoPath)
                        .placeholder(R.drawable.ic_profile_placeholder)
                        .error(R.drawable.ic_profile_placeholder)
                        .into(ivProfilePhoto);
            }
            // LOCAL IMAGE (fallback)
            else {
                Glide.with(this)
                        .load(photoPath)
                        .into(ivProfilePhoto);
            }

        } else {
            ivProfilePhoto.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }


    /* ================= SETTINGS ================= */

    private void loadSettings() {
        boolean darkEnabled = requireContext()
                .getSharedPreferences(PREFS_NAME, 0)
                .getBoolean(KEY_DARK_MODE, false);

        switchDarkMode.setChecked(darkEnabled);
        applyDarkMode(darkEnabled);
    }

    private void setupClicks() {

        btnEditProfile.setOnClickListener(v -> openGallery());

        switchDarkMode.setOnCheckedChangeListener((b, checked) -> {
            requireContext()
                    .getSharedPreferences(PREFS_NAME, 0)
                    .edit()
                    .putBoolean(KEY_DARK_MODE, checked)
                    .apply();
            applyDarkMode(checked);
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    private void applyDarkMode(boolean enabled) {
        AppCompatDelegate.setDefaultNightMode(
                enabled
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    /* ================= IMAGE PICK ================= */

    private void openGallery() {
        if (!hasPermission()) {
            requestPermission();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(
                    requireContext(),
                    Manifest.permission.READ_MEDIA_IMAGES
            ) == PackageManager.PERMISSION_GRANTED;
        }
        return ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED;
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 101);
        } else {
            requestPermissions(
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 101);
        }
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == requireActivity().RESULT_OK
                                && result.getData() != null
                                && result.getData().getData() != null) {

                            uploadProfileImage(result.getData().getData());
                        }
                    });

    /* ================= UPLOAD IMAGE ================= */

    private void uploadProfileImage(Uri imageUri) {
        try {
            Bitmap bmp = MediaStore.Images.Media
                    .getBitmap(requireContext().getContentResolver(), imageUri);

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bmp.compress(Bitmap.CompressFormat.JPEG, 70, baos);

            String base64 = Base64.encodeToString(
                    baos.toByteArray(), Base64.NO_WRAP);

            Map<String, String> body = new HashMap<>();
            body.put("name", session.getName());
            body.put("email", session.getEmail() == null ? "" : session.getEmail());
            body.put("photo", "data:image/jpeg;base64," + base64);

            ApiService api =
                    ApiClient.getClient(requireContext()).create(ApiService.class);

            api.updateProfile(body).enqueue(new Callback<Map<String, Object>>() {

                @Override
                public void onResponse(
                        Call<Map<String, Object>> call,
                        Response<Map<String, Object>> response) {

                    if (!response.isSuccessful()
                            || response.body() == null
                            || !Boolean.TRUE.equals(response.body().get("success"))) {

                        Toast.makeText(requireContext(),
                                "Profile update failed",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String photoPath = (String) response.body().get("photo");

                    if (photoPath != null) {
                        session.saveProfile(
                                session.getName(),
                                session.getEmail(),
                                photoPath
                        );

                        Glide.with(ProfileFragment.this)
                                .load(Constants.PHP_BASE_URL + photoPath)
                                .into(ivProfilePhoto);
                    }

                    Toast.makeText(requireContext(),
                            "Profile updated",
                            Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(requireContext(),
                            "Network error",
                            Toast.LENGTH_SHORT).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ================= LOGOUT ================= */

    private void logout() {
        session.logout();
        Intent i = new Intent(requireActivity(), LoginActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        requireActivity().finish();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(true);
        }
    }
}
