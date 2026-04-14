package com.example.voiceassist.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.voiceassist.MasterDevice;

import java.util.ArrayList;
import java.util.List;

public class SqliteDb extends SQLiteOpenHelper {
    private static final String DB_NAME = "voice_assist.db";
    private static final int DB_VERSION = 1;


    private static final String TABLE_MASTER = "Master";


    private static final String COL_ID = "ID";
    private static final String COL_NAME = "NAME";
    private static final String COL_ADD = "ADDR";


    public SqliteDb(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }


    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MASTER);
        onCreate(db);
    }


    public boolean insertMaster(MasterDevice master) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ID, master.getMasterId());
        cv.put(COL_NAME, master.getName());
        cv.put(COL_ADD, master.getAddress());

        long result = db.insert(TABLE_MASTER, null, cv);
        return result != -1;
    }

    // Xoá Master theo ID
    public boolean deleteMaster(String id) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_MASTER, COL_ID + "=?", new String[]{id});
        return rows > 0;
    }

    public boolean updateMaster(MasterDevice master) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_NAME, master.getName());
        cv.put(COL_ADD, master.getAddress());

        int rows = db.update(
                TABLE_MASTER,
                cv,
                COL_ID + "=?",
                new String[]{master.getMasterId()}
        );
        return rows > 0;
    }


    public List<MasterDevice> getAllMaster() {
        List<MasterDevice> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MASTER,
                null
        );

        if (cursor.moveToFirst()) {
            do {
                String id = cursor.getString(cursor.getColumnIndexOrThrow(COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                String add = cursor.getString(cursor.getColumnIndexOrThrow(COL_ADD));

                list.add(new MasterDevice(id, name, add,false,null,null));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    public MasterDevice getMasterById(String id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(
                TABLE_MASTER,
                null,
                COL_ID + "=?",
                new String[]{id},
                null,
                null,
                null
        );

        if (cursor.moveToFirst()) {
            MasterDevice master = new MasterDevice(
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_ADD)),
                    false,
                    null,
                    null
            );
            cursor.close();
            return master;
        }

        return null;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_MASTER + " (" +
                COL_ID + " TEXT PRIMARY KEY," +
                COL_NAME + " TEXT NOT NULL," +
                COL_ADD + " TEXT NOT NULL)";
        db.execSQL(sql);
    }
}
