package com.example.client_app_20.fragments;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.activities.MainActivity;
import com.example.client_app_20.adapters.ProductAdapter;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.db.CartDao;
import com.example.client_app_20.db.ProductDao;
import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.network.ApiClient;
import com.example.client_app_20.network.ApiService;
import com.example.client_app_20.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ShopFragment extends Fragment
        implements ProductAdapter.OnProductQuantityChangeListener {

    private static final int KG_PER_BOX = 15;

    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private ProductDao productDao;
    private CartDao cartDao;

    private LinearLayout cartBar;
    private TextView tvCartSummary;
    private TextView tvHelloUser;

    private SessionManager session;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_shop, container, false);

        // Views
        recyclerView = view.findViewById(R.id.recyclerView);
        cartBar = view.findViewById(R.id.cartBar);
        tvCartSummary = view.findViewById(R.id.tvCartSummary);
        tvHelloUser = view.findViewById(R.id.tvHelloUser);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        // Session
        session = new SessionManager(requireContext());

        // DB
        AppDatabase db = AppDatabase.getInstance(requireContext());
        productDao = db.productDao();
        cartDao = db.cartDao();

        // Adapter
        productAdapter = new ProductAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(productAdapter);

        cartBar.setOnClickListener(v -> openCart());

        loadProducts();

        return view;
    }

    /* ================= HELLO USER ================= */

    private void updateHelloUser() {

        String name = session.getName();
        String mobile = session.getMobileNumber();

        String displayName;

        if (name != null && !name.trim().isEmpty()) {
            displayName = name;
        } else if (mobile != null && !mobile.trim().isEmpty()) {
            displayName = mobile;
        } else {
            displayName = "Customer";
        }

        tvHelloUser.setText("Hello " + displayName);
    }

    /* ================= LOAD PRODUCTS ================= */

    private void loadProducts() {

        ApiService api =
                ApiClient.getClient(requireContext()).create(ApiService.class);

        api.getProductList().enqueue(new Callback<Map<String, Object>>() {

            @Override
            public void onResponse(
                    Call<Map<String, Object>> call,
                    Response<Map<String, Object>> response
            ) {

                if (!response.isSuccessful()
                        || response.body() == null
                        || !Boolean.TRUE.equals(response.body().get("success"))) {
                    return;
                }

                List<Map<String, Object>> data =
                        (List<Map<String, Object>>) response.body().get("data");

                AppDatabase.getExecutor().execute(() -> {

                    productDao.deleteAll();

                    for (Map<String, Object> m : data) {

                        Product p = new Product();
                        p.id = ((Number) m.get("id")).intValue();
                        p.name = (String) m.get("name");
                        p.description = (String) m.get("description");
                        p.pricePerKg =
                                ((Number) m.get("price_per_kg")).doubleValue();
                        p.minQuantity =
                                ((Number) m.get("min_quantity")).intValue();
                        p.imageUrl = (String) m.get("image_url");
                        p.about = (String) m.get("about");
                        p.benefits = (String) m.get("benefits");
                        p.storage = (String) m.get("storage");
                        p.isAvailable =
                                ((Number) m.get("is_available")).intValue() == 1;

                        productDao.insert(p);
                    }

                    List<Product> products = productDao.getAllProducts();

                    if (!isAdded()) return;

                    requireActivity().runOnUiThread(() -> {
                        productAdapter.updateProducts(products);
                        syncAdapterWithCart();
                        updateCartBar();
                    });
                });
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
            }
        });
    }

    /* ================= CART EVENTS ================= */

    @Override
    public void onQuantityChanged(Product product, int newQuantity) {

        AppDatabase.getExecutor().execute(() -> {

            CartItem existing = cartDao.getCartItemByProductId(product.id);

            if (newQuantity <= 0) {
                if (existing != null) {
                    cartDao.deleteByProductId(product.id);
                }
            } else {
                if (existing == null) {
                    CartItem item = new CartItem();
                    item.productId = product.id;
                    item.quantity = newQuantity;
                    cartDao.insertOrReplace(item);
                } else {
                    int delta = newQuantity - existing.quantity;
                    if (delta != 0) {
                        cartDao.incrementQuantity(product.id, delta);
                    }
                }
            }

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                productAdapter.setProductQuantity(product.id, newQuantity);
                updateCartBar();
            });
        });
    }

    /* ================= CART SYNC ================= */

    private void syncAdapterWithCart() {
        AppDatabase.getExecutor().execute(() -> {

            List<CartItem> items = cartDao.getAllItems();
            if (items == null || !isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                for (CartItem item : items) {
                    productAdapter.setProductQuantity(
                            item.productId,
                            item.quantity
                    );
                }
            });
        });
    }

    /* ================= CART BAR ================= */

    @SuppressLint("SetTextI18n")
    private void updateCartBar() {

        AppDatabase.getExecutor().execute(() -> {

            List<CartItem> cartItems = cartDao.getAllItems();

            int totalBoxes = 0;
            int totalKg = 0;
            double totalAmount = 0;

            if (cartItems != null) {
                for (CartItem item : cartItems) {
                    Product product = productDao.getProductById(item.productId);
                    if (product == null) continue;

                    int boxes = item.quantity;
                    int kg = boxes * KG_PER_BOX;
                    double amount = kg * product.pricePerKg;

                    totalBoxes += boxes;
                    totalKg += kg;
                    totalAmount += amount;
                }
            }

            int fBoxes = totalBoxes;
            int fKg = totalKg;
            int fAmount = (int) totalAmount;

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                if (fBoxes == 0) {
                    cartBar.setVisibility(View.GONE);
                } else {
                    cartBar.setVisibility(View.VISIBLE);
                    tvCartSummary.setText(
                            "₹" + fAmount +
                                    " (" + fBoxes + " boxes)\n" +
                                    fKg + "kg total"
                    );
                }
            });
        });
    }

    /* ================= NAV ================= */

    private void openCart() {
        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new CartFragment())
                .addToBackStack(null)
                .commit();
    }

    /* ================= LIFECYCLE ================= */

    @Override
    public void onResume() {
        super.onResume();

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(true);
        }

        updateHelloUser();   // 🔥 ALWAYS refresh
        syncAdapterWithCart();
        updateCartBar();
    }
}
