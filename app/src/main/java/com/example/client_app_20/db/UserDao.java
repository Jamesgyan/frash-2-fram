package com.example.client_app_20.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.client_app_20.models.User;

@Dao
public interface UserDao {

    // ================= INSERT / REPLACE =================
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(User user);

    // ================= READ =================
    @Query("SELECT * FROM users WHERE mobile_number = :mobile LIMIT 1")
    User getUserByMobile(String mobile);

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    User getUserById(int id);

    @Query("SELECT * FROM users WHERE is_logged_in = 1 LIMIT 1")
    User getLoggedInUser();

    // ================= LOGIN / LOGOUT =================
    @Query("UPDATE users SET is_logged_in = 0")
    void logoutAll();

    @Query("UPDATE users SET is_logged_in = 1 WHERE id = :userId")
    void loginUser(int userId);

    // ================= PROFILE FLOW =================
    @Query("UPDATE users SET profile_completed = 1 WHERE id = :userId")
    void markProfileCompleted(int userId);

    @Query("UPDATE users SET shop_completed = 1 WHERE id = :userId")
    void markShopCompleted(int userId);

    @Query("SELECT profile_completed FROM users WHERE id = :userId")
    boolean isProfileCompleted(int userId);

    @Query("SELECT shop_completed FROM users WHERE id = :userId")
    boolean isShopCompleted(int userId);

    // ================= APPROVAL =================
    @Query("UPDATE users SET is_approved = :approved WHERE id = :userId")
    void setApproved(int userId, boolean approved);

    @Query("SELECT is_approved FROM users WHERE id = :userId")
    boolean isApproved(int userId);

    // ================= MAINTENANCE =================
    @Query("DELETE FROM users")
    void deleteAll();
}
