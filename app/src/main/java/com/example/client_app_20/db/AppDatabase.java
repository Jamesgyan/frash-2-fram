package com.example.client_app_20.db;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;
import com.example.client_app_20.models.Product;
import com.example.client_app_20.models.User;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                Product.class,
                CartItem.class,
                Order.class,
                OrderItem.class,
                User.class
        },
        version = 7,   // ⭐ bump version after User schema fix
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    // Single thread executor for DB operations
    private static final ExecutorService databaseExecutor =
            Executors.newSingleThreadExecutor();

    // ================= DAO =================
    public abstract ProductDao productDao();
    public abstract CartDao cartDao();
    public abstract OrderDao orderDao();
    public abstract OrderItemDao orderItemDao();
    public abstract UserDao userDao();

    public static ExecutorService getExecutor() {
        return databaseExecutor;
    }

    // ================= INSTANCE =================
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    "farm2store.db"
                            )
                            // 🔥 During development ONLY
                            .fallbackToDestructiveMigration()
                            .allowMainThreadQueries()
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    // ================= RESET (debug helper) =================
    public static void destroyInstance() {
        INSTANCE = null;
    }
}
