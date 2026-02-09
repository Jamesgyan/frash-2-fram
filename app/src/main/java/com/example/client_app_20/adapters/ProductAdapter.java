package com.example.client_app_20.adapters;

import android.annotation.SuppressLint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.client_app_20.R;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.utils.Constants;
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

    // 🔥 Synced with DB from fragment
    private final Map<Integer, Integer> quantityMap = new HashMap<>();

    public ProductAdapter(
            List<Product> products,
            OnProductQuantityChangeListener listener
    ) {
        this.products = products;
        this.listener = listener;
    }

    public void updateProducts(List<Product> newProducts) {
        products.clear();
        products.addAll(newProducts);
        notifyDataSetChanged();
    }

    // 🔥 Refresh only affected row
    public void setProductQuantity(int productId, int quantity) {
        quantityMap.put(productId, quantity);

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).id == productId) {
                notifyItemChanged(i);
                break;
            }
        }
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

        if (position < 0 || position >= products.size()) return;

        Product p = products.get(position);

        h.tvName.setText(p.name);
        h.tvDesc.setText(p.description);
        h.tvPrice.setText("₹" + p.pricePerKg + "/kg");

        // ✅ FIX: Build FULL IMAGE URL safely
        String imageUrl = p.imageUrl;
        if (imageUrl != null && !imageUrl.startsWith("http")) {
            imageUrl = Constants.PHP_BASE_URL + imageUrl;
        }

        Glide.with(h.itemView.getContext())
                .load(imageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(h.ivProduct);

        int qty = quantityMap.containsKey(p.id)
                ? quantityMap.get(p.id)
                : 0;

        if (qty == 0) {
            h.layoutAdd.setVisibility(View.VISIBLE);
            h.layoutQty.setVisibility(View.GONE);
        } else {
            h.layoutAdd.setVisibility(View.GONE);
            h.layoutQty.setVisibility(View.VISIBLE);
            h.tvQty.setText(qty + " BOX");
        }

        int minQty = p.minQuantity > 0 ? p.minQuantity : 1;

        // ===== ADD =====
        h.layoutAdd.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;
            listener.onQuantityChanged(p, minQty);
        });

        // ===== PLUS =====
        h.btnPlus.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;

            int currentQty = quantityMap.containsKey(p.id)
                    ? quantityMap.get(p.id)
                    : 0;
            listener.onQuantityChanged(p, currentQty + 1);
        });

        // ===== MINUS =====
        h.btnMinus.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION || listener == null) return;

            int currentQty = quantityMap.containsKey(p.id)
                    ? quantityMap.get(p.id)
                    : 0;

            if (currentQty <= minQty) {
                listener.onQuantityChanged(p, 0);
            } else {
                listener.onQuantityChanged(p, currentQty - 1);
            }
        });

        // ===== INFO =====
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
