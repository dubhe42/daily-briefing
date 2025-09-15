package com.futurebang.briefing.service;

import com.futurebang.briefing.config.BriefingConfig;
import com.futurebang.briefing.repo.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * BriefingScheduler 测试类
 * 
 * 测试新的文章生成逻辑，包括：
 * - 文件名唯一性生成
 * - Obsidian 写入功能
 * - 分类处理逻辑
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("简报调度器测试")
class BriefingSchedulerTest {

    @Mock
    private OpmlService opmlService;
    
    @Mock
    private FeedService feedService;
    
    @Mock
    private DedupeService dedupeService;
    
    @Mock
    private SummaryService summaryService;
    
    @Mock
    private BriefingService briefingService;
    
    @Mock
    private DeliveryService deliveryService;
    
    @Mock
    private MarkdownExporter markdownExporter;
    
    @Mock
    private ItemRepository itemRepository;
    
    @Mock
    private BriefingConfig briefingConfig;

    private BriefingScheduler briefingScheduler;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // 创建 BriefingScheduler 实例
        briefingScheduler = new BriefingScheduler(
            opmlService, feedService, dedupeService, summaryService,
            briefingService, Optional.of(deliveryService), markdownExporter, itemRepository, briefingConfig
        );
    }

    @Test
    @DisplayName("测试文件名唯一性生成 - 新文件")
    void testGenerateUniqueFileName_NewFile() throws Exception {
        // 使用反射访问私有方法进行测试
        java.lang.reflect.Method method = BriefingScheduler.class
            .getDeclaredMethod("generateUniqueFileName", Path.class, LocalDate.class);
        method.setAccessible(true);
        
        // 执行测试
        String fileName = (String) method.invoke(briefingScheduler, tempDir, LocalDate.now());
        
        // 验证结果
        assertEquals("daily-briefing-" + LocalDate.now() + ".md", fileName, "新文件应使用基础名称");
    }

    @Test
    @DisplayName("测试文件名唯一性生成 - 文件已存在")
    void testGenerateUniqueFileName_FileExists() throws Exception {
        // 创建已存在的文件
        String baseName = "daily-briefing-" + LocalDate.now() + ".md";
        Files.createFile(tempDir.resolve(baseName));
        
        // 使用反射访问私有方法进行测试
        java.lang.reflect.Method method = BriefingScheduler.class
            .getDeclaredMethod("generateUniqueFileName", Path.class, LocalDate.class);
        method.setAccessible(true);
        
        // 执行测试
        String fileName = (String) method.invoke(briefingScheduler, tempDir, LocalDate.now());
        
        // 验证结果
        String expectedName = "daily-briefing-" + LocalDate.now() + "-1.md";
        assertEquals(expectedName, fileName, "文件已存在时应添加运行次数");
        
        // 验证文件确实不存在
        assertFalse(Files.exists(tempDir.resolve(fileName)), "生成的文件名对应的文件不应存在");
    }

    @Test
    @DisplayName("测试文件名唯一性生成 - 多个文件已存在")
    void testGenerateUniqueFileName_MultipleFilesExist() throws Exception {
        // 创建多个已存在的文件
        LocalDate today = LocalDate.now();
        String baseName = "daily-briefing-" + today + ".md";
        Files.createFile(tempDir.resolve(baseName));
        Files.createFile(tempDir.resolve("daily-briefing-" + today + "-1.md"));
        Files.createFile(tempDir.resolve("daily-briefing-" + today + "-2.md"));
        
        // 使用反射访问私有方法进行测试
        java.lang.reflect.Method method = BriefingScheduler.class
            .getDeclaredMethod("generateUniqueFileName", Path.class, LocalDate.class);
        method.setAccessible(true);
        
        // 执行测试
        String fileName = (String) method.invoke(briefingScheduler, tempDir, today);
        
        // 验证结果
        String expectedName = "daily-briefing-" + today + "-3.md";
        assertEquals(expectedName, fileName, "多个文件已存在时应使用下一个可用的运行次数");
        
        // 验证文件确实不存在
        assertFalse(Files.exists(tempDir.resolve(fileName)), "生成的文件名对应的文件不应存在");
    }

    @Test
    @DisplayName("测试文件名唯一性生成 - 带扩展名")
    void testGenerateUniqueFileName_WithExtension() throws Exception {
        // 使用反射访问私有方法进行测试
        java.lang.reflect.Method method = BriefingScheduler.class
            .getDeclaredMethod("generateUniqueFileName", Path.class, LocalDate.class, String.class);
        method.setAccessible(true);
        
        // 执行测试
        String fileName = (String) method.invoke(briefingScheduler, tempDir, LocalDate.now(), ".png");
        
        // 验证结果
        assertEquals("daily-briefing-" + LocalDate.now() + ".png", fileName, "应使用指定的扩展名");
    }

    @Test
    @DisplayName("测试文件名唯一性生成 - 带扩展名且文件已存在")
    void testGenerateUniqueFileName_WithExtensionFileExists() throws Exception {
        // 创建已存在的文件
        LocalDate today = LocalDate.now();
        String baseName = "daily-briefing-" + today + ".png";
        Files.createFile(tempDir.resolve(baseName));
        
        // 使用反射访问私有方法进行测试
        java.lang.reflect.Method method = BriefingScheduler.class
            .getDeclaredMethod("generateUniqueFileName", Path.class, LocalDate.class, String.class);
        method.setAccessible(true);
        
        // 执行测试
        String fileName = (String) method.invoke(briefingScheduler, tempDir, today, ".png");
        
        // 验证结果
        String expectedName = "daily-briefing-" + today + "-1.png";
        assertEquals(expectedName, fileName, "带扩展名的文件已存在时应添加运行次数");
    }

    @Test
    @DisplayName("测试 Obsidian 写入功能 - 基本写入")
    void testObsidianWrite_BasicWrite() throws Exception {
        // 设置测试环境
        Path obsidianDir = tempDir.resolve("obsidian");
        Files.createDirectories(obsidianDir);
        
        // 模拟配置
        when(briefingConfig.getDedupe()).thenReturn(createMockDedupeConfig());
        when(briefingConfig.getFetch()).thenReturn(createMockFetchConfig());
        when(briefingConfig.getCategory()).thenReturn(createMockCategoryConfig());
        
        // 模拟服务调用
        when(opmlService.parse(any())).thenReturn(createMockFolders());
        when(feedService.fetch(any(), any())).thenReturn(createMockFeedEntries());
        when(summaryService.bullets(any(), any(), any())).thenReturn("测试摘要");
        when(itemRepository.findByUrl(any())).thenReturn(Optional.empty());
        when(itemRepository.recentTitles(any())).thenReturn(new ArrayList<>());
        when(briefingService.buildMarkdown(any())).thenReturn("# 测试简报\n\n测试内容");
        
        // 使用反射设置私有字段
        setPrivateField(briefingScheduler, "obsidianEnable", true);
        setPrivateField(briefingScheduler, "vaultDir", obsidianDir.toString());
        setPrivateField(briefingScheduler, "subDir", "DailyBriefing");
        setPrivateField(briefingScheduler, "imageEnable", false);
        
        // 执行测试
        String result = briefingScheduler.buildAndSend(false);
        
        // 验证结果
        assertNotNull(result, "返回结果不应为空");
        assertEquals("# 测试简报\n\n测试内容", result, "应返回正确的Markdown内容");
        
        // 验证文件是否创建
        Path expectedFile = obsidianDir.resolve("DailyBriefing");
        assertTrue(Files.exists(expectedFile), "Obsidian目录应被创建");
        
        // 验证文件内容
        String[] files = expectedFile.toFile().list();
        assertNotNull(files, "DailyBriefing目录中应有文件");
        assertEquals(1, files.length, "应创建一个文件");
        assertTrue(files[0].startsWith("daily-briefing-"), "文件名应以daily-briefing-开头");
        assertTrue(files[0].endsWith(".md"), "文件名应以.md结尾");
    }

    @Test
    @DisplayName("测试 Obsidian 写入功能 - 文件重复处理")
    void testObsidianWrite_FileDuplicateHandling() throws Exception {
        // 设置测试环境
        Path obsidianDir = tempDir.resolve("obsidian");
        Files.createDirectories(obsidianDir);
        Path dailyBriefingDir = obsidianDir.resolve("DailyBriefing");
        Files.createDirectories(dailyBriefingDir);
        
        // 创建已存在的文件
        String existingFile = "daily-briefing-" + LocalDate.now() + ".md";
        Files.createFile(dailyBriefingDir.resolve(existingFile));
        
        // 模拟配置和服务
        setupMockServices();
        setPrivateField(briefingScheduler, "obsidianEnable", true);
        setPrivateField(briefingScheduler, "vaultDir", obsidianDir.toString());
        setPrivateField(briefingScheduler, "subDir", "DailyBriefing");
        
        // 执行测试
        briefingScheduler.buildAndSend(false);
        
        // 验证新文件是否创建
        String[] files = dailyBriefingDir.toFile().list();
        assertNotNull(files, "DailyBriefing目录中应有文件");
        assertEquals(2, files.length, "应创建两个文件");
        
        // 验证新文件名的格式
        boolean hasNewFile = false;
        for (String file : files) {
            if (file.equals("daily-briefing-" + LocalDate.now() + "-1.md")) {
                hasNewFile = true;
                break;
            }
        }
        assertTrue(hasNewFile, "应创建带运行次数的新文件");
    }

    // 辅助方法
    private BriefingConfig.DedupeConfig createMockDedupeConfig() {
        BriefingConfig.DedupeConfig config = mock(BriefingConfig.DedupeConfig.class);
        when(config.getRecentDays()).thenReturn(7);
        when(config.getSimilarityThreshold()).thenReturn(0.75);
        return config;
    }
    
    private BriefingConfig.FetchConfig createMockFetchConfig() {
        BriefingConfig.FetchConfig config = mock(BriefingConfig.FetchConfig.class);
        when(config.getMaxArticlesPerFeed()).thenReturn(30);
        return config;
    }
    
    private BriefingConfig.CategoryConfig createMockCategoryConfig() {
        BriefingConfig.CategoryConfig config = mock(BriefingConfig.CategoryConfig.class);
        Map<String, String> mapping = new HashMap<>();
        mapping.put("Macro & Economy", "宏观与经济");
        mapping.put("Tech Frontier", "科技前沿");
        when(config.getFolderMapping()).thenReturn(mapping);
        return config;
    }
    
    private Map<String, List<OpmlService.Feed>> createMockFolders() {
        Map<String, List<OpmlService.Feed>> folders = new HashMap<>();
        List<OpmlService.Feed> feeds = new ArrayList<>();
        feeds.add(new OpmlService.Feed("测试RSS", "https://example.com/rss", "https://example.com"));
        folders.put("Macro & Economy", feeds);
        return folders;
    }
    
    private List<FeedService.Entry> createMockFeedEntries() {
        List<FeedService.Entry> entries = new ArrayList<>();
        entries.add(new FeedService.Entry(
            "测试文章标题",
            "测试文章内容",
            "https://example.com/article1",
            java.time.Instant.now(),
            "测试来源",
            null
        ));
        return entries;
    }
    
    private void setupMockServices() throws Exception {
        when(briefingConfig.getDedupe()).thenReturn(createMockDedupeConfig());
        when(briefingConfig.getFetch()).thenReturn(createMockFetchConfig());
        when(briefingConfig.getCategory()).thenReturn(createMockCategoryConfig());
        when(opmlService.parse(any())).thenReturn(createMockFolders());
        when(feedService.fetch(any(), any())).thenReturn(createMockFeedEntries());
        when(summaryService.bullets(any(), any(), any())).thenReturn("测试摘要");
        when(itemRepository.findByUrl(any())).thenReturn(Optional.empty());
        when(itemRepository.recentTitles(any())).thenReturn(new ArrayList<>());
        when(briefingService.buildMarkdown(any())).thenReturn("# 测试简报\n\n测试内容");
    }
    
    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
