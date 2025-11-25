package net.jejer.hipda.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import net.jejer.hipda.utils.Logger;
import net.jejer.hipda.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * Data access object for reply caching
 */
public class ReplyDao {

    /**
     * Save or update a reply in database
     * @param tid Thread ID
     * @param pid Post ID
     * @param floor Floor number
     * @param author Author name
     * @param authorUid Author UID
     * @param postTime Post time
     * @param content Reply content
     * @param page Page number
     * @param isHot Whether this is a hot reply
     */
    public synchronized static void saveReply(String tid, String pid, int floor, String author,
                                             String authorUid, String postTime, String content,
                                             int page, boolean isHot) {
        if (!TextUtils.isEmpty(tid) && !TextUtils.isEmpty(pid)) {
            SQLiteDatabase db = null;
            Cursor cursor = null;
            try {
                db = ReplyDBHelper.getHelper().getWritableDatabase();
                ContentValues contentValues = new ContentValues();
                contentValues.put("tid", tid);
                contentValues.put("pid", pid);
                contentValues.put("floor", floor);
                contentValues.put("author", author);
                contentValues.put("author_uid", authorUid);
                contentValues.put("post_time", postTime);
                contentValues.put("content", content);
                contentValues.put("page", page);
                contentValues.put("is_hot", isHot ? 1 : 0);

                cursor = db.rawQuery("select id from " + ReplyDBHelper.TABLE_NAME + " where tid=? and pid=?",
                        new String[]{tid, pid});

                if (cursor.getCount() == 0) {
                    db.insert(ReplyDBHelper.TABLE_NAME, null, contentValues);
                } else {
                    db.update(ReplyDBHelper.TABLE_NAME, contentValues, "tid=? and pid=?", new String[]{tid, pid});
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
     * Get all replies for a thread
     * @param tid Thread ID
     * @return List of Reply objects
     */
    public static List<Reply> getRepliesByTid(String tid) {
        List<Reply> replies = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ReplyDBHelper.getHelper().getReadableDatabase();
            cursor = db.rawQuery("select * from " + ReplyDBHelper.TABLE_NAME + " where tid=? order by floor asc",
                    new String[]{tid});

            while (cursor.moveToNext()) {
                Reply reply = new Reply();
                reply.setId(cursor.getInt(cursor.getColumnIndex("id")));
                reply.setTid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("tid"))));
                reply.setPid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("pid"))));
                reply.setFloor(cursor.getInt(cursor.getColumnIndex("floor")));
                reply.setAuthor(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author"))));
                reply.setAuthorUid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author_uid"))));
                reply.setPostTime(Utils.nullToText(cursor.getString(cursor.getColumnIndex("post_time"))));
                reply.setContent(Utils.nullToText(cursor.getString(cursor.getColumnIndex("content"))));
                reply.setPage(cursor.getInt(cursor.getColumnIndex("page")));
                reply.setHot(cursor.getInt(cursor.getColumnIndex("is_hot")) == 1);
                replies.add(reply);
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return replies;
    }

    /**
     * Get replies for a specific page of a thread
     * @param tid Thread ID
     * @param page Page number
     * @return List of Reply objects
     */
    public static List<Reply> getRepliesByTidAndPage(String tid, int page) {
        List<Reply> replies = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ReplyDBHelper.getHelper().getReadableDatabase();
            cursor = db.rawQuery("select * from " + ReplyDBHelper.TABLE_NAME + " where tid=? and page=? order by floor asc",
                    new String[]{tid, String.valueOf(page)});

            while (cursor.moveToNext()) {
                Reply reply = new Reply();
                reply.setId(cursor.getInt(cursor.getColumnIndex("id")));
                reply.setTid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("tid"))));
                reply.setPid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("pid"))));
                reply.setFloor(cursor.getInt(cursor.getColumnIndex("floor")));
                reply.setAuthor(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author"))));
                reply.setAuthorUid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author_uid"))));
                reply.setPostTime(Utils.nullToText(cursor.getString(cursor.getColumnIndex("post_time"))));
                reply.setContent(Utils.nullToText(cursor.getString(cursor.getColumnIndex("content"))));
                reply.setPage(cursor.getInt(cursor.getColumnIndex("page")));
                reply.setHot(cursor.getInt(cursor.getColumnIndex("is_hot")) == 1);
                replies.add(reply);
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return replies;
    }

    /**
     * Get hot replies for a thread
     * @param tid Thread ID
     * @return List of Reply objects
     */
    public static List<Reply> getHotRepliesByTid(String tid) {
        List<Reply> replies = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ReplyDBHelper.getHelper().getReadableDatabase();
            cursor = db.rawQuery("select * from " + ReplyDBHelper.TABLE_NAME + " where tid=? and is_hot=1 order by floor asc",
                    new String[]{tid});

            while (cursor.moveToNext()) {
                Reply reply = new Reply();
                reply.setId(cursor.getInt(cursor.getColumnIndex("id")));
                reply.setTid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("tid"))));
                reply.setPid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("pid"))));
                reply.setFloor(cursor.getInt(cursor.getColumnIndex("floor")));
                reply.setAuthor(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author"))));
                reply.setAuthorUid(Utils.nullToText(cursor.getString(cursor.getColumnIndex("author_uid"))));
                reply.setPostTime(Utils.nullToText(cursor.getString(cursor.getColumnIndex("post_time"))));
                reply.setContent(Utils.nullToText(cursor.getString(cursor.getColumnIndex("content"))));
                reply.setPage(cursor.getInt(cursor.getColumnIndex("page")));
                reply.setHot(true);
                replies.add(reply);
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return replies;
    }

    /**
     * Delete all replies for a thread
     * @param tid Thread ID
     */
    public synchronized static void deleteRepliesByTid(String tid) {
        if (!TextUtils.isEmpty(tid)) {
            SQLiteDatabase db = null;
            try {
                db = ReplyDBHelper.getHelper().getWritableDatabase();
                db.delete(ReplyDBHelper.TABLE_NAME, "tid=?", new String[]{tid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }

    /**
     * Delete a specific reply
     * @param tid Thread ID
     * @param pid Post ID
     */
    public synchronized static void deleteReply(String tid, String pid) {
        if (!TextUtils.isEmpty(tid) && !TextUtils.isEmpty(pid)) {
            SQLiteDatabase db = null;
            try {
                db = ReplyDBHelper.getHelper().getWritableDatabase();
                db.delete(ReplyDBHelper.TABLE_NAME, "tid=? and pid=?", new String[]{tid, pid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }

    /**
     * Update hot status for a reply
     * @param tid Thread ID
     * @param pid Post ID
     * @param isHot Whether this is a hot reply
     */
    public synchronized static void updateReplyHotStatus(String tid, String pid, boolean isHot) {
        if (!TextUtils.isEmpty(tid) && !TextUtils.isEmpty(pid)) {
            SQLiteDatabase db = null;
            try {
                db = ReplyDBHelper.getHelper().getWritableDatabase();
                ContentValues contentValues = new ContentValues();
                contentValues.put("is_hot", isHot ? 1 : 0);
                db.update(ReplyDBHelper.TABLE_NAME, contentValues, "tid=? and pid=?", new String[]{tid, pid});
            } catch (Exception e) {
                Logger.e(e);
            } finally {
                if (db != null)
                    db.close();
            }
        }
    }
}