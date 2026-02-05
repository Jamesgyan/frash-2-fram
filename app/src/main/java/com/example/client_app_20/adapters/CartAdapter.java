package com.example.client_app_20.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Product;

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

    public CartAdapter(
            List<CartItem> items,
            Map<Integer, Product> productMap,
            CartItemListener listener,
            boolean readOnly
    ) {
        this.items = items;
        this.productMap = productMap;
        this.listener = listener;
        this.readOnly = readOnly;
    }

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

        int boxes = item.quantity;
        int totalKg = boxes * KG_PER_BOX;
        int totalPrice = (int) (totalKg * product.pricePerKg);

        holder.ivProductImage.setImageResource(product.imageResId);
        holder.tvProductName.setText(product.name);
        holder.tvQuantity.setText(boxes + " boxes (" + totalKg + "kg)");
        holder.tvTotalPrice.setText("₹" + totalPrice);

        if (readOnly || listener == null) {
            holder.btnIncrease.setEnabled(false);
            holder.btnDecrease.setEnabled(false);
            holder.btnDelete.setVisibility(View.GONE);
            return;
        }

        holder.btnIncrease.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onIncrease(item.productId);
            }
        });

        holder.btnDecrease.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && item.quantity > 1) {
                listener.onDecrease(item.productId);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                listener.onDelete(item.productId);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ================= VIEW HOLDER =================
    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView ivProductImage, btnDelete;
        TextView tvProductName, tvQuantity, tvTotalPrice;
        TextView btnIncrease, btnDecrease;

        ViewHolder(View itemView) {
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
