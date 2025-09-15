package com.futurebang.briefing.service;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 去重服务
 * 
 * 基于文章标题的相似度计算来去除重复或高度相似的文章
 * 使用LCS（最长公共子序列）算法计算相似度
 * 
 * @author futurebang
 */
@Service
public class DedupeService {
    /**
     * 对文章列表进行去重
     * 
     * @param items 待去重的文章列表
     * @param recentTitles 最近的文章标题列表
     * @param threshold 相似度阈值（0-1）
     * @return 去重后的文章列表
     */
    public List<FeedService.Entry> dedupe(List<FeedService.Entry> items, List<String> recentTitles, double threshold){
        List<FeedService.Entry> kept = new ArrayList<>();
        for (FeedService.Entry e : items){
            String t = norm(e.title());  // 标准化当前标题
            boolean dup = false;
            // 与历史标题比较相似度
            for (String past : recentTitles){
                if (sim(norm(past), t) >= threshold) { dup = true; break; }
            }
            if (!dup) kept.add(e);  // 不重复则保留
        }
        return kept;
    }
    
    /**
     * 标准化字符串
     * 
     * @param s 原始字符串
     * @return 标准化后的字符串（小写、去重音、只保留字母数字）
     */
    private String norm(String s) {
        s = s.toLowerCase(Locale.ENGLISH);  // 转小写
        s = StringUtils.stripAccents(s);    // 去除重音符号
        s = s.replaceAll("[^a-z0-9]", "");  // 只保留字母和数字
        return s;
    }
    
    /**
     * 计算两个字符串的相似度
     * 
     * @param a 字符串A
     * @param b 字符串B
     * @return 相似度（0-1）
     */
    private double sim(String a, String b) {
        if (a.length() < 3 || b.length() < 3) return 0;  // 太短的字符串相似度为0
        if (a.contains(b) || b.contains(a)) return 1.0;  // 包含关系相似度为1
        int lcs = lcs(a, b);  // 计算最长公共子序列长度
        return (double) lcs / Math.min(a.length(), b.length());  // 归一化相似度
    }
    
    /**
     * 计算两个字符串的最长公共子序列长度
     * 
     * 使用动态规划算法
     * 
     * @param a 字符串A
     * @param b 字符串B
     * @return 最长公共子序列长度
     */
    private int lcs(String a, String b) {
        int m = a.length();
        int n = b.length();
        int[][] dp = new int[m+1][n+1];  // 动态规划表
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.charAt(i-1) == b.charAt(j-1)) {
                    dp[i][j] = dp[i-1][j-1] + 1;  // 字符匹配
                } else {
                    dp[i][j] = Math.max(dp[i-1][j], dp[i][j-1]);  // 取最大值
                }
            }
        }
        return dp[m][n];  // 返回最长公共子序列长度
    }
}