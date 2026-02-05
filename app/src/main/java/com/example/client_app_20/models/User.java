package com.example.client_app_20.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "users",
        indices = {
                @Index(value = "mobile_number", unique = true)
        }
)
public class User {

    @PrimaryKey(autoGenerate = true)
    public int id;

    @ColumnInfo(name = "mobile_number")
    public String mobileNumber;

    // -------- PROFILE --------
    @ColumnInfo(name = "name")
    public String name;

    @ColumnInfo(name = "email")
    public String email;

    @ColumnInfo(name = "profile_image")
    public String profileImage;

    // -------- LOGIN STATE --------
    @ColumnInfo(name = "is_logged_in", defaultValue = "0")
    public boolean isLoggedIn;

    // -------- FLOW FLAGS (CRITICAL) --------
    @ColumnInfo(name = "profile_completed", defaultValue = "0")
    public boolean profileCompleted;

    @ColumnInfo(name = "shop_completed", defaultValue = "0")
    public boolean shopCompleted;

    @ColumnInfo(name = "is_approved", defaultValue = "0")
    public boolean isApproved;

    // -------- META --------
    @ColumnInfo(name = "created_at")
    public long createdAt;

    public User() {
        this.createdAt = System.currentTimeMillis();
        this.isLoggedIn = false;
        this.profileCompleted = false;
        this.shopCompleted = false;
        this.isApproved = false;
    }
}
