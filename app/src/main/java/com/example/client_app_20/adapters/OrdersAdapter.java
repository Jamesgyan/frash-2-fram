package com.example.client_app_20.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.models.Order;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class OrdersAdapter
        extends RecyclerView.Adapter<OrdersAdapter.OrderVH> {

    public interface OrderActionListener {
        void onViewInvoice(Order order);
        void onDownloadInvoice(Order order);
    }

    private final List<Order> orders = new ArrayList<>();
    private final OrderActionListener listener;

    public OrdersAdapter(List<Order> initial,
                         OrderActionListener listener) {
        if (initial != null) orders.addAll(initial);
        this.listener = listener;
    }

    public void updateOrders(List<Order> newOrders) {
        orders.clear();
        if (newOrders != null) orders.addAll(newOrders);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderVH onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_order, parent, false);
        return new OrderVH(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull OrderVH holder,
            int position
    ) {
        if (position < 0 || position >= orders.size()) return;

        Order order = orders.get(position);

        // ===== ORDER ID =====
        String displayId = order.serverOrderId > 0
                ? "ORD-" + order.serverOrderId
                : "ORD-" + order.id;

        holder.tvOrderId.setText(displayId);

        // ===== STATUS =====
        String status = order.status != null ? order.status : "Processing";
        holder.tvOrderStatus.setText(status);

        int color;
        switch (status.toLowerCase()) {
            case "paid":
                color = ContextCompat.getColor(
                        holder.itemView.getContext(),
                        R.color.primary_green
                );
                break;
            case "failed":
                color = ContextCompat.getColor(
                        holder.itemView.getContext(),
                        android.R.color.holo_red_dark
                );
                break;
            default:
                color = ContextCompat.getColor(
                        holder.itemView.getContext(),
                        android.R.color.holo_orange_dark
                );
        }
        holder.tvOrderStatus.setTextColor(color);

        // ===== AMOUNT =====
        holder.tvAmount.setText("₹" + (int) order.totalAmount);

        // ===== VIEW INVOICE =====
        holder.btnViewInvoice.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onViewInvoice(orders.get(pos));
            }
        });

        // ===== DOWNLOAD INVOICE =====
        holder.btnDownload.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos != RecyclerView.NO_POSITION && listener != null) {
                listener.onDownloadInvoice(orders.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    // ================= VIEW HOLDER =================

    static class OrderVH extends RecyclerView.ViewHolder {

        TextView tvOrderId, tvOrderStatus, tvAmount;
        MaterialButton btnViewInvoice;
        ImageButton btnDownload;

        OrderVH(@NonNull View itemView) {
            super(itemView);

            tvOrderId = itemView.findViewById(R.id.tvOrderId);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvAmount = itemView.findViewById(R.id.tvAmount);

            btnViewInvoice = itemView.findViewById(R.id.btnViewInvoice);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}
