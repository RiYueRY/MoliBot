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

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.servers.ServerHandler;

public class _3C3UServerHandler implements ServerHandler {
    private static final Logger log = LoggerFactory.getLogger(_3C3UServerHandler.class.getSimpleName());
    private final _3C3UPacketHandler packetHandler;
    
    public _3C3UServerHandler() {
        this.packetHandler = new _3C3UPacketHandler();
    }
    
    @Override
    public void initialize() {
        log.info("Initializing 3C3U server handler");
        // 初始化工作已移至_3C3UPacketHandler
    }
    
    @Override
    public void setSession(Session session) {
        // 3C3U服务器处理器不做特殊处理
    }
    
    @Override
    public void handlePacket(Session session, Packet packet) {
        // 3C3U服务器特殊处理逻辑
        // 使用专门的数据包处理器处理数据包
        packetHandler.handlePacket(packet);
        
        // 处理ClientboundPlayerInfoUpdatePacket，解决Collection is empty异常
        try {
            if (packet.getClass().getName().equals("org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerInfoUpdatePacket")) {
                // 尝试获取数据包的字段，检查是否有空集合
                java.lang.reflect.Field actionsField = packet.getClass().getDeclaredField("actions");
                actionsField.setAccessible(true);
                java.util.Collection<?> actions = (java.util.Collection<?>) actionsField.get(packet);
                
                if (actions == null || actions.isEmpty()) {
                    log.warn("Received ClientboundPlayerInfoUpdatePacket with empty actions collection, ignoring");
                }
            }
        } catch (Exception e) {
            // 忽略反射异常，继续处理其他数据包
            log.debug("Error handling ClientboundPlayerInfoUpdatePacket: {}", e.getMessage());
        }
    }
    
    @Override
    public void onConnected() {
        log.info("Connected to 3C3U server");
    }
    
    @Override
    public void onDisconnected() {
        log.info("Disconnected from 3C3U server");
    }
    
    @Override
    public String getServerName() {
        return "3C3U Server";
    }
}
