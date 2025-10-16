package com.macas.raffle.data;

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
public final class AppDatabase_Impl extends AppDatabase {
  private volatile ClassroomDao _classroomDao;

  private volatile StudentDao _studentDao;

  private volatile RaffleDao _raffleDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `classrooms` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `students` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `classroomId` INTEGER NOT NULL, `name` TEXT NOT NULL, FOREIGN KEY(`classroomId`) REFERENCES `classrooms`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_students_classroomId` ON `students` (`classroomId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `raffle_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `classroomId` INTEGER NOT NULL, `createdAtEpochMs` INTEGER NOT NULL, `active` INTEGER NOT NULL, FOREIGN KEY(`classroomId`) REFERENCES `classrooms`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_raffle_sessions_classroomId` ON `raffle_sessions` (`classroomId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS `drawn_students` (`sessionId` INTEGER NOT NULL, `studentId` INTEGER NOT NULL, PRIMARY KEY(`sessionId`, `studentId`), FOREIGN KEY(`sessionId`) REFERENCES `raffle_sessions`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`studentId`) REFERENCES `students`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_drawn_students_studentId` ON `drawn_students` (`studentId`)");
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_drawn_students_sessionId` ON `drawn_students` (`sessionId`)");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'c0f158edb16f045876a3ecf082627031')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `classrooms`");
        db.execSQL("DROP TABLE IF EXISTS `students`");
        db.execSQL("DROP TABLE IF EXISTS `raffle_sessions`");
        db.execSQL("DROP TABLE IF EXISTS `drawn_students`");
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
        final HashMap<String, TableInfo.Column> _columnsClassrooms = new HashMap<String, TableInfo.Column>(2);
        _columnsClassrooms.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsClassrooms.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysClassrooms = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesClassrooms = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoClassrooms = new TableInfo("classrooms", _columnsClassrooms, _foreignKeysClassrooms, _indicesClassrooms);
        final TableInfo _existingClassrooms = TableInfo.read(db, "classrooms");
        if (!_infoClassrooms.equals(_existingClassrooms)) {
          return new RoomOpenHelper.ValidationResult(false, "classrooms(com.macas.raffle.data.Classroom).\n"
                  + " Expected:\n" + _infoClassrooms + "\n"
                  + " Found:\n" + _existingClassrooms);
        }
        final HashMap<String, TableInfo.Column> _columnsStudents = new HashMap<String, TableInfo.Column>(3);
        _columnsStudents.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStudents.put("classroomId", new TableInfo.Column("classroomId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsStudents.put("name", new TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysStudents = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysStudents.add(new TableInfo.ForeignKey("classrooms", "CASCADE", "NO ACTION", Arrays.asList("classroomId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesStudents = new HashSet<TableInfo.Index>(1);
        _indicesStudents.add(new TableInfo.Index("index_students_classroomId", false, Arrays.asList("classroomId"), Arrays.asList("ASC")));
        final TableInfo _infoStudents = new TableInfo("students", _columnsStudents, _foreignKeysStudents, _indicesStudents);
        final TableInfo _existingStudents = TableInfo.read(db, "students");
        if (!_infoStudents.equals(_existingStudents)) {
          return new RoomOpenHelper.ValidationResult(false, "students(com.macas.raffle.data.Student).\n"
                  + " Expected:\n" + _infoStudents + "\n"
                  + " Found:\n" + _existingStudents);
        }
        final HashMap<String, TableInfo.Column> _columnsRaffleSessions = new HashMap<String, TableInfo.Column>(4);
        _columnsRaffleSessions.put("id", new TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRaffleSessions.put("classroomId", new TableInfo.Column("classroomId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRaffleSessions.put("createdAtEpochMs", new TableInfo.Column("createdAtEpochMs", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsRaffleSessions.put("active", new TableInfo.Column("active", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysRaffleSessions = new HashSet<TableInfo.ForeignKey>(1);
        _foreignKeysRaffleSessions.add(new TableInfo.ForeignKey("classrooms", "CASCADE", "NO ACTION", Arrays.asList("classroomId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesRaffleSessions = new HashSet<TableInfo.Index>(1);
        _indicesRaffleSessions.add(new TableInfo.Index("index_raffle_sessions_classroomId", false, Arrays.asList("classroomId"), Arrays.asList("ASC")));
        final TableInfo _infoRaffleSessions = new TableInfo("raffle_sessions", _columnsRaffleSessions, _foreignKeysRaffleSessions, _indicesRaffleSessions);
        final TableInfo _existingRaffleSessions = TableInfo.read(db, "raffle_sessions");
        if (!_infoRaffleSessions.equals(_existingRaffleSessions)) {
          return new RoomOpenHelper.ValidationResult(false, "raffle_sessions(com.macas.raffle.data.RaffleSession).\n"
                  + " Expected:\n" + _infoRaffleSessions + "\n"
                  + " Found:\n" + _existingRaffleSessions);
        }
        final HashMap<String, TableInfo.Column> _columnsDrawnStudents = new HashMap<String, TableInfo.Column>(2);
        _columnsDrawnStudents.put("sessionId", new TableInfo.Column("sessionId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsDrawnStudents.put("studentId", new TableInfo.Column("studentId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysDrawnStudents = new HashSet<TableInfo.ForeignKey>(2);
        _foreignKeysDrawnStudents.add(new TableInfo.ForeignKey("raffle_sessions", "CASCADE", "NO ACTION", Arrays.asList("sessionId"), Arrays.asList("id")));
        _foreignKeysDrawnStudents.add(new TableInfo.ForeignKey("students", "CASCADE", "NO ACTION", Arrays.asList("studentId"), Arrays.asList("id")));
        final HashSet<TableInfo.Index> _indicesDrawnStudents = new HashSet<TableInfo.Index>(2);
        _indicesDrawnStudents.add(new TableInfo.Index("index_drawn_students_studentId", false, Arrays.asList("studentId"), Arrays.asList("ASC")));
        _indicesDrawnStudents.add(new TableInfo.Index("index_drawn_students_sessionId", false, Arrays.asList("sessionId"), Arrays.asList("ASC")));
        final TableInfo _infoDrawnStudents = new TableInfo("drawn_students", _columnsDrawnStudents, _foreignKeysDrawnStudents, _indicesDrawnStudents);
        final TableInfo _existingDrawnStudents = TableInfo.read(db, "drawn_students");
        if (!_infoDrawnStudents.equals(_existingDrawnStudents)) {
          return new RoomOpenHelper.ValidationResult(false, "drawn_students(com.macas.raffle.data.DrawnStudent).\n"
                  + " Expected:\n" + _infoDrawnStudents + "\n"
                  + " Found:\n" + _existingDrawnStudents);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "c0f158edb16f045876a3ecf082627031", "cdb5b84cd2bd952d9c226d9f3ab2d24b");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "classrooms","students","raffle_sessions","drawn_students");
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
      _db.execSQL("DELETE FROM `classrooms`");
      _db.execSQL("DELETE FROM `students`");
      _db.execSQL("DELETE FROM `raffle_sessions`");
      _db.execSQL("DELETE FROM `drawn_students`");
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
    _typeConvertersMap.put(ClassroomDao.class, ClassroomDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(StudentDao.class, StudentDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(RaffleDao.class, RaffleDao_Impl.getRequiredConverters());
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
  public ClassroomDao classroomDao() {
    if (_classroomDao != null) {
      return _classroomDao;
    } else {
      synchronized(this) {
        if(_classroomDao == null) {
          _classroomDao = new ClassroomDao_Impl(this);
        }
        return _classroomDao;
      }
    }
  }

  @Override
  public StudentDao studentDao() {
    if (_studentDao != null) {
      return _studentDao;
    } else {
      synchronized(this) {
        if(_studentDao == null) {
          _studentDao = new StudentDao_Impl(this);
        }
        return _studentDao;
      }
    }
  }

  @Override
  public RaffleDao raffleDao() {
    if (_raffleDao != null) {
      return _raffleDao;
    } else {
      synchronized(this) {
        if(_raffleDao == null) {
          _raffleDao = new RaffleDao_Impl(this);
        }
        return _raffleDao;
      }
    }
  }
}
