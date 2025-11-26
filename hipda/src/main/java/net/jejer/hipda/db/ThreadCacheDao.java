package net.jejer.hipda.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.text.TextUtils;

import net.jejer.hipda.bean.DetailListBean;
import net.jejer.hipda.utils.Logger;
import net.jejer.hipda.utils.Utils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

/**
 * 帖子内容缓存Dao类
 * Created by GreenSkinMonster on 2024-05-20.
 */
public class ThreadCacheDao {

    /**
     * 保存帖子内容到数据库
     * @param tid 帖子ID
     * @param title 帖子标题
     * @param maxPage 最大页数
     * @param detailListBean 帖子内容
     */
    public synchronized static void saveThreadContent(String tid, String title, int maxPage, DetailListBean detailListBean) {
        try (SQLiteDatabase db = ThreadCacheDBHelper.getHelper().getWritableDatabase()) {
            if (TextUtils.isEmpty(tid) || detailListBean == null) {
                return;
            }

            // 将DetailListBean对象序列化为字节数组
            byte[] contentBytes = serialize(detailListBean);
            if (contentBytes == null) {
                return;
            }

            ContentValues contentValues = new ContentValues();
            contentValues.put("tid", tid);
            contentValues.put("title", title);
            contentValues.put("max_page", maxPage);
            contentValues.put("last_updated", System.currentTimeMillis());
            contentValues.put("content", contentBytes);

            db.replace(ThreadCacheDBHelper.TABLE_NAME, null, contentValues);
        } catch (Exception e) {
            Logger.e(e);
        }
    }

    /**
     * 从数据库中获取帖子内容
     * @param tid 帖子ID
     * @return DetailListBean 帖子内容对象
     */
    public synchronized static DetailListBean getThreadContent(String tid) {
        if (TextUtils.isEmpty(tid)) {
            return null;
        }

        SQLiteDatabase db = null;
        Cursor cursor = null;
        DetailListBean detailListBean = null;

        try {
            db = ThreadCacheDBHelper.getHelper().getReadableDatabase();

            String[] projection = {
                    "content"
            };

            cursor = db.query(
                    ThreadCacheDBHelper.TABLE_NAME,
                    projection,
                    "tid=?",
                    new String[]{tid},
                    null,
                    null,
                    null
            );

            if (cursor.moveToNext()) {
                byte[] contentBytes = cursor.getBlob(cursor.getColumnIndex("content"));
                if (contentBytes != null) {
                    // 将字节数组反序列化为DetailListBean对象
                    detailListBean = (DetailListBean) deserialize(contentBytes);
                }
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        return detailListBean;
    }

    /**
     * 获取帖子的最后更新时间
     * @param tid 帖子ID
     * @return long 最后更新时间戳
     */
    public synchronized static long getLastUpdatedTime(String tid) {
        if (TextUtils.isEmpty(tid)) {
            return 0;
        }

        SQLiteDatabase db = null;
        Cursor cursor = null;
        long lastUpdated = 0;

        try {
            db = ThreadCacheDBHelper.getHelper().getReadableDatabase();

            String[] projection = {
                    "last_updated"
            };

            cursor = db.query(
                    ThreadCacheDBHelper.TABLE_NAME,
                    projection,
                    "tid=?",
                    new String[]{tid},
                    null,
                    null,
                    null
            );

            if (cursor.moveToNext()) {
                lastUpdated = cursor.getLong(cursor.getColumnIndex("last_updated"));
            }
        } catch (Exception e) {
            Logger.e(e);
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null) {
                db.close();
            }
        }
        return lastUpdated;
    }

    /**
     * 删除过期的帖子缓存
     * @param maxAge 最大缓存时间（毫秒）
     */
    public synchronized static void cleanupExpiredCache(long maxAge) {
        try (SQLiteDatabase db = ThreadCacheDBHelper.getHelper().getWritableDatabase()) {
            long expireTime = System.currentTimeMillis() - maxAge;
            db.delete(ThreadCacheDBHelper.TABLE_NAME, "last_updated < ?", new String[]{String.valueOf(expireTime)});
        } catch (Exception e) {
            Logger.e(e);
        }
    }

    /**
     * 序列化对象为字节数组
     * @param obj 要序列化的对象
     * @return byte[] 字节数组
     */
    private static byte[] serialize(Object obj) {
        if (obj == null || !(obj instanceof Serializable)) {
            return null;
        }

        ByteArrayOutputStream baos = null;
        ObjectOutputStream oos = null;

        try {
            baos = new ByteArrayOutputStream();
            oos = new ObjectOutputStream(baos);
            oos.writeObject(obj);
            oos.flush();
            return baos.toByteArray();
        } catch (IOException e) {
            Logger.e(e);
            return null;
        } finally {
            Utils.close(oos);
            Utils.close(baos);
        }
    }

    /**
     * 反序列化字节数组为对象
     * @param bytes 字节数组
     * @return Object 反序列化后的对象
     */
    private static Object deserialize(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return null;
        }

        ByteArrayInputStream bais = null;
        ObjectInputStream ois = null;

        try {
            bais = new ByteArrayInputStream(bytes);
            ois = new ObjectInputStream(bais);
            return ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            Logger.e(e);
            return null;
        } finally {
            Utils.close(ois);
            Utils.close(bais);
        }
    }
}
