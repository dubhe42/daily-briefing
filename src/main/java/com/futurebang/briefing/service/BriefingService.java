package com.futurebang.briefing.service;

import com.futurebang.briefing.model.Item;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * 简报格式化服务
 * 
 * 负责将抓取的文章数据格式化为Markdown格式的简报
 * 包括时间戳、分类标题、文章列表等元素的格式化
 * 
 * @author futurebang
 */
@Service
public class BriefingService {

    /**
     * 构建Markdown格式的简报
     * 
     * @param sections 按分类组织的文章列表
     * @return 格式化的Markdown字符串
     */
    public String buildMarkdown(Map<String, List<Item>> sections){
        StringBuilder sb = new StringBuilder();
        
        // 生成简报标题和时间戳
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd").withZone(ZoneId.systemDefault());
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm").withZone(ZoneId.systemDefault());
        String currentDate = dateFormatter.format(java.time.Instant.now());
        String currentTime = timeFormatter.format(java.time.Instant.now());
        
        sb.append("# 每日简报 - ").append(currentDate).append("\n\n");
        
        // 添加简报摘要信息
        sb.append("## 📊 简报摘要\n\n");
        sb.append("- **生成时间**: ").append(currentTime).append("\n");
        sb.append("- **分类数量**: ").append(sections.size()).append("\n");
        int totalArticles = sections.values().stream().mapToInt(List::size).sum();
        sb.append("- **文章总数**: ").append(totalArticles).append("\n\n");
        
        // 遍历每个分类，使用测试文件中的分类处理方式
        sections.forEach((section, items) -> {
            sb.append("## ").append(section).append("\n\n");  // 分类标题
            
            // 添加分类摘要
            sb.append("### 内容摘要\n\n");
            sb.append("本分类包含 ").append(items.size()).append(" 篇精选文章：\n\n");
            
            // 文章列表
            sb.append("### 主要新闻\n\n");
            for (int i = 0; i < items.size(); i++) {
                Item it = items.get(i);
                sb.append(i + 1).append(". **").append(escape(it.getTitle())).append("**\n");
                
                // AI摘要
                if (it.getSummary() != null && !it.getSummary().trim().isEmpty()) {
                    sb.append("   ").append(it.getSummary()).append("\n");
                }
                
                // 如果有图片，显示图片
                if (it.getImageUrl() != null && !it.getImageUrl().trim().isEmpty()) {
                    sb.append("   ![图片](").append(it.getImageUrl()).append(")\n");
                }
                
                // 链接和来源
                sb.append("   [阅读原文](").append(it.getUrl()).append(") | 来源：").append(escape(it.getSource()));
                
                // 发布时间（如果有）
                if (it.getPublishedAt() != null) {
                    DateTimeFormatter pubFormatter = DateTimeFormatter.ofPattern("MM-dd HH:mm").withZone(ZoneId.systemDefault());
                    sb.append(" | 发布时间：").append(pubFormatter.format(it.getPublishedAt()));
                }
                sb.append("\n\n");
            }
            
            // 分类结束分隔线
            sb.append("---\n\n");
        });
        
        // 添加相关链接部分
        sb.append("## 🔗 相关链接\n\n");
        sb.append("- [项目主页](https://github.com/your-repo/daily-briefing)\n");
        sb.append("- [配置文档](https://github.com/your-repo/daily-briefing/blob/main/README.md)\n");
        sb.append("- [问题反馈](https://github.com/your-repo/daily-briefing/issues)\n\n");
        
        // 添加生成信息
        sb.append("*简报由 Daily Briefing 系统自动生成于 ").append(currentDate).append(" ").append(currentTime).append("*\n");
        
        return sb.toString();
    }

    /**
     * 转义字符串中的特殊字符
     * 
     * @param s 原始字符串
     * @return 转义后的字符串
     */
    private String escape(String s){
        if (s == null) return "";
        return s.replaceAll("[\\n\\r]", " ");  // 将换行符替换为空格
    }
}