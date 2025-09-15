package com.futurebang.briefing.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

/**
 * 新闻条目实体类
 * 
 * 用于存储从RSS源抓取的文章信息，包括：
 * - 文章URL、标题、摘要
 * - 发布时间、来源、分类
 * - 用于去重和存储的元数据
 * 
 * @author futurebang
 */
@Entity
@Table(name = "items", indexes = {
        @Index(name = "idx_pub", columnList = "publishedAt")  // 为发布时间创建索引，提高查询性能
})
@Data 
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Item {
    
    /**
     * 主键ID，自增
     */
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 文章URL，唯一标识，最大长度2048字符
     */
    @Column(unique = true, length = 2048)
    private String url;

    /**
     * 文章标题，最大长度1024字符
     */
    @Column(length = 1024)
    private String title;

    /**
     * AI生成的摘要内容，使用Lob类型存储大文本
     */
    @Lob
    private String summary;

    /**
     * 文章原始发布时间
     */
    private Instant publishedAt;

    /**
     * 文章来源（RSS源名称）
     */
    private String source;
    
    /**
     * 文章分类文件夹
     */
    private String folder;
    
    /**
     * 添加到数据库的时间
     */
    private Instant addedAt;
    
    /**
     * 文章图片URL，最大长度2048字符
     */
    @Column(length = 2048)
    private String imageUrl;
}