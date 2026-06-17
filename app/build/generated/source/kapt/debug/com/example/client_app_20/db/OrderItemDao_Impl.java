package com.example.client_app_20.db;

import android.database.Cursor;
import androidx.annotation.NonNull;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.example.client_app_20.models.OrderItem;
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
public final class OrderItemDao_Impl implements OrderItemDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<OrderItem> __insertionAdapterOfOrderItem;

  private final SharedSQLiteStatement __preparedStmtOfDeleteItemsByOrderId;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public OrderItemDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfOrderItem = new EntityInsertionAdapter<OrderItem>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `order_items` (`id`,`order_id`,`product_id`,`product_name`,`quantity`,`kg_per_box`,`price_per_kg`,`total_weight`,`total_price`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final OrderItem entity) {
        statement.bindLong(1, entity.id);
        statement.bindLong(2, entity.orderId);
        statement.bindLong(3, entity.productId);
        if (entity.productName == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.productName);
        }
        statement.bindLong(5, entity.quantity);
        statement.bindLong(6, entity.kgPerBox);
        statement.bindDouble(7, entity.pricePerKg);
        statement.bindDouble(8, entity.totalWeight);
        statement.bindDouble(9, entity.totalPrice);
      }
    };
    this.__preparedStmtOfDeleteItemsByOrderId = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM order_items WHERE order_id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM order_items";
        return _query;
      }
    };
  }

  @Override
  public void insert(final OrderItem item) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfOrderItem.insert(item);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<OrderItem> items) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfOrderItem.insert(items);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void deleteItemsByOrderId(final long orderId) {
    __db.assertNotSuspendingTransaction();
    final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteItemsByOrderId.acquire();
    int _argIndex = 1;
    _stmt.bindLong(_argIndex, orderId);
    try {
      __db.beginTransaction();
      try {
        _stmt.executeUpdateDelete();
        __db.setTransactionSuccessful();
      } finally {
        __db.endTransaction();
      }
    } finally {
      __preparedStmtOfDeleteItemsByOrderId.release(_stmt);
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
  public List<OrderItem> getOrderItemsByOrderId(final long orderId) {
    final String _sql = "    SELECT * FROM order_items\n"
            + "    WHERE order_id = ?\n"
            + "    ORDER BY id ASC\n";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, orderId);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "order_id");
      final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "product_id");
      final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "product_name");
      final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
      final int _cursorIndexOfKgPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "kg_per_box");
      final int _cursorIndexOfPricePerKg = CursorUtil.getColumnIndexOrThrow(_cursor, "price_per_kg");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfTotalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "total_price");
      final List<OrderItem> _result = new ArrayList<OrderItem>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final OrderItem _item;
        _item = new OrderItem();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.orderId = _cursor.getLong(_cursorIndexOfOrderId);
        _item.productId = _cursor.getInt(_cursorIndexOfProductId);
        if (_cursor.isNull(_cursorIndexOfProductName)) {
          _item.productName = null;
        } else {
          _item.productName = _cursor.getString(_cursorIndexOfProductName);
        }
        _item.quantity = _cursor.getInt(_cursorIndexOfQuantity);
        _item.kgPerBox = _cursor.getInt(_cursorIndexOfKgPerBox);
        _item.pricePerKg = _cursor.getDouble(_cursorIndexOfPricePerKg);
        _item.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        _item.totalPrice = _cursor.getDouble(_cursorIndexOfTotalPrice);
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<OrderItem> getAllItems() {
    final String _sql = "SELECT * FROM order_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfOrderId = CursorUtil.getColumnIndexOrThrow(_cursor, "order_id");
      final int _cursorIndexOfProductId = CursorUtil.getColumnIndexOrThrow(_cursor, "product_id");
      final int _cursorIndexOfProductName = CursorUtil.getColumnIndexOrThrow(_cursor, "product_name");
      final int _cursorIndexOfQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "quantity");
      final int _cursorIndexOfKgPerBox = CursorUtil.getColumnIndexOrThrow(_cursor, "kg_per_box");
      final int _cursorIndexOfPricePerKg = CursorUtil.getColumnIndexOrThrow(_cursor, "price_per_kg");
      final int _cursorIndexOfTotalWeight = CursorUtil.getColumnIndexOrThrow(_cursor, "total_weight");
      final int _cursorIndexOfTotalPrice = CursorUtil.getColumnIndexOrThrow(_cursor, "total_price");
      final List<OrderItem> _result = new ArrayList<OrderItem>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final OrderItem _item;
        _item = new OrderItem();
        _item.id = _cursor.getLong(_cursorIndexOfId);
        _item.orderId = _cursor.getLong(_cursorIndexOfOrderId);
        _item.productId = _cursor.getInt(_cursorIndexOfProductId);
        if (_cursor.isNull(_cursorIndexOfProductName)) {
          _item.productName = null;
        } else {
          _item.productName = _cursor.getString(_cursorIndexOfProductName);
        }
        _item.quantity = _cursor.getInt(_cursorIndexOfQuantity);
        _item.kgPerBox = _cursor.getInt(_cursorIndexOfKgPerBox);
        _item.pricePerKg = _cursor.getDouble(_cursorIndexOfPricePerKg);
        _item.totalWeight = _cursor.getDouble(_cursorIndexOfTotalWeight);
        _item.totalPrice = _cursor.getDouble(_cursorIndexOfTotalPrice);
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
