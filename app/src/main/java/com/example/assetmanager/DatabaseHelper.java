package com.example.assetmanager;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "assets.db";
    private static final int DB_VERSION = 1;

    public static final String TABLE_ASSETS = "assets";
    public static final String COL_ID = "id";
    public static final String COL_NAME = "name";
    public static final String COL_TYPE = "type";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_DATE_CREATED = "date_created";
    public static final String COL_DATE_MODIFIED = "date_modified";
    public static final String COL_DATE_CONSULTED = "date_consulted";
    public static final String COL_DATE_DELETED = "date_deleted";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_ASSETS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAME + " TEXT NOT NULL, " +
                COL_TYPE + " TEXT, " +
                COL_DESCRIPTION + " TEXT, " +
                COL_DATE_CREATED + " TEXT, " +
                COL_DATE_MODIFIED + " TEXT, " +
                COL_DATE_CONSULTED + " TEXT, " +
                COL_DATE_DELETED + " TEXT)";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ASSETS);
        onCreate(db);
    }

    // Helper to get current datetime
    private String getCurrentDate() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                .format(new Date());
    }

    // CREATE
    public long addAsset(Asset asset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, asset.getName());
        values.put(COL_TYPE, asset.getType());
        values.put(COL_DESCRIPTION, asset.getDescription());
        values.put(COL_DATE_CREATED, getCurrentDate());
        long id = db.insert(TABLE_ASSETS, null, values);
        db.close();
        return id;
    }

    // READ ALL
    public List<Asset> getAllAssets() {
        List<Asset> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ASSETS, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Asset a = cursorToAsset(cursor);
                // Update date consulted
                updateDateConsulted(a.getId());
                list.add(a);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // READ ONE by ID
    public Asset getAssetById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ASSETS, null, COL_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Asset asset = null;
        if (cursor.moveToFirst()) {
            asset = cursorToAsset(cursor);
            updateDateConsulted(id);
        }
        cursor.close();
        db.close();
        return asset;
    }

    // READ ONE by NAME
    public Asset getAssetByName(String name) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_ASSETS, null, COL_NAME + "=?",
                new String[]{name}, null, null, null);
        Asset asset = null;
        if (cursor.moveToFirst()) {
            asset = cursorToAsset(cursor);
            updateDateConsulted(asset.getId());
        }
        cursor.close();
        db.close();
        return asset;
    }

    // UPDATE
    public int updateAsset(Asset asset) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAME, asset.getName());
        values.put(COL_TYPE, asset.getType());
        values.put(COL_DESCRIPTION, asset.getDescription());
        values.put(COL_DATE_MODIFIED, getCurrentDate());
        int rows = db.update(TABLE_ASSETS, values, COL_ID + "=?",
                new String[]{String.valueOf(asset.getId())});
        db.close();
        return rows;
    }

    // DELETE
    public void deleteAsset(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DATE_DELETED, getCurrentDate());
        db.update(TABLE_ASSETS, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.delete(TABLE_ASSETS, COL_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Update date consulted
    private void updateDateConsulted(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DATE_CONSULTED, getCurrentDate());
        db.update(TABLE_ASSETS, values, COL_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    // Get most recent dates across all operations
    public String getMostRecentDate(String column) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT MAX(" + column + ") FROM " + TABLE_ASSETS, null);
        String date = null;
        if (cursor.moveToFirst()) date = cursor.getString(0);
        cursor.close();
        db.close();
        return date;
    }

    // Convert cursor row to Asset object
    private Asset cursorToAsset(Cursor cursor) {
        return new Asset(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_CREATED)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_MODIFIED)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_CONSULTED)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_DELETED))
        );
    }
}