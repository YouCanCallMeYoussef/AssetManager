package com.example.assetmanager;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;

public class AssetContentProvider extends ContentProvider {

    public static final String AUTHORITY = "com.example.assetmanager.provider";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/assets");

    private static final int ASSETS = 1;
    private static final int ASSET_ID = 2;

    private static final UriMatcher uriMatcher = new UriMatcher(UriMatcher.NO_MATCH);

    static {
        uriMatcher.addURI(AUTHORITY, "assets", ASSETS);
        uriMatcher.addURI(AUTHORITY, "assets/#", ASSET_ID);
    }

    private DatabaseHelper db;

    @Override
    public boolean onCreate() {
        db = new DatabaseHelper(getContext());
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection,
                        String[] selectionArgs, String sortOrder) {
        SQLiteDatabase database = db.getReadableDatabase();

        switch (uriMatcher.match(uri)) {
            case ASSETS:
                // Return all assets
                return database.query(
                        DatabaseHelper.TABLE_ASSETS,
                        projection, selection, selectionArgs,
                        null, null, sortOrder);

            case ASSET_ID:
                // Return single asset by ID
                String id = uri.getLastPathSegment();
                return database.query(
                        DatabaseHelper.TABLE_ASSETS,
                        projection,
                        DatabaseHelper.COL_ID + "=?",
                        new String[]{id},
                        null, null, sortOrder);

            default:
                throw new IllegalArgumentException("Unknown URI: " + uri);
        }
    }

    // Read-only: insert, update, delete are not supported
    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Read-only ContentProvider");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only ContentProvider");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Read-only ContentProvider");
    }

    @Override
    public String getType(Uri uri) {
        switch (uriMatcher.match(uri)) {
            case ASSETS:
                return "vnd.android.cursor.dir/vnd." + AUTHORITY + ".assets";
            case ASSET_ID:
                return "vnd.android.cursor.item/vnd." + AUTHORITY + ".assets";
            default:
                return null;
        }
    }
}