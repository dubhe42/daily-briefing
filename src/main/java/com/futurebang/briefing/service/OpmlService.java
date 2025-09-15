package com.futurebang.briefing.service;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilderFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import java.io.InputStream;
import java.util.*;

/**
 * OPML文件解析服务
 * 
 * 负责解析OPML格式的RSS订阅源配置文件
 * 提取分类和RSS源信息
 * 
 * @author futurebang
 */
@Service
public class OpmlService {

    private final ResourceLoader resourceLoader;

    public OpmlService(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    /**
     * RSS源信息数据类
     */
    public static class Feed {
        private final String folder;  // 分类文件夹
        private final String title;   // RSS源标题
        private final String xmlUrl;  // RSS源URL
        
        public Feed(String folder, String title, String xmlUrl) {
            this.folder = folder;
            this.title = title;
            this.xmlUrl = xmlUrl;
        }
        
        public String folder() { return folder; }
        public String title() { return title; }
        public String xmlUrl() { return xmlUrl; }
    }

    /**
     * 解析OPML文件
     * 
     * @param opmlPath OPML文件路径（支持classpath:前缀）
     * @return 按分类组织的RSS源映射
     */
    public Map<String, List<Feed>> parse(String opmlPath) {
        Map<String, List<Feed>> map = new LinkedHashMap<>();
        try {
            Resource resource = resourceLoader.getResource(opmlPath);
            try (InputStream in = resource.getInputStream()) {
                // 解析XML文档
                org.w3c.dom.Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(in);
                NodeList outlines = doc.getElementsByTagName("outline");
                
                // 遍历所有outline元素
                for (int i = 0; i < outlines.getLength(); i++) {
                    Element parent = (Element) outlines.item(i);
                    // 检查是否为分类节点（没有xmlUrl属性）
                    if (parent.getAttributeNode("xmlUrl") == null) {
                        String category = parent.getAttribute("text");
                        NodeList children = parent.getElementsByTagName("outline");
                        List<Feed> feeds = new ArrayList<>();
                        
                        // 遍历该分类下的所有RSS源
                        for (int j = 0; j < children.getLength(); j++) {
                            Element child = (Element) children.item(j);
                            String title = child.getAttribute("title");
                            String url = child.getAttribute("xmlUrl");
                            feeds.add(new Feed(category, title, url));
                        }
                        map.put(category, feeds);
                    }
                }
            }
        } catch (Exception ex) {
            System.err.println("解析OPML文件失败: " + opmlPath + ", 错误: " + ex.getMessage());
            ex.printStackTrace();
        }
        return map;
    }
}