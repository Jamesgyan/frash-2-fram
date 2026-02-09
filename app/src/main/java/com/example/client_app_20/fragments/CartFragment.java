package com.example.client_app_20.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import com.example.client_app_20.models.Product;
import com.example.client_app_20.utils.Constants;

import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class CartFragment extends Fragment implements CartAdapter.CartItemListener {

    private static final int KG_PER_BOX = 15;

    private RecyclerView recyclerViewCart;
    private TextView tvCartTitle, tvSubtotal, tvDelivery, tvPackaging, tvTotal;
    private Button btnProceedToPay;

    private CartAdapter cartAdapter;
    private final List<CartItem> cartItemList = new ArrayList<>();
    private final Map<Integer, Product> productMap = new HashMap<>();

    private int deliveryCharge = 0;
    private int packagingCharge = 0;

    private AppDatabase db;
    private final OkHttpClient client = new OkHttpClient();

    private boolean pricingLoaded = false;
    private boolean cartLoaded = false;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {

        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerViewCart = view.findViewById(R.id.recyclerViewCart);
        tvCartTitle = view.findViewById(R.id.tvCartTitle);
        tvSubtotal = view.findViewById(R.id.tvSubtotal);
        tvDelivery = view.findViewById(R.id.tvDelivery);
        tvPackaging = view.findViewById(R.id.tvPackaging);
        tvTotal = view.findViewById(R.id.tvTotal);
        btnProceedToPay = view.findViewById(R.id.btnProceedToPay);

        recyclerViewCart.setLayoutManager(new LinearLayoutManager(requireContext()));

        db = AppDatabase.getInstance(requireContext());

        cartAdapter = new CartAdapter(cartItemList, productMap, this);
        recyclerViewCart.setAdapter(cartAdapter);

        btnProceedToPay.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                Toast.makeText(requireContext(),
                        "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, new PaymentFragment())
                    .addToBackStack(null)
                    .commit();
        });

        loadProductsAndCart();
        fetchAdminPricing();

        return view;
    }

    /* ================= PRICING ================= */

    private void fetchAdminPricing() {

        Request request = new Request.Builder()
                .url(Constants.PHP_BASE_URL + "config/pricing.php")
                .addHeader("x-api-key", Constants.API_KEY)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {

            @Override public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response response) throws IOException {

                if (!response.isSuccessful() || response.body() == null) return;

                try {
                    JSONObject root = new JSONObject(response.body().string());
                    if (!root.getBoolean("success")) return;

                    deliveryCharge = root.getInt("delivery_charge");
                    packagingCharge = root.getInt("packaging_charge");

                    pricingLoaded = true;

                    if (isAdded()) {
                        requireActivity().runOnUiThread(CartFragment.this::updateCartSummary);
                    }
                } catch (Exception ignored) {}
            }
        });
    }

    /* ================= LOAD DATA ================= */

    private void loadProductsAndCart() {

        AppDatabase.getExecutor().execute(() -> {

            productMap.clear();
            for (Product p : db.productDao().getAllProducts()) {
                productMap.put(p.id, p);
            }

            cartItemList.clear();
            List<CartItem> items = db.cartDao().getAllItems();
            if (items != null) cartItemList.addAll(items);

            cartLoaded = true;

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                cartAdapter.notifyDataSetChanged();
                updateCartSummary();
            });
        });
    }

    /* ================= SUMMARY ================= */

    @SuppressLint("SetTextI18n")
    private void updateCartSummary() {

        if (!cartLoaded || !pricingLoaded) return;

        if (cartItemList.isEmpty()) {
            tvCartTitle.setText("Cart (0 boxes)");
            tvSubtotal.setText("Subtotal: ₹0");
            tvDelivery.setText("₹0");
            tvPackaging.setText("₹0");
            tvTotal.setText("₹0");
            return;
        }

        int totalBoxes = 0;
        int subTotal = 0;

        for (CartItem item : cartItemList) {

            if (item.quantity <= 0) continue;

            Product product = productMap.get(item.productId);
            if (product == null) continue;

            int kg = item.quantity * KG_PER_BOX;
            int amount = (int) (kg * product.pricePerKg);

            totalBoxes += item.quantity;
            subTotal += amount;
        }

        int grandTotal = subTotal + deliveryCharge + packagingCharge;

        tvCartTitle.setText("Cart (" + totalBoxes + " boxes)");
        tvSubtotal.setText("Subtotal: ₹" + subTotal);
        tvDelivery.setText(deliveryCharge == 0 ? "FREE" : "₹" + deliveryCharge);
        tvPackaging.setText("₹" + packagingCharge);
        tvTotal.setText("₹" + grandTotal);
    }

    /* ================= ADAPTER EVENTS ================= */

    @Override
    public void onIncrease(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().incrementQuantity(productId, 1);
            loadProductsAndCart();
        });
    }

    @Override
    public void onDecrease(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().incrementQuantity(productId, -1);

            CartItem item = db.cartDao().getCartItemByProductId(productId);
            if (item == null || item.quantity <= 0) {
                db.cartDao().deleteByProductId(productId);
            }

            loadProductsAndCart();
        });
    }

    @Override
    public void onDelete(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().deleteByProductId(productId);
            loadProductsAndCart();
        });
    }

    /* ================= NAV ================= */

    @Override
    public void onResume() {
        super.onResume();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(false);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(true);
        }
    }
}
