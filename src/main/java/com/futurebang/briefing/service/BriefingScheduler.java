package com.futurebang.briefing.service;

import com.futurebang.briefing.config.BriefingConfig;
import com.futurebang.briefing.model.Item;
import com.futurebang.briefing.repo.ItemRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 简报调度器
 * 
 * 核心业务逻辑组件，负责：
 * - 定时触发简报生成（默认每天08:30）
 * - 协调各个服务完成完整的简报生成流程
 * - 管理RSS源抓取、去重、AI摘要、格式化输出
 * - 支持Obsidian集成和邮件发送
 * 
 * @author futurebang
 */
@Component
public class BriefingScheduler {

    // 依赖注入的服务组件
    private final OpmlService opml;           // OPML文件解析服务
    private final FeedService feeds;          // RSS源抓取服务
    private final DedupeService dedupe;       // 去重服务
    private final SummaryService summary;     // AI摘要服务
    private final BriefingService briefing;   // 简报格式化服务
    private final MarkdownExporter exporter;  // Markdown导出服务
    private final ItemRepository repo;        // 数据访问层
    private final BriefingConfig config;      // 配置类
    private final DeliveryService delivery;   // 邮件发送服务（可选）

    // 配置参数
    @Value("${briefing.opml:feeds.opml}")
    private String opmlPath;                  // OPML文件路径

    @Value("${briefing.lang:zh}")
    private String lang;                      // 简报语言

    @Value("${briefing.section.limit:10}")
    private int sectionLimit;                 // 每个分类的最大文章数量

    @Value("${briefing.obsidian.enable:true}")
    private boolean obsidianEnable;           // 是否启用Obsidian集成

    @Value("${briefing.obsidian.vaultDir:}")
    private String vaultDir;                  // Obsidian Vault目录

    @Value("${briefing.obsidian.subDir:Briefings}")
    private String subDir;                    // Obsidian子目录

    @Value("${briefing.obsidian.image.enable:false}")
    private boolean imageEnable;              // 是否生成图片

    /**
     * 构造函数，注入所有依赖的服务
     * 
     * @param opml OPML解析服务
     * @param feeds RSS抓取服务
     * @param dedupe 去重服务
     * @param summary AI摘要服务
     * @param briefing 简报格式化服务
     * @param delivery 邮件发送服务（可选）
     * @param exporter Markdown导出服务
     * @param repo 数据访问层
     * @param config 配置类
     */
    public BriefingScheduler(OpmlService opml, FeedService feeds, DedupeService dedupe,
                              SummaryService summary, BriefingService briefing,
                              java.util.Optional<DeliveryService> delivery, MarkdownExporter exporter, ItemRepository repo, BriefingConfig config) {
        this.opml = opml; this.feeds = feeds; this.dedupe = dedupe;
        this.summary = summary; this.briefing = briefing; this.delivery = delivery.orElse(null); this.exporter = exporter; this.repo = repo; this.config = config;
    }

    /**
     * 定时任务：每日自动生成简报
     * 
     * 默认每天08:30执行，可通过配置修改
     * 不发送邮件，仅生成简报文件
     */
    @Scheduled(cron = "${briefing.cron:0 30 8 * * *}")
    public void runDaily(){
        buildAndSend(false);
    }

