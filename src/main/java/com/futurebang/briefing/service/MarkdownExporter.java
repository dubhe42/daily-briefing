package com.futurebang.briefing.service;

import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.imageio.ImageIO;

/**
 * Markdown导出服务
 * 
 * 负责将Markdown内容转换为图片格式
 * 用于生成社交媒体分享图片
 * 
 * @author futurebang
 */
@Service
public class MarkdownExporter {

    /**
     * 将Markdown内容保存为图片
     * 
     * @param markdown Markdown内容
     * @param outPath 输出图片路径
     * @throws IOException 文件操作异常
     */
    public void saveAsImage(String markdown, Path outPath) throws IOException {
        int width = 1200;  // 图片宽度
        String[] lines = markdown.split("\n");

        int lineHeight = 28;  // 行高
        int padding = 40;     // 边距
        int height = Math.max(padding * 2 + lines.length * lineHeight, 400);  // 计算图片高度

        // 创建图片
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);  // 白色背景
        g.setColor(Color.BLACK);
        g.setFont(new Font("SansSerif", Font.PLAIN, 18));  // 设置字体

        // 绘制文本
        int x = padding;
        int y = padding + 24;
        for (String line : lines) {
            g.drawString(line, x, y);
            y += lineHeight;
        }
        g.dispose();

        // 保存图片
        Files.createDirectories(outPath.getParent());
        ImageIO.write(image, "png", outPath.toFile());
    }
}