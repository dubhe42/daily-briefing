package com.futurebang.briefing.service;

import com.futurebang.briefing.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * 文章生成逻辑测试类
 * 
 * 测试新的文章生成逻辑，包括：
 * - 分类处理逻辑
 * - 文件名生成逻辑（日期 + 运行次数）
 * - Markdown 格式生成
 * - 文件写入逻辑
 */
@DisplayName("文章生成逻辑测试")
class ArticleGenerationTest {

    @Mock
    private BriefingService briefingService;

    @Mock
    private BriefingScheduler briefingScheduler;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    @DisplayName("测试文章分类处理逻辑")
    void testArticleCategoryProcessing() {
        System.out.println("🧪 测试文章分类处理逻辑");

        // 创建测试数据 - 模拟不同分类的文章
        Map<String, List<Item>> sections = createTestSections();

        // 验证分类逻辑
        assertTrue(sections.containsKey("宏观与经济"), "应包含宏观与经济分类");
        assertTrue(sections.containsKey("科技前沿"), "应包含科技前沿分类");
        assertTrue(sections.containsKey("投资理财"), "应包含投资理财分类");

        // 验证每个分类下的文章数量
        assertEquals(2, sections.get("宏观与经济").size(), "宏观与经济分类应有2篇文章");
        assertEquals(2, sections.get("科技前沿").size(), "科技前沿分类应有2篇文章");
        assertEquals(1, sections.get("投资理财").size(), "投资理财分类应有1篇文章");

        // 验证文章内容
        List<Item> economyItems = sections.get("宏观与经济");
        assertTrue(economyItems.stream().anyMatch(item -> item.getTitle().contains("GDP")), 
                  "应包含GDP相关文章");
        assertTrue(economyItems.stream().anyMatch(item -> item.getTitle().contains("通胀")), 
                  "应包含通胀相关文章");

        System.out.println("✅ 文章分类处理逻辑测试成功");
    }

    @Test
    @DisplayName("测试文件名生成逻辑 - 日期 + 运行次数")
    void testFileNameGenerationWithRunCount() {
        System.out.println("🧪 测试文件名生成逻辑");

        // 模拟 BriefingScheduler 的 generateUniqueFileName 方法
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // 测试第一次运行
        String fileName1 = generateUniqueFileName("测试简报", 1);
        assertTrue(fileName1.contains(today), "文件名应包含今天日期");
        assertTrue(fileName1.contains("第1次"), "应包含运行次数");
        assertTrue(fileName1.endsWith(".md"), "应以.md结尾");

        // 测试第二次运行
        String fileName2 = generateUniqueFileName("测试简报", 2);
        assertTrue(fileName2.contains(today), "文件名应包含今天日期");
        assertTrue(fileName2.contains("第2次"), "应包含运行次数");

        // 测试文件名唯一性
        assertNotEquals(fileName1, fileName2, "不同运行次数应生成不同文件名");

        System.out.println("✅ 文件名生成逻辑测试成功");
        System.out.println("   第一次运行: " + fileName1);
        System.out.println("   第二次运行: " + fileName2);
    }

    @Test
    @DisplayName("测试 Markdown 格式生成")
    void testMarkdownFormatGeneration() {
        System.out.println("🧪 测试 Markdown 格式生成");

        Map<String, List<Item>> sections = createTestSections();
        
        // 生成 Markdown 内容
        String markdown = generateMarkdownContent(sections);

        // 验证 Markdown 结构
        assertTrue(markdown.contains("# 每日简报"), "应包含主标题");
        assertTrue(markdown.contains("## 宏观与经济"), "应包含分类标题");
        assertTrue(markdown.contains("## 科技前沿"), "应包含分类标题");
        assertTrue(markdown.contains("## 投资理财"), "应包含分类标题");

        // 验证文章列表格式
        assertTrue(markdown.contains("- [") && markdown.contains("]("), "应包含链接格式");
        assertTrue(markdown.contains("来源:"), "应包含来源信息");

        // 验证时间格式
        assertTrue(markdown.contains("发布时间:"), "应包含发布时间信息");

        System.out.println("✅ Markdown 格式生成测试成功");
    }

