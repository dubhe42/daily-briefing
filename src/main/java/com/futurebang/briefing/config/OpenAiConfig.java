package com.futurebang.briefing.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * OpenAI兼容API配置类
 * 
 * 负责配置OpenAI兼容API相关的Bean
 * 支持DeepSeek等兼容OpenAI API的服务
 * 仅在spring.ai.provider=openai时生效
 * 
 * @author futurebang
 */
@Configuration
@ConditionalOnProperty(name = "spring.ai.provider", havingValue = "openai")
public class OpenAiConfig {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    @Value("${spring.ai.openai.base-url:https://api.openai.com}")
    private String baseUrl;

    @Value("${spring.ai.openai.chat.options.model:deepseek-chat}")
    private String model;

    @Value("${spring.ai.openai.chat.options.temperature:0.2}")
    private Double temperature;

    /**
     * 配置OpenAI API Bean
     * 
     * @return 配置好的OpenAiApi实例
     */
    @Bean
    public OpenAiApi openAiApi() {
        return new OpenAiApi(baseUrl, apiKey);
    }

    /**
     * 配置OpenAI ChatModel Bean
     * 
     * @param openAiApi OpenAI API实例
     * @return 配置好的ChatModel实例
     */
    @Bean
    @Primary
    public ChatModel chatModel(OpenAiApi openAiApi) {
        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .withModel(model)
                .withTemperature(temperature)
                .build();
        
        return new OpenAiChatModel(openAiApi, options);
    }

    /**
     * 配置ChatClient Bean
     * 
     * @param chatModel OpenAI聊天模型
     * @return 配置好的ChatClient实例
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
}
