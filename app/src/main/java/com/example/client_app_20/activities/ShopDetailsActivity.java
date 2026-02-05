package com.example.client_app_20.activities;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.client_app_20.R;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShopDetailsActivity extends AppCompatActivity {

    private EditText etShopName, etArea, etLandmark, etPincode, etCity;
    private LinearLayout imageContainer;

    private final List<Uri> images = new ArrayList<>();
    private SessionManager session;

    // ✅ Modern picker (fixes permission issues)
    private final ActivityResultLauncher<Intent> picker =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {

                            if (result.getData().getClipData() != null) {
                                for (int i = 0; i < result.getData().getClipData().getItemCount(); i++) {
                                    addImage(result.getData().getClipData().getItemAt(i).getUri());
                                }
                            } else if (result.getData().getData() != null) {
                                addImage(result.getData().getData());
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_shop_details);

        session = new SessionManager(this);

        etShopName = findViewById(R.id.etShopName);
        etArea = findViewById(R.id.etArea);
        etLandmark = findViewById(R.id.etLandmark);
        etPincode = findViewById(R.id.etPincode);
        etCity = findViewById(R.id.etCity);
        imageContainer = findViewById(R.id.imageContainer);

        findViewById(R.id.btnAddPhoto).setOnClickListener(v -> openPicker());
        findViewById(R.id.btnCompleteRegistration).setOnClickListener(v -> uploadShop());
    }

    private void openPicker() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        picker.launch(i);
    }

    private void addImage(Uri uri) {
        try {
            getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (Exception ignored) {}

        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(250, 250));
        iv.setImageURI(uri);

        imageContainer.addView(iv);
        images.add(uri);
    }

    private void uploadShop() {

        if (images.isEmpty()) {
            Toast.makeText(this, "Add photos", Toast.LENGTH_SHORT).show();
            return;
        }

        ApiService api = ApiClient.getClient().create(ApiService.class);

        List<MultipartBody.Part> parts = new ArrayList<>();

        try {
            for (Uri uri : images) {

                InputStream is = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }

                RequestBody reqFile = RequestBody.create(
                        baos.toByteArray(),
                        MediaType.parse("image/*")
                );

                // ✅ VERY IMPORTANT photos[]
                parts.add(MultipartBody.Part.createFormData(
                        "photos[]",
                        "shop.jpg",
                        reqFile
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Image read error", Toast.LENGTH_SHORT).show();
            return;
        }

        api.saveShopProfile(
                rb(etShopName.getText().toString()),
                rb("Street"),
                rb(etArea.getText().toString()),
                rb(etCity.getText().toString()),
                rb(etPincode.getText().toString()),
                rb(etLandmark.getText().toString()),
                parts
        ).enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                if (response.isSuccessful()) {

                    session.setShopCompleted(true);

                    Toast.makeText(ShopDetailsActivity.this,
                            "Shop uploaded!", Toast.LENGTH_SHORT).show();

                    startActivity(new Intent(
                            ShopDetailsActivity.this,
                            VerificationPendingActivity.class));
                    finish();

                } else {
                    Toast.makeText(ShopDetailsActivity.this,
                            "Upload failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(ShopDetailsActivity.this,
                        t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private RequestBody rb(String s) {
        return RequestBody.create(s, MediaType.parse("text/plain"));
    }
}
