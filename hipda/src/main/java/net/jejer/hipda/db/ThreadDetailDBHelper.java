package net.jejer.hipda.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import net.jejer.hipda.ui.HiApplication;

/**
 * 帖子详情数据库帮助类
 * Created by GreenSkinMonster on 2023-10-01.
 */
public class ThreadDetailDBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "thread_detail.db";
    public static final String TABLE_NAME = "thread_details";

    private static final String THREAD_DETAILS_TABLE_CREATE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "tid TEXT, " +
                    "page INTEGER, " +
                    "post_id TEXT PRIMARY KEY, " +
                    "author TEXT, " +
                    "uid TEXT, " +
                    "avatar_url TEXT, " +
                    "time_post TEXT, " +
                    "floor INTEGER, " +
                    "post_status TEXT, " +
                    "content TEXT, " +
                    "last_update_time INTEGER" +
            ");";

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
        sqLiteDatabase.execSQL(THREAD_DETAILS_TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级逻辑
    }
}
