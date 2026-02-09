package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "products")
public class Product {

    @PrimaryKey
    public int id; // server id

    public String name;
    public String description;

    @ColumnInfo(name = "price_per_kg")
    public double pricePerKg;

    @ColumnInfo(name = "min_quantity")
    public int minQuantity;

    @ColumnInfo(name = "image_url")
    public String imageUrl;

    @ColumnInfo(name = "about")
    public String about;

    @ColumnInfo(name = "benefits")
    public String benefits;

    @ColumnInfo(name = "storage")
    public String storage;

    @ColumnInfo(name = "is_available")
    public boolean isAvailable;
}
