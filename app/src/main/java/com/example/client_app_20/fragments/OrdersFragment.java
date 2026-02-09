package com.example.client_app_20.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.client_app_20.R;
import com.example.client_app_20.activities.MainActivity;
import com.example.client_app_20.adapters.OrdersAdapter;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.utils.SessionManager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class OrdersFragment extends Fragment
        implements OrdersAdapter.OrderActionListener {

    private RecyclerView recyclerViewOrders;
    private TextView tvNoOrders, tvDateFrom, tvDateTo;
    private OrdersAdapter ordersAdapter;

    private long fromMillis = 0;
    private long toMillis = System.currentTimeMillis();

    private SessionManager session;
    private AppDatabase db;

    private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.fragment_orders, container, false);

        recyclerViewOrders = view.findViewById(R.id.recyclerViewOrders);
        tvNoOrders = view.findViewById(R.id.tvNoOrders);
        tvDateFrom = view.findViewById(R.id.tvDateRange);
        tvDateTo = view.findViewById(R.id.tvToDateDisplay);

        recyclerViewOrders.setLayoutManager(
                new LinearLayoutManager(requireContext()));

        ordersAdapter = new OrdersAdapter(new ArrayList<>(), this);
        recyclerViewOrders.setAdapter(ordersAdapter);

        session = new SessionManager(requireContext());
        db = AppDatabase.getInstance(requireContext());

        tvDateFrom.setOnClickListener(v -> openPicker(true));
        tvDateTo.setOnClickListener(v -> openPicker(false));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).showBottomNavigation(true);
        }

        loadOrders();
    }

    /* ================= DATE PICKER ================= */

    private void openPicker(boolean isFrom) {

        Calendar today = Calendar.getInstance();

        new DatePickerDialog(
                requireContext(),
                (view, year, month, day) -> {

                    Calendar startCal = Calendar.getInstance();
                    startCal.set(year, month, day, 0, 0, 0);

                    Calendar endCal = Calendar.getInstance();
                    endCal.set(year, month, day, 23, 59, 59);

                    if (isFrom) {
                        fromMillis = startCal.getTimeInMillis();
                        toMillis = endCal.getTimeInMillis();

                        tvDateFrom.setText(sdf.format(startCal.getTime()));
                        tvDateTo.setText("—");
                    } else {
                        toMillis = endCal.getTimeInMillis();
                        tvDateTo.setText(sdf.format(endCal.getTime()));
                    }

                    loadOrders();
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    /* ================= LOAD ORDERS ================= */

    private void loadOrders() {

        if (!isAdded()) return;

        int userId = session.getUserId();

        AppDatabase.getExecutor().execute(() -> {

            List<Order> orders;

            if (fromMillis == 0) {
                orders = db.orderDao().getOrdersByUserId(userId);
            } else {
                orders = db.orderDao()
                        .getOrdersByDateRange(userId, fromMillis, toMillis);
            }

            if (!isAdded()) return;

            requireActivity().runOnUiThread(() -> {

                if (orders == null || orders.isEmpty()) {
                    ordersAdapter.updateOrders(Collections.emptyList());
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

    /* ================= ADAPTER CALLBACKS ================= */

    @Override
    public void onViewInvoice(Order order) {
        openInvoiceFragment(order.id, false);
    }

    @Override
    public void onDownloadInvoice(Order order) {
        openInvoiceFragment(order.id, true);
    }

    private void openInvoiceFragment(long orderId, boolean autoDownload) {

        InvoiceFragment fragment = new InvoiceFragment();

        Bundle args = new Bundle();
        args.putLong(InvoiceFragment.ARG_ORDER_ID, orderId);
        args.putBoolean("auto_download", autoDownload);

        fragment.setArguments(args);

        requireActivity()
                .getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit();
    }
}
