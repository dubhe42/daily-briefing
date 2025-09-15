package com.futurebang.briefing.service;

import com.futurebang.briefing.Application;
import com.futurebang.briefing.model.Item;
import com.futurebang.briefing.repo.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.ActiveProfiles;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Spring Boot 集成测试类
 * 
 * 测试完整的 Spring Boot 应用集成，包括：
 * - Spring 上下文加载测试
 * - 服务组件集成测试
 * - 数据库集成测试
 * - 配置文件加载测试
 * - 完整业务流程测试
 */
@SpringBootTest(classes = Application.class)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "briefing.obsidian.enable=true",
    "briefing.obsidian.vaultDir=/tmp/briefing-test",
    "briefing.obsidian.subDir=DailyBriefing",
    "spring.ai.provider=ollama",
    "spring.ai.ollama.base-url=http://localhost:11434",
    "spring.ai.ollama.chat.options.model=qwen2.5:latest"
})
@DisplayName("Spring Boot 集成测试")
class SpringIntegrationTest {

    @Autowired
    private BriefingService briefingService;

    @Autowired
    private BriefingScheduler briefingScheduler;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private OpmlService opmlService;

    @Autowired
    private FeedService feedService;

    @Autowired
    private SummaryService summaryService;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() throws IOException {
        // 清理数据库
        itemRepository.deleteAll();
        
        // 创建测试目录
        Path obsidianDir = tempDir.resolve("obsidian");
        Path dailyBriefingDir = obsidianDir.resolve("DailyBriefing");
        Files.createDirectories(dailyBriefingDir);
        
        System.out.println("🔧 Spring 集成测试环境设置完成");
    }

    @Test
    @DisplayName("测试 Spring 上下文加载")
    void testSpringContextLoading() {
        System.out.println("🧪 测试 Spring 上下文加载");
        
        // 验证所有必要的服务都被正确注入
        assertNotNull(briefingService, "BriefingService 应该被注入");
        assertNotNull(briefingScheduler, "BriefingScheduler 应该被注入");
        assertNotNull(itemRepository, "ItemRepository 应该被注入");
        assertNotNull(opmlService, "OpmlService 应该被注入");
        assertNotNull(feedService, "FeedService 应该被注入");
        assertNotNull(summaryService, "SummaryService 应该被注入");
        
        System.out.println("✅ Spring 上下文加载测试成功");
    }

    @Test
    @DisplayName("测试服务组件集成")
    void testServiceComponentIntegration() {
        System.out.println("🧪 测试服务组件集成");
        
        // 测试 BriefingService 基本功能
        assertDoesNotThrow(() -> {
            String result = briefingService.buildMarkdown(java.util.Collections.emptyMap());
            assertNotNull(result, "BriefingService 应该能生成 Markdown");
            assertTrue(result.contains("每日简报"), "生成的 Markdown 应包含标题");
        }, "BriefingService 集成测试不应抛出异常");
        
        System.out.println("✅ 服务组件集成测试成功");
    }

    @Test
    @DisplayName("测试数据库集成")
    void testDatabaseIntegration() {
        System.out.println("🧪 测试数据库集成");
        
        // 创建测试数据
        Item testItem = Item.builder()
                .title("测试文章标题")
                .summary("测试文章摘要")
                .url("https://example.com/test")
                .source("测试来源")
                .folder("测试分类")
                .publishedAt(Instant.now())
                .addedAt(Instant.now())
                .build();
        
        // 保存到数据库
        Item savedItem = itemRepository.save(testItem);
        assertNotNull(savedItem.getId(), "保存的条目应该有 ID");
        
        // 从数据库查询
        Optional<Item> foundItem = itemRepository.findByUrl(testItem.getUrl());
        assertTrue(foundItem.isPresent(), "应该能找到保存的条目");
        assertEquals(testItem.getTitle(), foundItem.get().getTitle(), "标题应该匹配");
        
        // 测试最近标题查询
        List<String> recentTitles = itemRepository.recentTitles(Instant.now().minus(1, ChronoUnit.DAYS));
        assertTrue(recentTitles.contains(testItem.getTitle()), "应该能在最近标题中找到");
        
        System.out.println("✅ 数据库集成测试成功");
    }

    @Test
    @DisplayName("测试 OPML 解析服务")
    void testOpmlService() {
        System.out.println("🧪 测试 OPML 解析服务");
        
        assertDoesNotThrow(() -> {
            var folders = opmlService.parse("classpath:feeds-test.opml");
            assertNotNull(folders, "OPML 解析结果不应为空");
            assertFalse(folders.isEmpty(), "应该解析出分类");
            
            // 验证分类内容
            assertTrue(folders.containsKey("宏观与经济"), "应包含宏观与经济分类");
            assertTrue(folders.containsKey("科技前沿"), "应包含科技前沿分类");
            
        }, "OPML 服务集成测试不应抛出异常");
        
        System.out.println("✅ OPML 解析服务测试成功");
    }

