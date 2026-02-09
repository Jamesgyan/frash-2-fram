package com.example.client_app_20.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.example.client_app_20.models.CartItem;
import com.example.client_app_20.models.Order;
import com.example.client_app_20.models.OrderItem;
import com.example.client_app_20.models.Product;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(
        entities = {
                Product.class,
                CartItem.class,
                Order.class,
                OrderItem.class
        },
        version = 10,          // ✅ Incremented after schema changes
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    private static final String DB_NAME = "farm2store.db";

    // ✅ Background executor (safe for Room + FK)
    private static final ExecutorService databaseExecutor =
            Executors.newFixedThreadPool(4);

    // ================= DAO =================
    public abstract ProductDao productDao();
    public abstract CartDao cartDao();
    public abstract OrderDao orderDao();
    public abstract OrderItemDao orderItemDao();

    public static ExecutorService getExecutor() {
        return databaseExecutor;
    }

    // ================= INSTANCE =================
    public static AppDatabase getInstance(@NonNull Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    AppDatabase.class,
                                    DB_NAME
                            )
                            // ✅ Clears DB on schema mismatch (DEV SAFE)
                            .fallbackToDestructiveMigration()

                            // ✅ Enforce foreign keys
                            .addCallback(new Callback() {
                                @Override
                                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                                    super.onOpen(db);
                                    db.execSQL("PRAGMA foreign_keys=ON;");
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static void destroyInstance() {
        INSTANCE = null;
    }
}
