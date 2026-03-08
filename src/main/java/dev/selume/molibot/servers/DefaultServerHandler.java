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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DefaultServerHandler implements ServerHandler {
    private static final Logger log = LoggerFactory.getLogger(DefaultServerHandler.class.getSimpleName());
    
    @Override
    public void initialize() {
        log.debug("Initializing default server handler");
    }
    
    @Override
    public void setSession(Session session) {
        // 默认处理器不做特殊处理
    }
    
    @Override
    public void handlePacket(Session session, Packet packet) {
        // 默认处理器不做特殊处理
    }
    
    @Override
    public void onConnected() {
        log.debug("Connected to default server");
    }
    
    @Override
    public void onDisconnected() {
        log.debug("Disconnected from default server");
    }
    
    @Override
    public String getServerName() {
        return "Default Server";
    }
}
