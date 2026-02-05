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

    // Safe insert (prevents crash on duplicate)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Product product);

    // Optional bulk insert for future use
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Product> products);

    @Update
    void update(Product product);

    @Query("SELECT * FROM products")
    List<Product> getAllProducts();

    @Query("SELECT * FROM products WHERE is_available = 1")
    List<Product> getAllAvailableProducts();

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getProductById(int id);

    // Used in ShopFragment to seed data safely
    @Query("SELECT COUNT(*) FROM products")
    int getCount();
}
