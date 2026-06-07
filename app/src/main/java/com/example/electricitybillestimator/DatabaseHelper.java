package com.example.electricitybillestimator;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "electricity.db";
    public static final String TABLE_NAME = "bill";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE bill (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "month TEXT," +
                        "unit_used INTEGER," +
                        "rebate INTEGER," +
                        "total_charges REAL," +
                        "final_cost REAL)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bill");
        onCreate(db);
    }

    public boolean insertData(String month,
                              int unit,
                              int rebate,
                              double total,
                              double finalCost)
    {
        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues cv =
                new ContentValues();

        cv.put("month", month);
        cv.put("unit_used", unit);
        cv.put("rebate", rebate);
        cv.put("total_charges", total);
        cv.put("final_cost", finalCost);

        long result =
                db.insert(TABLE_NAME,
                        null,
                        cv);

        return result != -1;
    }

    public Cursor getAllData()
    {
        SQLiteDatabase db =
                this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bill",
                null);
    }

    public Cursor getOneData(String id)
    {
        SQLiteDatabase db =
                this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bill WHERE id=?",
                new String[]{id});
    }

    public boolean updateData(String id,
                              String month,
                              int unit,
                              int rebate,
                              double total,
                              double finalCost)
    {
        SQLiteDatabase db =
                this.getWritableDatabase();

        ContentValues cv =
                new ContentValues();

        cv.put("month", month);
        cv.put("unit_used", unit);
        cv.put("rebate", rebate);
        cv.put("total_charges", total);
        cv.put("final_cost", finalCost);

        int result =
                db.update(
                        TABLE_NAME,
                        cv,
                        "id=?",
                        new String[]{id});

        return result > 0;
    }

    public boolean deleteData(String id)
    {
        SQLiteDatabase db =
                this.getWritableDatabase();

        int result =
                db.delete(
                        TABLE_NAME,
                        "id=?",
                        new String[]{id});

        return result > 0;
    }
}