package com.example.camera.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.camera.model.MediaItem;

import java.util.ArrayList;
import java.util.List;

public class MediaDao {

    private MediaDatabaseHelper dbHelper;

    public MediaDao(Context context) {
        dbHelper = new MediaDatabaseHelper(context);
    }

    public void insertMedia(String path, int type) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(MediaDatabaseHelper.COLUMN_PATH, path);
        values.put(MediaDatabaseHelper.COLUMN_TYPE, type);
        values.put(MediaDatabaseHelper.COLUMN_TIMESTAMP, System.currentTimeMillis());
        db.insert(MediaDatabaseHelper.TABLE_NAME, null, values);
        db.close();
    }

    public void deleteMedia(long id) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        db.delete(MediaDatabaseHelper.TABLE_NAME, MediaDatabaseHelper.COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }
    
    public String getLastMediaPath() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(MediaDatabaseHelper.TABLE_NAME, new String[]{MediaDatabaseHelper.COLUMN_PATH}, null, null, null, null, MediaDatabaseHelper.COLUMN_TIMESTAMP + " DESC", "1");
        if (cursor != null && cursor.moveToFirst()) {
            String path = cursor.getString(0);
            cursor.close();
            return path;
        }
        return null;
    }

    public List<MediaItem> getAllMedia() {
        return getMediaByType(-1);
    }

    public List<MediaItem> getImages() {
        return getMediaByType(0);
    }

    public List<MediaItem> getVideos() {
        return getMediaByType(1);
    }

    private List<MediaItem> getMediaByType(int typeFilter) {
        List<MediaItem> mediaList = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        String selection = null;
        String[] selectionArgs = null;
        
        if (typeFilter != -1) {
            selection = MediaDatabaseHelper.COLUMN_TYPE + "=?";
            selectionArgs = new String[]{String.valueOf(typeFilter)};
        }

        Cursor cursor = db.query(MediaDatabaseHelper.TABLE_NAME, null, selection, selectionArgs, null, null, MediaDatabaseHelper.COLUMN_TIMESTAMP + " DESC");

        if (cursor != null) {
            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaDatabaseHelper.COLUMN_ID));
                String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaDatabaseHelper.COLUMN_PATH));
                int type = cursor.getInt(cursor.getColumnIndexOrThrow(MediaDatabaseHelper.COLUMN_TYPE));
                long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(MediaDatabaseHelper.COLUMN_TIMESTAMP));
                mediaList.add(new MediaItem(id, path, type, timestamp));
            }
            cursor.close();
        }
        return mediaList;
    }
}
