package com.example.client_app_20.adapters;

import android.annotation.SuppressLint;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.models.Product;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.VH> {

    public interface OnProductQuantityChangeListener {
        void onQuantityChanged(Product product, int newQuantity);
    }

    private final List<Product> products;
    private final OnProductQuantityChangeListener listener;

    // ✅ quantity synced from DB
    private final Map<Integer, Integer> quantityMap = new HashMap<>();

    public ProductAdapter(
            List<Product> products,
            OnProductQuantityChangeListener listener
    ) {
        this.products = products;
        this.listener = listener;
    }

    // ✅ Update product list safely
    public void updateProducts(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();
    }

    // ✅ Sync quantity from fragment
    public void setProductQuantity(int productId, int quantity) {
        quantityMap.put(productId, quantity);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new VH(v);
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Product p = products.get(position);

        h.tvName.setText(p.name);
        h.tvDesc.setText(p.description);
        h.tvPrice.setText("₹" + p.pricePerKg + "/kg");
        h.ivProduct.setImageResource(p.imageResId);

        int qty = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            qty = quantityMap.getOrDefault(p.id, 0);
        }

        if (qty == 0) {
            h.layoutAdd.setVisibility(View.VISIBLE);
            h.layoutQty.setVisibility(View.GONE);
        } else {
            h.layoutAdd.setVisibility(View.GONE);
            h.layoutQty.setVisibility(View.VISIBLE);
            h.tvQty.setText(qty + " BOX");
        }

        // ➕ ADD
        h.layoutAdd.setOnClickListener(v ->
                listener.onQuantityChanged(p, p.minQuantity)
        );

        // ➕ PLUS (always read latest value)
        h.btnPlus.setOnClickListener(v -> {
            int currentQty = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                currentQty = quantityMap.getOrDefault(p.id, 0);
            }
            listener.onQuantityChanged(p, currentQty + 1);
        });

        // ➖ MINUS (safe)
        h.btnMinus.setOnClickListener(v -> {
            int currentQty = 0;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                currentQty = quantityMap.getOrDefault(p.id, 0);
            }
            if (currentQty <= p.minQuantity) {
                listener.onQuantityChanged(p, 0);
            } else {
                listener.onQuantityChanged(p, currentQty - 1);
            }
        });

        h.btnInfo.setOnClickListener(v -> showProductInfo(h.itemView, p));
    }

    private void showProductInfo(View view, Product p) {
        BottomSheetDialog dialog = new BottomSheetDialog(view.getContext());
        View sheetView = LayoutInflater.from(view.getContext())
                .inflate(R.layout.bottom_sheet_product_info, null);

        ((TextView) sheetView.findViewById(R.id.tvAbout)).setText(p.about);
        ((TextView) sheetView.findViewById(R.id.tvBenefits)).setText(p.benefits);
        ((TextView) sheetView.findViewById(R.id.tvStorage)).setText(p.storage);

        dialog.setContentView(sheetView);
        dialog.show();
    }

    @Override
    public int getItemCount() {
        return products.size();
    }

    // ================= VIEW HOLDER =================
    static class VH extends RecyclerView.ViewHolder {

        ImageView ivProduct, btnInfo;
        TextView tvName, tvDesc, tvPrice, tvQty, btnPlus, btnMinus;
        FrameLayout layoutAdd;
        LinearLayout layoutQty;

        VH(@NonNull View v) {
            super(v);
            ivProduct = v.findViewById(R.id.ivProduct);
            tvName = v.findViewById(R.id.tvProductName);
            tvDesc = v.findViewById(R.id.tvProductDescription);
            tvPrice = v.findViewById(R.id.tvProductPrice);
            tvQty = v.findViewById(R.id.tvQty);
            layoutAdd = v.findViewById(R.id.layoutAdd);
            layoutQty = v.findViewById(R.id.layoutQty);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnInfo = v.findViewById(R.id.btnInfo);
        }
    }
}
