package com.example.client_app_20.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.client_app_20.R;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProfileDetailsActivity extends AppCompatActivity {

    private EditText etName, etEmail;
    private ImageView ivProfilePhoto;
    private Button btnNext;

    private Uri selectedImageUri;
    private SessionManager session;
    private boolean isSaving = false;

    private final ActivityResultLauncher<Intent> imagePicker =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK &&
                                result.getData() != null) {

                            selectedImageUri = result.getData().getData();
                            ivProfilePhoto.setImageURI(selectedImageUri);

                            // Persist permission
                            getContentResolver().takePersistableUriPermission(
                                    selectedImageUri,
                                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                            );
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_details);

        session = new SessionManager(this);

        if (!session.isLoggedIn()) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        btnNext = findViewById(R.id.btnNextStep);

        ivProfilePhoto.setOnClickListener(v -> openImagePicker());
        btnNext.setOnClickListener(v -> saveProfileAndContinue());
    }

    private void saveProfileAndContinue() {

        if (isSaving) return;

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }

        isSaving = true;

        Map<String, Object> body = new HashMap<>();
        body.put("user_id", session.getUserId());
        body.put("name", name);
        body.put("email", email);

        try {
            if (selectedImageUri != null) {
                Bitmap bmp = MediaStore.Images.Media.getBitmap(
                        getContentResolver(), selectedImageUri);

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bmp.compress(Bitmap.CompressFormat.JPEG, 70, baos);

                String base64Image = Base64.encodeToString(
                        baos.toByteArray(), Base64.NO_WRAP);

                body.put("photo", base64Image);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.updateProfile(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                isSaving = false;

                if (!response.isSuccessful()) {
                    Toast.makeText(ProfileDetailsActivity.this,
                            "Profile save failed", Toast.LENGTH_SHORT).show();
                    return;
                }

                session.saveProfile(
                        name,
                        email,
                        selectedImageUri != null
                                ? selectedImageUri.toString()
                                : null
                );

                session.setProfileCompleted(true);

                startActivity(new Intent(
                        ProfileDetailsActivity.this,
                        ShopDetailsActivity.class));
                finish();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                isSaving = false;
                Toast.makeText(ProfileDetailsActivity.this,
                        "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openImagePicker() {

        if (!hasPermission()) {
            requestPermission();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        imagePicker.launch(intent);
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(this,
                    Manifest.permission.READ_EXTERNAL_STORAGE)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    private void requestPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(
                    new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                    101
            );
        } else {
            requestPermissions(
                    new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                    101
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            openImagePicker();
        }
    }
}
