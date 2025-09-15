package com.futurebang.briefing.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * 邮件发送服务
 * 
 * 负责发送简报邮件，支持SMTP配置
 * 
 * @author futurebang
 */
@Service
public class DeliveryService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String from;  // 发件人邮箱

    @Value("${briefing.mail.to:}")
    private String to;    // 收件人邮箱

    /**
     * 构造函数注入邮件发送器
     * 
     * @param mailSender Spring邮件发送器
     */
    public DeliveryService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * 发送邮件
     * 
     * @param subject 邮件主题
     * @param text 邮件内容
     */
    public void sendEmail(String subject, String text){
        if (to == null || to.isBlank()) return;  // 未配置收件人则跳过
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(text);
        mailSender.send(msg);
    }
}