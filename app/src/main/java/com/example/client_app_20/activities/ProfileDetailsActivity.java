package com.example.client_app_20.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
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
                                result.getData() != null &&
                                result.getData().getData() != null) {

                            selectedImageUri = result.getData().getData();
                            ivProfilePhoto.setImageURI(selectedImageUri);

                            try {
                                getContentResolver().takePersistableUriPermission(
                                        selectedImageUri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception ignored) {}
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_details);

        session = new SessionManager(this);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        ivProfilePhoto = findViewById(R.id.ivProfilePhoto);
        btnNext = findViewById(R.id.btnNextStep);

        ivProfilePhoto.setOnClickListener(v -> openImagePicker());
        btnNext.setOnClickListener(v -> saveProfileAndContinue());
    }

    /* ================= SAVE PROFILE ================= */

    private void saveProfileAndContinue() {

        if (isSaving) return;

        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Name is required");
            return;
        }

        isSaving = true;

        Map<String, String> fields = new HashMap<>();
        fields.put("name", name);
        fields.put("email", email);

        try {
            if (selectedImageUri != null) {

                Bitmap bitmap;

                if (Build.VERSION.SDK_INT >= 28) {
                    ImageDecoder.Source source =
                            ImageDecoder.createSource(
                                    getContentResolver(), selectedImageUri);
                    bitmap = ImageDecoder.decodeBitmap(source);
                } else {
                    bitmap = MediaStore.Images.Media
                            .getBitmap(getContentResolver(), selectedImageUri);
                }

                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                bitmap.compress(Bitmap.CompressFormat.JPEG, 70, baos);

                String base64Image =
                        Base64.encodeToString(
                                baos.toByteArray(), Base64.NO_WRAP);

                fields.put("photo", base64Image);
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this,
                    "Image processing failed",
                    Toast.LENGTH_SHORT).show();
            isSaving = false;
            return;
        }

        ApiService api = ApiClient.getClient(this).create(ApiService.class);

        api.updateProfile(fields).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(
                    Call<Map<String, Object>> call,
                    Response<Map<String, Object>> response) {

                isSaving = false;

                if (!response.isSuccessful()
                        || response.body() == null
                        || !Boolean.TRUE.equals(response.body().get("success"))) {

                    Toast.makeText(ProfileDetailsActivity.this,
                            "Profile save failed",
                            Toast.LENGTH_SHORT).show();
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
                        "Network error",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    /* ================= IMAGE PICK ================= */

    private void openImagePicker() {

        if (!hasPermission()) {
            requestPermission();
            return;
        }

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        // 🔥 REQUIRED FLAGS
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);

        imagePicker.launch(intent);
    }

    private boolean hasPermission() {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(
                    this, Manifest.permission.READ_MEDIA_IMAGES)
                    == PackageManager.PERMISSION_GRANTED;
        }
        return ContextCompat.checkSelfPermission(
                this, Manifest.permission.READ_EXTERNAL_STORAGE)
                == PackageManager.PERMISSION_GRANTED;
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
