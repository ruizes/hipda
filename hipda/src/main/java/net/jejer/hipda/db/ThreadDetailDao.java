package net.jejer.hipda.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import net.jejer.hipda.bean.DetailBean;
import net.jejer.hipda.bean.DetailListBean;
import net.jejer.hipda.utils.Logger;
import net.jejer.hipda.utils.Utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 帖子详情数据访问对象
 * Created by GreenSkinMonster on 2023-10-01.
 */
public class ThreadDetailDao {

    // 保存帖子详情到数据库
    public synchronized static void saveThreadDetail(DetailListBean detailListBean) {
        if (detailListBean == null || TextUtils.isEmpty(detailListBean.getTid()) || detailListBean.getCount() == 0) {
            return;
        }

        try (SQLiteDatabase db = ThreadDetailDBHelper.getHelper().getWritableDatabase()) {
            db.beginTransaction();
            try {
                for (DetailBean detailBean : detailListBean.getAll()) {
                    ContentValues contentValues = new ContentValues();
                    contentValues.put("tid", detailListBean.getTid());
                    contentValues.put("page", detailListBean.getPage());
                    contentValues.put("post_id", detailBean.getPostId());
                    contentValues.put("author", detailBean.getAuthor());
                    contentValues.put("uid", detailBean.getUid());
                    contentValues.put("avatar_url", detailBean.getAvatarUrl());
                    contentValues.put("time_post", detailBean.getTimePost());
                    contentValues.put("floor", detailBean.getFloor());
                    contentValues.put("post_status", detailBean.getPostStatus());
                    contentValues.put("content", detailBean.getContents().getContent());
                    contentValues.put("last_update_time", System.currentTimeMillis());

                    db.replace(ThreadDetailDBHelper.TABLE_NAME, null, contentValues);
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        } catch (Exception e) {
            Logger.e(e);
        }
    }

    // 根据tid和page获取帖子详情
    public static DetailListBean getThreadDetail(String tid, int page) {
        if (TextUtils.isEmpty(tid) || page <= 0) {
            return null;
        }

        DetailListBean detailListBean = null;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ThreadDetailDBHelper.getHelper().getReadableDatabase();

            String[] projection = {
                    "tid",
                    "page",
                    "post_id",
                    "author",
                    "uid",
                    "avatar_url",
                    "time_post",
                    "floor",
                    "post_status",
                    "content"
            };

            String selection = "tid = ? AND page = ?";
            String[] selectionArgs = {tid, String.valueOf(page)};

            cursor = db.query(
                    ThreadDetailDBHelper.TABLE_NAME,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    "floor ASC"
            );

            if (cursor.moveToFirst()) {
                detailListBean = new DetailListBean();
                detailListBean.setTid(tid);
                detailListBean.setPage(page);

                do {
                    DetailBean detailBean = new DetailBean();
                    detailBean.setPostId(cursor.getString(cursor.getColumnIndex("post_id")));
                    detailBean.setAuthor(cursor.getString(cursor.getColumnIndex("author")));
                    detailBean.setUid(cursor.getString(cursor.getColumnIndex("uid")));
                    detailBean.setAvatarUrl(cursor.getString(cursor.getColumnIndex("avatar_url")));
                    detailBean.setTimePost(cursor.getString(cursor.getColumnIndex("time_post")));
                    detailBean.setFloor(cursor.getInt(cursor.getColumnIndex("floor")));
                    detailBean.setPostStatus(cursor.getString(cursor.getColumnIndex("post_status")));

                    // 这里需要将content转换为DetailBean.Contents对象
                    // 由于Content对象的结构比较复杂，这里简化处理
                    String content = cursor.getString(cursor.getColumnIndex("content"));
                    if (!TextUtils.isEmpty(content)) {
                        detailBean.getContents().addText(content);
                    }

                    detailListBean.add(detailBean);
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return detailListBean;
    }

    // 根据tid获取所有缓存的帖子详情
    public static List<DetailListBean> getAllThreadDetails(String tid) {
        if (TextUtils.isEmpty(tid)) {
            return null;
        }

        List<DetailListBean> detailListBeans = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ThreadDetailDBHelper.getHelper().getReadableDatabase();

            String[] projection = {
                    "DISTINCT page"
            };

            String selection = "tid = ?";
            String[] selectionArgs = {tid};

            cursor = db.query(
                    ThreadDetailDBHelper.TABLE_NAME,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    "page ASC"
            );

            if (cursor.moveToFirst()) {
                do {
                    int page = cursor.getInt(cursor.getColumnIndex("page"));
                    DetailListBean detailListBean = getThreadDetail(tid, page);
                    if (detailListBean != null && detailListBean.getCount() > 0) {
                        detailListBeans.add(detailListBean);
                    }
                } while (cursor.moveToNext());
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return detailListBeans;
    }

    // 获取最后更新时间
    public static long getLastUpdateTime(String tid) {
        if (TextUtils.isEmpty(tid)) {
            return 0;
        }

        long lastUpdateTime = 0;
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = ThreadDetailDBHelper.getHelper().getReadableDatabase();

            String[] projection = {
                    "MAX(last_update_time) as last_update_time"
            };

            String selection = "tid = ?";
            String[] selectionArgs = {tid};

            cursor = db.query(
                    ThreadDetailDBHelper.TABLE_NAME,
                    projection,
                    selection,
                    selectionArgs,
                    null,
                    null,
                    null
            );

            if (cursor.moveToFirst()) {
                lastUpdateTime = cursor.getLong(cursor.getColumnIndex("last_update_time"));
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null)
                cursor.close();
            if (db != null)
                db.close();
        }
        return lastUpdateTime;
    }

    // 清除指定tid的缓存
    public synchronized static void clearThreadDetail(String tid) {
        if (TextUtils.isEmpty(tid)) {
            return;
        }

        try (SQLiteDatabase db = ThreadDetailDBHelper.getHelper().getWritableDatabase()) {
            String selection = "tid = ?";
            String[] selectionArgs = {tid};
            db.delete(ThreadDetailDBHelper.TABLE_NAME, selection, selectionArgs);
        } catch (Exception e) {
            Logger.e(e);
        }
    }

    // 清除过期的缓存（7天前）
    public synchronized static void cleanupExpired() {
        try (SQLiteDatabase db = ThreadDetailDBHelper.getHelper().getWritableDatabase()) {
            long sevenDaysAgo = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000;
            String selection = "last_update_time < ?";
            String[] selectionArgs = {String.valueOf(sevenDaysAgo)};
            db.delete(ThreadDetailDBHelper.TABLE_NAME, selection, selectionArgs);
        } catch (Exception e) {
            Logger.e(e);
        }
    }
}
