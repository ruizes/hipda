package net.jejer.hipda.utils;

import android.text.TextUtils;
import android.util.Log;

import net.jejer.hipda.db.Reply;

import java.util.List;

/**
 * Helper class for generating AI summaries of thread content
 */
public class AISummaryHelper {

    private static final String TAG = "AISummaryHelper";

    /**
     * Generate a summary of the thread content
     * @param threadTitle Thread title
     * @param threadContent Thread main content
     * @param replies List of replies
     * @return AI-generated summary
     */
    public static String generateThreadSummary(String threadTitle, String threadContent, List<Reply> replies) {
        if (TextUtils.isEmpty(threadContent)) {
            return "";
        }

        try {
            // Combine thread title and content
            StringBuilder fullContent = new StringBuilder();
            if (!TextUtils.isEmpty(threadTitle)) {
                fullContent.append("标题：").append(threadTitle).append("\n\n");
            }
            fullContent.append("正文：").append(threadContent).append("\n\n");

            // Add replies
            if (replies != null && !replies.isEmpty()) {
                fullContent.append("回复：\n");
                for (Reply reply : replies) {
                    if (!TextUtils.isEmpty(reply.getContent())) {
                        fullContent.append("[").append(reply.getFloor()).append("楼 - ").append(reply.getAuthor()).append("] ")
                                .append(reply.getContent()).append("\n");
                    }
                }
            }

            // Here we would normally call an AI API to generate the summary
            // For demonstration purposes, we'll generate a simple summary
            return generateSimpleSummary(fullContent.toString());

        } catch (Exception e) {
            Log.e(TAG, "Error generating summary", e);
            return "";
        }
    }

    /**
     * Generate a simple summary for demonstration purposes
     * @param content Full thread content
     * @return Simple summary
     */
    private static String generateSimpleSummary(String content) {
        if (TextUtils.isEmpty(content)) {
            return "";
        }

        // Split content into sentences
        String[] sentences = content.split("[。！？\n]");
        if (sentences.length == 0) {
            return content;
        }

        // Take the first 3 sentences as summary
        StringBuilder summary = new StringBuilder();
        int sentenceCount = Math.min(sentences.length, 3);
        for (int i = 0; i < sentenceCount; i++) {
            String sentence = sentences[i].trim();
            if (!TextUtils.isEmpty(sentence)) {
                summary.append(sentence).append("。");
            }
        }

        // Add information about total content length
        summary.append("\n\n")
                .append("全文共 ").append(content.length()).append(" 字符，包含 ")
                .append(sentences.length).append(" 个句子。");

        return summary.toString();
    }

    /**
     * Extract hot replies from the list
     * @param replies List of replies
     * @param maxCount Maximum number of hot replies to extract
     * @return List of hot replies
     */
    public static List<Reply> extractHotReplies(List<Reply> replies, int maxCount) {
        if (replies == null || replies.isEmpty()) {
            return replies;
        }

        // For demonstration purposes, we'll just take the first few replies as hot replies
        // In a real implementation, we could use AI to analyze and identify hot replies
        int count = Math.min(replies.size(), maxCount);
        return replies.subList(0, count);
    }
}
