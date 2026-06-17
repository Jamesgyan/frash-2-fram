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
import com.example.client_app_20.models.Product;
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
public final class ProductDao_Impl implements ProductDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<Product> __insertionAdapterOfProduct;

  private final EntityDeletionOrUpdateAdapter<Product> __updateAdapterOfProduct;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAll;

  public ProductDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfProduct = new EntityInsertionAdapter<Product>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `products` (`id`,`name`,`description`,`price_per_kg`,`min_quantity`,`image_url`,`about`,`benefits`,`storage`,`is_available`) VALUES (?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Product entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.description == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.description);
        }
        statement.bindDouble(4, entity.pricePerKg);
        statement.bindLong(5, entity.minQuantity);
        if (entity.imageUrl == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.imageUrl);
        }
        if (entity.about == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.about);
        }
        if (entity.benefits == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.benefits);
        }
        if (entity.storage == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.storage);
        }
        final int _tmp = entity.isAvailable ? 1 : 0;
        statement.bindLong(10, _tmp);
      }
    };
    this.__updateAdapterOfProduct = new EntityDeletionOrUpdateAdapter<Product>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `products` SET `id` = ?,`name` = ?,`description` = ?,`price_per_kg` = ?,`min_quantity` = ?,`image_url` = ?,`about` = ?,`benefits` = ?,`storage` = ?,`is_available` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement, final Product entity) {
        statement.bindLong(1, entity.id);
        if (entity.name == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.name);
        }
        if (entity.description == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.description);
        }
        statement.bindDouble(4, entity.pricePerKg);
        statement.bindLong(5, entity.minQuantity);
        if (entity.imageUrl == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.imageUrl);
        }
        if (entity.about == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.about);
        }
        if (entity.benefits == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.benefits);
        }
        if (entity.storage == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.storage);
        }
        final int _tmp = entity.isAvailable ? 1 : 0;
        statement.bindLong(10, _tmp);
        statement.bindLong(11, entity.id);
      }
    };
    this.__preparedStmtOfDeleteAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM products";
        return _query;
      }
    };
  }

  @Override
  public void insert(final Product product) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfProduct.insert(product);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void insertAll(final List<Product> products) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __insertionAdapterOfProduct.insert(products);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
    }
  }

  @Override
  public void update(final Product product) {
    __db.assertNotSuspendingTransaction();
    __db.beginTransaction();
    try {
      __updateAdapterOfProduct.handle(product);
      __db.setTransactionSuccessful();
    } finally {
      __db.endTransaction();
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
  public List<Product> getAllProducts() {
    final String _sql = "SELECT * FROM products ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfPricePerKg = CursorUtil.getColumnIndexOrThrow(_cursor, "price_per_kg");
      final int _cursorIndexOfMinQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "min_quantity");
      final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "image_url");
      final int _cursorIndexOfAbout = CursorUtil.getColumnIndexOrThrow(_cursor, "about");
      final int _cursorIndexOfBenefits = CursorUtil.getColumnIndexOrThrow(_cursor, "benefits");
      final int _cursorIndexOfStorage = CursorUtil.getColumnIndexOrThrow(_cursor, "storage");
      final int _cursorIndexOfIsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "is_available");
      final List<Product> _result = new ArrayList<Product>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Product _item;
        _item = new Product();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _item.description = null;
        } else {
          _item.description = _cursor.getString(_cursorIndexOfDescription);
        }
        _item.pricePerKg = _cursor.getDouble(_cursorIndexOfPricePerKg);
        _item.minQuantity = _cursor.getInt(_cursorIndexOfMinQuantity);
        if (_cursor.isNull(_cursorIndexOfImageUrl)) {
          _item.imageUrl = null;
        } else {
          _item.imageUrl = _cursor.getString(_cursorIndexOfImageUrl);
        }
        if (_cursor.isNull(_cursorIndexOfAbout)) {
          _item.about = null;
        } else {
          _item.about = _cursor.getString(_cursorIndexOfAbout);
        }
        if (_cursor.isNull(_cursorIndexOfBenefits)) {
          _item.benefits = null;
        } else {
          _item.benefits = _cursor.getString(_cursorIndexOfBenefits);
        }
        if (_cursor.isNull(_cursorIndexOfStorage)) {
          _item.storage = null;
        } else {
          _item.storage = _cursor.getString(_cursorIndexOfStorage);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsAvailable);
        _item.isAvailable = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public List<Product> getAllAvailableProducts() {
    final String _sql = "SELECT * FROM products WHERE is_available = 1 ORDER BY id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfPricePerKg = CursorUtil.getColumnIndexOrThrow(_cursor, "price_per_kg");
      final int _cursorIndexOfMinQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "min_quantity");
      final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "image_url");
      final int _cursorIndexOfAbout = CursorUtil.getColumnIndexOrThrow(_cursor, "about");
      final int _cursorIndexOfBenefits = CursorUtil.getColumnIndexOrThrow(_cursor, "benefits");
      final int _cursorIndexOfStorage = CursorUtil.getColumnIndexOrThrow(_cursor, "storage");
      final int _cursorIndexOfIsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "is_available");
      final List<Product> _result = new ArrayList<Product>(_cursor.getCount());
      while (_cursor.moveToNext()) {
        final Product _item;
        _item = new Product();
        _item.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _item.name = null;
        } else {
          _item.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _item.description = null;
        } else {
          _item.description = _cursor.getString(_cursorIndexOfDescription);
        }
        _item.pricePerKg = _cursor.getDouble(_cursorIndexOfPricePerKg);
        _item.minQuantity = _cursor.getInt(_cursorIndexOfMinQuantity);
        if (_cursor.isNull(_cursorIndexOfImageUrl)) {
          _item.imageUrl = null;
        } else {
          _item.imageUrl = _cursor.getString(_cursorIndexOfImageUrl);
        }
        if (_cursor.isNull(_cursorIndexOfAbout)) {
          _item.about = null;
        } else {
          _item.about = _cursor.getString(_cursorIndexOfAbout);
        }
        if (_cursor.isNull(_cursorIndexOfBenefits)) {
          _item.benefits = null;
        } else {
          _item.benefits = _cursor.getString(_cursorIndexOfBenefits);
        }
        if (_cursor.isNull(_cursorIndexOfStorage)) {
          _item.storage = null;
        } else {
          _item.storage = _cursor.getString(_cursorIndexOfStorage);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsAvailable);
        _item.isAvailable = _tmp != 0;
        _result.add(_item);
      }
      return _result;
    } finally {
      _cursor.close();
      _statement.release();
    }
  }

  @Override
  public Product getProductById(final int id) {
    final String _sql = "SELECT * FROM products WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
      final int _cursorIndexOfName = CursorUtil.getColumnIndexOrThrow(_cursor, "name");
      final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
      final int _cursorIndexOfPricePerKg = CursorUtil.getColumnIndexOrThrow(_cursor, "price_per_kg");
      final int _cursorIndexOfMinQuantity = CursorUtil.getColumnIndexOrThrow(_cursor, "min_quantity");
      final int _cursorIndexOfImageUrl = CursorUtil.getColumnIndexOrThrow(_cursor, "image_url");
      final int _cursorIndexOfAbout = CursorUtil.getColumnIndexOrThrow(_cursor, "about");
      final int _cursorIndexOfBenefits = CursorUtil.getColumnIndexOrThrow(_cursor, "benefits");
      final int _cursorIndexOfStorage = CursorUtil.getColumnIndexOrThrow(_cursor, "storage");
      final int _cursorIndexOfIsAvailable = CursorUtil.getColumnIndexOrThrow(_cursor, "is_available");
      final Product _result;
      if (_cursor.moveToFirst()) {
        _result = new Product();
        _result.id = _cursor.getInt(_cursorIndexOfId);
        if (_cursor.isNull(_cursorIndexOfName)) {
          _result.name = null;
        } else {
          _result.name = _cursor.getString(_cursorIndexOfName);
        }
        if (_cursor.isNull(_cursorIndexOfDescription)) {
          _result.description = null;
        } else {
          _result.description = _cursor.getString(_cursorIndexOfDescription);
        }
        _result.pricePerKg = _cursor.getDouble(_cursorIndexOfPricePerKg);
        _result.minQuantity = _cursor.getInt(_cursorIndexOfMinQuantity);
        if (_cursor.isNull(_cursorIndexOfImageUrl)) {
          _result.imageUrl = null;
        } else {
          _result.imageUrl = _cursor.getString(_cursorIndexOfImageUrl);
        }
        if (_cursor.isNull(_cursorIndexOfAbout)) {
          _result.about = null;
        } else {
          _result.about = _cursor.getString(_cursorIndexOfAbout);
        }
        if (_cursor.isNull(_cursorIndexOfBenefits)) {
          _result.benefits = null;
        } else {
          _result.benefits = _cursor.getString(_cursorIndexOfBenefits);
        }
        if (_cursor.isNull(_cursorIndexOfStorage)) {
          _result.storage = null;
        } else {
          _result.storage = _cursor.getString(_cursorIndexOfStorage);
        }
        final int _tmp;
        _tmp = _cursor.getInt(_cursorIndexOfIsAvailable);
        _result.isAvailable = _tmp != 0;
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
  public int getCount() {
    final String _sql = "SELECT COUNT(*) FROM products";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    __db.assertNotSuspendingTransaction();
    final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
    try {
      final int _result;
      if (_cursor.moveToFirst()) {
        _result = _cursor.getInt(0);
      } else {
        _result = 0;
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
