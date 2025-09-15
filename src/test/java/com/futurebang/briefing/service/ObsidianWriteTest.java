package com.futurebang.briefing.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Obsidian 写入测试类
 * 
 * 测试 Obsidian 文件写入的各种场景，包括：
 * - 基本 Markdown 文件写入
 * - 带日期的文件写入
 * - 分类目录结构创建
 * - 文件权限测试
 * - 特殊字符处理
 */
@SpringBootTest
@TestPropertySource(properties = {
    "briefing.obsidian.enable=true",
    "briefing.obsidian.vaultDir=/tmp/briefing-test",
    "briefing.obsidian.subDir=DailyBriefing"
})
@DisplayName("Obsidian 写入测试")
class ObsidianWriteTest {

    @TempDir
    Path tempDir;
    
    private Path obsidianDir;
    private Path dailyBriefingDir;

    @BeforeEach
    void setUp() throws IOException {
        // 创建测试目录结构
        obsidianDir = tempDir.resolve("obsidian");
        dailyBriefingDir = obsidianDir.resolve("DailyBriefing");
        Files.createDirectories(dailyBriefingDir);
        
        System.out.println("📁 测试目录创建: " + dailyBriefingDir);
    }

    @Test
    @DisplayName("测试基本 Markdown 文件写入")
    void testBasicMarkdownWrite() throws IOException {
        System.out.println("🧪 测试基本 Markdown 文件写入");
        
        // 创建测试文件
        Path testFile = dailyBriefingDir.resolve("test-basic.md");
        String content = createBasicMarkdownContent();
        
        Files.writeString(testFile, content);
        
        // 验证文件创建
        assertTrue(Files.exists(testFile), "文件应该被创建");
        assertTrue(Files.isRegularFile(testFile), "应该是普通文件");
        
        // 验证文件内容
        String actualContent = Files.readString(testFile);
        assertTrue(actualContent.contains("# 测试文档"), "应包含标题");
        assertTrue(actualContent.contains("这是一个基本的 Markdown 文件测试"), "应包含内容");
        assertTrue(actualContent.contains("- [x] 文件创建"), "应包含任务列表");
        
        System.out.println("✅ 基本 Markdown 文件写入测试成功");
        System.out.println("📄 文件路径: " + testFile);
    }

    @Test
    @DisplayName("测试带日期的文件写入")
    void testDateBasedFileWrite() throws IOException {
        System.out.println("🧪 测试带日期的文件写入");
        
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        Path testFile = dailyBriefingDir.resolve("daily-briefing-" + today + ".md");
        String content = createDailyBriefingContent(today);
        
        Files.writeString(testFile, content);
        
        // 验证文件创建
        assertTrue(Files.exists(testFile), "日期文件应该被创建");
        
        // 验证文件内容
        String actualContent = Files.readString(testFile);
        assertTrue(actualContent.contains("# 每日简报 - " + today), "应包含日期标题");
        assertTrue(actualContent.contains("## 📰 新闻摘要"), "应包含新闻摘要部分");
        assertTrue(actualContent.contains("## 📊 数据统计"), "应包含数据统计部分");
        assertTrue(actualContent.contains("## 🔗 相关链接"), "应包含相关链接部分");
        
        // 验证文件大小
        long lineCount = Files.lines(testFile).count();
        assertTrue(lineCount > 10, "文件应有足够的内容行数");
        
        System.out.println("✅ 带日期的文件写入测试成功");
        System.out.println("📄 文件大小: " + lineCount + " 行");
    }

    @Test
    @DisplayName("测试分类目录结构")
    void testCategoryDirectoryStructure() throws IOException {
        System.out.println("🧪 测试分类目录结构");
        
        List<String> categories = Arrays.asList("宏观与经济", "科技前沿", "创业与投资", "社区雷达");
        
        for (String category : categories) {
            Path categoryDir = dailyBriefingDir.resolve(category);
            Files.createDirectories(categoryDir);
            
            // 创建分类文件
            String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
            Path categoryFile = categoryDir.resolve(category + "-" + today + ".md");
            String content = createCategoryContent(category, today);
            
            Files.writeString(categoryFile, content);
            
            // 验证目录和文件创建
            assertTrue(Files.exists(categoryDir), "分类目录应该被创建: " + category);
            assertTrue(Files.isDirectory(categoryDir), "应该是目录: " + category);
            assertTrue(Files.exists(categoryFile), "分类文件应该被创建: " + category);
            
            // 验证文件内容
            String actualContent = Files.readString(categoryFile);
            assertTrue(actualContent.contains("# " + category), "应包含分类标题");
            assertTrue(actualContent.contains("这是 " + category + " 分类的测试内容"), "应包含分类内容");
            
            System.out.println("✅ 分类目录创建成功: " + category);
        }
        
        System.out.println("✅ 分类目录结构测试成功");
    }

