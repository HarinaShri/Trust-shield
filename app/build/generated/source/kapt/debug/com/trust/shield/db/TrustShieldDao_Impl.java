package com.trust.shield.db;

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
import java.lang.Boolean;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class TrustShieldDao_Impl implements TrustShieldDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppInfoEntity> __insertionAdapterOfAppInfoEntity;

  private final EntityInsertionAdapter<SecurityAlertEntity> __insertionAdapterOfSecurityAlertEntity;

  private final EntityInsertionAdapter<ScanHistoryEntity> __insertionAdapterOfScanHistoryEntity;

  private final EntityInsertionAdapter<WhitelistEntity> __insertionAdapterOfWhitelistEntity;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAppInfo;

  private final SharedSQLiteStatement __preparedStmtOfClearAppInfos;

  private final SharedSQLiteStatement __preparedStmtOfDeleteAlertsForPackage;

  private final SharedSQLiteStatement __preparedStmtOfClearAlerts;

  private final SharedSQLiteStatement __preparedStmtOfDeleteFromWhitelist;

  public TrustShieldDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppInfoEntity = new EntityInsertionAdapter<AppInfoEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_info` (`packageName`,`appName`,`permissions`,`riskScore`,`cpuUsage`,`ramUsage`,`networkUsage`,`batteryConsumption`,`isActive`,`isRecordingScreen`,`isSendingSms`,`isUsingAccessibility`,`isBackgroundChatbot`,`sensorActive`,`status`,`suspiciousReason`,`isWhitelisted`) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppInfoEntity entity) {
        if (entity.getPackageName() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getPackageName());
        }
        if (entity.getAppName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAppName());
        }
        if (entity.getPermissions() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPermissions());
        }
        statement.bindLong(4, entity.getRiskScore());
        statement.bindDouble(5, entity.getCpuUsage());
        statement.bindDouble(6, entity.getRamUsage());
        statement.bindDouble(7, entity.getNetworkUsage());
        statement.bindDouble(8, entity.getBatteryConsumption());
        final int _tmp = entity.isActive() ? 1 : 0;
        statement.bindLong(9, _tmp);
        final int _tmp_1 = entity.isRecordingScreen() ? 1 : 0;
        statement.bindLong(10, _tmp_1);
        final int _tmp_2 = entity.isSendingSms() ? 1 : 0;
        statement.bindLong(11, _tmp_2);
        final int _tmp_3 = entity.isUsingAccessibility() ? 1 : 0;
        statement.bindLong(12, _tmp_3);
        final int _tmp_4 = entity.isBackgroundChatbot() ? 1 : 0;
        statement.bindLong(13, _tmp_4);
        if (entity.getSensorActive() == null) {
          statement.bindNull(14);
        } else {
          statement.bindString(14, entity.getSensorActive());
        }
        if (entity.getStatus() == null) {
          statement.bindNull(15);
        } else {
          statement.bindString(15, entity.getStatus());
        }
        if (entity.getSuspiciousReason() == null) {
          statement.bindNull(16);
        } else {
          statement.bindString(16, entity.getSuspiciousReason());
        }
        final int _tmp_5 = entity.isWhitelisted() ? 1 : 0;
        statement.bindLong(17, _tmp_5);
      }
    };
    this.__insertionAdapterOfSecurityAlertEntity = new EntityInsertionAdapter<SecurityAlertEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `security_alert` (`id`,`appName`,`packageName`,`title`,`description`,`level`,`timestamp`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SecurityAlertEntity entity) {
        statement.bindLong(1, entity.getId());
        if (entity.getAppName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAppName());
        }
        if (entity.getPackageName() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getPackageName());
        }
        if (entity.getTitle() == null) {
          statement.bindNull(4);
        } else {
          statement.bindString(4, entity.getTitle());
        }
        if (entity.getDescription() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getDescription());
        }
        if (entity.getLevel() == null) {
          statement.bindNull(6);
        } else {
          statement.bindString(6, entity.getLevel());
        }
        statement.bindLong(7, entity.getTimestamp());
      }
    };
    this.__insertionAdapterOfScanHistoryEntity = new EntityInsertionAdapter<ScanHistoryEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `scan_history` (`id`,`scanTime`,`scanType`,`overallScore`,`threatLevel`,`safeCount`,`suspiciousCount`,`highRiskCount`,`criticalCount`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final ScanHistoryEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getScanTime());
        if (entity.getScanType() == null) {
          statement.bindNull(3);
        } else {
          statement.bindString(3, entity.getScanType());
        }
        statement.bindLong(4, entity.getOverallScore());
        if (entity.getThreatLevel() == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, entity.getThreatLevel());
        }
        statement.bindLong(6, entity.getSafeCount());
        statement.bindLong(7, entity.getSuspiciousCount());
        statement.bindLong(8, entity.getHighRiskCount());
        statement.bindLong(9, entity.getCriticalCount());
      }
    };
    this.__insertionAdapterOfWhitelistEntity = new EntityInsertionAdapter<WhitelistEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `whitelist` (`packageName`,`appName`,`timestamp`) VALUES (?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final WhitelistEntity entity) {
        if (entity.getPackageName() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getPackageName());
        }
        if (entity.getAppName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAppName());
        }
        statement.bindLong(3, entity.getTimestamp());
      }
    };
    this.__preparedStmtOfDeleteAppInfo = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM app_info WHERE packageName = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearAppInfos = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM app_info";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteAlertsForPackage = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM security_alert WHERE packageName = ?";
        return _query;
      }
    };
    this.__preparedStmtOfClearAlerts = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM security_alert";
        return _query;
      }
    };
    this.__preparedStmtOfDeleteFromWhitelist = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM whitelist WHERE packageName = ?";
        return _query;
      }
    };
  }

  @Override
  public Object insertAppInfos(final List<AppInfoEntity> apps,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppInfoEntity.insert(apps);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAlert(final SecurityAlertEntity alert,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSecurityAlertEntity.insert(alert);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertScanHistory(final ScanHistoryEntity scan,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfScanHistoryEntity.insert(scan);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertWhitelist(final WhitelistEntity whitelist,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfWhitelistEntity.insert(whitelist);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAppInfo(final String packageName,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAppInfo.acquire();
        int _argIndex = 1;
        if (packageName == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, packageName);
        }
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
          __preparedStmtOfDeleteAppInfo.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAppInfos(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAppInfos.acquire();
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
          __preparedStmtOfClearAppInfos.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteAlertsForPackage(final String packageName,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteAlertsForPackage.acquire();
        int _argIndex = 1;
        if (packageName == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, packageName);
        }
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
          __preparedStmtOfDeleteAlertsForPackage.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAlerts(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAlerts.acquire();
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
          __preparedStmtOfClearAlerts.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteFromWhitelist(final String packageName,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfDeleteFromWhitelist.acquire();
        int _argIndex = 1;
        if (packageName == null) {
          _stmt.bindNull(_argIndex);
        } else {
          _stmt.bindString(_argIndex, packageName);
        }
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
          __preparedStmtOfDeleteFromWhitelist.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object getAllAppInfos(final Continuation<? super List<AppInfoEntity>> $completion) {
    final String _sql = "SELECT * FROM app_info";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppInfoEntity>>() {
      @Override
      @NonNull
      public List<AppInfoEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfPermissions = CursorUtil.getColumnIndexOrThrow(_cursor, "permissions");
          final int _cursorIndexOfRiskScore = CursorUtil.getColumnIndexOrThrow(_cursor, "riskScore");
          final int _cursorIndexOfCpuUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "cpuUsage");
          final int _cursorIndexOfRamUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "ramUsage");
          final int _cursorIndexOfNetworkUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "networkUsage");
          final int _cursorIndexOfBatteryConsumption = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryConsumption");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfIsRecordingScreen = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecordingScreen");
          final int _cursorIndexOfIsSendingSms = CursorUtil.getColumnIndexOrThrow(_cursor, "isSendingSms");
          final int _cursorIndexOfIsUsingAccessibility = CursorUtil.getColumnIndexOrThrow(_cursor, "isUsingAccessibility");
          final int _cursorIndexOfIsBackgroundChatbot = CursorUtil.getColumnIndexOrThrow(_cursor, "isBackgroundChatbot");
          final int _cursorIndexOfSensorActive = CursorUtil.getColumnIndexOrThrow(_cursor, "sensorActive");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSuspiciousReason = CursorUtil.getColumnIndexOrThrow(_cursor, "suspiciousReason");
          final int _cursorIndexOfIsWhitelisted = CursorUtil.getColumnIndexOrThrow(_cursor, "isWhitelisted");
          final List<AppInfoEntity> _result = new ArrayList<AppInfoEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppInfoEntity _item;
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final String _tmpPermissions;
            if (_cursor.isNull(_cursorIndexOfPermissions)) {
              _tmpPermissions = null;
            } else {
              _tmpPermissions = _cursor.getString(_cursorIndexOfPermissions);
            }
            final int _tmpRiskScore;
            _tmpRiskScore = _cursor.getInt(_cursorIndexOfRiskScore);
            final double _tmpCpuUsage;
            _tmpCpuUsage = _cursor.getDouble(_cursorIndexOfCpuUsage);
            final double _tmpRamUsage;
            _tmpRamUsage = _cursor.getDouble(_cursorIndexOfRamUsage);
            final double _tmpNetworkUsage;
            _tmpNetworkUsage = _cursor.getDouble(_cursorIndexOfNetworkUsage);
            final double _tmpBatteryConsumption;
            _tmpBatteryConsumption = _cursor.getDouble(_cursorIndexOfBatteryConsumption);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final boolean _tmpIsRecordingScreen;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRecordingScreen);
            _tmpIsRecordingScreen = _tmp_1 != 0;
            final boolean _tmpIsSendingSms;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsSendingSms);
            _tmpIsSendingSms = _tmp_2 != 0;
            final boolean _tmpIsUsingAccessibility;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsUsingAccessibility);
            _tmpIsUsingAccessibility = _tmp_3 != 0;
            final boolean _tmpIsBackgroundChatbot;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsBackgroundChatbot);
            _tmpIsBackgroundChatbot = _tmp_4 != 0;
            final String _tmpSensorActive;
            if (_cursor.isNull(_cursorIndexOfSensorActive)) {
              _tmpSensorActive = null;
            } else {
              _tmpSensorActive = _cursor.getString(_cursorIndexOfSensorActive);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpSuspiciousReason;
            if (_cursor.isNull(_cursorIndexOfSuspiciousReason)) {
              _tmpSuspiciousReason = null;
            } else {
              _tmpSuspiciousReason = _cursor.getString(_cursorIndexOfSuspiciousReason);
            }
            final boolean _tmpIsWhitelisted;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsWhitelisted);
            _tmpIsWhitelisted = _tmp_5 != 0;
            _item = new AppInfoEntity(_tmpPackageName,_tmpAppName,_tmpPermissions,_tmpRiskScore,_tmpCpuUsage,_tmpRamUsage,_tmpNetworkUsage,_tmpBatteryConsumption,_tmpIsActive,_tmpIsRecordingScreen,_tmpIsSendingSms,_tmpIsUsingAccessibility,_tmpIsBackgroundChatbot,_tmpSensorActive,_tmpStatus,_tmpSuspiciousReason,_tmpIsWhitelisted);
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
  public Object getAppInfo(final String packageName,
      final Continuation<? super AppInfoEntity> $completion) {
    final String _sql = "SELECT * FROM app_info WHERE packageName = ?";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (packageName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, packageName);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AppInfoEntity>() {
      @Override
      @Nullable
      public AppInfoEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfPermissions = CursorUtil.getColumnIndexOrThrow(_cursor, "permissions");
          final int _cursorIndexOfRiskScore = CursorUtil.getColumnIndexOrThrow(_cursor, "riskScore");
          final int _cursorIndexOfCpuUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "cpuUsage");
          final int _cursorIndexOfRamUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "ramUsage");
          final int _cursorIndexOfNetworkUsage = CursorUtil.getColumnIndexOrThrow(_cursor, "networkUsage");
          final int _cursorIndexOfBatteryConsumption = CursorUtil.getColumnIndexOrThrow(_cursor, "batteryConsumption");
          final int _cursorIndexOfIsActive = CursorUtil.getColumnIndexOrThrow(_cursor, "isActive");
          final int _cursorIndexOfIsRecordingScreen = CursorUtil.getColumnIndexOrThrow(_cursor, "isRecordingScreen");
          final int _cursorIndexOfIsSendingSms = CursorUtil.getColumnIndexOrThrow(_cursor, "isSendingSms");
          final int _cursorIndexOfIsUsingAccessibility = CursorUtil.getColumnIndexOrThrow(_cursor, "isUsingAccessibility");
          final int _cursorIndexOfIsBackgroundChatbot = CursorUtil.getColumnIndexOrThrow(_cursor, "isBackgroundChatbot");
          final int _cursorIndexOfSensorActive = CursorUtil.getColumnIndexOrThrow(_cursor, "sensorActive");
          final int _cursorIndexOfStatus = CursorUtil.getColumnIndexOrThrow(_cursor, "status");
          final int _cursorIndexOfSuspiciousReason = CursorUtil.getColumnIndexOrThrow(_cursor, "suspiciousReason");
          final int _cursorIndexOfIsWhitelisted = CursorUtil.getColumnIndexOrThrow(_cursor, "isWhitelisted");
          final AppInfoEntity _result;
          if (_cursor.moveToFirst()) {
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final String _tmpPermissions;
            if (_cursor.isNull(_cursorIndexOfPermissions)) {
              _tmpPermissions = null;
            } else {
              _tmpPermissions = _cursor.getString(_cursorIndexOfPermissions);
            }
            final int _tmpRiskScore;
            _tmpRiskScore = _cursor.getInt(_cursorIndexOfRiskScore);
            final double _tmpCpuUsage;
            _tmpCpuUsage = _cursor.getDouble(_cursorIndexOfCpuUsage);
            final double _tmpRamUsage;
            _tmpRamUsage = _cursor.getDouble(_cursorIndexOfRamUsage);
            final double _tmpNetworkUsage;
            _tmpNetworkUsage = _cursor.getDouble(_cursorIndexOfNetworkUsage);
            final double _tmpBatteryConsumption;
            _tmpBatteryConsumption = _cursor.getDouble(_cursorIndexOfBatteryConsumption);
            final boolean _tmpIsActive;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsActive);
            _tmpIsActive = _tmp != 0;
            final boolean _tmpIsRecordingScreen;
            final int _tmp_1;
            _tmp_1 = _cursor.getInt(_cursorIndexOfIsRecordingScreen);
            _tmpIsRecordingScreen = _tmp_1 != 0;
            final boolean _tmpIsSendingSms;
            final int _tmp_2;
            _tmp_2 = _cursor.getInt(_cursorIndexOfIsSendingSms);
            _tmpIsSendingSms = _tmp_2 != 0;
            final boolean _tmpIsUsingAccessibility;
            final int _tmp_3;
            _tmp_3 = _cursor.getInt(_cursorIndexOfIsUsingAccessibility);
            _tmpIsUsingAccessibility = _tmp_3 != 0;
            final boolean _tmpIsBackgroundChatbot;
            final int _tmp_4;
            _tmp_4 = _cursor.getInt(_cursorIndexOfIsBackgroundChatbot);
            _tmpIsBackgroundChatbot = _tmp_4 != 0;
            final String _tmpSensorActive;
            if (_cursor.isNull(_cursorIndexOfSensorActive)) {
              _tmpSensorActive = null;
            } else {
              _tmpSensorActive = _cursor.getString(_cursorIndexOfSensorActive);
            }
            final String _tmpStatus;
            if (_cursor.isNull(_cursorIndexOfStatus)) {
              _tmpStatus = null;
            } else {
              _tmpStatus = _cursor.getString(_cursorIndexOfStatus);
            }
            final String _tmpSuspiciousReason;
            if (_cursor.isNull(_cursorIndexOfSuspiciousReason)) {
              _tmpSuspiciousReason = null;
            } else {
              _tmpSuspiciousReason = _cursor.getString(_cursorIndexOfSuspiciousReason);
            }
            final boolean _tmpIsWhitelisted;
            final int _tmp_5;
            _tmp_5 = _cursor.getInt(_cursorIndexOfIsWhitelisted);
            _tmpIsWhitelisted = _tmp_5 != 0;
            _result = new AppInfoEntity(_tmpPackageName,_tmpAppName,_tmpPermissions,_tmpRiskScore,_tmpCpuUsage,_tmpRamUsage,_tmpNetworkUsage,_tmpBatteryConsumption,_tmpIsActive,_tmpIsRecordingScreen,_tmpIsSendingSms,_tmpIsUsingAccessibility,_tmpIsBackgroundChatbot,_tmpSensorActive,_tmpStatus,_tmpSuspiciousReason,_tmpIsWhitelisted);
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
  public Object getAllAlerts(final Continuation<? super List<SecurityAlertEntity>> $completion) {
    final String _sql = "SELECT * FROM security_alert ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SecurityAlertEntity>>() {
      @Override
      @NonNull
      public List<SecurityAlertEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfDescription = CursorUtil.getColumnIndexOrThrow(_cursor, "description");
          final int _cursorIndexOfLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "level");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<SecurityAlertEntity> _result = new ArrayList<SecurityAlertEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SecurityAlertEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpTitle;
            if (_cursor.isNull(_cursorIndexOfTitle)) {
              _tmpTitle = null;
            } else {
              _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            }
            final String _tmpDescription;
            if (_cursor.isNull(_cursorIndexOfDescription)) {
              _tmpDescription = null;
            } else {
              _tmpDescription = _cursor.getString(_cursorIndexOfDescription);
            }
            final String _tmpLevel;
            if (_cursor.isNull(_cursorIndexOfLevel)) {
              _tmpLevel = null;
            } else {
              _tmpLevel = _cursor.getString(_cursorIndexOfLevel);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new SecurityAlertEntity(_tmpId,_tmpAppName,_tmpPackageName,_tmpTitle,_tmpDescription,_tmpLevel,_tmpTimestamp);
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
  public Object getScanHistory(final Continuation<? super List<ScanHistoryEntity>> $completion) {
    final String _sql = "SELECT * FROM scan_history ORDER BY scanTime DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<ScanHistoryEntity>>() {
      @Override
      @NonNull
      public List<ScanHistoryEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfScanTime = CursorUtil.getColumnIndexOrThrow(_cursor, "scanTime");
          final int _cursorIndexOfScanType = CursorUtil.getColumnIndexOrThrow(_cursor, "scanType");
          final int _cursorIndexOfOverallScore = CursorUtil.getColumnIndexOrThrow(_cursor, "overallScore");
          final int _cursorIndexOfThreatLevel = CursorUtil.getColumnIndexOrThrow(_cursor, "threatLevel");
          final int _cursorIndexOfSafeCount = CursorUtil.getColumnIndexOrThrow(_cursor, "safeCount");
          final int _cursorIndexOfSuspiciousCount = CursorUtil.getColumnIndexOrThrow(_cursor, "suspiciousCount");
          final int _cursorIndexOfHighRiskCount = CursorUtil.getColumnIndexOrThrow(_cursor, "highRiskCount");
          final int _cursorIndexOfCriticalCount = CursorUtil.getColumnIndexOrThrow(_cursor, "criticalCount");
          final List<ScanHistoryEntity> _result = new ArrayList<ScanHistoryEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final ScanHistoryEntity _item;
            final int _tmpId;
            _tmpId = _cursor.getInt(_cursorIndexOfId);
            final long _tmpScanTime;
            _tmpScanTime = _cursor.getLong(_cursorIndexOfScanTime);
            final String _tmpScanType;
            if (_cursor.isNull(_cursorIndexOfScanType)) {
              _tmpScanType = null;
            } else {
              _tmpScanType = _cursor.getString(_cursorIndexOfScanType);
            }
            final int _tmpOverallScore;
            _tmpOverallScore = _cursor.getInt(_cursorIndexOfOverallScore);
            final String _tmpThreatLevel;
            if (_cursor.isNull(_cursorIndexOfThreatLevel)) {
              _tmpThreatLevel = null;
            } else {
              _tmpThreatLevel = _cursor.getString(_cursorIndexOfThreatLevel);
            }
            final int _tmpSafeCount;
            _tmpSafeCount = _cursor.getInt(_cursorIndexOfSafeCount);
            final int _tmpSuspiciousCount;
            _tmpSuspiciousCount = _cursor.getInt(_cursorIndexOfSuspiciousCount);
            final int _tmpHighRiskCount;
            _tmpHighRiskCount = _cursor.getInt(_cursorIndexOfHighRiskCount);
            final int _tmpCriticalCount;
            _tmpCriticalCount = _cursor.getInt(_cursorIndexOfCriticalCount);
            _item = new ScanHistoryEntity(_tmpId,_tmpScanTime,_tmpScanType,_tmpOverallScore,_tmpThreatLevel,_tmpSafeCount,_tmpSuspiciousCount,_tmpHighRiskCount,_tmpCriticalCount);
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
  public Object getWhitelist(final Continuation<? super List<WhitelistEntity>> $completion) {
    final String _sql = "SELECT * FROM whitelist ORDER BY timestamp DESC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<WhitelistEntity>>() {
      @Override
      @NonNull
      public List<WhitelistEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfTimestamp = CursorUtil.getColumnIndexOrThrow(_cursor, "timestamp");
          final List<WhitelistEntity> _result = new ArrayList<WhitelistEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final WhitelistEntity _item;
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final long _tmpTimestamp;
            _tmpTimestamp = _cursor.getLong(_cursorIndexOfTimestamp);
            _item = new WhitelistEntity(_tmpPackageName,_tmpAppName,_tmpTimestamp);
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
  public Object isWhitelisted(final String packageName,
      final Continuation<? super Boolean> $completion) {
    final String _sql = "SELECT EXISTS(SELECT 1 FROM whitelist WHERE packageName = ? LIMIT 1)";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (packageName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, packageName);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Boolean>() {
      @Override
      @NonNull
      public Boolean call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Boolean _result;
          if (_cursor.moveToFirst()) {
            final Integer _tmp;
            if (_cursor.isNull(0)) {
              _tmp = null;
            } else {
              _tmp = _cursor.getInt(0);
            }
            _result = _tmp == null ? null : _tmp != 0;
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
