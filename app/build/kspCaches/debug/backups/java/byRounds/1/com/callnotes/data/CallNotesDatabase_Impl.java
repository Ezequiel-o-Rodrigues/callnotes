package com.callnotes.data;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class CallNotesDatabase_Impl extends CallNotesDatabase {
  private volatile CallDao _callDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `call_records` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sourceUri` TEXT NOT NULL, `fileName` TEXT NOT NULL, `fileSize` INTEGER NOT NULL, `modifiedAt` INTEGER NOT NULL, `recordedAt` INTEGER NOT NULL, `contentHash` TEXT, `durationMs` INTEGER, `phoneNumber` TEXT, `status` TEXT NOT NULL, `transcript` TEXT, `errorMessage` TEXT, `processedAt` INTEGER)");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_call_records_sourceUri` ON `call_records` (`sourceUri`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_call_records_contentHash` ON `call_records` (`contentHash`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `demands` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `callRecordId` INTEGER NOT NULL, `scheduled` INTEGER NOT NULL, `discarded` INTEGER NOT NULL, `customerName` TEXT, `phoneNumber` TEXT, `serviceDate` TEXT, `serviceTime` TEXT, `demand` TEXT, `summary` TEXT, `discardReason` TEXT, `createdAt` INTEGER NOT NULL, FOREIGN KEY(`callRecordId`) REFERENCES `call_records`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_demands_callRecordId` ON `demands` (`callRecordId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '64df7495c87fff90a8003a5772f2a42a')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `call_records`");
        db.execSQL("DROP TABLE IF EXISTS `demands`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        db.execSQL("PRAGMA foreign_keys = ON");
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsCallRecords = new HashMap<String, TableInfo.Column>(13);
        _columnsCallRecords.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("sourceUri", new TableInfo.Column("sourceUri", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("fileName", new TableInfo.Column("fileName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("fileSize", new TableInfo.Column("fileSize", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("modifiedAt", new TableInfo.Column("modifiedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("recordedAt", new TableInfo.Column("recordedAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("contentHash", new TableInfo.Column("contentHash", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("durationMs", new TableInfo.Column("durationMs", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("phoneNumber", new TableInfo.Column("phoneNumber", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("transcript", new TableInfo.Column("transcript", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("errorMessage", new TableInfo.Column("errorMessage", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsCallRecords.put("processedAt", new TableInfo.Column("processedAt", "INTEGER", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysCallRecords = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesCallRecords = new HashSet<TableInfo.Index>(2);
        _indicesCallRecords.add(new TableInfo.Index("index_call_records_sourceUri", true, Arrays.asList("sourceUri"), Arrays.asList("ASC")));
        _indicesCallRecords.add(new TableInfo.Index("index_call_records_contentHash", false, Arrays.asList("contentHash"), Arrays.asList("ASC")));
        final TableInfo _infoCallRecords = new TableInfo("call_records", _columnsCallRecords, _foreignKeysCallRecords, _indicesCallRecords);
        final TableInfo _existingCallRecords = TableInfo.read(db, "call_records");
        if (!_infoCallRecords.equals(_existingCallRecords)) {
          return new RoomOpenHelper.ValidationResult(false, "call_records(com.callnotes.data.CallRecordEntity).\n"
                  + " Expected:\n" + _infoCallRecords + "\n"
                  + " Found:\n" + _existingCallRecords);
        }
        final HashMap<String, TableInfo.Column> _columnsDemands = new HashMap<String, TableInfo.Column>(12);
        _columnsDemands.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("callRecordId", new TableInfo.Column("callRecordId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("scheduled", new TableInfo.Column("scheduled", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("discarded", new TableInfo.Column("discarded", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("customerName", new TableInfo.Column("customerName", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("phoneNumber", new TableInfo.Column("phoneNumber", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("serviceDate", new TableInfo.Column("serviceDate", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("serviceTime", new TableInfo.Column("serviceTime", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("demand", new TableInfo.Column("demand", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("summary", new TableInfo.Column("summary", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("discardReason", new TableInfo.Column("discardReason", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDemands.put("createdAt", new TableInfo.Column("createdAt", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDemands = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysDemands.add(new TableInfo.ForeignKey("call_records", "CASCADE", "NO ACTION", Arrays.asList("callRecordId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesDemands = new HashSet<TableInfo.Index>(1);
        _indicesDemands.add(new TableInfo.Index("index_demands_callRecordId", true, Arrays.asList("callRecordId"), Arrays.asList("ASC")));
        final TableInfo _infoDemands = new TableInfo("demands", _columnsDemands, _foreignKeysDemands, _indicesDemands);
        final TableInfo _existingDemands = TableInfo.read(db, "demands");
        if (!_infoDemands.equals(_existingDemands)) {
          return new RoomOpenHelper.ValidationResult(false, "demands(com.callnotes.data.DemandEntity).\n"
                  + " Expected:\n" + _infoDemands + "\n"
                  + " Found:\n" + _existingDemands);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "64df7495c87fff90a8003a5772f2a42a", "0c46782522d837ece59121a314e093fe");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "call_records","demands");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    final boolean _supportsDeferForeignKeys = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP;
    try {
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = FALSE");
      }
      super.beginTransaction();
      if (_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA defer_foreign_keys = TRUE");
      }
      _db.execSQL("DELETE FROM `call_records`");
      _db.execSQL("DELETE FROM `demands`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      if (!_supportsDeferForeignKeys) {
        _db.execSQL("PRAGMA foreign_keys = TRUE");
      }
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(CallDao.class, CallDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public CallDao callDao() {
    if (_callDao != null) {
      return _callDao;
    } else {
      synchronized(this) {
        if(_callDao == null) {
          _callDao = new CallDao_Impl(this);
        }
        return _callDao;
      }
    }
  }
}
