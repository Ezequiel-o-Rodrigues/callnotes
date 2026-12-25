package com.callnotes.data;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.collection.LongSparseArray;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.room.util.RelationUtil;
import androidx.room.util.StringUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.StringBuilder;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CallDao_Impl implements CallDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<CallRecordEntity> __insertionAdapterOfCallRecordEntity;

  private final EntityInsertionAdapter<DemandEntity> __insertionAdapterOfDemandEntity;

  private final SharedSQLiteStatement __preparedStmtOfUpdateFileMetadata;

  private final SharedSQLiteStatement __preparedStmtOfUpdateProcessing;

  private final SharedSQLiteStatement __preparedStmtOfMarkFailed;

  private final SharedSQLiteStatement __preparedStmtOfDeleteDemandForCall;

  private final SharedSQLiteStatement __preparedStmtOfUpdateContentHash;

  private final SharedSQLiteStatement __preparedStmtOfUpdatePhoneNumber;

  private final SharedSQLiteStatement __preparedStmtOfUpdateDemandPhoneNumber;

  public CallDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfCallRecordEntity = new EntityInsertionAdapter<CallRecordEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR IGNORE INTO `call_records` (`id`,`sourceUri`,`fileName`,`fileSize`,`modifiedAt`,`recordedAt`,`contentHash`,`durationMs`,`phoneNumber`,`status`,`transcript`,`errorMessage`,`processedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final CallRecordEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindString(2, entity.getSourceUri());
        statement.bindString(3, entity.getFileName());
        statement.bindLong(4, entity.getFileSize());
        statement.bindLong(5, entity.getModifiedAt());
        statement.bindLong(6, entity.getRecordedAt());
        if (entity.getContentHash() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getContentHash());
        }
        if (entity.getDurationMs() == null) {
          statement.bindNull(8);
        } else {
          statement.bindLong(8, entity.getDurationMs());
        }
        if (entity.getPhoneNumber() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getPhoneNumber());
        }
        statement.bindString(10, entity.getStatus());
        if (entity.getTranscript() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getTranscript());
        }
        if (entity.getErrorMessage() == null) {
          statement.bindNull(12);
        } else {
          statement.bindString(12, entity.getErrorMessage());
        }
        if (entity.getProcessedAt() == null) {
          statement.bindNull(13);
        } else {
          statement.bindLong(13, entity.getProcessedAt());
        }
      }
    };
    this.__insertionAdapterOfDemandEntity = new EntityInsertionAdapter<DemandEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `demands` (`id`,`callRecordId`,`scheduled`,`discarded`,`customerName`,`phoneNumber`,`serviceDate`,`serviceTime`,`demand`,`summary`,`discardReason`,`createdAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final DemandEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getCallRecordId());
        final int _tmp = entity.getScheduled() ? 1 : 0;
        statement.bindLong(3, _tmp);
        final int _tmp_1 = entity.getDiscarded() ? 1 : 0;
        statement.bindLong(4, _tmp_1);
        if (entity.getCustomerName() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getCustomerName());
        }
        if (entity.getPhoneNumber() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getPhoneNumber());
        }
        if (entity.getServiceDate() == null) {
          statement.bindNull(7);
        } else {
          statement.bindString(7, entity.getServiceDate());
        }
        if (entity.getServiceTime() == null) {
          statement.bindNull(8);
        } else {
          statement.bindString(8, entity.getServiceTime());
        }
        if (entity.getDemand() == null) {
          statement.bindNull(9);
        } else {
          statement.bindString(9, entity.getDemand());
        }
        if (entity.getSummary() == null) {
          statement.bindNull(10);
        } else {
          statement.bindString(10, entity.getSummary());
        }
        if (entity.getDiscardReason() == null) {
          statement.bindNull(11);
        } else {
          statement.bindString(11, entity.getDiscardReason());
        }
        statement.bindLong(12, entity.getCreatedAt());
      }
    };
    this.__preparedStmtOfUpdateFileMetadata = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE call_records SET\n"
                + "            fileName = ?,\n"
                + "            fileSize = ?,\n"
                + "            modifiedAt = ?,\n"
                + "            recordedAt = ?,\n"
                + "            phoneNumber = ?\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateProcessing = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE call_records SET\n"
                + "            status = ?,\n"
                + "            durationMs = ?,\n"
                + "            transcript = ?,\n"
                + "            errorMessage = ?,\n"
                + "            processedAt = ?\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfMarkFailed = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "\n"
                + "        UPDATE call_records SET\n"
                + "            status = ?,\n"
                + "            errorMessage = ?,\n"
                + "            processedAt = ?\n"
                + "        WHERE id = ?\n"
                + "        ";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteDemandForCall = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM demands WHERE callRecordId = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateContentHash = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE call_records SET contentHash = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdatePhoneNumber = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE call_records SET phoneNumber = ? WHERE id = ?";
        return _query;
      }
    };
    this.__preparedStmtOfUpdateDemandPhoneNumber = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "UPDATE demands SET phoneNumber = ? WHERE callRecordId = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertCall(final CallRecordEntity call,
      final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfCallRecordEntity.insertAndReturnId(call);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object upsertDemand(final DemandEntity demand,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfDemandEntity.insert(demand);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateFileMetadata(final long id, final String fileName, final long fileSize,
      final long modifiedAt, final long recordedAt, final String phoneNumber,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateFileMetadata.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, fileName);
        _argIndex = 2;
        _stmt.bindLong(_argIndex, fileSize);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, modifiedAt);
        _argIndex = 4;
        _stmt.bindLong(_argIndex, recordedAt);
        _argIndex = 5;
        if (phoneNumber == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, phoneNumber);
        }
        _argIndex = 6;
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
          __preparedStmtOfUpdateFileMetadata.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateProcessing(final long id, final String status, final Long durationMs,
      final String transcript, final String errorMessage, final Long processedAt,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateProcessing.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        if (durationMs == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, durationMs);
        }
        _argIndex = 3;
        if (transcript == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, transcript);
        }
        _argIndex = 4;
        if (errorMessage == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, errorMessage);
        }
        _argIndex = 5;
        if (processedAt == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindLong(_argIndex, processedAt);
        }
        _argIndex = 6;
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
          __preparedStmtOfUpdateProcessing.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object markFailed(final long id, final String status, final String errorMessage,
      final long processedAt, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfMarkFailed.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, status);
        _argIndex = 2;
        _stmt.bindString(_argIndex, errorMessage);
        _argIndex = 3;
        _stmt.bindLong(_argIndex, processedAt);
        _argIndex = 4;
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
          __preparedStmtOfMarkFailed.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteDemandForCall(final long callRecordId,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteDemandForCall.acquire();
        int _argIndex = 1;
        _stmt.bindLong(_argIndex, callRecordId);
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
          __preparedStmtOfDeleteDemandForCall.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateContentHash(final long id, final String contentHash,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateContentHash.acquire();
        int _argIndex = 1;
        _stmt.bindString(_argIndex, contentHash);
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
          __preparedStmtOfUpdateContentHash.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updatePhoneNumber(final long id, final String phoneNumber,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdatePhoneNumber.acquire();
        int _argIndex = 1;
        if (phoneNumber == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, phoneNumber);
        }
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
          __preparedStmtOfUpdatePhoneNumber.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object updateDemandPhoneNumber(final long callRecordId, final String phoneNumber,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfUpdateDemandPhoneNumber.acquire();
        int _argIndex = 1;
        if (phoneNumber == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, phoneNumber);
        }
        _argIndex = 2;
        _stmt.bindLong(_argIndex, callRecordId);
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
          __preparedStmtOfUpdateDemandPhoneNumber.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object findCallBySource(final String sourceUri,
      final Continuation<? super CallRecordEntity> $completion) {
    final String _sql = "SELECT * FROM call_records WHERE sourceUri = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, sourceUri);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CallRecordEntity>() {
      @Override
      @Nullable
      public CallRecordEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
          final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
          final int _cursorIndexOfRecordedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfPhoneNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "phoneNumber");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTranscript = CursorUtil.getColumnIndexOrThrow(_cursor, "transcript");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
          final CallRecordEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final long _tmpFileSize;
            _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
            final long _tmpModifiedAt;
            _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
            final long _tmpRecordedAt;
            _tmpRecordedAt = _cursor.getLong(_cursorIndexOfRecordedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final Long _tmpDurationMs;
            if (_cursor.isNull(_cursorIndexOfDurationMs)) {
              _tmpDurationMs = null;
            } else {
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            }
            final String _tmpPhoneNumber;
            if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
              _tmpPhoneNumber = null;
            } else {
              _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpTranscript;
            if (_cursor.isNull(_cursorIndexOfTranscript)) {
              _tmpTranscript = null;
            } else {
              _tmpTranscript = _cursor.getString(_cursorIndexOfTranscript);
            }
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            final Long _tmpProcessedAt;
            if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
              _tmpProcessedAt = null;
            } else {
              _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
            }
            _result = new CallRecordEntity(_tmpId,_tmpSourceUri,_tmpFileName,_tmpFileSize,_tmpModifiedAt,_tmpRecordedAt,_tmpContentHash,_tmpDurationMs,_tmpPhoneNumber,_tmpStatus,_tmpTranscript,_tmpErrorMessage,_tmpProcessedAt);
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
  public Object findCompletedByHash(final String contentHash,
      final Continuation<? super CallRecordEntity> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM call_records\n"
            + "        WHERE contentHash = ? AND status IN ('COMPLETED', 'DISCARDED')\n"
            + "        LIMIT 1\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, contentHash);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<CallRecordEntity>() {
      @Override
      @Nullable
      public CallRecordEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
          final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
          final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
          final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
          final int _cursorIndexOfRecordedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAt");
          final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
          final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
          final int _cursorIndexOfPhoneNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "phoneNumber");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfTranscript = CursorUtil.getColumnIndexOrThrow(_cursor, "transcript");
          final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
          final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
          final CallRecordEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final String _tmpSourceUri;
            _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
            final String _tmpFileName;
            _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
            final long _tmpFileSize;
            _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
            final long _tmpModifiedAt;
            _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
            final long _tmpRecordedAt;
            _tmpRecordedAt = _cursor.getLong(_cursorIndexOfRecordedAt);
            final String _tmpContentHash;
            if (_cursor.isNull(_cursorIndexOfContentHash)) {
              _tmpContentHash = null;
            } else {
              _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
            }
            final Long _tmpDurationMs;
            if (_cursor.isNull(_cursorIndexOfDurationMs)) {
              _tmpDurationMs = null;
            } else {
              _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
            }
            final String _tmpPhoneNumber;
            if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
              _tmpPhoneNumber = null;
            } else {
              _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
            }
            final String _tmpStatus;
            _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            final String _tmpTranscript;
            if (_cursor.isNull(_cursorIndexOfTranscript)) {
              _tmpTranscript = null;
            } else {
              _tmpTranscript = _cursor.getString(_cursorIndexOfTranscript);
            }
            final String _tmpErrorMessage;
            if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
              _tmpErrorMessage = null;
            } else {
              _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
            }
            final Long _tmpProcessedAt;
            if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
              _tmpProcessedAt = null;
            } else {
              _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
            }
            _result = new CallRecordEntity(_tmpId,_tmpSourceUri,_tmpFileName,_tmpFileSize,_tmpModifiedAt,_tmpRecordedAt,_tmpContentHash,_tmpDurationMs,_tmpPhoneNumber,_tmpStatus,_tmpTranscript,_tmpErrorMessage,_tmpProcessedAt);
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
  public Object getCallsWithDemands(final Continuation<? super List<CallWithDemand>> $completion) {
    final String _sql = "SELECT * FROM call_records ORDER BY recordedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<List<CallWithDemand>>() {
      @Override
      @NonNull
      public List<CallWithDemand> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
            final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
            final int _cursorIndexOfRecordedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAt");
            final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
            final int _cursorIndexOfPhoneNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "phoneNumber");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfTranscript = CursorUtil.getColumnIndexOrThrow(_cursor, "transcript");
            final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
            final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
            final LongSparseArray<DemandEntity> _collectionDemand = new LongSparseArray<DemandEntity>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              _collectionDemand.put(_tmpKey, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipdemandsAscomCallnotesDataDemandEntity(_collectionDemand);
            final List<CallWithDemand> _result = new ArrayList<CallWithDemand>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final CallWithDemand _item;
              final CallRecordEntity _tmpCall;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpSourceUri;
              _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final long _tmpModifiedAt;
              _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
              final long _tmpRecordedAt;
              _tmpRecordedAt = _cursor.getLong(_cursorIndexOfRecordedAt);
              final String _tmpContentHash;
              if (_cursor.isNull(_cursorIndexOfContentHash)) {
                _tmpContentHash = null;
              } else {
                _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
              }
              final Long _tmpDurationMs;
              if (_cursor.isNull(_cursorIndexOfDurationMs)) {
                _tmpDurationMs = null;
              } else {
                _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              }
              final String _tmpPhoneNumber;
              if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
                _tmpPhoneNumber = null;
              } else {
                _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
              }
              final String _tmpStatus;
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
              final String _tmpTranscript;
              if (_cursor.isNull(_cursorIndexOfTranscript)) {
                _tmpTranscript = null;
              } else {
                _tmpTranscript = _cursor.getString(_cursorIndexOfTranscript);
              }
              final String _tmpErrorMessage;
              if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
                _tmpErrorMessage = null;
              } else {
                _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
              }
              final Long _tmpProcessedAt;
              if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
                _tmpProcessedAt = null;
              } else {
                _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
              }
              _tmpCall = new CallRecordEntity(_tmpId,_tmpSourceUri,_tmpFileName,_tmpFileSize,_tmpModifiedAt,_tmpRecordedAt,_tmpContentHash,_tmpDurationMs,_tmpPhoneNumber,_tmpStatus,_tmpTranscript,_tmpErrorMessage,_tmpProcessedAt);
              final DemandEntity _tmpDemand;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpDemand = _collectionDemand.get(_tmpKey_1);
              _item = new CallWithDemand(_tmpCall,_tmpDemand);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<CallWithDemand>> observeCallsWithDemands() {
    final String _sql = "SELECT * FROM call_records ORDER BY recordedAt DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, true, new String[] {"demands",
        "call_records"}, new Callable<List<CallWithDemand>>() {
      @Override
      @NonNull
      public List<CallWithDemand> call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
            final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
            final int _cursorIndexOfRecordedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAt");
            final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
            final int _cursorIndexOfPhoneNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "phoneNumber");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfTranscript = CursorUtil.getColumnIndexOrThrow(_cursor, "transcript");
            final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
            final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
            final LongSparseArray<DemandEntity> _collectionDemand = new LongSparseArray<DemandEntity>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              _collectionDemand.put(_tmpKey, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipdemandsAscomCallnotesDataDemandEntity(_collectionDemand);
            final List<CallWithDemand> _result = new ArrayList<CallWithDemand>(_cursor.getCount());
            while (_cursor.moveToNext()) {
              final CallWithDemand _item;
              final CallRecordEntity _tmpCall;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpSourceUri;
              _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final long _tmpModifiedAt;
              _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
              final long _tmpRecordedAt;
              _tmpRecordedAt = _cursor.getLong(_cursorIndexOfRecordedAt);
              final String _tmpContentHash;
              if (_cursor.isNull(_cursorIndexOfContentHash)) {
                _tmpContentHash = null;
              } else {
                _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
              }
              final Long _tmpDurationMs;
              if (_cursor.isNull(_cursorIndexOfDurationMs)) {
                _tmpDurationMs = null;
              } else {
                _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              }
              final String _tmpPhoneNumber;
              if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
                _tmpPhoneNumber = null;
              } else {
                _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
              }
              final String _tmpStatus;
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
              final String _tmpTranscript;
              if (_cursor.isNull(_cursorIndexOfTranscript)) {
                _tmpTranscript = null;
              } else {
                _tmpTranscript = _cursor.getString(_cursorIndexOfTranscript);
              }
              final String _tmpErrorMessage;
              if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
                _tmpErrorMessage = null;
              } else {
                _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
              }
              final Long _tmpProcessedAt;
              if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
                _tmpProcessedAt = null;
              } else {
                _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
              }
              _tmpCall = new CallRecordEntity(_tmpId,_tmpSourceUri,_tmpFileName,_tmpFileSize,_tmpModifiedAt,_tmpRecordedAt,_tmpContentHash,_tmpDurationMs,_tmpPhoneNumber,_tmpStatus,_tmpTranscript,_tmpErrorMessage,_tmpProcessedAt);
              final DemandEntity _tmpDemand;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpDemand = _collectionDemand.get(_tmpKey_1);
              _item = new CallWithDemand(_tmpCall,_tmpDemand);
              _result.add(_item);
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
          }
        } finally {
          __db.endTransaction();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getCallWithDemand(final long id,
      final Continuation<? super CallWithDemand> $completion) {
    final String _sql = "SELECT * FROM call_records WHERE id = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindLong(_argIndex, id);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, true, _cancellationSignal, new Callable<CallWithDemand>() {
      @Override
      @Nullable
      public CallWithDemand call() throws Exception {
        __db.beginTransaction();
        try {
          final Cursor _cursor = DBUtil.query(__db, _statement, true, null);
          try {
            final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
            final int _cursorIndexOfSourceUri = CursorUtil.getColumnIndexOrThrow(_cursor, "sourceUri");
            final int _cursorIndexOfFileName = CursorUtil.getColumnIndexOrThrow(_cursor, "fileName");
            final int _cursorIndexOfFileSize = CursorUtil.getColumnIndexOrThrow(_cursor, "fileSize");
            final int _cursorIndexOfModifiedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "modifiedAt");
            final int _cursorIndexOfRecordedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "recordedAt");
            final int _cursorIndexOfContentHash = CursorUtil.getColumnIndexOrThrow(_cursor, "contentHash");
            final int _cursorIndexOfDurationMs = CursorUtil.getColumnIndexOrThrow(_cursor, "durationMs");
            final int _cursorIndexOfPhoneNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "phoneNumber");
            final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
            final int _cursorIndexOfTranscript = CursorUtil.getColumnIndexOrThrow(_cursor, "transcript");
            final int _cursorIndexOfErrorMessage = CursorUtil.getColumnIndexOrThrow(_cursor, "errorMessage");
            final int _cursorIndexOfProcessedAt = CursorUtil.getColumnIndexOrThrow(_cursor, "processedAt");
            final LongSparseArray<DemandEntity> _collectionDemand = new LongSparseArray<DemandEntity>();
            while (_cursor.moveToNext()) {
              final long _tmpKey;
              _tmpKey = _cursor.getLong(_cursorIndexOfId);
              _collectionDemand.put(_tmpKey, null);
            }
            _cursor.moveToPosition(-1);
            __fetchRelationshipdemandsAscomCallnotesDataDemandEntity(_collectionDemand);
            final CallWithDemand _result;
            if (_cursor.moveToFirst()) {
              final CallRecordEntity _tmpCall;
              final long _tmpId;
              _tmpId = _cursor.getLong(_cursorIndexOfId);
              final String _tmpSourceUri;
              _tmpSourceUri = _cursor.getString(_cursorIndexOfSourceUri);
              final String _tmpFileName;
              _tmpFileName = _cursor.getString(_cursorIndexOfFileName);
              final long _tmpFileSize;
              _tmpFileSize = _cursor.getLong(_cursorIndexOfFileSize);
              final long _tmpModifiedAt;
              _tmpModifiedAt = _cursor.getLong(_cursorIndexOfModifiedAt);
              final long _tmpRecordedAt;
              _tmpRecordedAt = _cursor.getLong(_cursorIndexOfRecordedAt);
              final String _tmpContentHash;
              if (_cursor.isNull(_cursorIndexOfContentHash)) {
                _tmpContentHash = null;
              } else {
                _tmpContentHash = _cursor.getString(_cursorIndexOfContentHash);
              }
              final Long _tmpDurationMs;
              if (_cursor.isNull(_cursorIndexOfDurationMs)) {
                _tmpDurationMs = null;
              } else {
                _tmpDurationMs = _cursor.getLong(_cursorIndexOfDurationMs);
              }
              final String _tmpPhoneNumber;
              if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
                _tmpPhoneNumber = null;
              } else {
                _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
              }
              final String _tmpStatus;
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
              final String _tmpTranscript;
              if (_cursor.isNull(_cursorIndexOfTranscript)) {
                _tmpTranscript = null;
              } else {
                _tmpTranscript = _cursor.getString(_cursorIndexOfTranscript);
              }
              final String _tmpErrorMessage;
              if (_cursor.isNull(_cursorIndexOfErrorMessage)) {
                _tmpErrorMessage = null;
              } else {
                _tmpErrorMessage = _cursor.getString(_cursorIndexOfErrorMessage);
              }
              final Long _tmpProcessedAt;
              if (_cursor.isNull(_cursorIndexOfProcessedAt)) {
                _tmpProcessedAt = null;
              } else {
                _tmpProcessedAt = _cursor.getLong(_cursorIndexOfProcessedAt);
              }
              _tmpCall = new CallRecordEntity(_tmpId,_tmpSourceUri,_tmpFileName,_tmpFileSize,_tmpModifiedAt,_tmpRecordedAt,_tmpContentHash,_tmpDurationMs,_tmpPhoneNumber,_tmpStatus,_tmpTranscript,_tmpErrorMessage,_tmpProcessedAt);
              final DemandEntity _tmpDemand;
              final long _tmpKey_1;
              _tmpKey_1 = _cursor.getLong(_cursorIndexOfId);
              _tmpDemand = _collectionDemand.get(_tmpKey_1);
              _result = new CallWithDemand(_tmpCall,_tmpDemand);
            } else {
              _result = null;
            }
            __db.setTransactionSuccessful();
            return _result;
          } finally {
            _cursor.close();
            _statement.release();
          }
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }

  private void __fetchRelationshipdemandsAscomCallnotesDataDemandEntity(
      @NonNull final LongSparseArray<DemandEntity> _map) {
    if (_map.isEmpty()) {
      return;
    }
    if (_map.size() > RoomDatabase.MAX_BIND_PARAMETER_CNT) {
      RelationUtil.recursiveFetchLongSparseArray(_map, false, (map) -> {
        __fetchRelationshipdemandsAscomCallnotesDataDemandEntity(map);
        return Unit.INSTANCE;
      });
      return;
    }
    final StringBuilder _stringBuilder = StringUtil.newStringBuilder();
    _stringBuilder.append("SELECT `id`,`callRecordId`,`scheduled`,`discarded`,`customerName`,`phoneNumber`,`serviceDate`,`serviceTime`,`demand`,`summary`,`discardReason`,`createdAt` FROM `demands` WHERE `callRecordId` IN (");
    final int _inputSize = _map.size();
    StringUtil.appendPlaceholders(_stringBuilder, _inputSize);
    _stringBuilder.append(")");
    final String _sql = _stringBuilder.toString();
    final int _argCount = 0 + _inputSize;
    final RoomSQLiteQuery _stmt = RoomSQLiteQuery.acquire(_sql, _argCount);
    int _argIndex = 1;
    for (int i = 0; i < _map.size(); i++) {
      final long _item = _map.keyAt(i);
      _stmt.bindLong(_argIndex, _item);
      _argIndex++;
    }
    final Cursor _cursor = DBUtil.query(__db, _stmt, false, null);
    try {
      final int _itemKeyIndex = CursorUtil.getColumnIndex(_cursor, "callRecordId");
      if (_itemKeyIndex == -1) {
        return;
      }
      final int _cursorIndexOfId = 0;
      final int _cursorIndexOfCallRecordId = 1;
      final int _cursorIndexOfScheduled = 2;
      final int _cursorIndexOfDiscarded = 3;
      final int _cursorIndexOfCustomerName = 4;
      final int _cursorIndexOfPhoneNumber = 5;
      final int _cursorIndexOfServiceDate = 6;
      final int _cursorIndexOfServiceTime = 7;
      final int _cursorIndexOfDemand = 8;
      final int _cursorIndexOfSummary = 9;
      final int _cursorIndexOfDiscardReason = 10;
      final int _cursorIndexOfCreatedAt = 11;
      while (_cursor.moveToNext()) {
        final long _tmpKey;
        _tmpKey = _cursor.getLong(_itemKeyIndex);
        if (_map.containsKey(_tmpKey)) {
          final DemandEntity _item_1;
          final long _tmpId;
          _tmpId = _cursor.getLong(_cursorIndexOfId);
          final long _tmpCallRecordId;
          _tmpCallRecordId = _cursor.getLong(_cursorIndexOfCallRecordId);
          final boolean _tmpScheduled;
          final int _tmp;
          _tmp = _cursor.getInt(_cursorIndexOfScheduled);
          _tmpScheduled = _tmp != 0;
          final boolean _tmpDiscarded;
          final int _tmp_1;
          _tmp_1 = _cursor.getInt(_cursorIndexOfDiscarded);
          _tmpDiscarded = _tmp_1 != 0;
          final String _tmpCustomerName;
          if (_cursor.isNull(_cursorIndexOfCustomerName)) {
            _tmpCustomerName = null;
          } else {
            _tmpCustomerName = _cursor.getString(_cursorIndexOfCustomerName);
          }
          final String _tmpPhoneNumber;
          if (_cursor.isNull(_cursorIndexOfPhoneNumber)) {
            _tmpPhoneNumber = null;
          } else {
            _tmpPhoneNumber = _cursor.getString(_cursorIndexOfPhoneNumber);
          }
          final String _tmpServiceDate;
          if (_cursor.isNull(_cursorIndexOfServiceDate)) {
            _tmpServiceDate = null;
          } else {
            _tmpServiceDate = _cursor.getString(_cursorIndexOfServiceDate);
          }
          final String _tmpServiceTime;
          if (_cursor.isNull(_cursorIndexOfServiceTime)) {
            _tmpServiceTime = null;
          } else {
            _tmpServiceTime = _cursor.getString(_cursorIndexOfServiceTime);
          }
          final String _tmpDemand;
          if (_cursor.isNull(_cursorIndexOfDemand)) {
            _tmpDemand = null;
          } else {
            _tmpDemand = _cursor.getString(_cursorIndexOfDemand);
          }
          final String _tmpSummary;
          if (_cursor.isNull(_cursorIndexOfSummary)) {
            _tmpSummary = null;
          } else {
            _tmpSummary = _cursor.getString(_cursorIndexOfSummary);
          }
          final String _tmpDiscardReason;
          if (_cursor.isNull(_cursorIndexOfDiscardReason)) {
            _tmpDiscardReason = null;
          } else {
            _tmpDiscardReason = _cursor.getString(_cursorIndexOfDiscardReason);
          }
          final long _tmpCreatedAt;
          _tmpCreatedAt = _cursor.getLong(_cursorIndexOfCreatedAt);
          _item_1 = new DemandEntity(_tmpId,_tmpCallRecordId,_tmpScheduled,_tmpDiscarded,_tmpCustomerName,_tmpPhoneNumber,_tmpServiceDate,_tmpServiceTime,_tmpDemand,_tmpSummary,_tmpDiscardReason,_tmpCreatedAt);
          _map.put(_tmpKey, _item_1);
        }
      }
    } finally {
      _cursor.close();
    }
  }
}
