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

package dev.selume.molibot.servers;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.servers._2b2t_xin._2B2TServerHandler;
import dev.selume.molibot.servers._3c3u_org._3C3UServerHandler;

public class ServerHandlerFactory {
    private static final Logger log = LoggerFactory.getLogger(ServerHandlerFactory.class.getSimpleName());
    
    /**
     * 根据服务器地址创建服务器处理器
     * @param serverHost 服务器主机地址
     * @return 服务器处理器
     */
    public static ServerHandler createServerHandler(String serverHost) {
        if (serverHost == null) {
            log.debug("Server host is null, using default handler");
            return new DefaultServerHandler();
        }
        
        String hostLower = serverHost.toLowerCase();
        
        // 2b2t.xin服务器
        if (hostLower.contains("2b2t.xin")) {
            log.debug("Creating 2B2T server handler");
            return new _2B2TServerHandler();
        }
        
        // 3c3u.org服务器
        if (hostLower.contains("3c3u.org")) {
            log.debug("Creating 3C3U server handler");
            return new _3C3UServerHandler();
        }
        
        // 默认服务器处理器
        log.debug("Creating default server handler for {}", serverHost);
        return new DefaultServerHandler();
    }
}
