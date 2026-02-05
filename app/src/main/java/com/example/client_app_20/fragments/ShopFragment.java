package com.example.client_app_20.fragments;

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
import com.example.client_app_20.utils.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class ShopFragment extends Fragment
        implements ProductAdapter.OnProductQuantityChangeListener {

    private RecyclerView recyclerView;
    private ProductAdapter productAdapter;
    private ProductDao productDao;
    private CartDao cartDao;

    private LinearLayout cartBar;
    private TextView tvCartSummary;
    private TextView tvHelloUser;

    private static final int KG_PER_BOX = 15;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_shop, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        cartBar = view.findViewById(R.id.cartBar);
        tvCartSummary = view.findViewById(R.id.tvCartSummary);
        tvHelloUser = view.findViewById(R.id.tvHelloUser);

        AppDatabase db = AppDatabase.getInstance(requireContext());
        productDao = db.productDao();
        cartDao = db.cartDao();

        productAdapter = new ProductAdapter(new ArrayList<>(), this);
        recyclerView.setAdapter(productAdapter);

        cartBar.setOnClickListener(v -> openCart());

        loadProducts();
        syncAdapterWithCart();
        updateCartBar();
        updateHelloUser();

        return view;
    }

    // ================= HELLO USER =================

    private void updateHelloUser() {
        SessionManager session = new SessionManager(requireContext());
        String name = session.getName();
        if (name != null && !name.isEmpty()) {
            tvHelloUser.setText("Hello " + name);
        } else {
            tvHelloUser.setText("Hello");
        }
    }

    // ================= PRODUCTS =================

    private void loadProducts() {
        AppDatabase.getExecutor().execute(() -> {

            if (productDao.getCount() == 0) {
                seedProducts();
            }

            List<Product> products = productDao.getAllProducts();

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() ->
                    productAdapter.updateProducts(products)
            );
        });
    }

    // ================= CART LOGIC =================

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

    private void updateCartBar() {

        AppDatabase.getExecutor().execute(() -> {

            List<CartItem> cartItems = cartDao.getAllItems();

            int totalBoxes = 0;
            int totalKg = 0;
            int totalAmount = 0;

            if (cartItems != null) {
                for (CartItem item : cartItems) {
                    Product product = productDao.getProductById(item.productId);
                    if (product == null) continue;

                    int boxes = item.quantity;
                    int kg = boxes * KG_PER_BOX;
                    int amount = kg * (int) product.pricePerKg;

                    totalBoxes += boxes;
                    totalKg += kg;
                    totalAmount += amount;
                }
            }

            int fBoxes = totalBoxes;
            int fKg = totalKg;
            int fAmount = totalAmount;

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

    private void openCart() {
        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new CartFragment())
                .addToBackStack(null)
                .commit();
    }

    // ================= SEED =================

    private void seedProducts() {
        Product p1 = new Product();
        p1.name = "Raw Banana";
        p1.description = "Wholesale: 1 box = 15kg";
        p1.pricePerKg = 24;
        p1.imageResId = R.drawable.banana1;

        Product p2 = new Product();
        p2.name = "Green Banana";
        p2.description = "Wholesale pricing";
        p2.pricePerKg = 30;
        p2.imageResId = R.drawable.banana2;

        productDao.insert(p1);
        productDao.insert(p2);
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(true);
        }

        updateHelloUser();
        syncAdapterWithCart();
        updateCartBar();
    }
}
