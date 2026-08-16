package com.is2205.texteditor.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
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
public final class VersionDao_Impl implements VersionDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<VersionEntity> __insertionAdapterOfVersionEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAllForFile;

  public VersionDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfVersionEntity = new EntityInsertionAdapter<VersionEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR ABORT INTO `versions` (`id`,`fileId`,`versionNumber`,`label`,`patchText`,`isCheckpoint`,`checkpointContent`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final VersionEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getFileId());
        statement.bindLong(3, entity.getVersionNumber());
        statement.bindString(4, entity.getLabel());
        statement.bindString(5, entity.getPatchText());
        final int _tmp = entity.isCheckpoint() ? 1 : 0;
        statement.bindLong(6, _tmp);
        if (entity.getCheckpointContent() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getCheckpointContent());
        }
        statement.bindLong(8, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfDeleteAllForFile = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM versions WHERE fileId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insert(final VersionEntity version, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfVersionEntity.insertAndReturnId(version);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAllForFile(final long fileId, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAllForFile.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, fileId);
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
          __preparedStmtOfDeleteAllForFile.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getVersionsForFile(final long fileId,
      final Continuation<? super List<VersionEntity>> $completion) {
    final String _sql = "SELECT * FROM versions WHERE fileId = ? ORDER BY versionNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fileId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VersionEntity>>() {
      @Override
      @NonNull
      public List<VersionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFileId = CursorUtil.getColumnIndexOrThrow(_cursor, "fileId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPatchText = CursorUtil.getColumnIndexOrThrow(_cursor, "patchText");
          final int _cursorIndexOfIsCheckpoint = CursorUtil.getColumnIndexOrThrow(_cursor, "isCheckpoint");
          final int _cursorIndexOfCheckpointContent = CursorUtil.getColumnIndexOrThrow(_cursor, "checkpointContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<VersionEntity> _result = new ArrayList<VersionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VersionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpFileId;
            _tmpFileId = _cursor.getLong(_cursorIndexOfFileId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final String _tmpPatchText;
            _tmpPatchText = _cursor.getString(_cursorIndexOfPatchText);
            final boolean _tmpIsCheckpoint;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCheckpoint);
            _tmpIsCheckpoint = _tmp != 0;
            final String _tmpCheckpointContent;
            if (_cursor.isNull(_cursorIndexOfCheckpointContent)) {
              _tmpCheckpointContent = null;
            } else {
              _tmpCheckpointContent = _cursor.getString(_cursorIndexOfCheckpointContent);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new VersionEntity(_tmpId,_tmpFileId,_tmpVersionNumber,_tmpLabel,_tmpPatchText,_tmpIsCheckpoint,_tmpCheckpointContent,_tmpCreatedAt);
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
  public Object getLatestVersion(final long fileId,
      final Continuation<? super VersionEntity> $completion) {
    final String _sql = "SELECT * FROM versions WHERE fileId = ? ORDER BY versionNumber DESC LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fileId);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<VersionEntity>() {
      @Override
      @Nullable
      public VersionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFileId = CursorUtil.getColumnIndexOrThrow(_cursor, "fileId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPatchText = CursorUtil.getColumnIndexOrThrow(_cursor, "patchText");
          final int _cursorIndexOfIsCheckpoint = CursorUtil.getColumnIndexOrThrow(_cursor, "isCheckpoint");
          final int _cursorIndexOfCheckpointContent = CursorUtil.getColumnIndexOrThrow(_cursor, "checkpointContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final VersionEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpFileId;
            _tmpFileId = _cursor.getLong(_cursorIndexOfFileId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final String _tmpPatchText;
            _tmpPatchText = _cursor.getString(_cursorIndexOfPatchText);
            final boolean _tmpIsCheckpoint;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCheckpoint);
            _tmpIsCheckpoint = _tmp != 0;
            final String _tmpCheckpointContent;
            if (_cursor.isNull(_cursorIndexOfCheckpointContent)) {
              _tmpCheckpointContent = null;
            } else {
              _tmpCheckpointContent = _cursor.getString(_cursorIndexOfCheckpointContent);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new VersionEntity(_tmpId,_tmpFileId,_tmpVersionNumber,_tmpLabel,_tmpPatchText,_tmpIsCheckpoint,_tmpCheckpointContent,_tmpCreatedAt);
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

  @Override
  public Object getNearestCheckpoint(final long fileId, final int upToVersion,
      final Continuation<? super VersionEntity> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM versions \n"
            + "        WHERE fileId = ? AND isCheckpoint = 1 AND versionNumber <= ?\n"
            + "        ORDER BY versionNumber DESC LIMIT 1\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fileId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, upToVersion);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<VersionEntity>() {
      @Override
      @Nullable
      public VersionEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFileId = CursorUtil.getColumnIndexOrThrow(_cursor, "fileId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPatchText = CursorUtil.getColumnIndexOrThrow(_cursor, "patchText");
          final int _cursorIndexOfIsCheckpoint = CursorUtil.getColumnIndexOrThrow(_cursor, "isCheckpoint");
          final int _cursorIndexOfCheckpointContent = CursorUtil.getColumnIndexOrThrow(_cursor, "checkpointContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final VersionEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpFileId;
            _tmpFileId = _cursor.getLong(_cursorIndexOfFileId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final String _tmpPatchText;
            _tmpPatchText = _cursor.getString(_cursorIndexOfPatchText);
            final boolean _tmpIsCheckpoint;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCheckpoint);
            _tmpIsCheckpoint = _tmp != 0;
            final String _tmpCheckpointContent;
            if (_cursor.isNull(_cursorIndexOfCheckpointContent)) {
              _tmpCheckpointContent = null;
            } else {
              _tmpCheckpointContent = _cursor.getString(_cursorIndexOfCheckpointContent);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _result = new VersionEntity(_tmpId,_tmpFileId,_tmpVersionNumber,_tmpLabel,_tmpPatchText,_tmpIsCheckpoint,_tmpCheckpointContent,_tmpCreatedAt);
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

  @Override
  public Object getPatchesBetween(final long fileId, final int fromVersion, final int toVersion,
      final Continuation<? super List<VersionEntity>> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM versions \n"
            + "        WHERE fileId = ? AND versionNumber > ? AND versionNumber <= ? \n"
            + "        ORDER BY versionNumber ASC\n"
            + "    ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 3);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, fileId);
    _argIndex = 2;
    _statement.bindLong(_argIndex, fromVersion);
    _argIndex = 3;
    _statement.bindLong(_argIndex, toVersion);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<VersionEntity>>() {
      @Override
      @NonNull
      public List<VersionEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfFileId = CursorUtil.getColumnIndexOrThrow(_cursor, "fileId");
          final int _cursorIndexOfVersionNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "versionNumber");
          final int _cursorIndexOfLabel = CursorUtil.getColumnIndexOrThrow(_cursor, "label");
          final int _cursorIndexOfPatchText = CursorUtil.getColumnIndexOrThrow(_cursor, "patchText");
          final int _cursorIndexOfIsCheckpoint = CursorUtil.getColumnIndexOrThrow(_cursor, "isCheckpoint");
          final int _cursorIndexOfCheckpointContent = CursorUtil.getColumnIndexOrThrow(_cursor, "checkpointContent");
          final int _cursorIndexOfCreatedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "createdAt");
          final List<VersionEntity> _result = new ArrayList<VersionEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final VersionEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final long _tmpFileId;
            _tmpFileId = _cursor.getLong(_cursorIndexOfFileId);
            final int _tmpVersionNumber;
            _tmpVersionNumber = _cursor.getInt(_cursorIndexOfVersionNumber);
            final String _tmpLabel;
            _tmpLabel = _cursor.getString(_cursorIndexOfLabel);
            final String _tmpPatchText;
            _tmpPatchText = _cursor.getString(_cursorIndexOfPatchText);
            final boolean _tmpIsCheckpoint;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsCheckpoint);
            _tmpIsCheckpoint = _tmp != 0;
            final String _tmpCheckpointContent;
            if (_cursor.isNull(_cursorIndexOfCheckpointContent)) {
              _tmpCheckpointContent = null;
            } else {
              _tmpCheckpointContent = _cursor.getString(_cursorIndexOfCheckpointContent);
            }
            final long _tmpCreatedAt;
            _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
            _item = new VersionEntity(_tmpId,_tmpFileId,_tmpVersionNumber,_tmpLabel,_tmpPatchText,_tmpIsCheckpoint,_tmpCheckpointContent,_tmpCreatedAt);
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

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
