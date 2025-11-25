package net.jejer.hipda.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import net.jejer.hipda.utils.Logger;
import net.jejer.hipda.utils.Utils;

/**
 * Data access object for thread detail caching
 */
public class ThreadDetailDao {

    /**
     * Save or update thread detail in database
     * @param tid Thread ID
     * @param title Thread title
     * @param content Thread content
     * @param author Thread author
     * @param authorUid Author UID
     * @param postTime Post time
     * @param lastUpdateTime Last update time (timestamp)
     * @param totalPages Total pages
     * @param totalReplies Total replies
     * @param cachedPages Cached pages (comma-separated string)
     * @param aiSummary AI-generated summary
     */
    public synchronized static void saveThreadDetail(String tid, String title, String content,
                                                     String author, String authorUid, String postTime,
                                                     long lastUpdateTime, int totalPages, int totalReplies,
                                                     String cachedPages, String aiSummary) {
        if (!TextUtils.isEmpty(tid)) {
            SQLiteDatabase db = null;
            Cursor cursor = null;
            try {
                db = ThreadDetailDBHelper.getHelper().getWritableDatabase();
                ContentValues contentValues = new ContentValues();
                contentValues.put("tid", tid);
                contentValues.put("title", title);
                contentValues.put("content", content);
                contentValues.put("author", author);
                contentValues.put("author_uid", authorUid);
                contentValues.put("post_time", postTime);
                contentValues.put("last_update_time", lastUpdateTime);
                contentValues.put("total_pages", totalPages);
                contentValues.put("total_replies", totalReplies);
                contentValues.put("cached_pages", cachedPages);
                contentValues.put("ai_summary", aiSummary);

                cursor = db.rawQuery("select tid from " + ThreadDetailDBHelper.TABLE_NAME + " where tid=?",
                        new String[]{tid});

                if (cursor.getCount() == 0) {
                    db.insert(ThreadDetailDBHelper.TABLE_NAME, null, contentValues);
                } else {
                    contentValues.remove("tid");
                    db.update(ThreadDetailDBHelper.TABLE_NAME, contentValues, "tid=?", new String[]{tid});
                }
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (cursor != null)
                    cursor.close();
                if (db != null)
                    db.close();
            }
        }
    }

    /**
     * Get thread detail from database
     * @param tid Thread ID
     * @return ThreadDetail object or null if not found
     */
    public static ThreadDetail getThreadDetail(String tid) {
        ThreadDetail threadDetail = null;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ThreadDetailDBHelper.getHelper().getReadableDatabase();
            cursor = db.rawQuery("select * from " + ThreadDetailDBHelper.TABLE_NAME + " where tid=?",
                    new String[]{tid});

            if (cursor.moveToFirst()) {
                threadDetail = new ThreadDetail();
                threadDetail.setTid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("tid"))));
                threadDetail.setTitle(Utils.nullToText(cursor.getString(cursor.getColumnIndex("title"))));
                threadDetail.setContent(Utils.nullToText(cursor.getString(cursor.getColumnIndex("content"))));
                threadDetail.setAuthor(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author"))));
                threadDetail.setAuthorUid(Utils.nullToText(cursor.getColumnIndex("author_uid")));
                threadDetail.setPostTime(Utils.nullToText(cursor.getString(cursor.getColumnIndex("post_time"))));
                threadDetail.setLastUpdateTime(cursor.getLong(cursor.getColumnIndex("last_update_time")));
                threadDetail.setTotalPages(cursor.getInt(cursor.getColumnIndex("total_pages")));
                threadDetail.setTotalReplies(cursor.getInt(cursor.getColumnIndex("total_replies")));
                threadDetail.setCachedPages(Utils.nullToText(cursor.getString(cursor.getColumnIndex("cached_pages"))));
                threadDetail.setAiSummary(Utils.nullToText(cursor.getString(cursor.getColumnIndex("ai_summary"))));
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return threadDetail;
    }

    /**
     * Delete thread detail from database
     * @param tid Thread ID
     */
    public synchronized static void deleteThreadDetail(String tid) {
        if (!TextUtils.isEmpty(tid)) {
            SQLiteDatabase db = null;
            try {
                db = ThreadDetailDBHelper.getHelper().getWritableDatabase();
                db.delete(ThreadDetailDBHelper.TABLE_NAME, "tid=?", new String[]{tid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }

    /**
     * Update AI summary for a thread
     * @param tid Thread ID
     * @param aiSummary AI-generated summary
     */
    public synchronized static void updateAiSummary(String tid, String aiSummary) {
        if (!TextUtils.isEmpty(tid) && !TextUtils.isEmpty(aiSummary)) {
            SQLiteDatabase db = null;
            try {
                db = ThreadDetailDBHelper.getHelper().getWritableDatabase();
                ContentValues contentValues = new ContentValues();
                contentValues.put("ai_summary", aiSummary);
                db.update(ThreadDetailDBHelper.TABLE_NAME, contentValues, "tid=?", new String[]{tid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }

    /**
     * Update cached pages for a thread
     * @param tid Thread ID
     * @param cachedPages Cached pages (comma-separated string)
     */
    public synchronized static void updateCachedPages(String tid, String cachedPages) {
        if (!TextUtils.isEmpty(tid) && !TextUtils.isEmpty(cachedPages)) {
            SQLiteDatabase db = null;
            try {
                db = ThreadDetailDBHelper.getHelper().getWritableDatabase();
                ContentValues contentValues = new ContentValues();
                contentValues.put("cached_pages", cachedPages);
                db.update(ThreadDetailDBHelper.TABLE_NAME, contentValues, "tid=?", new String[]{tid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }
}