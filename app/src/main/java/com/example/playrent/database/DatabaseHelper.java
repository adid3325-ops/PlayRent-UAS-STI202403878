package com.example.playrent.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.playrent.model.PlayStationUnit;
import com.example.playrent.model.RentalTransaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "playrent.db";
    private static final int DATABASE_VERSION = 2; // Diubah ke 2 agar tabel otomatis diperbarui

    public static final String TABLE_UNITS = "units";
    public static final String COL_UNIT_ID = "id";
    public static final String COL_UNIT_CODE = "unit_code";
    public static final String COL_PS_TYPE = "ps_type";
    public static final String COL_UNIT_STATUS = "status";

    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COL_TRANS_ID = "id";
    public static final String COL_CUSTOMER_NAME = "customer_name";
    public static final String COL_TRANS_UNIT_CODE = "unit_code";
    public static final String COL_TRANS_PS_TYPE = "ps_type";
    public static final String COL_SERVICE_TYPE = "service_type";
    public static final String COL_DURATION_HOURS = "duration_hours";
    public static final String COL_START_TIME = "start_time";
    public static final String COL_END_TIME = "end_time";
    public static final String COL_TOTAL_COST = "total_cost";
    public static final String COL_TRANS_STATUS = "status";

    public static final String TABLE_RATES = "rates";
    public static final String COL_RATE_PS_TYPE = "ps_type";
    public static final String COL_HOURLY_RATE = "hourly_rate";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUnits = "CREATE TABLE " + TABLE_UNITS + " (" +
                COL_UNIT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_UNIT_CODE + " TEXT UNIQUE, " +
                COL_PS_TYPE + " TEXT, " +
                COL_UNIT_STATUS + " TEXT)";
        db.execSQL(createUnits);

        String createTransactions = "CREATE TABLE " + TABLE_TRANSACTIONS + " (" +
                COL_TRANS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_CUSTOMER_NAME + " TEXT, " +
                COL_TRANS_UNIT_CODE + " TEXT, " +
                COL_TRANS_PS_TYPE + " TEXT, " +
                COL_SERVICE_TYPE + " TEXT, " +
                COL_DURATION_HOURS + " INTEGER, " +
                COL_START_TIME + " INTEGER, " +
                COL_END_TIME + " INTEGER, " +
                COL_TOTAL_COST + " INTEGER, " +
                COL_TRANS_STATUS + " TEXT)";
        db.execSQL(createTransactions);

        String createRates = "CREATE TABLE " + TABLE_RATES + " (" +
                COL_RATE_PS_TYPE + " TEXT PRIMARY KEY, " +
                COL_HOURLY_RATE + " INTEGER)";
        db.execSQL(createRates);

        seedInitialUnits(db);
        seedInitialRates(db);
    }

    private void seedInitialUnits(SQLiteDatabase db) {
        for (int i = 1; i <= 10; i++) {
            insertInitialUnit(db, String.format(Locale.US, "PS3-%02d", i), "PS3");
        }
        for (int i = 1; i <= 10; i++) {
            insertInitialUnit(db, String.format(Locale.US, "PS4-%02d", i), "PS4");
        }
        for (int i = 1; i <= 5; i++) {
            insertInitialUnit(db, String.format(Locale.US, "PS5-%02d", i), "PS5");
        }
    }

    private void insertInitialUnit(SQLiteDatabase db, String code, String type) {
        ContentValues values = new ContentValues();
        values.put(COL_UNIT_CODE, code);
        values.put(COL_PS_TYPE, type);
        values.put(COL_UNIT_STATUS, "Tersedia");
        db.insert(TABLE_UNITS, null, values);
    }

    private void seedInitialRates(SQLiteDatabase db) {
        insertInitialRate(db, "PS3", 5000);
        insertInitialRate(db, "PS4", 10000);
        insertInitialRate(db, "PS5", 15000);
    }

    private void insertInitialRate(SQLiteDatabase db, String type, int rate) {
        ContentValues values = new ContentValues();
        values.put(COL_RATE_PS_TYPE, type);
        values.put(COL_HOURLY_RATE, rate);
        db.insert(TABLE_RATES, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_UNITS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSACTIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATES);
        onCreate(db);
    }

    public List<PlayStationUnit> getAllUnits(String filterType) {
        List<PlayStationUnit> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (filterType == null || filterType.equals("ALL")) {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_UNITS + " ORDER BY " + COL_UNIT_ID + " ASC", null);
        } else {
            cursor = db.rawQuery("SELECT * FROM " + TABLE_UNITS + " WHERE " + COL_PS_TYPE + " = ? ORDER BY " + COL_UNIT_ID + " ASC", new String[]{filterType});
        }

        if (cursor.moveToFirst()) {
            do {
                list.add(new PlayStationUnit(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_UNIT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_UNIT_CODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_PS_TYPE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_UNIT_STATUS))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<String> getAvailableUnitCodesByType(String psType) {
        List<String> codes = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT " + COL_UNIT_CODE + " FROM " + TABLE_UNITS +
                        " WHERE " + COL_PS_TYPE + " = ? AND " + COL_UNIT_STATUS + " = 'Tersedia' ORDER BY " + COL_UNIT_ID + " ASC",
                new String[]{psType}
        );
        if (cursor.moveToFirst()) {
            do {
                codes.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return codes;
    }

    public int getUnitCountByStatus(String status) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor;
        if (status == null) {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_UNITS, null);
        } else {
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_UNITS + " WHERE " + COL_UNIT_STATUS + " = ?", new String[]{status});
        }
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public boolean startRental(String customerName, String unitCode, String psType,
                               String serviceType, int durationHours, long startTime,
                               long endTime, int totalCost) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues transValues = new ContentValues();
            transValues.put(COL_CUSTOMER_NAME, customerName);
            transValues.put(COL_TRANS_UNIT_CODE, unitCode);
            transValues.put(COL_TRANS_PS_TYPE, psType);
            transValues.put(COL_SERVICE_TYPE, serviceType);
            transValues.put(COL_DURATION_HOURS, durationHours);
            transValues.put(COL_START_TIME, startTime);
            transValues.put(COL_END_TIME, endTime);
            transValues.put(COL_TOTAL_COST, totalCost);
            transValues.put(COL_TRANS_STATUS, "Aktif");

            long rowId = db.insert(TABLE_TRANSACTIONS, null, transValues);
            if (rowId == -1) return false;

            ContentValues unitValues = new ContentValues();
            unitValues.put(COL_UNIT_STATUS, "Digunakan");
            db.update(TABLE_UNITS, unitValues, COL_UNIT_CODE + " = ?", new String[]{unitCode});

            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    public void returnUnit(int transactionId, String unitCode) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues transValues = new ContentValues();
            transValues.put(COL_TRANS_STATUS, "Selesai");
            db.update(TABLE_TRANSACTIONS, transValues, COL_TRANS_ID + " = ?", new String[]{String.valueOf(transactionId)});

            ContentValues unitValues = new ContentValues();
            unitValues.put(COL_UNIT_STATUS, "Tersedia");
            db.update(TABLE_UNITS, unitValues, COL_UNIT_CODE + " = ?", new String[]{unitCode});

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<RentalTransaction> getActiveRentals() {
        List<RentalTransaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS + " WHERE " + COL_TRANS_STATUS + " = 'Aktif' ORDER BY " + COL_END_TIME + " ASC",
                null
        );
        if (cursor.moveToFirst()) {
            do {
                list.add(extractTransactionFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public List<RentalTransaction> getAllTransactions() {
        List<RentalTransaction> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TRANSACTIONS + " ORDER BY " + COL_TRANS_ID + " DESC",
                null
        );
        if (cursor.moveToFirst()) {
            do {
                list.add(extractTransactionFromCursor(cursor));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getTotalRevenue() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_TOTAL_COST + ") FROM " + TABLE_TRANSACTIONS, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    private RentalTransaction extractTransactionFromCursor(Cursor cursor) {
        return new RentalTransaction(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRANS_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CUSTOMER_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_UNIT_CODE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_PS_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SERVICE_TYPE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_DURATION_HOURS)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_START_TIME)),
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_END_TIME)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_TOTAL_COST)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TRANS_STATUS))
        );
    }

    public int getHourlyRate(String psType) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + COL_HOURLY_RATE + " FROM " + TABLE_RATES + " WHERE " + COL_RATE_PS_TYPE + " = ?", new String[]{psType});
        int rate = 0;
        if (cursor.moveToFirst()) {
            rate = cursor.getInt(0);
        }
        cursor.close();
        return rate;
    }

    public void updateHourlyRate(String psType, int newRate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_HOURLY_RATE, newRate);
        db.update(TABLE_RATES, values, COL_RATE_PS_TYPE + " = ?", new String[]{psType});
    }
}