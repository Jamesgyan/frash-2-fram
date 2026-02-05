package com.example.client_app_20.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.client_app_20.R;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.*;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentFragment extends Fragment {

    private static final int KG_PER_BOX = 15;

    private TextView tvSubtotal, tvDelivery, tvPackaging, tvToPay;
    private FrameLayout sliderPay;

    private AppDatabase db;
    private SessionManager session;

    private int deliveryCharge = 0;
    private int freeDeliveryAbove = 0;
    private int packagingCharge = 0;
    private int otherCharge = 0;

    private int subtotal = 0;
    private int delivery = 0;
    private int finalAmount = 0;
    private int totalWeight = 0;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_payment, container, false);

        session = new SessionManager(requireContext());
        db = AppDatabase.getInstance(requireContext());

        tvSubtotal = view.findViewById(R.id.tvSubtotal);
        tvDelivery = view.findViewById(R.id.tvDeliveryCharge);
        tvPackaging = view.findViewById(R.id.tvPackagingCharge);
        tvToPay = view.findViewById(R.id.tvToPay);
        sliderPay = view.findViewById(R.id.sliderPay);

        fetchPricingFromAdmin();
        sliderPay.setOnClickListener(v -> saveOrder());

        return view;
    }

    // ---------------- PRICING ----------------

    private void fetchPricingFromAdmin() {

        ApiService api = ApiClient.getClient().create(ApiService.class);

        api.getPricingSettings().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                if (response.isSuccessful() && response.body() != null) {

                    Map<String, Object> data =
                            (Map<String, Object>) response.body().get("data");

                    deliveryCharge = ((Double) data.get("delivery_charge")).intValue();
                    freeDeliveryAbove = ((Double) data.get("free_delivery_above")).intValue();
                    packagingCharge = ((Double) data.get("packaging_charge")).intValue();
                    otherCharge = ((Double) data.get("other_charge")).intValue();
                }

                calculateAmounts();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                calculateAmounts();
            }
        });
    }

    // ---------------- CALCULATION ----------------

    private void calculateAmounts() {

        subtotal = 0;
        totalWeight = 0;

        List<CartItem> cartItems = db.cartDao().getAllItems();

        for (CartItem c : cartItems) {
            Product p = db.productDao().getProductById(c.productId);
            if (p != null) {
                int weight = c.quantity * KG_PER_BOX;
                subtotal += weight * p.pricePerKg;
                totalWeight += weight;
            }
        }

        delivery = subtotal >= freeDeliveryAbove ? 0 : deliveryCharge;
        finalAmount = subtotal + delivery + packagingCharge + otherCharge;

        tvSubtotal.setText("Subtotal: ₹" + subtotal);
        tvDelivery.setText("Delivery: ₹" + delivery);
        tvPackaging.setText("Packaging: ₹" + packagingCharge);
        tvToPay.setText("To Pay: ₹" + finalAmount);
    }

    // ---------------- CREATE ORDER ----------------

    private void saveOrder() {

        try {
            List<CartItem> cartItems = db.cartDao().getAllItems();

            JSONArray itemsArray = new JSONArray();

            for (CartItem c : cartItems) {
                Product p = db.productDao().getProductById(c.productId);
                if (p == null) continue;

                JSONObject obj = new JSONObject();
                obj.put("product_name", p.name);
                obj.put("quantity", c.quantity);
                obj.put("price", p.pricePerKg * KG_PER_BOX);

                itemsArray.put(obj);
            }

            Map<String, Object> body = new HashMap<>();
            body.put("sub_total", subtotal);
            body.put("delivery_charge", delivery);
            body.put("packaging_charge", packagingCharge);
            body.put("other_charge", otherCharge);
            body.put("total_amount", finalAmount);
            body.put("total_weight", totalWeight);
            body.put("payment_method", "Online");
            body.put("items", itemsArray.toString()); // ⭐ MUST BE STRING

            ApiService api = ApiClient.getClient().create(ApiService.class);

            api.createOrder(body).enqueue(new Callback<Map<String, Object>>() {
                @Override
                public void onResponse(Call<Map<String, Object>> call,
                                       Response<Map<String, Object>> response) {

                    if (response.isSuccessful()) {
                        db.cartDao().clearCart();

                        Toast.makeText(getContext(),
                                "Order Placed Successfully",
                                Toast.LENGTH_LONG).show();

                        getParentFragmentManager()
                                .beginTransaction()
                                .replace(R.id.fragment_container, new OrdersFragment())
                                .commit();
                    } else {
                        Toast.makeText(getContext(),
                                "Order failed: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                    Toast.makeText(getContext(),
                            t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
