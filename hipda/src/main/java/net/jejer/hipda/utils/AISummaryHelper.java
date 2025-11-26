package net.jejer.hipda.utils;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import net.jejer.hipda.bean.DetailBean;
import net.jejer.hipda.bean.DetailListBean;

import java.util.List;

/**
 * AI摘要生成工具类
 * 用于生成帖子内容的核心观点和热门评论摘要
 */
public class AISummaryHelper {

    private static final String TAG = "AISummaryHelper";
    private static final int MAX_CONTENT_LENGTH = 10000; // 最大处理内容长度
    private static final int SUMMARY_LENGTH = 200; // 摘要长度
    private static final int MAX_COMMENTS = 5; // 热门评论数量

    /**
     * 生成帖子摘要的回调接口
     */
    public interface OnSummaryGeneratedListener {
        void onSummaryGenerated(String summary, List<String> hotComments);
        void onError(String errorMessage);
    }

    /**
     * 生成帖子内容摘要
     * @param context 上下文
     * @param detailList 帖子详情列表
     * @param listener 回调监听器
     */
    public static void generateSummary(Context context, DetailListBean detailList, OnSummaryGeneratedListener listener) {
        new GenerateSummaryTask(context, detailList, listener).execute();
    }

    /**
     * 异步生成摘要的任务
     */
    private static class GenerateSummaryTask extends AsyncTask<Void, Void, Boolean> {

        private Context mContext;
        private DetailListBean mDetailList;
        private OnSummaryGeneratedListener mListener;
        private String mSummary;
        private List<String> mHotComments;
        private String mErrorMessage;

        public GenerateSummaryTask(Context context, DetailListBean detailList, OnSummaryGeneratedListener listener) {
            mContext = context;
            mDetailList = detailList;
            mListener = listener;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                if (mDetailList == null || mDetailList.getAll().isEmpty()) {
                    mErrorMessage = "帖子内容为空";
                    return false;
                }

                // 提取帖子所有内容
                StringBuilder contentBuilder = new StringBuilder();
                List<DetailBean> detailBeans = mDetailList.getAll();
                for (DetailBean detailBean : detailBeans) {
                    String textContent = HtmlUtils.extractTextFromHtml(detailBean.getContent());
                    contentBuilder.append(textContent).append("\n");
                    if (contentBuilder.length() > MAX_CONTENT_LENGTH) {
                        break; // 限制内容长度
                    }
                }

                // 生成核心观点摘要
                mSummary = generateCoreSummary(contentBuilder.toString());

                // 提取热门评论
                mHotComments = extractHotComments(detailBeans);

                return true;
            } catch (Exception e) {
                Log.e(TAG, "生成摘要失败: " + e.getMessage(), e);
                mErrorMessage = "生成摘要失败: " + e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            super.onPostExecute(success);
            if (mListener != null) {
                if (success) {
                    mListener.onSummaryGenerated(mSummary, mHotComments);
                } else {
                    mListener.onError(mErrorMessage);
                }
            }
        }

        /**
         * 生成核心观点摘要
         * @param content 帖子内容
         * @return 核心观点摘要
         */
        private String generateCoreSummary(String content) {
            // 这里可以集成真实的AI API，比如OpenAI GPT、百度文心一言等
            // 目前使用简单的关键词提取和摘要生成算法
            
            // 简化实现：提取前SUMMARY_LENGTH个字符作为摘要
            if (TextUtils.isEmpty(content)) {
                return "";
            }

            String summary = content.trim();
            if (summary.length() > SUMMARY_LENGTH) {
                summary = summary.substring(0, SUMMARY_LENGTH) + "...";
            }

            // 可以在这里添加更复杂的摘要生成逻辑
            // 比如关键词提取、句子权重计算等

            return summary;
        }

        /**
         * 提取热门评论
         * @param detailBeans 帖子详情列表
         * @return 热门评论列表
         */
        private List<String> extractHotComments(List<DetailBean> detailBeans) {
            // 这里可以根据评论的点赞数、回复数等指标来判断热门评论
            // 目前简化实现：提取前MAX_COMMENTS条评论

            List<String> hotComments = new java.util.ArrayList<>();
            for (int i = 0; i < detailBeans.size() && i < MAX_COMMENTS; i++) {
                DetailBean detailBean = detailBeans.get(i);
                String textContent = HtmlUtils.extractTextFromHtml(detailBean.getContent());
                String comment = detailBean.getAuthor() + ": " + textContent;
                hotComments.add(comment);
            }

            return hotComments;
        }
    }

}