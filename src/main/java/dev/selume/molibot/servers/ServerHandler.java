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

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.packet.Packet;

public interface ServerHandler {
    /**
     * 初始化服务器处理器
     */
    void initialize();
    
    /**
     * 设置会话对象
     * @param session 会话
     */
    void setSession(Session session);
    
    /**
     * 处理数据包
     * @param session 会话
     * @param packet 数据包
     */
    void handlePacket(Session session, Packet packet);
    
    /**
     * 连接成功时调用
     */
    void onConnected();
    
    /**
     * 断开连接时调用
     */
    void onDisconnected();
    
    /**
     * 获取服务器名称
     * @return 服务器名称
     */
    String getServerName();
}
