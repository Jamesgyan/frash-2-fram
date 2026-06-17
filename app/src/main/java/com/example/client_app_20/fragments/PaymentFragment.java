package com.example.client_app_20.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.activities.MainActivity;
import com.example.client_app_20.adapters.CartAdapter;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentFragment extends Fragment {

    private static final int KG_PER_BOX = 15;

    private RecyclerView rvCartItems;
    private TextView tvSubtotal, tvDeliveryCharge, tvPackagingCharge, tvToPay;
    private FrameLayout sliderPay;

    private AppDatabase db;
    private SessionManager session;

    private final List<CartItem> cartItems = new ArrayList<>();
    private final Map<Integer, Product> productMap = new HashMap<>();
    private CartAdapter adapter;

    private int deliveryCharge = 0;
    private int packagingCharge = 0;

    private int subtotal = 0;
    private int totalWeight = 0;
    private int finalAmount = 0;

    private boolean pricingLoaded = false;
    private boolean cartLoaded = false;
    private boolean orderInProgress = false;

    private long currentServerOrderId = -1;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_payment, container, false);

        session = new SessionManager(requireContext());
        db = AppDatabase.getInstance(requireContext());

        rvCartItems = view.findViewById(R.id.rvCartItems);
        tvSubtotal = view.findViewById(R.id.tvSubtotal);
        tvDeliveryCharge = view.findViewById(R.id.tvDeliveryCharge);
        tvPackagingCharge = view.findViewById(R.id.tvPackagingCharge);
        tvToPay = view.findViewById(R.id.tvToPay);
        sliderPay = view.findViewById(R.id.sliderPay);

        adapter = new CartAdapter(cartItems, productMap);
        rvCartItems.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCartItems.setAdapter(adapter);

        sliderPay.setOnClickListener(v -> {
            if (!orderInProgress) saveOrder();
        });

        loadCart();
        fetchPricing();

        return view;
    }

    /* ================= LOAD CART ================= */

    private void loadCart() {
        AppDatabase.getExecutor().execute(() -> {

            cartItems.clear();
            List<CartItem> items = db.cartDao().getAllItems();
            if (items != null) cartItems.addAll(items);

            productMap.clear();
            for (CartItem c : cartItems) {
                Product p = db.productDao().getProductById(c.productId);
                if (p != null) productMap.put(c.productId, p);
            }

            cartLoaded = true;

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                adapter.notifyDataSetChanged();
                tryCalculateTotals();
            });
        });
    }

    /* ================= FETCH PRICING ================= */

    private void fetchPricing() {
        ApiService api = ApiClient.getClient(requireContext()).create(ApiService.class);

        api.getPricingSettings().enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(
                    Call<Map<String, Object>> call,
                    Response<Map<String, Object>> response
            ) {
                if (!response.isSuccessful() || response.body() == null) return;

                Map<String, Object> data =
                        (Map<String, Object>) response.body().get("data");

                if (data == null) return;

                deliveryCharge = ((Number) data.get("delivery_charge")).intValue();
                packagingCharge = ((Number) data.get("packaging_charge")).intValue();

                pricingLoaded = true;
                tryCalculateTotals();
            }

            @Override public void onFailure(Call<Map<String, Object>> call, Throwable t) {}
        });
    }

    /* ================= TOTAL CALC ================= */

    private void tryCalculateTotals() {
        if (!pricingLoaded || !cartLoaded || !isAdded()) return;

        subtotal = 0;
        totalWeight = 0;

        for (CartItem c : cartItems) {
            if (c.quantity <= 0) continue;

            Product p = productMap.get(c.productId);
            if (p == null) continue;

            int weight = c.quantity * KG_PER_BOX;
            int itemTotal = (int) (weight * p.pricePerKg);

            subtotal += itemTotal;
            totalWeight += weight;
        }

        finalAmount = subtotal + deliveryCharge + packagingCharge;

        tvSubtotal.setText("Subtotal: ₹" + subtotal);
        tvDeliveryCharge.setText(
                deliveryCharge == 0 ? "Delivery: FREE" : "Delivery: ₹" + deliveryCharge
        );
        tvPackagingCharge.setText("Packaging: ₹" + packagingCharge);
        tvToPay.setText("To Pay: ₹" + finalAmount);
    }

    /* ================= SAVE ORDER ================= */

    private void saveOrder() {

        if (finalAmount <= 0) {
            Toast.makeText(requireContext(),
                    "Invalid order amount", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check if token exists
        if (session.getToken() == null || session.getToken().isEmpty()) {
            Toast.makeText(requireContext(),
                    "Please login again", Toast.LENGTH_LONG).show();
            return;
        }

        orderInProgress = true;
        sliderPay.setEnabled(false);

        // Create proper items array as expected by PHP
        Map<String, Object> body = new HashMap<>();

        body.put("delivery_charge", deliveryCharge);
        body.put("packaging_charge", packagingCharge);
        body.put("payment_method", "COD"); // Changed to COD for demo

        // Build items array with product_name, quantity, and price
        List<Map<String, Object>> items = new ArrayList<>();

        for (CartItem cartItem : cartItems) {
            Product product = productMap.get(cartItem.productId);
            if (product == null) continue;

            Map<String, Object> item = new HashMap<>();
            item.put("product_name", product.name);
            item.put("quantity", cartItem.quantity);
            // price per box (15kg)
            item.put("price", product.pricePerKg * KG_PER_BOX);

            items.add(item);
        }

        if (items.isEmpty()) {
            orderInProgress = false;
            sliderPay.setEnabled(true);
            Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_LONG).show();
            return;
        }

        body.put("items", items);

        ApiService api = ApiClient.getClient(requireContext()).create(ApiService.class);

        api.createOrder(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                if (!response.isSuccessful()) {
                    orderInProgress = false;
                    sliderPay.setEnabled(true);
                    Toast.makeText(requireContext(),
                            "HTTP Error: " + response.code(), Toast.LENGTH_LONG).show();
                    return;
                }

                if (response.body() == null) {
                    orderInProgress = false;
                    sliderPay.setEnabled(true);
                    Toast.makeText(requireContext(),
                            "Empty response from server", Toast.LENGTH_LONG).show();
                    return;
                }

                Map<String, Object> res = response.body();
                Boolean success = Boolean.TRUE.equals(res.get("success"));

                if (!success) {
                    orderInProgress = false;
                    sliderPay.setEnabled(true);

                    // Show actual error message from PHP
                    String msg = "Order failed";
                    if (res.get("message") != null) {
                        msg = res.get("message").toString();
                    }
                    if (res.get("error") != null) {
                        msg += ": " + res.get("error").toString();
                    }

                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                    return;
                }

                // Success - get order ID and save locally immediately
                currentServerOrderId = ((Number) res.get("order_id")).longValue();

                // Show success message
                Toast.makeText(requireContext(),
                        "Order placed successfully!", Toast.LENGTH_LONG).show();

                // Save order locally and navigate to orders page
                saveOrderLocally();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                orderInProgress = false;
                sliderPay.setEnabled(true);
                t.printStackTrace();
                Toast.makeText(requireContext(),
                        "Network error: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    /* ================= LOCAL SAVE ================= */

    private void saveOrderLocally() {

        AppDatabase.getExecutor().execute(() -> {

            Order order = new Order();
            order.userId = session.getUserId();
            order.serverOrderId = currentServerOrderId;
            order.subTotal = subtotal;
            order.deliveryCharge = deliveryCharge;
            order.packagingCharge = packagingCharge;
            order.totalAmount = finalAmount;
            order.totalWeight = totalWeight;
            order.paymentMethod = "COD";
            // ✅ Set status to empty string to hide "Pending 🔴"
            order.status = ""; // Empty status - will show nothing in orders

            // Insert order locally
            db.orderDao().insert(order);

            // Clear cart after successful order
            db.cartDao().clearCart();

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                orderInProgress = false;
                sliderPay.setEnabled(true);

                // Navigate to Orders page
                ((MainActivity) requireActivity())
                        .setSelectedTab(R.id.nav_orders);
            });
        });
    }
}