package com.example.client_app_20.models;

import androidx.room.*;

@Entity(
        tableName = "order_items",
        foreignKeys = {
                @ForeignKey(
                        entity = Order.class,
                        parentColumns = "id",
                        childColumns = "order_id",
                        onDelete = ForeignKey.CASCADE
                ),
                @ForeignKey(
                        entity = Product.class,
                        parentColumns = "id",
                        childColumns = "product_id",
                        onDelete = ForeignKey.CASCADE
                )
        },
        indices = {@Index("order_id"), @Index("product_id")}
)
public class OrderItem {

    @PrimaryKey(autoGenerate = true)
    public long id;

    @ColumnInfo(name = "order_id")
    public long orderId;

    @ColumnInfo(name = "product_id")
    public int productId;

    @ColumnInfo(name = "product_name")
    public String productName;

    @ColumnInfo(name = "quantity")
    public int quantity;

    @ColumnInfo(name = "kg_per_box")
    public int kgPerBox;

    @ColumnInfo(name = "price_per_kg")
    public double pricePerKg;

    @ColumnInfo(name = "total_weight")
    public double totalWeight;

    @ColumnInfo(name = "total_price")
    public double totalPrice;
}
