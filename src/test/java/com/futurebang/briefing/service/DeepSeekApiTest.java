package com.futurebang.briefing.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/**
 * DeepSeek API 调用测试类
 * 
 * 测试 DeepSeek API 的各种调用场景，包括：
 * - 简单问候测试
 * - 中文对话测试
 * - 长文本生成测试
 * - 错误处理测试
 */
@SpringBootTest
@TestPropertySource(properties = {
    "spring.ai.provider=openai",
    "spring.ai.openai.api-key=${OPENAI_API_KEY:}",
    "spring.ai.openai.base-url=https://api.deepseek.com",
    "spring.ai.openai.chat.options.model=deepseek-chat"
})
@DisplayName("DeepSeek API 调用测试")
class DeepSeekApiTest {

    private HttpClient httpClient;
    private ObjectMapper objectMapper;
    private String apiKey;
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/chat/completions";

    @BeforeEach
    void setUp() {
        httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        objectMapper = new ObjectMapper();
        
        // 从环境变量获取 API Key
        apiKey = System.getenv("OPENAI_API_KEY");
        if (apiKey == null || apiKey.trim().isEmpty()) {
            fail("OPENAI_API_KEY 环境变量未设置");
        }
    }

    @Test
    @DisplayName("测试简单问候")
    void testSimpleGreeting() throws IOException, InterruptedException {
        System.out.println("🧪 测试简单问候");
        
        String requestBody = """
                {
                    "model": "deepseek-chat",
                    "messages": [{"role": "user", "content": "Hello, how are you?"}],
                    "max_tokens": 50
                }
                """;

        ApiResponse response = callDeepSeekApi(requestBody);
        
        assertEquals(200, response.statusCode, "API 调用应该成功");
        assertNotNull(response.responseBody, "响应体不应为空");
        
        JsonNode jsonResponse = objectMapper.readTree(response.responseBody);
        assertTrue(jsonResponse.has("choices"), "响应应包含 choices 字段");
        
        String content = jsonResponse.get("choices").get(0).get("message").get("content").asText();
        assertNotNull(content, "回复内容不应为空");
        assertFalse(content.trim().isEmpty(), "回复内容不应为空字符串");
        
        System.out.println("✅ 简单问候测试成功");
        System.out.println("回复: " + content);
    }

    @Test
    @DisplayName("测试中文对话")
    void testChineseConversation() throws IOException, InterruptedException {
        System.out.println("🧪 测试中文对话");
        
        String requestBody = """
                {
                    "model": "deepseek-chat",
                    "messages": [{"role": "user", "content": "请用中文介绍一下你自己"}],
                    "max_tokens": 100
                }
                """;

        ApiResponse response = callDeepSeekApi(requestBody);
        
        assertEquals(200, response.statusCode, "API 调用应该成功");
        assertNotNull(response.responseBody, "响应体不应为空");
        
        JsonNode jsonResponse = objectMapper.readTree(response.responseBody);
        String content = jsonResponse.get("choices").get(0).get("message").get("content").asText();
        
        assertNotNull(content, "回复内容不应为空");
        assertFalse(content.trim().isEmpty(), "回复内容不应为空字符串");
        
        System.out.println("✅ 中文对话测试成功");
        System.out.println("回复: " + content);
    }

    @Test
    @DisplayName("测试长文本生成")
    void testLongTextGeneration() throws IOException, InterruptedException {
        System.out.println("🧪 测试长文本生成");
        
        String requestBody = """
                {
                    "model": "deepseek-chat",
                    "messages": [{"role": "user", "content": "请写一篇关于人工智能发展历史的短文，大约200字"}],
                    "max_tokens": 300
                }
                """;

        ApiResponse response = callDeepSeekApi(requestBody);
        
        assertEquals(200, response.statusCode, "API 调用应该成功");
        assertNotNull(response.responseBody, "响应体不应为空");
        
        JsonNode jsonResponse = objectMapper.readTree(response.responseBody);
        String content = jsonResponse.get("choices").get(0).get("message").get("content").asText();
        
        assertNotNull(content, "回复内容不应为空");
        assertTrue(content.length() > 50, "长文本生成应返回足够长的内容");
        
        System.out.println("✅ 长文本生成测试成功");
        System.out.println("回复长度: " + content.length() + " 字符");
    }

    @Test
    @DisplayName("测试错误处理 - 无效模型")
    void testErrorHandling_InvalidModel() throws IOException, InterruptedException {
        System.out.println("🧪 测试错误处理 - 无效模型");
        
        String requestBody = """
                {
                    "model": "invalid-model",
                    "messages": [{"role": "user", "content": "Hello"}],
                    "max_tokens": 10
                }
                """;

        ApiResponse response = callDeepSeekApi(requestBody);
        
        // 应该返回错误状态码
        assertTrue(response.statusCode >= 400, "无效模型应该返回错误状态码");
        
        System.out.println("✅ 错误处理测试成功 - 状态码: " + response.statusCode);
    }

    @Test
    @DisplayName("测试错误处理 - 无效 API Key")
    void testErrorHandling_InvalidApiKey() throws IOException, InterruptedException {
        System.out.println("🧪 测试错误处理 - 无效 API Key");
        
        String requestBody = """
                {
                    "model": "deepseek-chat",
                    "messages": [{"role": "user", "content": "Hello"}],
                    "max_tokens": 10
                }
                """;

        // 使用无效的 API Key
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer invalid-api-key")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        assertEquals(401, response.statusCode(), "无效 API Key 应该返回 401 状态码");
        
        System.out.println("✅ 无效 API Key 测试成功 - 状态码: " + response.statusCode());
    }

    @Test
    @DisplayName("测试多轮对话")
    void testMultiTurnConversation() throws IOException, InterruptedException {
        System.out.println("🧪 测试多轮对话");
        
        String requestBody = """
                {
                    "model": "deepseek-chat",
                    "messages": [
                        {"role": "user", "content": "你好"},
                        {"role": "assistant", "content": "你好！我是 DeepSeek，很高兴为您服务。"},
                        {"role": "user", "content": "你能做什么？"}
                    ],
                    "max_tokens": 100
                }
                """;

        ApiResponse response = callDeepSeekApi(requestBody);
        
        assertEquals(200, response.statusCode, "多轮对话应该成功");
        assertNotNull(response.responseBody, "响应体不应为空");
        
        JsonNode jsonResponse = objectMapper.readTree(response.responseBody);
        String content = jsonResponse.get("choices").get(0).get("message").get("content").asText();
        
        assertNotNull(content, "回复内容不应为空");
        assertFalse(content.trim().isEmpty(), "回复内容不应为空字符串");
        
        System.out.println("✅ 多轮对话测试成功");
        System.out.println("回复: " + content);
    }

    /**
     * 调用 DeepSeek API 的辅助方法
     */
    private ApiResponse callDeepSeekApi(String requestBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(DEEPSEEK_API_URL))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .timeout(Duration.ofSeconds(30))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        
        return new ApiResponse(response.statusCode(), response.body());
    }

    /**
     * API 响应封装类
     */
    private static class ApiResponse {
        final int statusCode;
        final String responseBody;

        ApiResponse(int statusCode, String responseBody) {
            this.statusCode = statusCode;
            this.responseBody = responseBody;
        }
    }
}