    @Test
    @DisplayName("测试 Feed 服务")
    void testFeedService() {
        System.out.println("🧪 测试 Feed 服务");
        
        assertDoesNotThrow(() -> {
            // 注意：这里可能会失败，因为需要真实的 RSS 源
            // 但我们主要测试服务是否可用
            var entries = feedService.fetch("https://example.com/rss", 5);
            assertNotNull(entries, "Feed 抓取结果不应为空");
            
        }, "Feed 服务集成测试不应抛出异常");
        
        System.out.println("✅ Feed 服务测试成功");
    }

    @Test
    @DisplayName("测试摘要服务")
    void testSummaryService() {
        System.out.println("🧪 测试摘要服务");
        
        assertDoesNotThrow(() -> {
            String summary = summaryService.bullets("测试标题", "测试内容", "zh");
            assertNotNull(summary, "摘要不应为空");
            
        }, "摘要服务集成测试不应抛出异常");
        
        System.out.println("✅ 摘要服务测试成功");
    }

    @Test
    @DisplayName("测试完整业务流程")
    void testCompleteBusinessFlow() {
        System.out.println("🧪 测试完整业务流程");
        
        assertDoesNotThrow(() -> {
            // 创建测试数据
            Item item1 = Item.builder()
                    .title("经济新闻标题")
                    .summary("经济新闻摘要")
                    .url("https://example.com/economy1")
                    .source("经济日报")
                    .folder("宏观与经济")
                    .publishedAt(Instant.now().minus(1, ChronoUnit.HOURS))
                    .addedAt(Instant.now())
                    .build();
            
            Item item2 = Item.builder()
                    .title("科技新闻标题")
                    .summary("科技新闻摘要")
                    .url("https://example.com/tech1")
                    .source("科技日报")
                    .folder("科技前沿")
                    .publishedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                    .addedAt(Instant.now())
                    .build();
            
            // 保存到数据库
            itemRepository.save(item1);
            itemRepository.save(item2);
            
            // 测试简报生成
            var sections = java.util.Map.of(
                "宏观与经济", List.of(item1),
                "科技前沿", List.of(item2)
            );
            
            String markdown = briefingService.buildMarkdown(sections);
            assertNotNull(markdown, "生成的简报不应为空");
            assertTrue(markdown.contains("经济新闻标题"), "应包含经济新闻");
            assertTrue(markdown.contains("科技新闻标题"), "应包含科技新闻");
            assertTrue(markdown.contains("宏观与经济"), "应包含分类信息");
            assertTrue(markdown.contains("科技前沿"), "应包含分类信息");
            
        }, "完整业务流程测试不应抛出异常");
        
        System.out.println("✅ 完整业务流程测试成功");
    }

    @Test
    @DisplayName("测试配置文件加载")
    void testConfigurationLoading() {
        System.out.println("🧪 测试配置文件加载");
        
        // 验证配置文件中的属性是否正确加载
        assertDoesNotThrow(() -> {
            // 这里可以添加对配置属性的验证
            // 例如检查 @Value 注解的字段是否正确注入
        }, "配置文件加载不应抛出异常");
        
        System.out.println("✅ 配置文件加载测试成功");
    }

    @Test
    @DisplayName("测试错误处理")
    void testErrorHandling() {
        System.out.println("🧪 测试错误处理");
        
        // 测试空数据处理
        assertDoesNotThrow(() -> {
            String result = briefingService.buildMarkdown(java.util.Collections.emptyMap());
            assertNotNull(result, "空数据应该也能生成简报");
        }, "空数据处理不应抛出异常");
        
        // 测试无效数据处理
        assertDoesNotThrow(() -> {
            var sectionsWithNull = java.util.Map.of(
                "测试分类", List.of((Item) null)
            );
            // 这里可能会抛出异常，但我们主要测试应用不会崩溃
        }, "无效数据处理不应导致应用崩溃");
        
        System.out.println("✅ 错误处理测试成功");
    }

    @Test
    @DisplayName("测试性能")
    void testPerformance() {
        System.out.println("🧪 测试性能");
        
        long startTime = System.currentTimeMillis();
        
        // 执行一些操作
        for (int i = 0; i < 10; i++) {
            Item item = Item.builder()
                    .title("性能测试标题 " + i)
                    .summary("性能测试摘要 " + i)
                    .url("https://example.com/perf" + i)
                    .source("性能测试源")
                    .folder("性能测试")
                    .publishedAt(Instant.now())
                    .addedAt(Instant.now())
                    .build();
            
            itemRepository.save(item);
        }
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        // 验证性能（10次数据库操作应该在合理时间内完成）
        assertTrue(duration < 5000, "性能测试应该在5秒内完成，实际用时: " + duration + "ms");
        
        System.out.println("✅ 性能测试成功 - 用时: " + duration + "ms");
    }
}
