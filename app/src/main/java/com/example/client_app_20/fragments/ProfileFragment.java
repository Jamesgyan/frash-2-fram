package com.example.client_app_20.fragments;

import android.content.Intent;
import android.net.Uri;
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
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.client_app_20.R;
import com.example.client_app_20.activities.LoginActivity;
import com.example.client_app_20.activities.MainActivity;
import com.example.client_app_20.utils.Constants;
import com.example.client_app_20.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private ImageView ivProfilePhoto;
    private FloatingActionButton btnEditProfile;
    private TextView tvName, tvMobile, tvShopName;
    private SwitchCompat switchDarkMode, switchNotification;
    private View layoutCall, layoutMessage, btnLogout;

    private SessionManager session;

    private static final String PREFS_NAME = "profile_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_NOTIFICATION = "notification_enabled";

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
        switchNotification = view.findViewById(R.id.switchNotification);

        layoutCall = view.findViewById(R.id.layoutCall);
        layoutMessage = view.findViewById(R.id.layoutMessage);
        btnLogout = view.findViewById(R.id.btnLogout);

        session = new SessionManager(requireContext());

        loadProfile();
        loadSettings();
        setupClicks();

        return view;
    }

    // ---------------- LOAD PROFILE ----------------
    private void loadProfile() {
        String name = session.getName();
        String mobile = session.getMobileNumber();

        tvName.setText(name != null && !name.isEmpty() ? name : "Customer");
        tvMobile.setText(mobile != null ? mobile : "Unknown");
        tvShopName.setText("My Shop");

        String uriString = session.getProfileImage();
        if (uriString != null && !uriString.isEmpty()) {
            try {
                ivProfilePhoto.setImageURI(Uri.parse(uriString));
            } catch (Exception e) {
                ivProfilePhoto.setImageResource(R.drawable.ic_profile_placeholder);
            }
        } else {
            ivProfilePhoto.setImageResource(R.drawable.ic_profile_placeholder);
        }
    }

    // ---------------- LOAD SETTINGS ----------------
    private void loadSettings() {
        boolean darkEnabled = requireContext()
                .getSharedPreferences(PREFS_NAME, 0)
                .getBoolean(KEY_DARK_MODE, false);

        switchDarkMode.setChecked(darkEnabled);
        applyDarkMode(darkEnabled);

        boolean notificationEnabled = requireContext()
                .getSharedPreferences(PREFS_NAME, 0)
                .getBoolean(KEY_NOTIFICATION, true);

        switchNotification.setChecked(notificationEnabled);
    }

    // ---------------- CLICK HANDLERS ----------------
    private void setupClicks() {

        btnEditProfile.setOnClickListener(v -> openGallery());

        switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
            requireContext()
                    .getSharedPreferences(PREFS_NAME, 0)
                    .edit()
                    .putBoolean(KEY_DARK_MODE, isChecked)
                    .apply();
            applyDarkMode(isChecked);
        });

        switchNotification.setOnCheckedChangeListener((buttonView, isChecked) -> {
            requireContext()
                    .getSharedPreferences(PREFS_NAME, 0)
                    .edit()
                    .putBoolean(KEY_NOTIFICATION, isChecked)
                    .apply();
        });

        btnLogout.setOnClickListener(v -> logout());
    }

    // ---------------- DARK MODE ----------------
    private void applyDarkMode(boolean enabled) {
        AppCompatDelegate.setDefaultNightMode(
                enabled
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );
    }

    // ---------------- IMAGE PICK ----------------
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == requireActivity().RESULT_OK &&
                                result.getData() != null &&
                                result.getData().getData() != null) {

                            Uri imageUri = result.getData().getData();
                            uploadProfileImage(imageUri);
                        }
                    });

    private void uploadProfileImage(Uri imageUri) {
        try {
            JSONObject body = new JSONObject();
            body.put("name", session.getName());
            body.put("email", ""); // keep same

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            MediaStore.Images.Media
                    .getBitmap(requireContext().getContentResolver(), imageUri)
                    .compress(android.graphics.Bitmap.CompressFormat.JPEG, 70, baos);

            String base64Image = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            body.put("photo", base64Image);

            JsonObjectRequest request = new JsonObjectRequest(
                    Request.Method.POST,
                    Constants.API_UPDATE_PROFILE,
                    body,
                    response -> {
                        ivProfilePhoto.setImageURI(imageUri);

                        // Save locally
                        session.saveProfile(
                                session.getName(),
                                null,
                                imageUri.toString()
                        );

                        Toast.makeText(requireContext(),
                                "Profile updated",
                                Toast.LENGTH_SHORT).show();
                    },
                    error -> Toast.makeText(requireContext(),
                            "Failed to update profile",
                            Toast.LENGTH_SHORT).show()
            ) {
                @Override
                public Map<String, String> getHeaders() {
                    Map<String, String> h = new HashMap<>();
                    h.put("x-api-key", Constants.API_KEY);          // ⭐ REQUIRED
                    h.put("Authorization", "Bearer " + session.getToken());
                    h.put("Content-Type", "application/json");
                    return h;
                }

            };

            Volley.newRequestQueue(requireContext()).add(request);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(requireContext(),
                    "Image error",
                    Toast.LENGTH_SHORT).show();
        }
    }

    // ---------------- LOGOUT ----------------
    private void logout() {
        session.logout();

        Intent intent = new Intent(requireActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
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