    /**
     * 构建并发送简报
     * 
     * 完整的简报生成流程：
     * 1. 解析OPML文件获取RSS源配置
     * 2. 抓取各RSS源的最新文章
     * 3. 基于历史数据去重
     * 4. 使用AI生成文章摘要
     * 5. 按分类整理并限制数量
     * 6. 生成Markdown格式简报
     * 7. 保存到Obsidian（可选）
     * 8. 发送邮件（可选）
     * 
     * @param email 是否发送邮件
     * @return 生成的Markdown格式简报内容
     */
    public String buildAndSend(boolean email){
        // 1. 解析OPML文件，获取RSS源配置
        Map<String, List<OpmlService.Feed>> folders = opml.parse(opmlPath);
        
        // 2. 获取最近N天的文章标题，用于去重
        Instant since = Instant.now().minusSeconds(config.getDedupe().getRecentDays() * 86400L);
        List<String> recentTitles = repo.recentTitles(since);

        // 3. 按分类处理RSS源
        Map<String, List<Item>> sections = new LinkedHashMap<>();
        for (Map.Entry<String, List<OpmlService.Feed>> entry : folders.entrySet()){
            String folder = entry.getKey();
            List<Item> collected = new ArrayList<>();
            
            // 4. 遍历该分类下的所有RSS源
            for (OpmlService.Feed f : entry.getValue()){
                // 5. 抓取RSS源的最新N篇文章
                List<FeedService.Entry> list = feeds.fetch(f.xmlUrl(), config.getFetch().getMaxArticlesPerFeed());
                
                // 6. 基于历史标题进行去重（临时禁用去重测试）
                List<FeedService.Entry> filtered = list; // dedupe.dedupe(list, recentTitles, config.getDedupe().getSimilarityThreshold());
                
                // 7. 为每篇文章生成AI摘要并保存到数据库
                for (FeedService.Entry e : filtered){
                    Item item = Item.builder()
                            .url(e.url())
                            .title(e.title())
                            .summary(summary.bullets(e.title(), e.content(), lang))  // AI生成摘要
                            .publishedAt(e.published())
                            .source(e.source())
                            .folder(folder)
                            .addedAt(Instant.now())
                            .imageUrl(e.imageUrl())  // 添加图片URL
                            .build();
                    try { 
                        // 检查URL是否已存在，避免重复保存
                        if (repo.findByUrl(e.url()).isEmpty()) {
                            repo.save(item);  // 保存到数据库
                        }
                    } catch (Exception ex) {
                        // 记录保存失败但不中断流程
                        System.err.println("保存文章失败: " + item.getTitle() + ", 错误: " + ex.getMessage());
                    }
                    collected.add(item);
                }
            }
            
            // 8. 按发布时间排序，限制每个分类的文章数量
            List<Item> top = collected.stream()
                    .sorted(Comparator.comparing(Item::getPublishedAt, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                    .limit(sectionLimit)
                    .collect(Collectors.toList());
            if (!top.isEmpty()) sections.put(folderToCn(folder), top);
        }

        // 9. 生成Markdown格式的简报
        String md = briefing.buildMarkdown(sections);

        // 10. 保存到Obsidian（如果启用）
        if (obsidianEnable && vaultDir != null && !vaultDir.isBlank()) {
            try {
                Path dir = Path.of(vaultDir, subDir);
                Files.createDirectories(dir);  // 确保目录存在
                
                // 生成带运行次数的文件名，避免重复
                String fileName = generateUniqueFileName(dir, LocalDate.now());
                Path out = dir.resolve(fileName);
                Files.writeString(out, md, StandardCharsets.UTF_8);  // 写入Markdown文件

                // 11. 生成图片（如果启用）
                if (imageEnable) {
                    String imageName = generateUniqueFileName(dir, LocalDate.now(), ".png");
                    exporter.saveAsImage(md, dir.resolve(imageName));
                }
                
                System.out.println("[Obsidian] 简报已保存到: " + out);
            } catch (Exception ex) {
                System.err.println("[Obsidian] 写入失败: " + ex.getMessage());
            }
        }

        // 12. 发送邮件（如果需要且服务可用）
        if (email && delivery != null) delivery.sendEmail("Daily Briefing", md);
        return md;
    }

    /**
     * 生成唯一的文件名，避免重复
     * 
     * @param dir 目录路径
     * @param date 日期
     * @return 唯一文件名
     */
    private String generateUniqueFileName(Path dir, LocalDate date) {
        return generateUniqueFileName(dir, date, ".md");
    }
    
    /**
     * 生成唯一的文件名，避免重复
     * 
     * @param dir 目录路径
     * @param date 日期
     * @param extension 文件扩展名
     * @return 唯一文件名
     */
    private String generateUniqueFileName(Path dir, LocalDate date, String extension) {
        String baseName = "daily-briefing-" + date.toString();
        String fileName = baseName + extension;
        Path filePath = dir.resolve(fileName);
        
        // 如果文件不存在，直接返回
        if (!Files.exists(filePath)) {
            return fileName;
        }
        
        // 如果文件存在，添加运行次数
        int runCount = 1;
        do {
            fileName = baseName + "-" + runCount + extension;
            filePath = dir.resolve(fileName);
            runCount++;
        } while (Files.exists(filePath));
        
        return fileName;
    }

    /**
     * 将英文分类名称转换为中文
     * 
     * @param folder 英文分类名称
     * @return 对应的中文分类名称
     */
    private String folderToCn(String folder){
        // 从配置中获取映射关系
        if (config.getCategory().getFolderMapping() != null) {
            return config.getCategory().getFolderMapping().getOrDefault(folder, folder);
        }
        
        // 如果没有配置映射，使用默认映射
        if ("🌍 Macro & Economy".equals(folder)) {
            return "宏观与经济";
        } else if ("💡 Tech Frontier".equals(folder)) {
            return "科技前沿";
        } else if ("🚀 Startups & VC".equals(folder)) {
            return "创业与投资";
        } else if ("🌐 Community Radar".equals(folder)) {
            return "社区雷达";
        } else {
            return folder;  // 未知分类保持原样
        }
    }
}