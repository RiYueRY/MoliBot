/*
 *   Copyright (C) 2024-2026 huangdihd
 *
 *   This program is free software: you can redistribute it and/or modify
 *   it under the terms of the GNU General Public License as published by
 *   the Free Software Foundation, either version 3 of the License, or
 *   (at your option) any later version.
 *
 *   This program is distributed in the hope that it will be useful,
 *   but WITHOUT ANY WARRANTY; without even the implied warranty of
 *   MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *   GNU General Public License for more details.
 *
 *   You should have received a copy of the GNU General Public License
 *   along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package dev.selume.molibot.servers._3c3u_org;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;

public class _3C3UMessageHandler {
    private static final Logger log = LoggerFactory.getLogger(_3C3UMessageHandler.class.getSimpleName());
    
    /**
     * 处理3C3U服务器的TextComponentImpl格式消息
     * @param message 原始消息对象
     * @return 处理后的简洁消息
     */
    public static String processMessage(Object message) {
        if (message == null) {
            return "";
        }
        
        try {
            // 检查是否是TextComponentImpl
            if (message.getClass().getName().contains("TextComponentImpl")) {
                return processTextComponent(message);
            }
            
            // 如果是其他类型，直接返回其字符串表示
            return message.toString();
        } catch (Exception e) {
            log.debug("Error processing message: {}", e.getMessage());
            // 出错时返回原始消息
            return message.toString();
        }
    }
    
    /**
     * 处理TextComponentImpl对象
     * @param component TextComponentImpl对象
     * @return 处理后的字符串
     */
    private static String processTextComponent(Object component) throws Exception {
        StringBuilder result = new StringBuilder();
        
        // 获取content字段
        try {
            Field contentField = component.getClass().getDeclaredField("content");
            contentField.setAccessible(true);
            Object content = contentField.get(component);
            if (content != null && !content.toString().isEmpty()) {
                result.append(content.toString());
            }
        } catch (Exception e) {
            // 忽略content字段获取失败的情况
        }
        
        // 获取children字段
        try {
            Field childrenField = component.getClass().getDeclaredField("children");
            childrenField.setAccessible(true);
            Object children = childrenField.get(component);
            if (children instanceof List) {
                List<?> childrenList = (List<?>) children;
                for (Object child : childrenList) {
                    result.append(processTextComponent(child));
                }
            }
        } catch (Exception e) {
            // 忽略children字段获取失败的情况
        }
        
        return result.toString();
    }
    
    /**
     * 提取消息中的纯文本内容，移除所有格式信息
     * @param message 原始消息字符串
     * @return 纯文本内容
     */
    public static String extractPlainText(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // 移除TextComponentImpl相关的结构信息
        String plainText = message;
        
        // 移除各种Impl{...}结构
        plainText = removeStructures(plainText, "TextComponentImpl");
        plainText = removeStructures(plainText, "StyleImpl");
        plainText = removeStructures(plainText, "NamedTextColor");
        plainText = removeStructures(plainText, "TextColorImpl");
        plainText = removeStructures(plainText, "ClickEvent");
        plainText = removeStructures(plainText, "HoverEvent");
        
        // 移除多余的空白字符
        plainText = plainText.trim();
        plainText = plainText.replaceAll("\\s+", " ");
        
        return plainText;
    }
    
    /**
     * 移除指定结构的内容
     * @param text 原始文本
     * @param structureName 结构名称
     * @return 处理后的文本
     */
    private static String removeStructures(String text, String structureName) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        
        int startIndex;
        while ((startIndex = text.indexOf(structureName)) != -1) {
            // 找到结构开始位置
            int openBrace = text.indexOf('{', startIndex);
            if (openBrace == -1) {
                break;
            }
            
            // 找到匹配的结束括号
            int closeBrace = findMatchingBrace(text, openBrace);
            if (closeBrace == -1) {
                break;
            }
            
            // 移除结构
            text = text.substring(0, startIndex) + text.substring(closeBrace + 1);
        }
        
        return text;
    }
    
    /**
     * 查找匹配的结束括号
     * @param text 文本
     * @param openBrace 开始括号位置
     * @return 结束括号位置
     */
    private static int findMatchingBrace(String text, int openBrace) {
        int count = 1;
        for (int i = openBrace + 1; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '{') {
                count++;
            } else if (c == '}') {
                count--;
                if (count == 0) {
                    return i;
                }
            }
        }
        return -1;
    }
    
    /**
     * 处理聊天消息，使其更简洁易读
     * @param message 原始聊天消息
     * @return 处理后的简洁消息
     */
    public static String processChatMessage(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // 首先尝试提取纯文本
        String plainText = extractPlainText(message);
        
        // 如果提取成功且不为空，返回提取的文本
        if (!plainText.isEmpty()) {
            return plainText;
        }
        
        // 如果提取失败，尝试其他方法
        try {
            // 检查是否包含"content="
            if (message.contains("content=")) {
                // 提取content部分
                int start = message.indexOf("content=") + 8;
                int end = message.indexOf(",", start);
                if (end == -1) {
                    end = message.indexOf("}", start);
                }
                if (start < end) {
                    String content = message.substring(start, end);
                    // 移除引号
                    content = content.replaceAll("^\"|\"$", "");
                    return content;
                }
            }
        } catch (Exception e) {
            log.debug("Error processing chat message: {}", e.getMessage());
        }
        
        // 如果所有方法都失败，返回原始消息的简化版本
        return simplifyMessage(message);
    }
    
    /**
     * 简化消息，移除复杂结构
     * @param message 原始消息
     * @return 简化后的消息
     */
    private static String simplifyMessage(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // 移除所有{...}结构
        String simplified = message;
        int openBrace;
        while ((openBrace = simplified.indexOf('{')) != -1) {
            int closeBrace = findMatchingBrace(simplified, openBrace);
            if (closeBrace == -1) {
                break;
            }
            simplified = simplified.substring(0, openBrace) + simplified.substring(closeBrace + 1);
        }
        
        // 移除多余的空白字符
        simplified = simplified.trim();
        simplified = simplified.replaceAll("\\s+", " ");
        
        // 如果简化后为空，返回原始消息的前100个字符
        if (simplified.isEmpty()) {
            return message.length() > 100 ? message.substring(0, 100) + "..." : message;
        }
        
        return simplified;
    }
    
    /**
     * 分析消息类型并进行相应处理
     * @param message 原始消息
     * @return 处理后的消息
     */
    public static String analyzeAndProcessMessage(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // 提取纯文本内容
        String plainText = extractPlainText(message);
        
        // 分析消息类型
        if (message.contains("You're already logged in")) {
            return "[登录提示] 您已经登录了！";
        } else if (message.contains("欢迎加入")) {
            return "[系统消息] 欢迎加入服务器！";
        } else if (message.contains("绑定邮箱")) {
            return "[系统提示] 请绑定邮箱以找回密码";
        } else if (message.contains("警告") || message.contains("错误") || message.contains("Error")) {
            return "[警告] " + plainText;
        }
        
        // 检查是否包含队列位置信息
        if (plainText.contains("队列") || plainText.contains("等待") || plainText.contains("排队")) {
            // 提取队列位置
            String queuePosition = extractQueuePosition(plainText);
            if (!queuePosition.isEmpty()) {
                return "[队列位置] " + queuePosition;
            } else {
                return "[队列信息] " + plainText;
            }
        }
        
        // 检查是否包含数字和位置相关的词汇
        if ((plainText.matches(".*\\d+.*位.*") || plainText.matches(".*\\d+.*名.*")) && 
            (plainText.contains("等") || plainText.contains("队列") || plainText.contains("排队"))) {
            return "[队列位置] " + plainText;
        }
        
        // 默认处理
        return processChatMessage(message);
    }
    
    /**
     * 提取队列位置信息
     * @param text 文本内容
     * @return 队列位置信息
     */
    private static String extractQueuePosition(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        // 匹配队列位置格式，例如："第123位"、"排队中... 123"、"队列位置: 123"、"Position: 123"
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(".*?第(\\d+)位|.*?排队.*?(\\d+)|.*?队列.*?(\\d+)|.*?Position: (\\d+)");
        java.util.regex.Matcher matcher = pattern.matcher(text);
        
        if (matcher.find()) {
            for (int i = 1; i <= matcher.groupCount(); i++) {
                if (matcher.group(i) != null) {
                    return "您当前在队列中第" + matcher.group(i) + "位";
                }
            }
        }
        
        return "";
    }
}
