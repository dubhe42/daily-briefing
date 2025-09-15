package com.futurebang.briefing.controller;

import com.futurebang.briefing.service.BriefingScheduler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 简报控制器
 * 
 * 提供REST API接口用于手动触发简报生成
 * 支持通过HTTP请求立即生成和发送每日简报
 * 
 * @author futurebang
 */
@RestController
public class BriefingController {

    private final BriefingScheduler scheduler;

    /**
     * 构造函数注入简报调度器
     * 
     * @param scheduler 简报调度器服务
     */
    public BriefingController(BriefingScheduler scheduler) { 
        this.scheduler = scheduler; 
    }

    /**
     * 手动触发简报生成
     * 
     * 接口：GET /run?email=false
     * 
     * @param email 是否发送邮件，默认为false
     * @return 生成的Markdown格式简报内容
     */
    @GetMapping("/run")
    public String run(@RequestParam(name = "email", defaultValue = "false") boolean email){
        return scheduler.buildAndSend(email);
    }
}