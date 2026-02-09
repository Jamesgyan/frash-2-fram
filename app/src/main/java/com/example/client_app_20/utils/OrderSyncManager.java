package com.example.client_app_20.utils;

import android.util.Log;

import com.example.client_app_20.App;
import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OrderSyncManager {

    private static final String TAG = "OrderSyncManager";

    private static final AtomicBoolean isSyncing = new AtomicBoolean(false);

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build();

    public static void syncOrders(AppDatabase db, int userId) {

        if (!isSyncing.compareAndSet(false, true)) {
            Log.d(TAG, "Sync already running");
            return;
        }

        AppDatabase.getExecutor().execute(() -> {

            try {

                SessionManager session = new SessionManager(App.get());
                String token = session.getToken();

                if (token == null || token.isEmpty()) {
                    Log.e(TAG, "Token missing");
                    return;
                }

                List<Order> orders =
                        db.orderDao().getUnsyncedOrdersForUser(userId);

                if (orders == null || orders.isEmpty()) {
                    Log.d(TAG, "No unsynced orders");
                    return;
                }

                for (Order order : orders) {

                    List<OrderItem> items =
                            db.orderItemDao()
                                    .getOrderItemsByOrderId(order.id);

                    if (items == null || items.isEmpty()) {
                        Log.e(TAG, "Order has no items: " + order.id);
                        continue;
                    }

                    JSONArray itemsArray = new JSONArray();
                    int subTotal = 0;
                    int totalWeight = 0;

                    for (OrderItem it : items) {

                        if (it.quantity <= 0) continue;

                        // ✅ SAFE & ACCURATE
                        int pricePerBox =
                                (int) Math.round(it.totalPrice / it.quantity);

                        JSONObject itemJson = new JSONObject();
                        itemJson.put("product_name", it.productName);
                        itemJson.put("quantity", it.quantity);
                        itemJson.put("price", pricePerBox);

                        itemsArray.put(itemJson);

                        subTotal += pricePerBox * it.quantity;
                        totalWeight += it.quantity * it.kgPerBox;
                    }

                    JSONObject payload = new JSONObject();
                    payload.put("sub_total", subTotal);
                    payload.put("delivery_charge", order.deliveryCharge);
                    payload.put("packaging_charge", order.packagingCharge);
                    payload.put(
                            "total_amount",
                            subTotal
                                    + order.deliveryCharge
                                    + order.packagingCharge
                    );
                    payload.put("total_weight", totalWeight);
                    payload.put("payment_method", order.paymentMethod);
                    payload.put("items", itemsArray);

                    RequestBody body = RequestBody.create(
                            payload.toString(),
                            MediaType.get("application/json; charset=utf-8")
                    );

                    Request request = new Request.Builder()
                            .url(Constants.PHP_BASE_URL + "client/create_order.php")
                            .addHeader("x-api-key", Constants.API_KEY)
                            .addHeader("Authorization", "Bearer " + token)
                            .post(body)
                            .build();

                    try (Response response = client.newCall(request).execute()) {

                        if (response.body() == null) continue;

                        String resStr = response.body().string();
                        Log.d(TAG, "SERVER: " + resStr);

                        if (!response.isSuccessful()) continue;

                        JSONObject res = new JSONObject(resStr);

                        if (res.optBoolean("success")) {

                            long serverId = res.optLong("order_id", 0);

                            if (serverId > 0) {
                                db.orderDao()
                                        .markOrderAsSynced(order.id, serverId);

                                Log.d(TAG,
                                        "Order synced: local="
                                                + order.id
                                                + " server="
                                                + serverId
                                );
                            }
                        }
                    }
                }

            } catch (Exception e) {
                Log.e(TAG, "Sync failed", e);
            } finally {
                isSyncing.set(false);
            }
        });
    }
}