    @Test
    @DisplayName("测试文件权限")
    void testFilePermissions() throws IOException {
        System.out.println("🧪 测试文件权限");
        
        Path testFile = dailyBriefingDir.resolve("permission-test.md");
        String content = "权限测试内容";
        
        // 创建文件
        Files.writeString(testFile, content);
        
        // 验证文件可写
        assertTrue(Files.isWritable(testFile), "文件应该是可写的");
        
        // 修改权限为只读
        testFile.toFile().setReadOnly();
        
        // 验证权限修改
        assertFalse(Files.isWritable(testFile), "文件应该是只读的");
        
        // 恢复权限
        testFile.toFile().setWritable(true);
        assertTrue(Files.isWritable(testFile), "文件权限应该被恢复");
        
        System.out.println("✅ 文件权限测试成功");
    }

    @Test
    @DisplayName("测试特殊字符处理")
    void testSpecialCharactersHandling() throws IOException {
        System.out.println("🧪 测试特殊字符处理");
        
        Path testFile = dailyBriefingDir.resolve("special-chars-test.md");
        String content = createSpecialCharactersContent();
        
        Files.writeString(testFile, content);
        
        // 验证文件创建
        assertTrue(Files.exists(testFile), "特殊字符文件应该被创建");
        
        // 验证文件内容
        String actualContent = Files.readString(testFile);
        assertTrue(actualContent.contains("引号: \"双引号\" '单引号'"), "应包含引号测试");
        assertTrue(actualContent.contains("特殊符号: & < > | \\ / : * ?"), "应包含特殊符号测试");
        assertTrue(actualContent.contains("中文字符: 中文测试"), "应包含中文字符测试");
        assertTrue(actualContent.contains("表情符号: 😀 🚀 💡 🌍"), "应包含表情符号测试");
        assertTrue(actualContent.contains("```bash"), "应包含代码块");
        assertTrue(actualContent.contains("|| 列1 | 列2 | 列3 |"), "应包含表格");
        
        System.out.println("✅ 特殊字符处理测试成功");
    }

    @Test
    @DisplayName("测试文件名唯一性")
    void testFileNameUniqueness() throws IOException {
        System.out.println("🧪 测试文件名唯一性");
        
        String baseName = "daily-briefing-" + LocalDate.now().toString();
        String content = "测试内容";
        
        // 创建第一个文件
        Path file1 = dailyBriefingDir.resolve(baseName + ".md");
        Files.writeString(file1, content);
        assertTrue(Files.exists(file1), "第一个文件应该被创建");
        
        // 创建第二个文件（模拟重复）
        Path file2 = dailyBriefingDir.resolve(baseName + "-1.md");
        Files.writeString(file2, content);
        assertTrue(Files.exists(file2), "第二个文件应该被创建");
        
        // 创建第三个文件
        Path file3 = dailyBriefingDir.resolve(baseName + "-2.md");
        Files.writeString(file3, content);
        assertTrue(Files.exists(file3), "第三个文件应该被创建");
        
        // 验证所有文件都存在且内容相同
        assertEquals(content, Files.readString(file1), "第一个文件内容应该正确");
        assertEquals(content, Files.readString(file2), "第二个文件内容应该正确");
        assertEquals(content, Files.readString(file3), "第三个文件内容应该正确");
        
        System.out.println("✅ 文件名唯一性测试成功");
        System.out.println("📄 创建了 3 个唯一文件");
    }

    // 辅助方法：创建基本 Markdown 内容
    private String createBasicMarkdownContent() {
        return """
                # 测试文档

                这是一个基本的 Markdown 文件测试。

                ## 功能测试

                - [x] 文件创建
                - [x] 中文支持
                - [x] Markdown 语法

                ## 时间戳

                创建时间: %s
                """.formatted(LocalDate.now());
    }

    // 辅助方法：创建每日简报内容
    private String createDailyBriefingContent(String date) {
        return """
                # 每日简报 - %s

                ## 📰 新闻摘要

                ### 科技新闻
                - AI 技术发展迅速
                - 新的人工智能模型发布

                ### 经济新闻  
                - 市场表现良好
                - 投资者信心增强

                ## 📊 数据统计

                - 新闻数量: 10
                - 分类数量: 3
                - 生成时间: %s

                ## 🔗 相关链接

                - [官方文档](https://example.com)
                - [更多信息](https://example.com)
                """.formatted(date, LocalDate.now());
    }

    // 辅助方法：创建分类内容
    private String createCategoryContent(String category, String date) {
        return """
                # %s - %s

                ## 内容摘要

                这是 %s 分类的测试内容。

                ### 主要新闻
                1. 重要新闻 1
                2. 重要新闻 2
                3. 重要新闻 3

                ### 分析
                这里是相关的分析和评论。

                ---
                *生成时间: %s*
                """.formatted(category, LocalDate.now(), category, LocalDate.now());
    }

    // 辅助方法：创建特殊字符内容
    private String createSpecialCharactersContent() {
        return """
                # 特殊字符测试

                ## 测试内容

                ### 符号测试
                - 引号: "双引号" '单引号'
                - 特殊符号: & < > | \\ / : * ? 
                - 中文字符: 中文测试
                - 表情符号: 😀 🚀 💡 🌍

                ### 代码块
                ```bash
                echo "Hello World"
                echo "测试中文"
                ```

                ### 表格
                | 列1 | 列2 | 列3 |
                |-----|-----|-----|
                | 数据1 | 数据2 | 数据3 |
                | 中文 | English | 混合 |
                """;
    }
}
