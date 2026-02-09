package com.example.client_app_20.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.client_app_20.models.Product;

import java.util.List;

@Dao
public interface ProductDao {

    /* =========================
       INSERT / UPDATE
       ========================= */

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Product> products);

    @Update
    void update(Product product);

    /* =========================
       READ
       ========================= */

    @Query("SELECT * FROM products ORDER BY id ASC")
    List<Product> getAllProducts();

    @Query(
            "SELECT * FROM products " +
                    "WHERE is_available = 1 " +
                    "ORDER BY id ASC"
    )
    List<Product> getAllAvailableProducts();

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getProductById(int id);

    /* =========================
       UTIL / SAFETY
       ========================= */

    @Query("SELECT COUNT(*) FROM products")
    int getCount();

    @Query("DELETE FROM products")
    void deleteAll();
}
