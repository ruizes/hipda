package net.jejer.hipda.db;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import net.jejer.hipda.ui.HiApplication;

/**
 * 帖子内容缓存数据库帮助类
 * Created by GreenSkinMonster on 2024-05-20.
 */
public class ThreadCacheDBHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "thread_cache.db";
    public static final String TABLE_NAME = "ThreadCache";

    private static final String THREAD_CACHE_TABLE_CREATE = 
            "CREATE TABLE " + TABLE_NAME + " (" +
                    "tid TEXT PRIMARY KEY, " +
                    "title TEXT, " +
                    "max_page INTEGER, " +
                    "last_updated NUMERIC, " +
                    "content TEXT);";

    private static ThreadCacheDBHelper instance;

    ThreadCacheDBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    public static synchronized ThreadCacheDBHelper getHelper() {
        if (instance == null)
            instance = new ThreadCacheDBHelper(HiApplication.getAppContext());

        return instance;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(THREAD_CACHE_TABLE_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // 数据库升级逻辑
    }
}
