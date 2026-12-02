package com.example.voltly;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "voltly.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "month TEXT NOT NULL, " +
                "units INTEGER NOT NULL, " +
                "total_charges REAL NOT NULL, " +
                "rebate INTEGER NOT NULL, " +
                "final_cost REAL NOT NULL)";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {
        // Future database migrations will go here.
    }

    // Insert a new electricity bill
    public long insertBill(String month,
                           int units,
                           double totalCharges,
                           int rebate,
                           double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        return db.insert(TABLE_BILLS, null, values);
    }

    // Retrieve all saved bills
    public Cursor getAllBills() {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills ORDER BY id DESC",
                null
        );
    }

    // Retrieve one bill by ID
    public Cursor getBillById(int id) {
        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills WHERE id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Update an existing bill
    public int updateBill(int id,
                          String month,
                          int units,
                          double totalCharges,
                          int rebate,
                          double finalCost) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("month", month);
        values.put("units", units);
        values.put("total_charges", totalCharges);
        values.put("rebate", rebate);
        values.put("final_cost", finalCost);

        return db.update(
                TABLE_BILLS,
                values,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }

    // Delete a bill
    public int deleteBill(int id) {
        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                "id = ?",
                new String[]{String.valueOf(id)}
        );
    }
}

