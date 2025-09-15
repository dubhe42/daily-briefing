package com.futurebang.briefing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

/**
 * 简报配置类
 * 
 * 集中管理所有配置参数，避免硬编码
 * 
 * @author futurebang
 */
@Configuration
@ConfigurationProperties(prefix = "briefing")
public class BriefingConfig {
    
    /**
     * 去重配置
     */
    public static class DedupeConfig {
        private double similarityThreshold = 0.75;  // 相似度阈值
        private int recentDays = 7;                 // 最近天数
        
        // getters and setters
        public double getSimilarityThreshold() { return similarityThreshold; }
        public void setSimilarityThreshold(double similarityThreshold) { this.similarityThreshold = similarityThreshold; }
        public int getRecentDays() { return recentDays; }
        public void setRecentDays(int recentDays) { this.recentDays = recentDays; }
    }
    
    /**
     * 抓取配置
     */
    public static class FetchConfig {
        private int maxArticlesPerFeed = 30;        // 每个RSS源最大抓取文章数
        private int connectionTimeout = 10000;      // 连接超时（毫秒）
        private int readTimeout = 30000;            // 读取超时（毫秒）
        
        // getters and setters
        public int getMaxArticlesPerFeed() { return maxArticlesPerFeed; }
        public void setMaxArticlesPerFeed(int maxArticlesPerFeed) { this.maxArticlesPerFeed = maxArticlesPerFeed; }
        public int getConnectionTimeout() { return connectionTimeout; }
        public void setConnectionTimeout(int connectionTimeout) { this.connectionTimeout = connectionTimeout; }
        public int getReadTimeout() { return readTimeout; }
        public void setReadTimeout(int readTimeout) { this.readTimeout = readTimeout; }
    }
    
    /**
     * 分类映射配置
     */
    public static class CategoryConfig {
        private Map<String, String> folderMapping;  // 文件夹名称映射
        
        // getters and setters
        public Map<String, String> getFolderMapping() { return folderMapping; }
        public void setFolderMapping(Map<String, String> folderMapping) { this.folderMapping = folderMapping; }
    }
    
    private DedupeConfig dedupe = new DedupeConfig();
    private FetchConfig fetch = new FetchConfig();
    private CategoryConfig category = new CategoryConfig();
    
    // getters and setters
    public DedupeConfig getDedupe() { return dedupe; }
    public void setDedupe(DedupeConfig dedupe) { this.dedupe = dedupe; }
    public FetchConfig getFetch() { return fetch; }
    public void setFetch(FetchConfig fetch) { this.fetch = fetch; }
    public CategoryConfig getCategory() { return category; }
    public void setCategory(CategoryConfig category) { this.category = category; }
}
