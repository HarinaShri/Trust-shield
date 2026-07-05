package com.trust.shield.db;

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
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.annotation.processing.Generated;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class TrustShieldDatabase_Impl extends TrustShieldDatabase {
  private volatile TrustShieldDao _trustShieldDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(2) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_info` (`packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `permissions` TEXT NOT NULL, `riskScore` INTEGER NOT NULL, `cpuUsage` REAL NOT NULL, `ramUsage` REAL NOT NULL, `networkUsage` REAL NOT NULL, `batteryConsumption` REAL NOT NULL, `isActive` INTEGER NOT NULL, `isRecordingScreen` INTEGER NOT NULL, `isSendingSms` INTEGER NOT NULL, `isUsingAccessibility` INTEGER NOT NULL, `isBackgroundChatbot` INTEGER NOT NULL, `sensorActive` TEXT NOT NULL, `status` TEXT NOT NULL, `suspiciousReason` TEXT NOT NULL, `isWhitelisted` INTEGER NOT NULL, PRIMARY KEY(`packageName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `security_alert` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `appName` TEXT NOT NULL, `packageName` TEXT NOT NULL, `title` TEXT NOT NULL, `description` TEXT NOT NULL, `level` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `scan_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `scanTime` INTEGER NOT NULL, `scanType` TEXT NOT NULL, `overallScore` INTEGER NOT NULL, `threatLevel` TEXT NOT NULL, `safeCount` INTEGER NOT NULL, `suspiciousCount` INTEGER NOT NULL, `highRiskCount` INTEGER NOT NULL, `criticalCount` INTEGER NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `whitelist` (`packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `timestamp` INTEGER NOT NULL, PRIMARY KEY(`packageName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'e673c9f4f1401915e9340cb146346e32')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `app_info`");
        db.execSQL("DROP TABLE IF EXISTS `security_alert`");
        db.execSQL("DROP TABLE IF EXISTS `scan_history`");
        db.execSQL("DROP TABLE IF EXISTS `whitelist`");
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
        final HashMap<String, TableInfo.Column> _columnsAppInfo = new HashMap<String, TableInfo.Column>(17);
        _columnsAppInfo.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("permissions", new TableInfo.Column("permissions", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("riskScore", new TableInfo.Column("riskScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("cpuUsage", new TableInfo.Column("cpuUsage", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("ramUsage", new TableInfo.Column("ramUsage", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("networkUsage", new TableInfo.Column("networkUsage", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("batteryConsumption", new TableInfo.Column("batteryConsumption", "REAL", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isActive", new TableInfo.Column("isActive", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isRecordingScreen", new TableInfo.Column("isRecordingScreen", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isSendingSms", new TableInfo.Column("isSendingSms", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isUsingAccessibility", new TableInfo.Column("isUsingAccessibility", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isBackgroundChatbot", new TableInfo.Column("isBackgroundChatbot", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("sensorActive", new TableInfo.Column("sensorActive", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("status", new TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("suspiciousReason", new TableInfo.Column("suspiciousReason", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppInfo.put("isWhitelisted", new TableInfo.Column("isWhitelisted", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppInfo = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppInfo = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppInfo = new TableInfo("app_info", _columnsAppInfo, _foreignKeysAppInfo, _indicesAppInfo);
        final TableInfo _existingAppInfo = TableInfo.read(db, "app_info");
        if (!_infoAppInfo.equals(_existingAppInfo)) {
          return new RoomOpenHelper.ValidationResult(false, "app_info(com.trust.shield.db.AppInfoEntity).\n"
                  + " Expected:\n" + _infoAppInfo + "\n"
                  + " Found:\n" + _existingAppInfo);
        }
        final HashMap<String, TableInfo.Column> _columnsSecurityAlert = new HashMap<String, TableInfo.Column>(7);
        _columnsSecurityAlert.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("title", new TableInfo.Column("title", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("description", new TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("level", new TableInfo.Column("level", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsSecurityAlert.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysSecurityAlert = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesSecurityAlert = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoSecurityAlert = new TableInfo("security_alert", _columnsSecurityAlert, _foreignKeysSecurityAlert, _indicesSecurityAlert);
        final TableInfo _existingSecurityAlert = TableInfo.read(db, "security_alert");
        if (!_infoSecurityAlert.equals(_existingSecurityAlert)) {
          return new RoomOpenHelper.ValidationResult(false, "security_alert(com.trust.shield.db.SecurityAlertEntity).\n"
                  + " Expected:\n" + _infoSecurityAlert + "\n"
                  + " Found:\n" + _existingSecurityAlert);
        }
        final HashMap<String, TableInfo.Column> _columnsScanHistory = new HashMap<String, TableInfo.Column>(9);
        _columnsScanHistory.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("scanTime", new TableInfo.Column("scanTime", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("scanType", new TableInfo.Column("scanType", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("overallScore", new TableInfo.Column("overallScore", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("threatLevel", new TableInfo.Column("threatLevel", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("safeCount", new TableInfo.Column("safeCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("suspiciousCount", new TableInfo.Column("suspiciousCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("highRiskCount", new TableInfo.Column("highRiskCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsScanHistory.put("criticalCount", new TableInfo.Column("criticalCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysScanHistory = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesScanHistory = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoScanHistory = new TableInfo("scan_history", _columnsScanHistory, _foreignKeysScanHistory, _indicesScanHistory);
        final TableInfo _existingScanHistory = TableInfo.read(db, "scan_history");
        if (!_infoScanHistory.equals(_existingScanHistory)) {
          return new RoomOpenHelper.ValidationResult(false, "scan_history(com.trust.shield.db.ScanHistoryEntity).\n"
                  + " Expected:\n" + _infoScanHistory + "\n"
                  + " Found:\n" + _existingScanHistory);
        }
        final HashMap<String, TableInfo.Column> _columnsWhitelist = new HashMap<String, TableInfo.Column>(3);
        _columnsWhitelist.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWhitelist.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsWhitelist.put("timestamp", new TableInfo.Column("timestamp", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysWhitelist = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesWhitelist = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoWhitelist = new TableInfo("whitelist", _columnsWhitelist, _foreignKeysWhitelist, _indicesWhitelist);
        final TableInfo _existingWhitelist = TableInfo.read(db, "whitelist");
        if (!_infoWhitelist.equals(_existingWhitelist)) {
          return new RoomOpenHelper.ValidationResult(false, "whitelist(com.trust.shield.db.WhitelistEntity).\n"
                  + " Expected:\n" + _infoWhitelist + "\n"
                  + " Found:\n" + _existingWhitelist);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "e673c9f4f1401915e9340cb146346e32", "f28417ee8f51ba5bd54437a824f8f4a1");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "app_info","security_alert","scan_history","whitelist");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `app_info`");
      _db.execSQL("DELETE FROM `security_alert`");
      _db.execSQL("DELETE FROM `scan_history`");
      _db.execSQL("DELETE FROM `whitelist`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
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
    _typeConvertersMap.put(TrustShieldDao.class, TrustShieldDao_Impl.getRequiredConverters());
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
  public TrustShieldDao trustShieldDao() {
    if (_trustShieldDao != null) {
      return _trustShieldDao;
    } else {
      synchronized(this) {
        if(_trustShieldDao == null) {
          _trustShieldDao = new TrustShieldDao_Impl(this);
        }
        return _trustShieldDao;
      }
    }
  }
}