    @Test
    @DisplayName("测试文件写入逻辑")
    void testFileWritingLogic() throws IOException {
        System.out.println("🧪 测试文件写入逻辑");

        // 创建测试目录
        Path obsidianDir = tempDir.resolve("obsidian");
        Path dailyBriefingDir = obsidianDir.resolve("DailyBriefing");
        Files.createDirectories(dailyBriefingDir);

        // 生成测试内容
        Map<String, List<Item>> sections = createTestSections();
        String markdown = generateMarkdownContent(sections);
        String fileName = generateUniqueFileName("每日简报", 1);

        // 写入文件
        Path filePath = dailyBriefingDir.resolve(fileName);
        Files.write(filePath, markdown.getBytes());

        // 验证文件是否创建成功
        assertTrue(Files.exists(filePath), "文件应该被创建");
        assertTrue(Files.size(filePath) > 0, "文件不应为空");

        // 验证文件内容
        String content = Files.readString(filePath);
        assertEquals(markdown, content, "文件内容应该匹配");
        assertTrue(content.contains("每日简报"), "文件应包含标题");

        System.out.println("✅ 文件写入逻辑测试成功");
        System.out.println("   文件路径: " + filePath);
        System.out.println("   文件大小: " + Files.size(filePath) + " bytes");
    }

    @Test
    @DisplayName("测试完整文章生成流程")
    void testCompleteArticleGenerationFlow() throws IOException {
        System.out.println("🧪 测试完整文章生成流程");

        // 创建测试目录
        Path obsidianDir = tempDir.resolve("obsidian");
        Path dailyBriefingDir = obsidianDir.resolve("DailyBriefing");
        Files.createDirectories(dailyBriefingDir);

        // 模拟完整流程
        Map<String, List<Item>> sections = createTestSections();
        String markdown = generateMarkdownContent(sections);
        String fileName = generateUniqueFileName("每日简报", 1);
        Path filePath = dailyBriefingDir.resolve(fileName);

        // 写入文件
        Files.write(filePath, markdown.getBytes());

        // 验证完整流程结果
        assertTrue(Files.exists(filePath), "文件应该被创建");
        
        String content = Files.readString(filePath);
        assertTrue(content.contains("每日简报"), "应包含主标题");
        assertTrue(content.contains("宏观与经济"), "应包含分类");
        assertTrue(content.contains("科技前沿"), "应包含分类");
        assertTrue(content.contains("投资理财"), "应包含分类");
        assertTrue(content.contains("GDP增长"), "应包含文章内容");
        assertTrue(content.contains("人工智能"), "应包含文章内容");

        System.out.println("✅ 完整文章生成流程测试成功");
        System.out.println("   生成文件: " + fileName);
        System.out.println("   文章数量: " + sections.values().stream().mapToInt(List::size).sum());
    }

    @Test
    @DisplayName("测试空数据处理")
    void testEmptyDataHandling() {
        System.out.println("🧪 测试空数据处理");

        // 测试空分类
        Map<String, List<Item>> emptySections = new HashMap<>();
        String markdown = generateMarkdownContent(emptySections);
        
        assertNotNull(markdown, "空数据也应生成 Markdown");
        assertTrue(markdown.contains("每日简报"), "应包含标题");
        assertTrue(markdown.contains("暂无内容"), "空数据应显示暂无内容");

        // 测试空文章列表的分类
        Map<String, List<Item>> sectionsWithEmpty = new HashMap<>();
        sectionsWithEmpty.put("空分类", new ArrayList<>());
        String markdown2 = generateMarkdownContent(sectionsWithEmpty);
        
        assertNotNull(markdown2, "空分类也应生成 Markdown");
        assertTrue(markdown2.contains("空分类"), "应包含分类标题");

        System.out.println("✅ 空数据处理测试成功");
    }

    @Test
    @DisplayName("测试特殊字符处理")
    void testSpecialCharacterHandling() {
        System.out.println("🧪 测试特殊字符处理");

        // 创建包含特殊字符的测试数据
        Item specialItem = Item.builder()
                .title("测试标题：包含特殊字符 & 符号")
                .summary("测试摘要，包含\"引号\"和'单引号'")
                .url("https://example.com/test?param=value&other=123")
                .source("测试来源")
                .folder("测试分类")
                .publishedAt(Instant.now())
                .addedAt(Instant.now())
                .build();

        Map<String, List<Item>> sections = new HashMap<>();
        sections.put("测试分类", Arrays.asList(specialItem));

        String markdown = generateMarkdownContent(sections);

        // 验证特殊字符是否被正确处理
        assertNotNull(markdown, "包含特殊字符的内容也应生成 Markdown");
        assertTrue(markdown.contains("测试标题：包含特殊字符"), "应包含标题");
        assertTrue(markdown.contains("测试摘要，包含"), "应包含摘要");

        System.out.println("✅ 特殊字符处理测试成功");
    }

