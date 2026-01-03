package com.example.studenthub.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class CourseDbHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "student_hub.db";
    private static final int DATABASE_VERSION = 1;

    private static final String SQL_CREATE_COURSE_TABLE =
            "CREATE TABLE " + CourseContract.CourseEntry.TABLE_NAME + " (" +
                    CourseContract.CourseEntry._ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    CourseContract.CourseEntry.COLUMN_COURSE_NAME + " TEXT NOT NULL, " +
                    CourseContract.CourseEntry.COLUMN_CREDITS + " INTEGER, " +
                    CourseContract.CourseEntry.COLUMN_SEMESTER + " TEXT);";

    public CourseDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_COURSE_TABLE);
        Log.i("DB_HELPER", "Database table created for the first time.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Migration logic would go here
        }

        db.execSQL("DROP TABLE IF EXISTS " + CourseContract.CourseEntry.TABLE_NAME);
        onCreate(db);
    }
}