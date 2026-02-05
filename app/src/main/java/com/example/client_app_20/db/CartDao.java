package com.example.client_app_20.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.client_app_20.models.CartItem;

import java.util.List;

@Dao
public interface CartDao {

    /* =========================
       INSERT / UPDATE
       ========================= */

    // ✅ SAFE INSERT (prevents crash on duplicate)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrReplace(CartItem cartItem);

    // ✏️ Update full item
    @Update
    void update(CartItem cartItem);

    // 🔁 ATOMIC quantity update
    @Query("""
        UPDATE cart_items
        SET quantity = quantity + :delta
        WHERE product_id = :productId
    """)
    void incrementQuantity(int productId, int delta);

    /* =========================
       DELETE
       ========================= */

    @Query("DELETE FROM cart_items WHERE product_id = :productId")
    void deleteByProductId(int productId);

    @Query("DELETE FROM cart_items")
    void clearCart();

    /* =========================
       READ
       ========================= */

    // ✅ ALWAYS returns non-null list
    @Query("SELECT * FROM cart_items ORDER BY id DESC")
    List<CartItem> getAllItems();

    @Query("SELECT * FROM cart_items WHERE product_id = :productId LIMIT 1")
    CartItem getCartItemByProductId(int productId);

    /* =========================
       SUMMARY
       ========================= */

    @Query("SELECT IFNULL(SUM(quantity), 0) FROM cart_items")
    int getTotalQuantity();

    @Query("SELECT COUNT(*) FROM cart_items")
    int getItemCount();
}
