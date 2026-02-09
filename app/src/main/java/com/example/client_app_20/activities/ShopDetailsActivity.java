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

    private EditText etShopName, etArea, etLandmark, etPincode, etCity, etStreet;
    private LinearLayout imageContainer;

    private final List<Uri> images = new ArrayList<>();
    private SessionManager session;

    private static final int MAX_IMAGES = 3;

    private final ActivityResultLauncher<Intent> picker =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK &&
                                result.getData() != null) {

                            if (result.getData().getClipData() != null) {
                                for (int i = 0;
                                     i < result.getData().getClipData().getItemCount();
                                     i++) {

                                    if (images.size() >= MAX_IMAGES) break;

                                    addImage(
                                            result.getData()
                                                    .getClipData()
                                                    .getItemAt(i)
                                                    .getUri()
                                    );
                                }
                            } else {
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
        etStreet = findViewById(R.id.etStreet);
        imageContainer = findViewById(R.id.imageContainer);

        findViewById(R.id.btnAddPhoto).setOnClickListener(v -> openPicker());
        findViewById(R.id.btnCompleteRegistration).setOnClickListener(v -> uploadShop());
    }

    private void openPicker() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.setType("image/*");
        i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION |
                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        picker.launch(i);
    }

    private void addImage(Uri uri) {

        if (uri == null || images.contains(uri) || images.size() >= MAX_IMAGES)
            return;

        try {
            getContentResolver().takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
            );
        } catch (Exception ignored) {}

        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(250, 250));
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setImageURI(uri);

        imageContainer.addView(iv);
        images.add(uri);
    }

    private void uploadShop() {

        String shopName = etShopName.getText().toString().trim();
        String area = etArea.getText().toString().trim();
        String pincode = etPincode.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String street = etStreet.getText().toString().trim();


        if (shopName.isEmpty() || area.isEmpty() || city.isEmpty()
                || !pincode.matches("\\d{6}")) {
            Toast.makeText(this,
                    "Fill all shop details correctly",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (images.isEmpty()) {
            Toast.makeText(this,
                    "Select shop photos",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        if (street.isEmpty()) {
            Toast.makeText(this, "Enter street", Toast.LENGTH_SHORT).show();
            return;
        }


        try {
            List<MultipartBody.Part> parts = new ArrayList<>();

            for (Uri uri : images) {

                InputStream is = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream baos = new ByteArrayOutputStream();

                byte[] buffer = new byte[4096];
                int read;
                while ((read = is.read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }

                is.close();

                RequestBody req = RequestBody.create(
                        baos.toByteArray(),
                        MediaType.parse("image/*")
                );

                parts.add(MultipartBody.Part.createFormData(
                        "photos[]",
                        "photo.jpg",
                        req
                ));
            }

            ApiService api = ApiClient.getClient(this)
                    .create(ApiService.class);

            api.saveShopProfile(
                    rb(shopName),
                    rb(street),
                    rb(area),
                    rb(city),
                    rb(pincode),
                    rb(etLandmark.getText().toString()),
                    parts
            ).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call,
                                       Response<Map<String, Object>> response) {

                    if (!response.isSuccessful()) {
                        Toast.makeText(ShopDetailsActivity.this,
                                "Upload failed",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // ✅ ONLY AFTER SERVER SUCCESS
                    session.setShopCompleted(true);

                    startActivity(new Intent(
                            ShopDetailsActivity.this,
                            VerificationPendingActivity.class
                    ));

                    finish();
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(ShopDetailsActivity.this,
                            "Network error",
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            Toast.makeText(this,
                    e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private RequestBody rb(String s) {
        return RequestBody.create(
                s == null ? "" : s,
                MediaType.parse("text/plain")
        );
    }
}
