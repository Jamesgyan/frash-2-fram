package com.example.client_app_20.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;

@Entity(tableName = "shops")
public class Shop {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "shop_name")
    public String shopName;

    @ColumnInfo(name = "street")
    public String street;

    @ColumnInfo(name = "area")
    public String area;

    @ColumnInfo(name = "landmark")
    public String landmark;

    @ColumnInfo(name = "pincode")
    public String pincode;

    @ColumnInfo(name = "city")
    public String city;

    @ColumnInfo(name = "full_address")
    public String fullAddress;

    @ColumnInfo(name = "shop_images")
    public String shopImages; // JSON array

    @ColumnInfo(name = "is_verified")
    public boolean isVerified;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Shop() {
        this.createdAt = System.currentTimeMillis();
        this.isVerified = false;
    }
}
