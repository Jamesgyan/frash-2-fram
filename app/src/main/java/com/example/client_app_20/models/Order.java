package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "orders")
public class Order {

    @PrimaryKey(autoGenerate = true)
    public long id;

    // Server order id from PHP
    @ColumnInfo(name = "server_order_id")
    public long serverOrderId = 0;

    @ColumnInfo(name = "user_id")
    public int userId;

    @ColumnInfo(name = "sub_total")
    public double subTotal;

    @ColumnInfo(name = "delivery_charge")
    public double deliveryCharge;

    @ColumnInfo(name = "packaging_charge")
    public double packagingCharge;

    @ColumnInfo(name = "other_charge")
    public double otherCharge;

    @ColumnInfo(name = "total_amount")
    public double totalAmount;

    @ColumnInfo(name = "total_weight")
    public double totalWeight;

    @ColumnInfo(name = "payment_method")
    public String paymentMethod;

    @ColumnInfo(name = "status")
    public String status;

    @ColumnInfo(name = "created_at")
    public long createdAt = System.currentTimeMillis();

    @ColumnInfo(name = "synced")
    public int synced = 0;
}
