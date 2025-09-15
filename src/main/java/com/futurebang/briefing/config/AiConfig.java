package com.futurebang.briefing.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.ollama.api.OllamaApi;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * AI配置类
 * 
 * 负责配置Spring AI相关的Bean，包括ChatClient等
 * 支持多种AI提供商：OpenAI、Azure OpenAI、Ollama、阿里云DashScope等
 * 
 * @author futurebang
 */
@Configuration
@ConditionalOnProperty(name = "spring.ai.provider", havingValue = "ollama", matchIfMissing = true)
public class AiConfig {
    
    // Ollama配置
    @Value("${spring.ai.ollama.base-url:http://localhost:11434}")
    private String ollamaBaseUrl;
    
    @Value("${spring.ai.ollama.chat.options.model:qwen2.5:7b}")
    private String ollamaModel;
    
    // AI提供商选择
    @Value("${spring.ai.provider:ollama}")
    private String aiProvider;
    
    /**
     * 配置Ollama API Bean
     * 
     * @return OllamaApi实例
     */
    @Bean
    public OllamaApi ollamaApi() {
        return new OllamaApi(ollamaBaseUrl);
    }
    
    /**
     * 配置Ollama聊天模型Bean
     * 
     * @param ollamaApi Ollama API实例
     * @return OllamaChatModel实例
     */
    @Bean
    public OllamaChatModel ollamaChatModel(OllamaApi ollamaApi) {
        OllamaOptions options = OllamaOptions.create()
                .withModel(ollamaModel)
                .withTemperature(0.2);
        return new OllamaChatModel(ollamaApi, options);
    }
    
    /**
     * 配置主要的ChatModel Bean
     * 根据配置选择使用Ollama或DashScope
     * 
     * @param ollamaChatModel Ollama聊天模型
     * @return 配置好的ChatModel实例
     */
    @Bean
    public ChatModel chatModel(OllamaChatModel ollamaChatModel) {
        // 阿里云DashScope通过自动配置提供ChatModel Bean
        // 当provider设置为dashscope时，Spring会自动注入DashScope的ChatModel
        return ollamaChatModel;
    }
    
    /**
     * 配置ChatClient Bean（仅用于Ollama）
     * 
     * ChatClient是Spring AI的核心组件，用于与大语言模型交互
     * 仅在spring.ai.provider=ollama时生效
     * 
     * @param chatModel Ollama聊天模型
     * @return 配置好的ChatClient实例
     */
    @Bean
    public ChatClient chatClient(OllamaChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}