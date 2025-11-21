package net.jejer.hipda.cache;

import android.util.SparseArray;

import net.jejer.hipda.bean.DetailBean;
import net.jejer.hipda.bean.DetailListBean;
import net.jejer.hipda.db.ThreadDetailDao;
import net.jejer.hipda.utils.Logger;

import java.util.HashMap;
import java.util.List;

/**
 * keep thread detail in cache and manage a postId to page map
 * Created by GreenSkinMonster on 2015-03-31.
 */
public class ThreadDetailCache {

    private final SparseArray<DetailListBean> mCache = new SparseArray<>();
    private final HashMap<String, Integer> mPostIdToPageMap = new HashMap<>();
    private String mCurrentTid;

    public void put(DetailListBean detailListBean) {
        mCache.put(detailListBean.getPage(), detailListBean);
        for (DetailBean detailBean : detailListBean.getAll()) {
            mPostIdToPageMap.put(detailBean.getPostId(), detailListBean.getPage());
        }
        // 保存到数据库
        ThreadDetailDao.saveThreadDetail(detailListBean);
    }

    // 从数据库加载指定tid的所有缓存
    public void loadFromDatabase(String tid) {
        if (tid == null || tid.equals(mCurrentTid)) {
            return;
        }
        clear();
        mCurrentTid = tid;
        try {
            List<DetailListBean> detailListBeans = ThreadDetailDao.getAllThreadDetails(tid);
            if (detailListBeans != null) {
                for (DetailListBean detailListBean : detailListBeans) {
                    put(detailListBean);
                }
            }
        } catch (Exception e) {
            Logger.e(e);
        }
    }

    // 获取最后更新时间
    public long getLastUpdateTime(String tid) {
        return ThreadDetailDao.getLastUpdateTime(tid);
    }

    // 清除指定tid的缓存
    public void clear(String tid) {
        if (tid != null && tid.equals(mCurrentTid)) {
            clear();
            mCurrentTid = null;
        }
        ThreadDetailDao.clearThreadDetail(tid);
    }

    public void remove(int page) {
        mCache.remove(page);
    }

    public void clear() {
        mCache.clear();
        mPostIdToPageMap.clear();
    }

    public DetailListBean get(int page) {
        return mCache.get(page);
    }

    public DetailBean getPostByPostId(String postId) {
        Integer page = mPostIdToPageMap.get(postId);
        if (page != null && page > 0 && mCache.get(page) != null) {
            return mCache.get(page).getPostInPage(postId);
        }
        return null;
    }

    public int getFirstFloorOfPage(int page) {
        DetailListBean detailListBean = mCache.get(page);
        if (detailListBean == null) return -1;
        return detailListBean.getAll().get(0).getFloor();
    }

    public int getLastFloorOfPage(int page) {
        DetailListBean detailListBean = mCache.get(page);
        if (detailListBean == null) return -1;
        return detailListBean.getAll().get(detailListBean.getCount() - 1).getFloor();
    }

}
