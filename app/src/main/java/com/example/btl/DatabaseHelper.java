package com.example.btl;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "NutritionManager.db";
    private static final int DATABASE_VERSION = 9;

    // Users Table
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USER_NAME = "username";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_USER_GENDER = "gender";
    public static final String COLUMN_USER_AGE = "age";
    public static final String COLUMN_USER_HEIGHT = "height";
    public static final String COLUMN_USER_WEIGHT = "weight";
    public static final String COLUMN_USER_GOAL = "goal";

    // Dishes Table
    public static final String TABLE_DISHES = "dishes";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_CALORIES = "calories";
    public static final String COLUMN_PROTEIN = "protein";
    public static final String COLUMN_CARBS = "carbs";
    public static final String COLUMN_FAT = "fat";
    public static final String COLUMN_INGREDIENTS = "ingredients";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_IMAGE_PATH = "image_path";
    public static final String COLUMN_DISH_TYPE = "dish_type";
    public static final String COLUMN_DISH_USER_ID = "fk_user_id";
    public static final String COLUMN_WEIGHT = "weight_grams";
    public static final String COLUMN_CALORIES_PER_100G = "calories_per_100g";

    // Weight Logs Table
    public static final String TABLE_WEIGHT_LOGS = "weight_logs";
    public static final String COLUMN_LOG_ID = "log_id";
    public static final String COLUMN_LOG_USER_ID = "log_user_id";
    public static final String COLUMN_LOG_WEIGHT = "log_weight";
    public static final String COLUMN_LOG_DATE = "log_date";

    // Sleep Logs Table
    public static final String TABLE_SLEEP_LOGS = "sleep_logs";
    public static final String COLUMN_SLEEP_ID = "sleep_id";
    public static final String COLUMN_SLEEP_USER_ID = "sleep_user_id";
    public static final String COLUMN_SLEEP_HOURS = "hours";
    public static final String COLUMN_SLEEP_DATE = "sleep_date";

    // Exercise Table
    public static final String TABLE_EXERCISES = "exercises";
    public static final String COLUMN_EXE_ID = "exe_id";
    public static final String COLUMN_EXE_NAME = "exe_name";
    public static final String COLUMN_EXE_BURNED = "exe_burned";
    public static final String COLUMN_EXE_DATE = "exe_date";
    public static final String COLUMN_EXE_USER_ID = "exe_user_id";

    // Chat History Table (MỚI)
    public static final String TABLE_CHAT = "chat_history";
    public static final String COLUMN_CHAT_ID = "chat_id";
    public static final String COLUMN_CHAT_USER_ID = "chat_user_id";
    public static final String COLUMN_CHAT_MESSAGE = "message";
    public static final String COLUMN_CHAT_IS_AI = "is_ai";
    public static final String COLUMN_CHAT_DATE = "chat_date";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (" +
                COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_USER_NAME + " TEXT UNIQUE, " +
                COLUMN_USER_PASSWORD + " TEXT, " +
                COLUMN_USER_GENDER + " TEXT, " +
                COLUMN_USER_AGE + " INTEGER, " +
                COLUMN_USER_HEIGHT + " INTEGER, " +
                COLUMN_USER_WEIGHT + " INTEGER, " +
                COLUMN_USER_GOAL + " TEXT DEFAULT 'Duy trì'" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_DISHES + " (" +
                COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_NAME + " TEXT, " +
                COLUMN_CALORIES + " INTEGER, " +
                COLUMN_PROTEIN + " INTEGER DEFAULT 0, " +
                COLUMN_CARBS + " INTEGER DEFAULT 0, " +
                COLUMN_FAT + " INTEGER DEFAULT 0, " +
                COLUMN_INGREDIENTS + " TEXT, " +
                COLUMN_DATE + " TEXT, " +
                COLUMN_IMAGE_PATH + " TEXT, " +
                COLUMN_DISH_TYPE + " TEXT, " +
                COLUMN_DISH_USER_ID + " INTEGER, " +
                COLUMN_WEIGHT + " REAL DEFAULT 0, " +
                COLUMN_CALORIES_PER_100G + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY(" + COLUMN_DISH_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_WEIGHT_LOGS + " (" +
                COLUMN_LOG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_LOG_USER_ID + " INTEGER, " +
                COLUMN_LOG_WEIGHT + " REAL, " +
                COLUMN_LOG_DATE + " TEXT" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_SLEEP_LOGS + " (" +
                COLUMN_SLEEP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_SLEEP_USER_ID + " INTEGER, " +
                COLUMN_SLEEP_HOURS + " REAL, " +
                COLUMN_SLEEP_DATE + " TEXT" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_EXERCISES + " (" +
                COLUMN_EXE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_EXE_USER_ID + " INTEGER, " +
                COLUMN_EXE_NAME + " TEXT, " +
                COLUMN_EXE_BURNED + " INTEGER, " +
                COLUMN_EXE_DATE + " TEXT" +
                ");");

        db.execSQL("CREATE TABLE " + TABLE_CHAT + " (" +
                COLUMN_CHAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COLUMN_CHAT_USER_ID + " INTEGER, " +
                COLUMN_CHAT_MESSAGE + " TEXT, " +
                COLUMN_CHAT_IS_AI + " INTEGER DEFAULT 0, " +
                COLUMN_CHAT_DATE + " TEXT" +
                ");");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 8) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_EXERCISES + " (" +
                    COLUMN_EXE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_EXE_USER_ID + " INTEGER, " +
                    COLUMN_EXE_NAME + " TEXT, " +
                    COLUMN_EXE_BURNED + " INTEGER, " +
                    COLUMN_EXE_DATE + " TEXT" +
                    ");");
        }
        if (oldVersion < 9) {
            db.execSQL("ALTER TABLE " + TABLE_DISHES + " ADD COLUMN " + COLUMN_WEIGHT + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_DISHES + " ADD COLUMN " + COLUMN_CALORIES_PER_100G + " INTEGER DEFAULT 0");
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CHAT + " (" +
                    COLUMN_CHAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_CHAT_USER_ID + " INTEGER, " +
                    COLUMN_CHAT_MESSAGE + " TEXT, " +
                    COLUMN_CHAT_IS_AI + " INTEGER DEFAULT 0, " +
                    COLUMN_CHAT_DATE + " TEXT" +
                    ");");
        }
    }

    // ==================== USER METHODS ====================
    public boolean registerUser(String username, String password, String gender, int age, int height, int weight) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, username);
        values.put(COLUMN_USER_PASSWORD, password);
        values.put(COLUMN_USER_GENDER, gender);
        values.put(COLUMN_USER_AGE, age);
        values.put(COLUMN_USER_HEIGHT, height);
        values.put(COLUMN_USER_WEIGHT, weight);
        return db.insert(TABLE_USERS, null, values) != -1;
    }

    public boolean updateUser(int userId, String gender, int age, int height, int weight, String goal) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_GENDER, gender);
        values.put(COLUMN_USER_AGE, age);
        values.put(COLUMN_USER_HEIGHT, height);
        values.put(COLUMN_USER_WEIGHT, weight);
        values.put(COLUMN_USER_GOAL, goal);
        return db.update(TABLE_USERS, values, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}) > 0;
    }

    public Cursor getUserData(int userId) {
        return getReadableDatabase().query(TABLE_USERS, null, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)}, null, null, null);
    }

    public int checkUser(String username, String password) {
        Cursor cursor = getReadableDatabase().query(TABLE_USERS, new String[]{COLUMN_USER_ID},
                COLUMN_USER_NAME + "=? AND " + COLUMN_USER_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);
        int id = -1;
        if (cursor.moveToFirst()) id = cursor.getInt(0);
        cursor.close();
        return id;
    }

    // ==================== DISH METHODS ====================
    public long addDish(Dish dish) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, dish.getName());
        values.put(COLUMN_CALORIES, dish.getCalories());
        values.put(COLUMN_PROTEIN, dish.getProtein());
        values.put(COLUMN_CARBS, dish.getCarbs());
        values.put(COLUMN_FAT, dish.getFat());
        values.put(COLUMN_INGREDIENTS, dish.getIngredients());
        values.put(COLUMN_DATE, dish.getDate());
        values.put(COLUMN_IMAGE_PATH, dish.getImagePath());
        values.put(COLUMN_DISH_TYPE, dish.getDishType());
        values.put(COLUMN_DISH_USER_ID, dish.getUserId());
        values.put(COLUMN_WEIGHT, dish.getWeightGrams());
        values.put(COLUMN_CALORIES_PER_100G, dish.getCaloriesPer100g());
        return db.insert(TABLE_DISHES, null, values);
    }

    public List<Dish> getDishesByDateAndUser(String date, int userId) {
        List<Dish> list = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABLE_DISHES, null,
                COLUMN_DATE + "=? AND " + COLUMN_DISH_USER_ID + "=?",
                new String[]{date, String.valueOf(userId)}, null, null, COLUMN_ID + " DESC");
        if (cursor.moveToFirst()) {
            do {
                Dish d = new Dish();
                d.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID)));
                d.setName(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)));
                d.setCalories(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CALORIES)));
                d.setProtein(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_PROTEIN)));
                d.setCarbs(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CARBS)));
                d.setFat(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_FAT)));
                d.setIngredients(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_INGREDIENTS)));
                d.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                d.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)));
                d.setDishType(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DISH_TYPE)));
                d.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DISH_USER_ID)));

                int weightIdx = cursor.getColumnIndex(COLUMN_WEIGHT);
                if (weightIdx >= 0) d.setWeightGrams(cursor.getDouble(weightIdx));

                int cal100Idx = cursor.getColumnIndex(COLUMN_CALORIES_PER_100G);
                if (cal100Idx >= 0) d.setCaloriesPer100g(cursor.getInt(cal100Idx));

                list.add(d);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public void deleteDish(int id) {
        getWritableDatabase().delete(TABLE_DISHES, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
    }

    // ==================== EXERCISE METHODS ====================
    public void addExercise(int userId, String name, int burned, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_EXE_USER_ID, userId);
        v.put(COLUMN_EXE_NAME, name);
        v.put(COLUMN_EXE_BURNED, burned);
        v.put(COLUMN_EXE_DATE, date);
        db.insert(TABLE_EXERCISES, null, v);
    }

    public int getBurnedCaloriesByDate(int userId, String date) {
        Cursor cursor = getReadableDatabase().query(TABLE_EXERCISES,
                new String[]{"SUM(" + COLUMN_EXE_BURNED + ")"},
                COLUMN_EXE_DATE + "=? AND " + COLUMN_EXE_USER_ID + "=?",
                new String[]{date, String.valueOf(userId)}, null, null, null);
        int burned = 0;
        if (cursor.moveToFirst()) burned = cursor.getInt(0);
        cursor.close();
        return burned;
    }

    // ==================== HEALTH LOGS ====================
    public void logWeight(int userId, double weight, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_LOG_USER_ID, userId);
        v.put(COLUMN_LOG_WEIGHT, weight);
        v.put(COLUMN_LOG_DATE, date);
        db.insert(TABLE_WEIGHT_LOGS, null, v);
        ContentValues uv = new ContentValues();
        uv.put(COLUMN_USER_WEIGHT, (int)weight);
        db.update(TABLE_USERS, uv, COLUMN_USER_ID + "=?", new String[]{String.valueOf(userId)});
    }

    public void logSleep(int userId, double hours, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_SLEEP_USER_ID, userId);
        v.put(COLUMN_SLEEP_HOURS, hours);
        v.put(COLUMN_SLEEP_DATE, date);
        db.insertWithOnConflict(TABLE_SLEEP_LOGS, null, v, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public double getSleepByDate(int userId, String date) {
        Cursor cursor = getReadableDatabase().query(TABLE_SLEEP_LOGS,
                new String[]{COLUMN_SLEEP_HOURS},
                COLUMN_SLEEP_USER_ID + "=? AND " + COLUMN_SLEEP_DATE + "=?",
                new String[]{String.valueOf(userId), date}, null, null, null);
        double hours = 0;
        if (cursor.moveToFirst()) hours = cursor.getDouble(0);
        cursor.close();
        return hours;
    }

    // ==================== CHAT METHODS (MỚI) ====================
    public void saveChatMessage(int userId, String message, boolean isAI, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues v = new ContentValues();
        v.put(COLUMN_CHAT_USER_ID, userId);
        v.put(COLUMN_CHAT_MESSAGE, message);
        v.put(COLUMN_CHAT_IS_AI, isAI ? 1 : 0);
        v.put(COLUMN_CHAT_DATE, date);
        db.insert(TABLE_CHAT, null, v);
    }

    public List<ChatMessage> getChatHistory(int userId) {
        List<ChatMessage> list = new ArrayList<>();
        Cursor cursor = getReadableDatabase().query(TABLE_CHAT, null,
                COLUMN_CHAT_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, COLUMN_CHAT_ID + " ASC");
        if (cursor.moveToFirst()) {
            do {
                ChatMessage msg = new ChatMessage(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHAT_MESSAGE)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CHAT_IS_AI)) == 1,
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CHAT_DATE))
                );
                list.add(msg);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }
    // CẬP NHẬT món ăn
    public void updateDish(int dishId, String name, int calories, int protein, int carbs, int fat,
                           String ingredients, String imagePath, double weight, int caloriesPer100g) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_NAME, name);
        values.put(COLUMN_CALORIES, calories);
        values.put(COLUMN_PROTEIN, protein);
        values.put(COLUMN_CARBS, carbs);
        values.put(COLUMN_FAT, fat);
        values.put(COLUMN_INGREDIENTS, ingredients);
        values.put(COLUMN_IMAGE_PATH, imagePath);
        values.put(COLUMN_WEIGHT, weight);
        values.put(COLUMN_CALORIES_PER_100G, caloriesPer100g);
        db.update(TABLE_DISHES, values, COLUMN_ID + "=?", new String[]{String.valueOf(dishId)});
    }
}