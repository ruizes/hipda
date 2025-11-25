package net.jejer.hipda.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import net.jejer.hipda.ui.HiApplication;

/**
 * Database helper for thread detail caching
 */
public class ThreadDetailDBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "thread_detail.db";
    public static final String TABLE_NAME = "ThreadDetails";

    private static final String THREAD_DETAIL_TABLE_CREATE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "tid TEXT PRIMARY KEY, " +
                    "title TEXT, " +
                    "content TEXT, " +
                    "author TEXT, " +
                    "author_uid TEXT, " +
                    "post_time TEXT, " +
                    "last_update_time NUMERIC, " +
                    "total_pages INTEGER, " +
                    "total_replies INTEGER, " +
                    "cached_pages TEXT, " +
                    "ai_summary TEXT);";

    private static ThreadDetailDBHelper instance;

    ThreadDetailDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized ThreadDetailDBHelper getHelper() {
        if (instance == null)
            instance = new ThreadDetailDBHelper(HiApplication.getAppContext());

        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(THREAD_DETAIL_TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle database upgrades if needed
    }
}