package com.example.mhikeapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.mhikeapp.model.Hike;
import com.example.mhikeapp.model.Observation;
import java.util.ArrayList;
import java.util.List;
import com.example.mhikeapp.model.User;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database Info
    private static final String DATABASE_NAME = "mhike_database.db";
    private static final int DATABASE_VERSION = 4; // Tăng version để update schema

    // Table Names
    private static final String TABLE_HIKES = "hikes";
    private static final String TABLE_OBSERVATIONS = "observations";
    private static final String TABLE_USERS = "users";

    // Hikes Table Columns
    private static final String KEY_HIKE_ID = "id";
    private static final String KEY_HIKE_USER_ID = "user_id"; // ← ĐÃ CÓ DÒNG NÀY
    private static final String KEY_HIKE_NAME = "name";
    private static final String KEY_HIKE_LOCATION = "location";
    private static final String KEY_HIKE_DATE = "date";
    private static final String KEY_HIKE_PARKING = "parking_available";
    private static final String KEY_HIKE_LENGTH = "length";
    private static final String KEY_HIKE_DIFFICULTY = "difficulty";
    private static final String KEY_HIKE_DESCRIPTION = "description";
    private static final String KEY_HIKE_DURATION = "estimated_duration";
    private static final String KEY_HIKE_WEATHER = "weather_condition";
    private static final String KEY_HIKE_IMAGE = "image_path";
    // GPS Columns
    private static final String KEY_HIKE_LATITUDE = "latitude";
    private static final String KEY_HIKE_LONGITUDE = "longitude";
    private static final String KEY_HIKE_GPS_ROUTE = "gps_route";

    // Observations Table Columns
    private static final String KEY_OBS_ID = "id";
    private static final String KEY_OBS_HIKE_ID = "hike_id";
    private static final String KEY_OBS_OBSERVATION = "observation";
    private static final String KEY_OBS_TIME = "time";
    private static final String KEY_OBS_COMMENT = "comment";

    // User Table Columns
    private static final String KEY_USER_ID = "id";
    private static final String KEY_USER_USERNAME = "username";
    private static final String KEY_USER_PASSWORD = "password";
    private static final String KEY_USER_EMAIL = "email";
    private static final String KEY_USER_CREATED_AT = "created_at";

    // Singleton instance
    private static DatabaseHelper instance;
    private static SQLiteDatabase keepAliveDatabase;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create Users Table
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_USERNAME + " TEXT NOT NULL UNIQUE,"
                + KEY_USER_PASSWORD + " TEXT NOT NULL,"
                + KEY_USER_EMAIL + " TEXT NOT NULL,"
                + KEY_USER_CREATED_AT + " TEXT NOT NULL"
                + ")";
        db.execSQL(CREATE_USERS_TABLE);

        // Create Hikes Table (with GPS columns)
        String CREATE_HIKES_TABLE = "CREATE TABLE " + TABLE_HIKES + "("
                + KEY_HIKE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_HIKE_USER_ID + " INTEGER NOT NULL,"
                + KEY_HIKE_NAME + " TEXT NOT NULL,"
                + KEY_HIKE_LOCATION + " TEXT NOT NULL,"
                + KEY_HIKE_DATE + " TEXT NOT NULL,"
                + KEY_HIKE_PARKING + " INTEGER NOT NULL,"
                + KEY_HIKE_LENGTH + " REAL NOT NULL,"
                + KEY_HIKE_DIFFICULTY + " TEXT NOT NULL,"
                + KEY_HIKE_DESCRIPTION + " TEXT,"
                + KEY_HIKE_DURATION + " TEXT,"
                + KEY_HIKE_WEATHER + " TEXT,"
                + KEY_HIKE_IMAGE + " TEXT,"
                + KEY_HIKE_LATITUDE + " REAL DEFAULT 0.0,"
                + KEY_HIKE_LONGITUDE + " REAL DEFAULT 0.0,"
                + KEY_HIKE_GPS_ROUTE + " TEXT,"
                + "FOREIGN KEY(" + KEY_HIKE_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + KEY_USER_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_HIKES_TABLE);

        // Create Observations Table
        String CREATE_OBSERVATIONS_TABLE = "CREATE TABLE " + TABLE_OBSERVATIONS + "("
                + KEY_OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_OBS_HIKE_ID + " INTEGER NOT NULL,"
                + KEY_OBS_OBSERVATION + " TEXT NOT NULL,"
                + KEY_OBS_TIME + " TEXT NOT NULL,"
                + KEY_OBS_COMMENT + " TEXT,"
                + "FOREIGN KEY(" + KEY_OBS_HIKE_ID + ") REFERENCES "
                + TABLE_HIKES + "(" + KEY_HIKE_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_OBSERVATIONS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 4) {
            // Add GPS columns to existing table
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + KEY_HIKE_LATITUDE + " REAL DEFAULT 0.0");
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + KEY_HIKE_LONGITUDE + " REAL DEFAULT 0.0");
            db.execSQL("ALTER TABLE " + TABLE_HIKES + " ADD COLUMN " + KEY_HIKE_GPS_ROUTE + " TEXT");
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    public static void keepDatabaseOpenForInspection(Context context) {
        DatabaseHelper helper = getInstance(context);
        if (keepAliveDatabase == null || !keepAliveDatabase.isOpen()) {
            keepAliveDatabase = helper.getReadableDatabase();
        }
    }

    // ==================== HIKE CRUD OPERATIONS ====================

    public long addHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_HIKE_USER_ID, hike.getUserId());
        values.put(KEY_HIKE_NAME, hike.getName());
        values.put(KEY_HIKE_LOCATION, hike.getLocation());
        values.put(KEY_HIKE_DATE, hike.getDate());
        values.put(KEY_HIKE_PARKING, hike.isParkingAvailable() ? 1 : 0);
        values.put(KEY_HIKE_LENGTH, hike.getLength());
        values.put(KEY_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(KEY_HIKE_DESCRIPTION, hike.getDescription());
        values.put(KEY_HIKE_DURATION, hike.getEstimatedDuration());
        values.put(KEY_HIKE_WEATHER, hike.getWeatherCondition());
        values.put(KEY_HIKE_IMAGE, hike.getImagePath());
        values.put(KEY_HIKE_LATITUDE, hike.getLatitude());
        values.put(KEY_HIKE_LONGITUDE, hike.getLongitude());
        values.put(KEY_HIKE_GPS_ROUTE, hike.getGpsRoute());

        long id = db.insert(TABLE_HIKES, null, values);
        return id;
    }

    public Hike getHike(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_HIKES,
                null,
                KEY_HIKE_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        Hike hike = null;
        if (cursor != null && cursor.moveToFirst()) {
            hike = cursorToHike(cursor);
            cursor.close();
        }

        return hike;
    }

    public List<Hike> getAllHikes(long userId) {
        List<Hike> hikeList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_HIKES
                + " WHERE " + KEY_HIKE_USER_ID + " = " + userId
                + " ORDER BY " + KEY_HIKE_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Hike hike = cursorToHike(cursor);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return hikeList;
    }

    public int updateHike(Hike hike) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_HIKE_NAME, hike.getName());
        values.put(KEY_HIKE_LOCATION, hike.getLocation());
        values.put(KEY_HIKE_DATE, hike.getDate());
        values.put(KEY_HIKE_PARKING, hike.isParkingAvailable() ? 1 : 0);
        values.put(KEY_HIKE_LENGTH, hike.getLength());
        values.put(KEY_HIKE_DIFFICULTY, hike.getDifficulty());
        values.put(KEY_HIKE_DESCRIPTION, hike.getDescription());
        values.put(KEY_HIKE_DURATION, hike.getEstimatedDuration());
        values.put(KEY_HIKE_WEATHER, hike.getWeatherCondition());
        values.put(KEY_HIKE_IMAGE, hike.getImagePath());
        values.put(KEY_HIKE_LATITUDE, hike.getLatitude());
        values.put(KEY_HIKE_LONGITUDE, hike.getLongitude());
        values.put(KEY_HIKE_GPS_ROUTE, hike.getGpsRoute());

        int rowsAffected = db.update(TABLE_HIKES, values,
                KEY_HIKE_ID + "=?",
                new String[]{String.valueOf(hike.getId())});

        return rowsAffected;
    }

    public void deleteHike(int hikeId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, KEY_OBS_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)});
        db.delete(TABLE_HIKES, KEY_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)});
    }

    public void deleteAllHikes() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, null, null);
        db.delete(TABLE_HIKES, null, null);
    }

    public int getHikeCount() {
        String countQuery = "SELECT * FROM " + TABLE_HIKES;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    public List<Hike> searchHikesByName(String name, long userId) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_HIKES,
                null,
                KEY_HIKE_NAME + " LIKE ? AND " + KEY_HIKE_USER_ID + " = ?",
                new String[]{"%" + name + "%", String.valueOf(userId)},
                null, null,
                KEY_HIKE_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Hike hike = cursorToHike(cursor);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return hikeList;
    }

    public List<Hike> advancedSearch(String name, String location, String date, Double length, long userId) {
        List<Hike> hikeList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selection = new StringBuilder(KEY_HIKE_USER_ID + " = ? ");
        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(userId));

        if (name != null && !name.isEmpty()) {
            selection.append(" AND ").append(KEY_HIKE_NAME).append(" LIKE ? ");
            selectionArgs.add("%" + name + "%");
        }

        if (location != null && !location.isEmpty()) {
            selection.append(" AND ").append(KEY_HIKE_LOCATION).append(" LIKE ? ");
            selectionArgs.add("%" + location + "%");
        }

        if (date != null && !date.isEmpty()) {
            selection.append(" AND ").append(KEY_HIKE_DATE).append(" = ? ");
            selectionArgs.add(date);
        }

        if (length != null) {
            selection.append(" AND ").append(KEY_HIKE_LENGTH).append(" = ? ");
            selectionArgs.add(String.valueOf(length));
        }

        Cursor cursor = db.query(TABLE_HIKES,
                null,
                selection.toString(),
                selectionArgs.toArray(new String[0]),
                null, null,
                KEY_HIKE_DATE + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Hike hike = cursorToHike(cursor);
                hikeList.add(hike);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return hikeList;
    }

    // ==================== OBSERVATION CRUD OPERATIONS ====================

    public long addObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_OBS_HIKE_ID, observation.getHikeId());
        values.put(KEY_OBS_OBSERVATION, observation.getObservation());
        values.put(KEY_OBS_TIME, observation.getTime());
        values.put(KEY_OBS_COMMENT, observation.getComment());

        long id = db.insert(TABLE_OBSERVATIONS, null, values);
        return id;
    }

    public List<Observation> getObservationsByHikeId(int hikeId) {
        List<Observation> observationList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null,
                KEY_OBS_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null, null,
                KEY_OBS_TIME + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Observation observation = cursorToObservation(cursor);
                observationList.add(observation);
            } while (cursor.moveToNext());
        }

        cursor.close();
        return observationList;
    }

    public Observation getObservation(int id) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null,
                KEY_OBS_ID + "=?",
                new String[]{String.valueOf(id)},
                null, null, null);

        Observation observation = null;
        if (cursor != null && cursor.moveToFirst()) {
            observation = cursorToObservation(cursor);
            cursor.close();
        }

        return observation;
    }

    public int updateObservation(Observation observation) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(KEY_OBS_OBSERVATION, observation.getObservation());
        values.put(KEY_OBS_TIME, observation.getTime());
        values.put(KEY_OBS_COMMENT, observation.getComment());

        int rowsAffected = db.update(TABLE_OBSERVATIONS, values,
                KEY_OBS_ID + "=?",
                new String[]{String.valueOf(observation.getId())});

        return rowsAffected;
    }

    public void deleteObservation(int observationId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_OBSERVATIONS, KEY_OBS_ID + "=?",
                new String[]{String.valueOf(observationId)});
    }

    public int getObservationCount(int hikeId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_OBSERVATIONS,
                null,
                KEY_OBS_HIKE_ID + "=?",
                new String[]{String.valueOf(hikeId)},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }

    // ==================== USER CRUD OPERATIONS ====================

    public long registerUser(String username, String password, String email) {
        SQLiteDatabase db = this.getWritableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                null,
                KEY_USER_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        if (cursor.getCount() > 0) {
            cursor.close();
            return -1;
        }
        cursor.close();

        ContentValues values = new ContentValues();
        values.put(KEY_USER_USERNAME, username);
        values.put(KEY_USER_PASSWORD, password);
        values.put(KEY_USER_EMAIL, email);
        values.put(KEY_USER_CREATED_AT, getCurrentDateTime());

        long id = db.insert(TABLE_USERS, null, values);
        return id;
    }

    public long loginUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_USER_ID},
                KEY_USER_USERNAME + "=? AND " + KEY_USER_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        long userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID));
        }

        cursor.close();
        return userId;
    }

    public User getUserById(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                null,
                KEY_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }

        cursor.close();
        return user;
    }

    public boolean isUsernameExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_USER_ID},
                KEY_USER_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // ==================== HELPER METHODS ====================

    private Hike cursorToHike(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_HIKE_ID));
        long userId = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_HIKE_USER_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_NAME));
        String location = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_LOCATION));
        String date = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_DATE));
        boolean parkingAvailable = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_HIKE_PARKING)) == 1;
        double length = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HIKE_LENGTH));
        String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_DIFFICULTY));
        String description = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_DESCRIPTION));
        String duration = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_DURATION));
        String weather = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_WEATHER));
        String imagePath = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_IMAGE));

        // GPS data
        double latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HIKE_LATITUDE));
        double longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(KEY_HIKE_LONGITUDE));
        String gpsRoute = cursor.getString(cursor.getColumnIndexOrThrow(KEY_HIKE_GPS_ROUTE));

        return new Hike(id, userId, name, location, date, parkingAvailable, length,
                difficulty, description, duration, weather, imagePath, latitude, longitude, gpsRoute);
    }

    private Observation cursorToObservation(Cursor cursor) {
        int id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_OBS_ID));
        int hikeId = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_OBS_HIKE_ID));
        String observation = cursor.getString(cursor.getColumnIndexOrThrow(KEY_OBS_OBSERVATION));
        String time = cursor.getString(cursor.getColumnIndexOrThrow(KEY_OBS_TIME));
        String comment = cursor.getString(cursor.getColumnIndexOrThrow(KEY_OBS_COMMENT));

        return new Observation(id, hikeId, observation, time, comment);
    }

    private User cursorToUser(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(KEY_USER_ID));
        String username = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_USERNAME));
        String email = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL));
        String createdAt = cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_CREATED_AT));

        return new User(id, username, email, createdAt);
    }

    private String getCurrentDateTime() {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date());
    }
}