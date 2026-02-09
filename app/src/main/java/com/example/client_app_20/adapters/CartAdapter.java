package com.example.client_app_20.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.client_app_20.R;
import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.utils.Constants;

import java.util.List;
import java.util.Map;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    public interface CartItemListener {
        void onIncrease(int productId);
        void onDecrease(int productId);
        void onDelete(int productId);
    }

    private static final int KG_PER_BOX = 15;

    private final List<CartItem> items;
    private final Map<Integer, Product> productMap;
    private final CartItemListener listener;
    private final boolean readOnly;

    // ================= CONSTRUCTORS =================

    // PAYMENT / INVOICE (read-only)
    public CartAdapter(List<CartItem> items,
                       Map<Integer, Product> productMap) {
        this.items = items;
        this.productMap = productMap;
        this.listener = null;
        this.readOnly = true;
    }

    // CART (editable)
    public CartAdapter(List<CartItem> items,
                       Map<Integer, Product> productMap,
                       CartItemListener listener) {
        this.items = items;
        this.productMap = productMap;
        this.listener = listener;
        this.readOnly = false;
    }

    // ================= ADAPTER =================

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull ViewHolder holder,
            int position
    ) {
        CartItem item = items.get(position);
        Product product = productMap.get(item.productId);

        if (product == null) return;

        int boxes = Math.max(item.quantity, 0);
        int totalKg = boxes * KG_PER_BOX;
        int totalPrice = (int) (totalKg * product.pricePerKg);

        // ✅ FIX: LOAD IMAGE FROM SERVER
        Glide.with(holder.itemView.getContext())
                .load(Constants.PHP_BASE_URL + product.imageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(holder.ivProductImage);

        holder.tvProductName.setText(product.name);
        holder.tvQuantity.setText(boxes + " boxes (" + totalKg + "kg)");
        holder.tvTotalPrice.setText("₹" + totalPrice);

        if (readOnly) {
            holder.btnIncrease.setVisibility(View.GONE);
            holder.btnDecrease.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.btnIncrease.setVisibility(View.VISIBLE);
            holder.btnDecrease.setVisibility(View.VISIBLE);
            holder.btnDelete.setVisibility(View.VISIBLE);

            if (listener != null) {
                holder.btnIncrease.setOnClickListener(v ->
                        listener.onIncrease(item.productId));

                holder.btnDecrease.setOnClickListener(v ->
                        listener.onDecrease(item.productId));

                holder.btnDelete.setOnClickListener(v ->
                        listener.onDelete(item.productId));
            }
        }
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    // ================= VIEW HOLDER =================

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView ivProductImage, btnDelete;
        TextView tvProductName, tvQuantity, tvTotalPrice;
        TextView btnIncrease, btnDecrease;

        ViewHolder(@NonNull View itemView) {
            super(itemView);

            ivProductImage = itemView.findViewById(R.id.ivProductImage);
            tvProductName = itemView.findViewById(R.id.tvProductName);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            tvTotalPrice = itemView.findViewById(R.id.tvTotalPrice);

            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
