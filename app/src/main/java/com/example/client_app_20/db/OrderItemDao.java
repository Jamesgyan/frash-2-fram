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
       INSERT (FK SAFE)
       ========================= */

    // 🔥 NEVER use REPLACE with foreign keys
    @Insert(onConflict = OnConflictStrategy.ABORT)
    void insert(OrderItem item);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    void insertAll(List<OrderItem> items);


    /* =========================
       READ
       ========================= */

    @Query("""
        SELECT * FROM order_items
        WHERE order_id = :orderId
        ORDER BY id ASC
    """)
    List<OrderItem> getOrderItemsByOrderId(long orderId);

    @Query("SELECT * FROM order_items")
    List<OrderItem> getAllItems();


    /* =========================
       DELETE
       ========================= */

    @Query("DELETE FROM order_items WHERE order_id = :orderId")
    void deleteItemsByOrderId(long orderId);

    @Query("DELETE FROM order_items")
    void deleteAll();
}
