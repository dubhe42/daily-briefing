package com.futurebang.briefing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 每日信息简报应用程序主类
 * 
 * 功能：
 * - 启动Spring Boot应用
 * - 启用定时任务调度
 * - 集成Spring AI进行内容摘要
 * - 支持RSS订阅源抓取和去重
 * - 生成Markdown格式的每日简报
 * - 支持Obsidian集成和邮件发送
 * 
 * @author futurebang
 * @version 0.1.0
 */
@SpringBootApplication
@EnableScheduling  // 启用定时任务功能
public class Application {
    
    /**
     * 应用程序入口点
     * 
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}