package com.is2205.texteditor.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class FileDao_Impl implements FileDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<FileEntity> __insertionAdapterOfFileEntity;

  private final EntityDeletionOrUpdateAdapter<FileEntity> __deletionAdapterOfFileEntity;

  private final EntityDeletionOrUpdateAdapter<FileEntity> __updateAdapterOfFileEntity;

  private final SharedSQLiteStatement __preparedStmtOfSetReadOnly;

  private final SharedSQLiteStatement __preparedStmtOfUpdateContent;

  public FileDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfFileEntity = new EntityInsertionAdapter<FileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `files` (`id`,`displayName`,`uriString`,`encoding`,`isReadOnly`,`lastOpenedAt`,`baseContent`,`currentContent`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDisplayName());
        statement.bindString(3, entity.getUriString());
        statement.bindString(4, entity.getEncoding());
        final int _tmp = entity.isReadOnly() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getLastOpenedAt());
        statement.bindString(7, entity.getBaseContent());
        statement.bindString(8, entity.getCurrentContent());
      }
    };
    this.__deletionAdapterOfFileEntity = new EntityDeletionOrUpdateAdapter<FileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `files` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FileEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfFileEntity = new EntityDeletionOrUpdateAdapter<FileEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `files` SET `id` = ?,`displayName` = ?,`uriString` = ?,`encoding` = ?,`isReadOnly` = ?,`lastOpenedAt` = ?,`baseContent` = ?,`currentContent` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final FileEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getDisplayName());
        statement.bindString(3, entity.getUriString());
        statement.bindString(4, entity.getEncoding());
        final int _tmp = entity.isReadOnly() ? 1 : 0;
        statement.bindLong(5, _tmp);
        statement.bindLong(6, entity.getLastOpenedAt());
        statement.bindString(7, entity.getBaseContent());
        statement.bindString(8, entity.getCurrentContent());
        statement.bindLong(9, entity.getId());
      }
    };
    this.__preparedStmtOfSetReadOnly = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE files SET isReadOnly = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateContent = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE files SET currentContent = ?, lastOpenedAt = ? WHERE id = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final FileEntity file, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfFileEntity.insertAndReturnId(file);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final FileEntity file, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfFileEntity.handle(file);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final FileEntity file, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfFileEntity.handle(file);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object setReadOnly(final long id, final boolean readOnly,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfSetReadOnly.acquire();
        int _argIndex = 1;
        final int _tmp = readOnly ? 1 : 0;
        _stmt.bindLong(_argIndex, _tmp);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfSetReadOnly.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateContent(final long id, final String content, final long time,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateContent.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, content);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, time);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, id);
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfUpdateContent.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getRecentFiles(final Continuation<? super List<FileEntity>> $completion) {
    final String _sql = "SELECT * FROM files ORDER BY lastOpenedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<FileEntity>>() {
      @Override
      @NonNull
      public List<FileEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfUriString = CursorUtil.getColumnIndexOrThrow(_cursor, "uriString");
          final int _cursorIndexOfEncoding = CursorUtil.getColumnIndexOrThrow(_cursor, "encoding");
          final int _cursorIndexOfIsReadOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isReadOnly");
          final int _cursorIndexOfLastOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastOpenedAt");
          final int _cursorIndexOfBaseContent = CursorUtil.getColumnIndexOrThrow(_cursor, "baseContent");
          final int _cursorIndexOfCurrentContent = CursorUtil.getColumnIndexOrThrow(_cursor, "currentContent");
          final List<FileEntity> _result = new ArrayList<FileEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final FileEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final String _tmpUriString;
            _tmpUriString = _cursor.getString(_cursorIndexOfUriString);
            final String _tmpEncoding;
            _tmpEncoding = _cursor.getString(_cursorIndexOfEncoding);
            final boolean _tmpIsReadOnly;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsReadOnly);
            _tmpIsReadOnly = _tmp != 0;
            final long _tmpLastOpenedAt;
            _tmpLastOpenedAt = _cursor.getLong(_cursorIndexOfLastOpenedAt);
            final String _tmpBaseContent;
            _tmpBaseContent = _cursor.getString(_cursorIndexOfBaseContent);
            final String _tmpCurrentContent;
            _tmpCurrentContent = _cursor.getString(_cursorIndexOfCurrentContent);
            _item = new FileEntity(_tmpId,_tmpDisplayName,_tmpUriString,_tmpEncoding,_tmpIsReadOnly,_tmpLastOpenedAt,_tmpBaseContent,_tmpCurrentContent);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getFileById(final long id, final Continuation<? super FileEntity> $completion) {
    final String _sql = "SELECT * FROM files WHERE id = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<FileEntity>() {
      @Override
      @Nullable
      public FileEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfDisplayName = CursorUtil.getColumnIndexOrThrow(_cursor, "displayName");
          final int _cursorIndexOfUriString = CursorUtil.getColumnIndexOrThrow(_cursor, "uriString");
          final int _cursorIndexOfEncoding = CursorUtil.getColumnIndexOrThrow(_cursor, "encoding");
          final int _cursorIndexOfIsReadOnly = CursorUtil.getColumnIndexOrThrow(_cursor, "isReadOnly");
          final int _cursorIndexOfLastOpenedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "lastOpenedAt");
          final int _cursorIndexOfBaseContent = CursorUtil.getColumnIndexOrThrow(_cursor, "baseContent");
          final int _cursorIndexOfCurrentContent = CursorUtil.getColumnIndexOrThrow(_cursor, "currentContent");
          final FileEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpDisplayName;
            _tmpDisplayName = _cursor.getString(_cursorIndexOfDisplayName);
            final String _tmpUriString;
            _tmpUriString = _cursor.getString(_cursorIndexOfUriString);
            final String _tmpEncoding;
            _tmpEncoding = _cursor.getString(_cursorIndexOfEncoding);
            final boolean _tmpIsReadOnly;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsReadOnly);
            _tmpIsReadOnly = _tmp != 0;
            final long _tmpLastOpenedAt;
            _tmpLastOpenedAt = _cursor.getLong(_cursorIndexOfLastOpenedAt);
            final String _tmpBaseContent;
            _tmpBaseContent = _cursor.getString(_cursorIndexOfBaseContent);
            final String _tmpCurrentContent;
            _tmpCurrentContent = _cursor.getString(_cursorIndexOfCurrentContent);
            _result = new FileEntity(_tmpId,_tmpDisplayName,_tmpUriString,_tmpEncoding,_tmpIsReadOnly,_tmpLastOpenedAt,_tmpBaseContent,_tmpCurrentContent);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
