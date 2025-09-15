package com.futurebang.briefing.service;

import com.rometools.rome.feed.synd.*;
import com.rometools.rome.io.SyndFeedInput;
import com.rometools.rome.io.XmlReader;
import org.jsoup.Jsoup;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * RSS源抓取服务
 * 
 * 负责从RSS/Atom源抓取文章内容，包括：
 * - 解析RSS/Atom XML格式
 * - 提取文章标题、内容、发布时间等信息
 * - 清理HTML标签，提取纯文本内容
 * - 处理各种RSS源的格式差异
 * 
 * @author futurebang
 */
@Service
public class FeedService {

    /**
     * RSS条目数据类
     * 
     * 封装从RSS源抓取的文章信息
     */
    public static class Entry {
        private final String url;        // 文章链接
        private final String title;      // 文章标题
        private final String content;    // 文章内容（纯文本）
        private final Instant published; // 发布时间
        private final String source;     // 来源RSS名称
        private final String imageUrl;   // 文章图片URL
        
        public Entry(String url, String title, String content, Instant published, String source, String imageUrl) {
            this.url = url;
            this.title = title;
            this.content = content;
            this.published = published;
            this.source = source;
            this.imageUrl = imageUrl;
        }
        
        public String url() { return url; }
        public String title() { return title; }
        public String content() { return content; }
        public Instant published() { return published; }
        public String source() { return source; }
        public String imageUrl() { return imageUrl; }
    }

    /**
     * 从RSS源抓取文章
     * 
     * @param feedUrl RSS源URL
     * @param limit 最大抓取文章数量
     * @return 文章条目列表
     */
    public List<Entry> fetch(String feedUrl, int limit) {
        List<Entry> out = new ArrayList<>();
        try {
            // 使用ROME库解析RSS/Atom XML
            SyndFeedInput input = new SyndFeedInput();
            SyndFeed feed = input.build(new XmlReader(URI.create(feedUrl).toURL()));
            List<SyndEntry> items = feed.getEntries();
            
            // 处理每个条目，限制数量
            for (int i = 0; i < Math.min(items.size(), limit); i++) {
                SyndEntry item = items.get(i);
                String content = "";
                String imageUrl = "";
                
                // 优先获取文章内容，兼容不同的RSS格式
                if (item.getContents() != null && !item.getContents().isEmpty()) {
                    content = item.getContents().get(0).getValue();
                } else if (item.getDescription() != null) {
                    content = item.getDescription().getValue();
                }
                
                // 使用Jsoup解析HTML内容，提取纯文本和图片
                org.jsoup.nodes.Document doc = Jsoup.parse(content);
                String plainText = doc.text();
                
                // 提取第一张图片URL
                org.jsoup.nodes.Element img = doc.select("img").first();
                if (img != null && img.hasAttr("src")) {
                    String src = img.attr("src");
                    // 处理相对URL
                    if (src.startsWith("//")) {
                        imageUrl = "https:" + src;
                    } else if (src.startsWith("/")) {
                        imageUrl = "https://" + URI.create(feedUrl).getHost() + src;
                    } else if (src.startsWith("http")) {
                        imageUrl = src;
                    }
                }
                
                // 创建Entry对象
                out.add(new Entry(
                        item.getLink(),                    // 文章链接
                        item.getTitle(),                   // 文章标题
                        plainText,                         // 纯文本内容
                        item.getPublishedDate() != null ?  // 发布时间，如果为空则使用当前时间
                            item.getPublishedDate().toInstant() : Instant.now(),
                        feed.getTitle(),                   // RSS源名称
                        imageUrl                           // 图片URL
                ));
            }
        } catch (Exception e) {
            // 记录异常但不中断处理，确保单个RSS源失败不影响整体流程
            System.err.println("抓取RSS源失败: " + feedUrl + ", 错误: " + e.getMessage());
            // 可以选择记录到日志系统而不是打印到stderr
        }
        return out;
    }
}