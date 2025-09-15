package com.futurebang.briefing.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Service;

/**
 * AI摘要服务
 * 
 * 使用Spring AI调用大语言模型生成文章摘要
 * 支持多种AI提供商（OpenAI、Azure、Ollama等）
 * 
 * @author futurebang
 */
@Service
public class SummaryService {

    private final ChatClient chatClient;

    /**
     * 构造函数注入ChatClient
     * 
     * @param chatClient Spring AI聊天客户端
     */
    public SummaryService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * 生成文章摘要要点
     * 
     * @param title 文章标题
     * @param content 文章内容
     * @param lang 摘要语言
     * @return AI生成的摘要要点
     */
    public String bullets(String title, String content, String lang) {
        String prompt = String.format(
            "请将以下文章内容翻译成中文并生成详细摘要，要求：\n" +
            "1. 将标题和内容翻译成中文\n" +
            "2. 生成3-4条详细要点，每条100字以内\n" +
            "3. 在要点中标注重要信息、数据、时间等关键信息\n" +
            "4. 使用• 作为前缀\n" +
            "5. 如果涉及重要政策、技术突破、投资金额等，请特别标注\n\n" +
            "标题：%s\n" +
            "正文：%s", title, content);
            
        ChatResponse response = chatClient.prompt()
                .user(prompt)
                .call()
                .chatResponse();
        return response.getResult().getOutput().getContent();
    }
}