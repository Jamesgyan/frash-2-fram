package com.example.client_app_20.utils;

import android.util.Log;

import com.example.client_app_20.db.AppDatabase;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.TimeUnit;

import io.socket.client.Socket;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class OrderSyncManager {

    private static final String TAG = "OrderSyncManager";
    private static boolean isSyncing = false;

    private static final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build();

    public static void syncOrders(AppDatabase db, int userId) {

        if (isSyncing) return;
        isSyncing = true;

        AppDatabase.getExecutor().execute(() -> {
            try {
                List<Order> orders = db.orderDao().getUnsyncedOrdersForUser(userId);

                for (Order order : orders) {

                    List<OrderItem> items =
                            db.orderItemDao().getOrderItemsByOrderId(order.id);

                    JSONObject json = new JSONObject();
                    json.put("user_id", order.userId);
                    json.put("total_amount", order.totalAmount);

                    JSONArray arr = new JSONArray();
                    for (OrderItem it : items) {
                        JSONObject o = new JSONObject();
                        o.put("product_name", it.productName);
                        o.put("quantity", it.quantity);
                        o.put("price", it.totalPrice);
                        arr.put(o);
                    }
                    json.put("items", arr);

                    RequestBody body = RequestBody.create(
                            MediaType.parse("application/json"),
                            json.toString()
                    );

                    // ✅ VERY IMPORTANT FIX
                    Request req = new Request.Builder()
                            .url(Constants.API_CREATE_ORDER)
                            .addHeader("x-api-key", Constants.API_KEY)
                            .addHeader("Content-Type", "application/json")
                            .post(body)
                            .build();

                    Response res = client.newCall(req).execute();

                    String responseStr = res.body() != null
                            ? res.body().string()
                            : "";

                    Log.d(TAG, "SERVER: " + responseStr);

                    if (res.isSuccessful()) {
                        JSONObject resp = new JSONObject(responseStr);

                        if (resp.optBoolean("success")) {
                            long serverOrderId = resp.optLong("order_id", 0);

                            db.orderDao()
                                    .markOrderAsSynced(order.id, serverOrderId);

                            Log.d(TAG, "Order synced OK");
                        }
                    }

                    res.close();
                }

            } catch (Exception e) {
                Log.e(TAG, "Sync error", e);
            } finally {
                isSyncing = false;
            }
        });
    }

    public static void listenForSyncConfirmation(Socket socket) {
        // no-op
    }
}
