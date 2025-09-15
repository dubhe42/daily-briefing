package com.futurebang.briefing.config;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.util.List;
import java.util.stream.Collectors;

/**
 * DashScope AI配置类
 * 
 * 负责配置阿里云DashScope相关的Bean
 * 仅在spring.ai.provider=dashscope时生效
 * 
 * @author futurebang
 */
@Configuration
@ConditionalOnProperty(name = "spring.ai.provider", havingValue = "dashscope")
public class DashScopeConfig {
    
    @Value("${spring.ai.dashscope.api-key:}")
    private String apiKey;
    
    @Value("${spring.ai.dashscope.model:qwen-plus}")
    private String model;
    
    /**
     * 配置DashScope ChatModel Bean
     * 
     * @return 配置好的ChatModel实例
     */
    @Bean
    @Primary
    public ChatModel chatModel() {
        return new DashScopeChatModel(apiKey, model);
    }
    
    /**
     * 配置ChatClient Bean
     * 
     * @param chatModel DashScope聊天模型
     * @return 配置好的ChatClient实例
     */
    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel).build();
    }
    
    /**
     * DashScope ChatModel 实现
     */
    public static class DashScopeChatModel implements ChatModel {
        
        private final Generation generation;
        private final String model;
        
        public DashScopeChatModel(String apiKey, String model) {
            this.generation = new Generation();
            this.model = model;
            // 设置 API Key
            if (apiKey != null && !apiKey.isEmpty()) {
                System.setProperty("DASHSCOPE_API_KEY", apiKey);
            }
        }
        
        @Override
        public ChatResponse call(Prompt prompt) {
            try {
                List<Message> messages = prompt.getInstructions().stream()
                    .map(instruction -> {
                        Message message = new Message();
                        message.setRole(Role.USER.getValue());
                        message.setContent(instruction.getContent());
                        return message;
                    })
                    .collect(Collectors.toList());
                
                GenerationParam param = GenerationParam.builder()
                    .apiKey(System.getenv("DASHSCOPE_API_KEY"))
                    .model(model)
                    .messages(messages)
                    .build();
                
                GenerationResult result = generation.call(param);
                
                // 简化的响应处理
                String content = result.getOutput().getChoices().get(0).getMessage().getContent();
                return new ChatResponse(List.of(
                    new org.springframework.ai.chat.model.Generation(content)
                ));
                
            } catch (Exception e) {
                throw new RuntimeException("DashScope API调用失败", e);
            }
        }
        
        @Override
        public org.springframework.ai.chat.prompt.ChatOptions getDefaultOptions() {
            return null; // 简化实现
        }
    }
}