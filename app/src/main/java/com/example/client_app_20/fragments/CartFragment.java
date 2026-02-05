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

    private RecyclerView recyclerViewCart;
    private TextView tvCartTitle, tvDelivery, tvPackaging, tvTotal;

    private CartAdapter cartAdapter;
    private final List<CartItem> cartItemList = new ArrayList<>();
    private final Map<Integer, Product> productMap = new HashMap<>();

    private static final int KG_PER_BOX = 15;

    private int deliveryCharge = 0;
    private int freeAbove = 0;
    private int packagingCharge = 0;
    private int otherCharge = 0;

    private AppDatabase db;
    private final OkHttpClient client = new OkHttpClient();

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_cart, container, false);

        recyclerViewCart = view.findViewById(R.id.recyclerViewCart);
        tvCartTitle = view.findViewById(R.id.tvCartTitle);
        tvDelivery = view.findViewById(R.id.tvDelivery);
        tvPackaging = view.findViewById(R.id.tvPackaging);
        tvTotal = view.findViewById(R.id.tvTotal);
        Button btnProceedToPay = view.findViewById(R.id.btnProceedToPay);

        recyclerViewCart.setLayoutManager(new LinearLayoutManager(requireContext()));

        db = AppDatabase.getInstance(requireContext());

        cartAdapter = new CartAdapter(cartItemList, productMap, this, false);
        recyclerViewCart.setAdapter(cartAdapter);

        btnProceedToPay.setOnClickListener(v -> {
            if (cartItemList.isEmpty()) {
                Toast.makeText(requireContext(), "Cart is empty", Toast.LENGTH_SHORT).show();
                return;
            }

            PaymentFragment fragment = new PaymentFragment();
            getParentFragmentManager()
                    .beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        });

        loadProducts();
        loadCartItems();
        fetchAdminPricing();

        return view;
    }

    private void fetchAdminPricing() {
        Request request = new Request.Builder()
                .url(Constants.API_PRICING)
                .get()
                .build();

        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) {}

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) return;

                try {
                    JSONObject obj = new JSONObject(response.body().string());
                    deliveryCharge = obj.getInt("delivery_charge");
                    freeAbove = obj.getInt("free_delivery_above");
                    packagingCharge = obj.getInt("packaging_charge");
                    otherCharge = obj.getInt("other_charge");

                    if (isAdded()) {
                        requireActivity().runOnUiThread(CartFragment.this::updateCartSummary);
                    }
                } catch (Exception ignored) {}
            }
        });
    }

    private void loadProducts() {
        AppDatabase.getExecutor().execute(() -> {
            List<Product> products = db.productDao().getAllProducts();
            productMap.clear();
            for (Product p : products) {
                productMap.put(p.id, p);
            }

            if (isAdded()) {
                requireActivity().runOnUiThread(this::updateCartSummary);
            }
        });
    }

    private void loadCartItems() {
        AppDatabase.getExecutor().execute(() -> {
            List<CartItem> freshItems = db.cartDao().getAllItems();

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                cartItemList.clear();
                if (freshItems != null) {
                    cartItemList.addAll(freshItems);
                }
                cartAdapter.notifyDataSetChanged();

                if (cartItemList.isEmpty()) {
                    getParentFragmentManager().popBackStack();
                } else {
                    updateCartSummary();
                }
            });
        });
    }

    @SuppressLint("SetTextI18n")
    private void updateCartSummary() {
        int totalBoxes = 0;
        int subTotal = 0;

        for (CartItem item : cartItemList) {
            Product product = productMap.get(item.productId);
            if (product == null) continue;

            int boxes = item.quantity;
            int kg = boxes * KG_PER_BOX;
            int amount = (int) (kg * product.pricePerKg);

            totalBoxes += boxes;
            subTotal += amount;
        }

        int finalDelivery = (subTotal >= freeAbove) ? 0 : deliveryCharge;
        int grandTotal = subTotal + finalDelivery + packagingCharge + otherCharge;

        tvCartTitle.setText("Cart (" + totalBoxes + " boxes)");
        tvDelivery.setText(finalDelivery == 0 ? "FREE" : "₹" + finalDelivery);
        tvPackaging.setText("₹" + packagingCharge);
        tvTotal.setText("₹" + grandTotal);
    }

    @Override
    public void onIncrease(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().incrementQuantity(productId, 1);
            loadCartItems();
        });
    }

    @Override
    public void onDecrease(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().incrementQuantity(productId, -1);
            loadCartItems();
        });
    }

    @Override
    public void onDelete(int productId) {
        AppDatabase.getExecutor().execute(() -> {
            db.cartDao().deleteByProductId(productId);
            loadCartItems();
        });
    }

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
