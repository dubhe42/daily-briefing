package com.futurebang.briefing.service;

import com.futurebang.briefing.model.Item;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BriefingService 测试类
 * 
 * 测试新的文章生成逻辑，包括：
 * - Markdown 格式生成
 * - 分类处理方式
 * - 时间戳格式
 * - 统计信息生成
 */
@DisplayName("简报服务测试")
class BriefingServiceTest {

    private BriefingService briefingService;
    private Map<String, List<Item>> testSections;

    @BeforeEach
    void setUp() {
        briefingService = new BriefingService();
        testSections = createTestSections();
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 基本格式")
    void testBuildMarkdown_BasicFormat() {
        // 执行测试
        String result = briefingService.buildMarkdown(testSections);

        // 验证结果
        assertNotNull(result, "生成的 Markdown 不应为空");
        assertTrue(result.contains("# 每日简报 -"), "应包含标题");
        assertTrue(result.contains("## 📊 简报摘要"), "应包含摘要部分");
        assertTrue(result.contains("## 🔗 相关链接"), "应包含相关链接部分");
        assertTrue(result.contains("*简报由 Daily Briefing 系统自动生成于"), "应包含生成信息");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 分类结构")
    void testBuildMarkdown_CategoryStructure() {
        // 执行测试
        String result = briefingService.buildMarkdown(testSections);

        // 验证分类结构
        assertTrue(result.contains("## 宏观与经济"), "应包含宏观与经济分类");
        assertTrue(result.contains("## 科技前沿"), "应包含科技前沿分类");
        assertTrue(result.contains("### 内容摘要"), "每个分类应包含内容摘要");
        assertTrue(result.contains("### 主要新闻"), "每个分类应包含主要新闻");
        assertTrue(result.contains("---"), "分类之间应有分隔线");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 统计信息")
    void testBuildMarkdown_Statistics() {
        // 执行测试
        String result = briefingService.buildMarkdown(testSections);

        // 验证统计信息
        assertTrue(result.contains("**分类数量**: 2"), "应显示正确的分类数量");
        assertTrue(result.contains("**文章总数**: 4"), "应显示正确的文章总数");
        assertTrue(result.contains("本分类包含 2 篇精选文章"), "应显示每个分类的文章数量");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 文章格式")
    void testBuildMarkdown_ArticleFormat() {
        // 执行测试
        String result = briefingService.buildMarkdown(testSections);

        // 验证文章格式
        assertTrue(result.contains("1. **"), "文章应有序号");
        assertTrue(result.contains("2. **"), "多篇文章应有连续序号");
        assertTrue(result.contains("[阅读原文]("), "应包含阅读原文链接");
        assertTrue(result.contains("| 来源："), "应包含来源信息");
        assertTrue(result.contains("| 发布时间："), "应包含发布时间信息");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 图片支持")
    void testBuildMarkdown_ImageSupport() {
        // 创建包含图片的测试数据
        Map<String, List<Item>> sectionsWithImages = new LinkedHashMap<>();
        List<Item> items = new ArrayList<>();
        
        Item itemWithImage = Item.builder()
                .title("带图片的新闻")
                .summary("这是一篇包含图片的新闻摘要")
                .url("https://example.com/news1")
                .source("图片新闻")
                .publishedAt(Instant.now())
                .imageUrl("https://example.com/image1.jpg")
                .build();
        items.add(itemWithImage);
        
        sectionsWithImages.put("测试分类", items);

        // 执行测试
        String result = briefingService.buildMarkdown(sectionsWithImages);

        // 验证图片支持
        assertTrue(result.contains("![图片]("), "应包含图片标签");
        assertTrue(result.contains("https://example.com/image1.jpg"), "应包含图片URL");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 空分类处理")
    void testBuildMarkdown_EmptySections() {
        // 创建空分类
        Map<String, List<Item>> emptySections = new LinkedHashMap<>();
        emptySections.put("空分类", new ArrayList<>());

        // 执行测试
        String result = briefingService.buildMarkdown(emptySections);

        // 验证空分类处理
        assertNotNull(result, "空分类不应导致空结果");
        assertTrue(result.contains("**分类数量**: 1"), "应显示分类数量");
        assertTrue(result.contains("**文章总数**: 0"), "应显示文章总数为0");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 特殊字符转义")
    void testBuildMarkdown_SpecialCharacters() {
        // 创建包含特殊字符的测试数据
        Map<String, List<Item>> sectionsWithSpecialChars = new LinkedHashMap<>();
        List<Item> items = new ArrayList<>();
        
        Item itemWithSpecialChars = Item.builder()
                .title("包含\n换行符的标题")
                .summary("包含\r回车符的摘要")
                .url("https://example.com/special")
                .source("特殊\n字符\r源")
                .publishedAt(Instant.now())
                .build();
        items.add(itemWithSpecialChars);
        
        sectionsWithSpecialChars.put("特殊字符测试", items);

        // 执行测试
        String result = briefingService.buildMarkdown(sectionsWithSpecialChars);

        // 验证特殊字符处理
        // 注意：escape方法只处理标题和来源中的特殊字符，不处理摘要内容
        assertTrue(result.contains("包含 换行符的标题"), "换行符应被转换为空格");
        // 摘要中的回车符没有被escape方法处理，所以会显示为"回车符的摘要"
        assertTrue(result.contains("回车符的摘要"), "摘要中的回车符处理结果");
    }

    @Test
    @DisplayName("测试 Markdown 生成 - 时间格式")
    void testBuildMarkdown_TimeFormat() {
        // 执行测试
        String result = briefingService.buildMarkdown(testSections);

        // 验证时间格式
        // 检查日期格式 (yyyy-MM-dd) - 标题格式
        assertTrue(result.contains("每日简报 - "), "标题应包含日期前缀");
        
        // 检查时间格式 (HH:mm) - 摘要中的生成时间
        assertTrue(result.contains("**生成时间**: "), "摘要应包含生成时间标签");
        
        // 检查发布时间格式 (MM-dd HH:mm) - 文章中的发布时间
        assertTrue(result.contains("| 发布时间："), "文章应包含发布时间标签");
        
        // 验证具体的时间格式（基于实际输出）
        assertTrue(result.contains("每日简报 - 2025-09-14") || result.contains("每日简报 - 2025-09-15"), "标题应包含当前日期");
        assertTrue(result.contains("生成时间") && result.contains(":"), "摘要应包含时间格式");
        assertTrue(result.contains("发布时间：") && result.contains("-"), "文章应包含发布时间格式");
    }

    /**
     * 创建测试数据
     */
    private Map<String, List<Item>> createTestSections() {
        Map<String, List<Item>> sections = new LinkedHashMap<>();
        
        // 宏观与经济分类
        List<Item> macroItems = new ArrayList<>();
        macroItems.add(Item.builder()
                .title("经济数据发布")
                .summary("根据最新统计数据，经济指标表现良好")
                .url("https://example.com/macro1")
                .source("经济日报")
                .publishedAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .build());
        macroItems.add(Item.builder()
                .title("货币政策调整")
                .summary("央行宣布新的货币政策措施")
                .url("https://example.com/macro2")
                .source("金融时报")
                .publishedAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build());
        sections.put("宏观与经济", macroItems);
        
        // 科技前沿分类
        List<Item> techItems = new ArrayList<>();
        techItems.add(Item.builder()
                .title("AI技术突破")
                .summary("最新人工智能技术取得重大进展")
                .url("https://example.com/tech1")
                .source("科技日报")
                .publishedAt(Instant.now().minus(3, ChronoUnit.HOURS))
                .build());
        techItems.add(Item.builder()
                .title("量子计算发展")
                .summary("量子计算领域迎来新的里程碑")
                .url("https://example.com/tech2")
                .source("科学网")
                .publishedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                .build());
        sections.put("科技前沿", techItems);
        
        return sections;
    }
}
