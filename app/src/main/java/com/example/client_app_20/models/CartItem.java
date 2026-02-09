package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "cart_items",
        foreignKeys = @ForeignKey(
                entity = Product.class,
                parentColumns = "id",
                childColumns = "product_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("product_id")}
)
public class CartItem {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "product_id")
    public int productId;

    // quantity = number of boxes
    @ColumnInfo(name = "quantity")
    public int quantity;

    @ColumnInfo(name = "added_at")
    public long addedAt;

    public CartItem() {
        this.addedAt = System.currentTimeMillis();
        this.quantity = 1; // ✅ Correct default (1 box)
    }
}
