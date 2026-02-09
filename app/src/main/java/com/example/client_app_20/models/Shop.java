package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "shops",
        indices = {@Index("user_id")}
)
public class Shop {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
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

    // Stored as JSON array string
    @ColumnInfo(name = "shop_images")
    public String shopImages;

    // stored as INTEGER 0/1
    @ColumnInfo(name = "is_verified")
    public boolean isVerified;

    @ColumnInfo(name = "created_at")
    public long createdAt;

    public Shop() {
        this.createdAt = System.currentTimeMillis();
        this.isVerified = false;
    }
}