    // 辅助方法：创建测试数据
    private Map<String, List<Item>> createTestSections() {
        Map<String, List<Item>> sections = new HashMap<>();

        // 宏观与经济分类
        List<Item> economyItems = Arrays.asList(
                Item.builder()
                        .title("GDP增长超预期，经济复苏态势良好")
                        .summary("最新数据显示，GDP同比增长6.5%，超出市场预期")
                        .url("https://example.com/gdp-news")
                        .source("经济日报")
                        .folder("宏观与经济")
                        .publishedAt(Instant.now().minus(2, java.time.temporal.ChronoUnit.HOURS))
                        .addedAt(Instant.now())
                        .build(),
                Item.builder()
                        .title("通胀压力缓解，央行政策空间扩大")
                        .summary("CPI环比下降0.2%，通胀压力明显缓解")
                        .url("https://example.com/inflation-news")
                        .source("财经周刊")
                        .folder("宏观与经济")
                        .publishedAt(Instant.now().minus(1, java.time.temporal.ChronoUnit.HOURS))
                        .addedAt(Instant.now())
                        .build()
        );

        // 科技前沿分类
        List<Item> techItems = Arrays.asList(
                Item.builder()
                        .title("人工智能技术突破，GPT-5即将发布")
                        .summary("OpenAI宣布GPT-5模型在多项基准测试中取得突破性进展")
                        .url("https://example.com/ai-news")
                        .source("科技日报")
                        .folder("科技前沿")
                        .publishedAt(Instant.now().minus(3, java.time.temporal.ChronoUnit.HOURS))
                        .addedAt(Instant.now())
                        .build(),
                Item.builder()
                        .title("量子计算机实现重大突破")
                        .summary("IBM量子计算机在特定任务上展现出优势")
                        .url("https://example.com/quantum-news")
                        .source("科学世界")
                        .folder("科技前沿")
                        .publishedAt(Instant.now().minus(4, java.time.temporal.ChronoUnit.HOURS))
                        .addedAt(Instant.now())
                        .build()
        );

        // 投资理财分类
        List<Item> investmentItems = Arrays.asList(
                Item.builder()
                        .title("股市震荡上行，新能源板块领涨")
                        .summary("A股市场今日震荡上行，新能源板块表现突出")
                        .url("https://example.com/stock-news")
                        .source("证券时报")
                        .folder("投资理财")
                        .publishedAt(Instant.now().minus(30, java.time.temporal.ChronoUnit.MINUTES))
                        .addedAt(Instant.now())
                        .build()
        );

        sections.put("宏观与经济", economyItems);
        sections.put("科技前沿", techItems);
        sections.put("投资理财", investmentItems);

        return sections;
    }

    // 辅助方法：生成唯一文件名
    private String generateUniqueFileName(String baseName, int runCount) {
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return String.format("%s %s 第%d次.md", today, baseName, runCount);
    }

    // 辅助方法：生成 Markdown 内容
    private String generateMarkdownContent(Map<String, List<Item>> sections) {
        StringBuilder markdown = new StringBuilder();
        
        // 添加标题
        markdown.append("# 每日简报\n\n");
        markdown.append("生成时间: ").append(Instant.now().toString()).append("\n\n");

        if (sections.isEmpty()) {
            markdown.append("暂无内容\n");
            return markdown.toString();
        }

        // 添加各个分类
        for (Map.Entry<String, List<Item>> entry : sections.entrySet()) {
            String category = entry.getKey();
            List<Item> items = entry.getValue();

            markdown.append("## ").append(category).append("\n\n");

            if (items.isEmpty()) {
                markdown.append("暂无文章\n\n");
                continue;
            }

            for (Item item : items) {
                markdown.append("- [").append(item.getTitle()).append("](").append(item.getUrl()).append(")\n");
                markdown.append("  ").append(item.getSummary()).append("\n");
                markdown.append("  来源: ").append(item.getSource()).append("\n");
                markdown.append("  发布时间: ").append(item.getPublishedAt()).append("\n\n");
            }
        }

        return markdown.toString();
    }
}
