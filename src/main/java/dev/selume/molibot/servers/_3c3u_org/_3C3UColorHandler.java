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

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class _3C3UColorHandler {
    private static final Logger log = LoggerFactory.getLogger(_3C3UColorHandler.class.getSimpleName());
    
    // 3C3U服务器的颜色规则映射
    private static final Map<String, String> COLOR_MAPPINGS = new HashMap<>();
    
    static {
        // 初始化颜色映射
        // 标准Minecraft颜色代码
        COLOR_MAPPINGS.put("&0", "§0"); // 黑色
        COLOR_MAPPINGS.put("&1", "§1"); // 深蓝色
        COLOR_MAPPINGS.put("&2", "§2"); // 深绿色
        COLOR_MAPPINGS.put("&3", "§3"); // 深青色
        COLOR_MAPPINGS.put("&4", "§4"); // 深红色
        COLOR_MAPPINGS.put("&5", "§5"); // 深紫色
        COLOR_MAPPINGS.put("&6", "§6"); // 金色
        COLOR_MAPPINGS.put("&7", "§7"); // 灰色
        COLOR_MAPPINGS.put("&8", "§8"); // 深灰色
        COLOR_MAPPINGS.put("&9", "§9"); // 蓝色
        COLOR_MAPPINGS.put("&a", "§a"); // 绿色
        COLOR_MAPPINGS.put("&b", "§b"); // 青色
        COLOR_MAPPINGS.put("&c", "§c"); // 红色
        COLOR_MAPPINGS.put("&d", "§d"); // 紫色
        COLOR_MAPPINGS.put("&e", "§e"); // 黄色
        COLOR_MAPPINGS.put("&f", "§f"); // 白色
        
        // 格式代码
        COLOR_MAPPINGS.put("&k", "§k"); // 模糊
        COLOR_MAPPINGS.put("&l", "§l"); // 粗体
        COLOR_MAPPINGS.put("&m", "§m"); // 删除线
        COLOR_MAPPINGS.put("&n", "§n"); // 下划线
        COLOR_MAPPINGS.put("&o", "§o"); // 斜体
        COLOR_MAPPINGS.put("&r", "§r"); // 重置
        
        // 3C3U可能使用的自定义颜色代码
        COLOR_MAPPINGS.put("<black>", "§0");
        COLOR_MAPPINGS.put("<dark_blue>", "§1");
        COLOR_MAPPINGS.put("<dark_green>", "§2");
        COLOR_MAPPINGS.put("<dark_aqua>", "§3");
        COLOR_MAPPINGS.put("<dark_red>", "§4");
        COLOR_MAPPINGS.put("<dark_purple>", "§5");
        COLOR_MAPPINGS.put("<gold>", "§6");
        COLOR_MAPPINGS.put("<gray>", "§7");
        COLOR_MAPPINGS.put("<dark_gray>", "§8");
        COLOR_MAPPINGS.put("<blue>", "§9");
        COLOR_MAPPINGS.put("<green>", "§a");
        COLOR_MAPPINGS.put("<aqua>", "§b");
        COLOR_MAPPINGS.put("<red>", "§c");
        COLOR_MAPPINGS.put("<light_purple>", "§d");
        COLOR_MAPPINGS.put("<yellow>", "§e");
        COLOR_MAPPINGS.put("<white>", "§f");
    }
    
    /**
     * 处理3C3U服务器的颜色代码
     * @param message 包含颜色代码的消息
     * @return 处理后的消息
     */
    public static String processColor(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        String processedMessage = message;
        
        // 处理&符号颜色代码
        for (Map.Entry<String, String> entry : COLOR_MAPPINGS.entrySet()) {
            processedMessage = processedMessage.replace(entry.getKey(), entry.getValue());
        }
        
        // 处理可能的其他颜色格式
        processedMessage = processCustomColorFormats(processedMessage);
        
        return processedMessage;
    }
    
    /**
     * 处理自定义颜色格式
     * @param message 消息
     * @return 处理后的消息
     */
    private static String processCustomColorFormats(String message) {
        // 处理十六进制颜色代码，如 #RRGGBB
        Pattern hexColorPattern = Pattern.compile("#([A-Fa-f0-9]{6})");
        Matcher hexColorMatcher = hexColorPattern.matcher(message);
        
        StringBuffer sb = new StringBuffer();
        while (hexColorMatcher.find()) {
            String hexColor = hexColorMatcher.group(1);
            // 转换为Minecraft颜色代码格式
            String mcColor = "§x";
            for (char c : hexColor.toCharArray()) {
                mcColor += "§" + c;
            }
            hexColorMatcher.appendReplacement(sb, mcColor);
        }
        hexColorMatcher.appendTail(sb);
        
        return sb.toString();
    }
    
    /**
     * 提取消息中的颜色代码，返回纯文本
     * @param message 包含颜色代码的消息
     * @return 纯文本消息
     */
    public static String stripColors(String message) {
        if (message == null || message.isEmpty()) {
            return message;
        }
        
        // 移除Minecraft颜色代码
        String stripped = message.replaceAll("§[0-9a-fk-or]", "");
        
        // 移除自定义颜色标签
        stripped = stripped.replaceAll("<[^>]+>", "");
        
        // 移除十六进制颜色代码
        stripped = stripped.replaceAll("#([A-Fa-f0-9]{6})", "");
        
        return stripped;
    }
    
    /**
     * 分析消息中的颜色模式，记录到日志
     * @param message 消息
     */
    public static void analyzeColorPatterns(String message) {
        if (message == null || message.isEmpty()) {
            return;
        }
        
        // 查找所有颜色相关的模式
        Pattern colorPattern = Pattern.compile("(&[0-9a-fk-or]|<[^>]+>|#[A-Fa-f0-9]{6})");
        Matcher colorMatcher = colorPattern.matcher(message);
        
        while (colorMatcher.find()) {
            String colorCode = colorMatcher.group();
            log.debug("[3C3U] Found color pattern: {}", colorCode);
        }
    }
}
