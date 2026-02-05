package com.example.client_app_20.fragments;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.adapters.OrdersAdapter;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.User;

import java.util.ArrayList;
import java.util.List;

public class OrdersFragment extends Fragment
        implements OrdersAdapter.OrderActionListener {

    private RecyclerView recyclerViewOrders;
    private TextView tvNoOrders;
    private OrdersAdapter ordersAdapter;

    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        recyclerViewOrders = view.findViewById(R.id.recyclerViewOrders);
        tvNoOrders = view.findViewById(R.id.tvNoOrders);

        recyclerViewOrders.setLayoutManager(new LinearLayoutManager(requireContext()));
        ordersAdapter = new OrdersAdapter(new ArrayList<>(), this);
        recyclerViewOrders.setAdapter(ordersAdapter);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {

        if (!isAdded()) return;

        Context appCtx = requireContext().getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(appCtx);
        User user = db.userDao().getLoggedInUser();

        if (user == null) return;

        AppDatabase.getExecutor().execute(() -> {

            List<Order> orders = db.orderDao().getOrdersByUserId(user.id);

            mainHandler.post(() -> {
                if (!isAdded()) return;

                if (orders == null || orders.isEmpty()) {
                    recyclerViewOrders.setVisibility(View.GONE);
                    tvNoOrders.setVisibility(View.VISIBLE);
                } else {
                    tvNoOrders.setVisibility(View.GONE);
                    recyclerViewOrders.setVisibility(View.VISIBLE);
                    ordersAdapter.updateOrders(orders);
                }
            });
        });
    }

    @Override
    public void onViewInvoice(Order order) {
        InvoiceFragment fragment = new InvoiceFragment();
        Bundle b = new Bundle();
        b.putInt(InvoiceFragment.ARG_ORDER_ID, (int) order.id);
        fragment.setArguments(b);

        getParentFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onDownloadInvoice(Order order) {
        onViewInvoice(order);
    }
}
