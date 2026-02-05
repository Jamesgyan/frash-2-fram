package com.example.client_app_20.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.client_app_20.models.Order;

import java.util.List;

@Dao
public interface OrderDao {

    @Insert
    long insert(Order order);

    @Update
    void update(Order order);

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    Order getOrderById(long orderId);

    @Query("SELECT * FROM orders ORDER BY created_at DESC")
    List<Order> getAllOrders();

    @Query("""
        SELECT * FROM orders
        WHERE user_id = :userId
        ORDER BY created_at DESC
    """)
    List<Order> getOrdersByUserId(int userId);

    @Query("UPDATE orders SET total_weight = :weight WHERE id = :id")
    void updateTotalWeight(long id, double weight);

    // ⭐ REQUIRED FOR SYNC MANAGER
    @Query("""
        SELECT * FROM orders
        WHERE synced = 0 AND user_id = :userId
        ORDER BY created_at ASC
    """)
    List<Order> getUnsyncedOrdersForUser(int userId);

    @Query("""
        UPDATE orders
        SET synced = 1,
            server_order_id = :serverId
        WHERE id = :localId
    """)
    void markOrderAsSynced(long localId, long serverId);

    @Query("DELETE FROM orders")
    void deleteAll();
}
