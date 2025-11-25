package net.jejer.hipda.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import net.jejer.hipda.ui.HiApplication;

/**
 * Database helper for reply caching
 */
public class ReplyDBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "reply.db";
    public static final String TABLE_NAME = "Replies";

    private static final String REPLY_TABLE_CREATE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "tid TEXT, " +
                    "pid TEXT, " +
                    "floor INTEGER, " +
                    "author TEXT, " +
                    "author_uid TEXT, " +
                    "post_time TEXT, " +
                    "content TEXT, " +
                    "page INTEGER, " +
                    "is_hot INTEGER DEFAULT 0, " +
                    "FOREIGN KEY(tid) REFERENCES ThreadDetails(tid));";

    private static ReplyDBHelper instance;

    ReplyDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized ReplyDBHelper getHelper() {
        if (instance == null)
            instance = new ReplyDBHelper(HiApplication.getAppContext());

        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(REPLY_TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Handle database upgrades if needed
    }
}