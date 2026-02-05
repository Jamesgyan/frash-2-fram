package com.example.client_app_20.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.client_app_20.models.OrderItem;

import java.util.List;

@Dao
public interface OrderItemDao {

    /* =========================
       INSERT
       ========================= */

    // Safe insert (prevents duplicate crash)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(OrderItem item);

    // Bulk insert (faster & safer)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<OrderItem> items);

    /* =========================
       READ
       ========================= */

    // Use LONG (matches Order.id)
    @Query("SELECT * FROM order_items WHERE order_id = :orderId")
    List<OrderItem> getOrderItemsByOrderId(long orderId);

    /* =========================
       DELETE
       ========================= */

    @Query("DELETE FROM order_items")
    void deleteAll();
}
