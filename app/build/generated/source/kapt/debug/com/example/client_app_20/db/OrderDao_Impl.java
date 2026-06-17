package com.example.client_app_20.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.client_app_20.models.Order;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class OrderDao_Impl implements OrderDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Order> __insertionAdapterOfOrder;

  private final EntityDeletionOrUpdateAdapter<Order> __updateAdapterOfOrder;

  private final SharedSQLiteStatement __preparedStmtOfMarkOrderAsSynced;

  private final SharedSQLiteStatement __preparedStmtOfUpdateTotalWeight;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public OrderDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOrder = new EntityInsertionAdapter<Order>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `orders` (`id`,`server_order_id`,`user_id`,`sub_total`,`delivery_charge`,`packaging_charge`,`total_amount`,`total_weight`,`payment_method`,`status`,`created_at`,`synced`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Order entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.serverOrderId);
        statement.bindLong(3, entity.userId);
        statement.bindDouble(4, entity.subTotal);
        statement.bindDouble(5, entity.deliveryCharge);
        statement.bindDouble(6, entity.packagingCharge);
        statement.bindDouble(7, entity.totalAmount);
        statement.bindDouble(8, entity.totalWeight);
        if (entity.paymentMethod == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.paymentMethod);
        }
        if (entity.status == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.status);
        }
        statement.bindLong(11, entity.createdAt);
        statement.bindLong(12, entity.synced);
      }
    };
    this.__updateAdapterOfOrder = new EntityDeletionOrUpdateAdapter<Order>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `orders` SET `id` = ?,`server_order_id` = ?,`user_id` = ?,`sub_total` = ?,`delivery_charge` = ?,`packaging_charge` = ?,`total_amount` = ?,`total_weight` = ?,`payment_method` = ?,`status` = ?,`created_at` = ?,`synced` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Order entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.serverOrderId);
        statement.bindLong(3, entity.userId);
        statement.bindDouble(4, entity.subTotal);
        statement.bindDouble(5, entity.deliveryCharge);
        statement.bindDouble(6, entity.packagingCharge);
        statement.bindDouble(7, entity.totalAmount);
        statement.bindDouble(8, entity.totalWeight);
        if (entity.paymentMethod == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.paymentMethod);
        }
        if (entity.status == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.status);
        }
        statement.bindLong(11, entity.createdAt);
        statement.bindLong(12, entity.synced);
        statement.bindLong(13, entity.id);
      }
    };
    this.__preparedStmtOfMarkOrderAsSynced = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "    UPDATE orders\n"
                + "    SET synced = 1,\n"
                + "        server_order_id = ?\n"
                + "    WHERE id = ?\n";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateTotalWeight = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE orders SET total_weight = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM orders";
        return _query;
      }
    };
  }

  @Override
  public long insert(final Order order) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      final long _result = __insertionAdapterOfOrder.insertAndReturnId(order);
      __db.setTransactionSuccessful();
      return _result;
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Order order) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfOrder.handle(order);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void markOrderAsSynced(final long localId, final long serverId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfMarkOrderAsSynced.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, serverId);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, localId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfMarkOrderAsSynced.release(_stmt);
    }
  }

  @Override
  public void updateTotalWeight(final long id, final double weight) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateTotalWeight.acquire();
    int _argIndex = 1;
    _stmt.bindDouble(_argIndex, weight);
    _argIndex = 2;
    _stmt.bindLong(_argIndex, id);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfUpdateTotalWeight.release(_stmt);
    }
  }

  @Override
  public void deleteAll() {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAll.acquire();
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteAll.release(_stmt);
    }
  }

  @Override
  public Order getOrderById(final long orderId) {
    final String _sql = "SELECT * FROM orders WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, orderId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfServerOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "server_order_id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
      final int _cursorIndexOfSubTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "sub_total");
      final int _cursorIndexOfDeliveryCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "delivery_charge");
      final int _cursorIndexOfPackagingCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "packaging_charge");
      final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "total_amount");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final Order _result;
      if (_cursor.moveToFirst()) {
        _result = new Order();
        _result.id = _cursor.getLong(_cursorIndexOfId);
        _result.serverOrderId = _cursor.getLong(_cursorIndexOfServerOrderId);
        _result.userId = _cursor.getInt(_cursorIndexOfUserId);
        _result.subTotal = _cursor.getDouble(_cursorIndexOfSubTotal);
        _result.deliveryCharge = _cursor.getDouble(_cursorIndexOfDeliveryCharge);
        _result.packagingCharge = _cursor.getDouble(_cursorIndexOfPackagingCharge);
        _result.totalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
        _result.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
          _result.paymentMethod = null;
        } else {
          _result.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _result.status = null;
        } else {
          _result.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _result.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _result.synced = _cursor.getInt(_cursorIndexOfSynced);
      } else {
        _result = null;
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Order> getOrdersByUserId(final int userId) {
    final String _sql = "    SELECT * FROM orders\n"
            + "    WHERE user_id = ?\n"
            + "    ORDER BY created_at DESC\n";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfServerOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "server_order_id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
      final int _cursorIndexOfSubTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "sub_total");
      final int _cursorIndexOfDeliveryCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "delivery_charge");
      final int _cursorIndexOfPackagingCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "packaging_charge");
      final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "total_amount");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<Order> _result = new ArrayList<Order>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Order _item;
        _item = new Order();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.serverOrderId = _cursor.getLong(_cursorIndexOfServerOrderId);
        _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        _item.subTotal = _cursor.getDouble(_cursorIndexOfSubTotal);
        _item.deliveryCharge = _cursor.getDouble(_cursorIndexOfDeliveryCharge);
        _item.packagingCharge = _cursor.getDouble(_cursorIndexOfPackagingCharge);
        _item.totalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
        _item.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
          _item.paymentMethod = null;
        } else {
          _item.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.synced = _cursor.getInt(_cursorIndexOfSynced);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Order> getUnsyncedOrdersForUser(final int userId) {
    final String _sql = "    SELECT * FROM orders\n"
            + "    WHERE synced = 0 AND user_id = ?\n"
            + "    ORDER BY created_at ASC\n";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfServerOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "server_order_id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
      final int _cursorIndexOfSubTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "sub_total");
      final int _cursorIndexOfDeliveryCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "delivery_charge");
      final int _cursorIndexOfPackagingCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "packaging_charge");
      final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "total_amount");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<Order> _result = new ArrayList<Order>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Order _item;
        _item = new Order();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.serverOrderId = _cursor.getLong(_cursorIndexOfServerOrderId);
        _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        _item.subTotal = _cursor.getDouble(_cursorIndexOfSubTotal);
        _item.deliveryCharge = _cursor.getDouble(_cursorIndexOfDeliveryCharge);
        _item.packagingCharge = _cursor.getDouble(_cursorIndexOfPackagingCharge);
        _item.totalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
        _item.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
          _item.paymentMethod = null;
        } else {
          _item.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.synced = _cursor.getInt(_cursorIndexOfSynced);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Order> getOrdersByDateRange(final int userId, final long from, final long to) {
    final String _sql = "    SELECT * FROM orders\n"
            + "    WHERE user_id = ?\n"
            + "    AND created_at BETWEEN ? AND ?\n"
            + "    ORDER BY created_at DESC\n";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, userId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, from);
    _argIndex = 3;
    _statement.bindLong(_argIndex, to);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfServerOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "server_order_id");
      final int _cursorIndexOfUserId = CursorUtil.getColumnIndexOrThrow(_cursor, "user_id");
      final int _cursorIndexOfSubTotal = CursorUtil.getColumnIndexOrThrow(_cursor, "sub_total");
      final int _cursorIndexOfDeliveryCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "delivery_charge");
      final int _cursorIndexOfPackagingCharge = CursorUtil.getColumnIndexOrThrow(_cursor, "packaging_charge");
      final int _cursorIndexOfTotalAmount = CursorUtil.getColumnIndexOrThrow(_cursor, "total_amount");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfPaymentMethod = CursorUtil.getColumnIndexOrThrow(_cursor, "payment_method");
      final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
      final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "created_at");
      final int _cursorIndexOfSynced = CursorUtil.getColumnIndexOrThrow(_cursor, "synced");
      final List<Order> _result = new ArrayList<Order>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Order _item;
        _item = new Order();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.serverOrderId = _cursor.getLong(_cursorIndexOfServerOrderId);
        _item.userId = _cursor.getInt(_cursorIndexOfUserId);
        _item.subTotal = _cursor.getDouble(_cursorIndexOfSubTotal);
        _item.deliveryCharge = _cursor.getDouble(_cursorIndexOfDeliveryCharge);
        _item.packagingCharge = _cursor.getDouble(_cursorIndexOfPackagingCharge);
        _item.totalAmount = _cursor.getDouble(_cursorIndexOfTotalAmount);
        _item.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        if (_cursor.isNull(_cursorIndexOfPaymentMethod)) {
          _item.paymentMethod = null;
        } else {
          _item.paymentMethod = _cursor.getString(_cursorIndexOfPaymentMethod);
        }
        if (_cursor.isNull(_cursorIndexOfStatus)) {
          _item.status = null;
        } else {
          _item.status = _cursor.getString(_cursorIndexOfStatus);
        }
        _item.createdAt = _cursor.getLong(_cursorIndexOfCreatedAt);
        _item.synced = _cursor.getInt(_cursorIndexOfSynced);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
