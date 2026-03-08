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

package dev.selume.molibot.utils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ColorUtils {
    private static final Logger log = LoggerFactory.getLogger(ColorUtils.class.getSimpleName());
    
    // Minecraft颜色代码正则表达式
    private static final Pattern MINECRAFT_COLOR_PATTERN = Pattern.compile("§([0-9a-fA-F])");
    
    // 颜色代码映射
    private static final java.util.Map<Character, String> COLOR_MAP = new java.util.HashMap<>();
    static {
        COLOR_MAP.put('0', "黑色");
        COLOR_MAP.put('1', "深蓝色");
        COLOR_MAP.put('2', "深绿色");
        COLOR_MAP.put('3', "湖蓝色");
        COLOR_MAP.put('4', "深红色");
        COLOR_MAP.put('5', "紫色");
        COLOR_MAP.put('6', "金色");
        COLOR_MAP.put('7', "浅灰色");
        COLOR_MAP.put('8', "深灰色");
        COLOR_MAP.put('9', "蓝色");
        COLOR_MAP.put('a', "绿色");
        COLOR_MAP.put('b', "浅蓝色");
        COLOR_MAP.put('c', "红色");
        COLOR_MAP.put('d', "粉色");
        COLOR_MAP.put('e', "黄色");
        COLOR_MAP.put('f', "白色");
    }
    
    /**
     * 解析Minecraft颜色代码
     */
    public static String parseMinecraftColors(String text) {
        if (text == null) return "";
        
        Matcher matcher = MINECRAFT_COLOR_PATTERN.matcher(text);
        StringBuilder result = new StringBuilder();
        
        int lastIndex = 0;
        while (matcher.find()) {
            // 添加颜色代码之前的文本
            result.append(text.substring(lastIndex, matcher.start()));
            
            // 获取颜色代码
            char colorCode = matcher.group(1).charAt(0);
            String colorName = COLOR_MAP.getOrDefault(colorCode, "未知颜色");
            
            // 添加颜色信息
            result.append("[颜色: ").append(colorName).append("]");
            
            lastIndex = matcher.end();
        }
        
        // 添加剩余文本
        result.append(text.substring(lastIndex));
        return result.toString();
    }
}
