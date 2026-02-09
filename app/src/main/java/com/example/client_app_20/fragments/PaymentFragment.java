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
import com.example.client_app_20.models.OrderItem;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;
import com.razorpay.Checkout;
import com.razorpay.PaymentResultListener;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PaymentFragment extends Fragment implements PaymentResultListener {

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

        orderInProgress = true;
        sliderPay.setEnabled(false);

        Map<String, Object> body = new HashMap<>();
        body.put("sub_total", subtotal);
        body.put("delivery_charge", deliveryCharge);
        body.put("packaging_charge", packagingCharge);
        body.put("total_amount", finalAmount);
        body.put("total_weight", totalWeight);
        body.put("payment_method", "Online");

        ApiService api = ApiClient.getClient(requireContext()).create(ApiService.class);

        api.createOrder(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                if (!response.isSuccessful()
                        || response.body() == null
                        || !Boolean.TRUE.equals(response.body().get("success"))) {

                    orderInProgress = false;
                    sliderPay.setEnabled(true);
                    Toast.makeText(requireContext(),
                            "Order failed", Toast.LENGTH_LONG).show();
                    return;
                }

                currentServerOrderId =
                        ((Number) response.body().get("order_id")).longValue();

                startRazorpay();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                orderInProgress = false;
                sliderPay.setEnabled(true);
                Toast.makeText(requireContext(),
                        "Network error", Toast.LENGTH_LONG).show();
            }
        });
    }

    /* ================= RAZORPAY ================= */

    private void startRazorpay() {

        Checkout checkout = new Checkout();
        checkout.setKeyID("rzp_test_1234567890"); // 🔴 DEMO KEY (replace later)

        try {
            JSONObject options = new JSONObject();
            options.put("name", "Fresh2Farm");
            options.put("description", "Order Payment");
            options.put("currency", "INR");
            options.put("amount", finalAmount * 100);

            checkout.open(requireActivity(), options);

        } catch (Exception e) {
            Toast.makeText(requireContext(),
                    "Payment init failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onPaymentSuccess(String razorpayPaymentId) {
        confirmPayment(razorpayPaymentId);
    }

    @Override
    public void onPaymentError(int code, String response) {
        orderInProgress = false;
        sliderPay.setEnabled(true);
        Toast.makeText(requireContext(),
                "Payment failed", Toast.LENGTH_LONG).show();
    }

    /* ================= CONFIRM PAYMENT ================= */

    private void confirmPayment(String paymentId) {

        ApiService api = ApiClient.getClient(requireContext()).create(ApiService.class);

        api.confirmPayment(
                String.valueOf(currentServerOrderId),
                paymentId,
                "PAID"
        ).enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(Call<Map<String, Object>> call,
                                   Response<Map<String, Object>> response) {

                saveOrderLocally();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(requireContext(),
                        "Payment save failed", Toast.LENGTH_LONG).show();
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
            order.paymentMethod = "Online";
            order.status = "Paid";

            db.orderDao().insert(order);
            db.cartDao().clearCart();

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                orderInProgress = false;
                sliderPay.setEnabled(true);
                Toast.makeText(requireContext(),
                        "Payment successful!", Toast.LENGTH_LONG).show();
                ((MainActivity) requireActivity())
                        .setSelectedTab(R.id.nav_orders);
            });
        });
    }
}
