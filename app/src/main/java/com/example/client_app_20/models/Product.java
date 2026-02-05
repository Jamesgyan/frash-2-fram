package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;
    public String description;

    @ColumnInfo(name = "price_per_kg")
    public double pricePerKg;

    @ColumnInfo(name = "image_res_id")
    public int imageResId;

    // ✅ MIN BOX QUANTITY (1 box minimum)
    @ColumnInfo(name = "min_quantity")
    public int minQuantity;

    @ColumnInfo(name = "is_available")
    public boolean isAvailable;

    public String about;
    public String benefits;
    public String storage;

    public Product() {
        minQuantity = 1;     // ✅ CORRECT
        isAvailable = true;
    }
}
