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

package dev.selume.molibot.listeners;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.Bot;
import dev.selume.molibot.Server;
import dev.selume.molibot.events.ServerChangeEvent;

public class ServerRecorder extends SessionAdapter {
    private static final Logger log = LoggerFactory.getLogger(ServerRecorder.class.getSimpleName());

    @Override
    public void packetReceived(Session session, Packet packet) {
        if (!(packet instanceof ClientboundLoginPacket loginPacket)) return;
        Server newServer = null;
        
        // 尝试根据游戏模式设置服务器类型
        String packetString = loginPacket.toString();
        if (packetString.contains(", gameMode=ADVENTURE")) {
            newServer = Server.Login;
        } else if (packetString.contains(", gameMode=SURVIVAL")) {
            newServer = Server.Xin;
        } else {
            // 对于其他服务器，设置为默认服务器类型
            newServer = Server.Xin;
            log.info("Unknown game mode in login packet, setting to default server type: {}", packetString);
        }
        
        ServerChangeEvent event = new ServerChangeEvent(newServer, Bot.Instance.getServer());
        if (newServer != null) {
            Bot.Instance.setServer(newServer);
            log.info("Server initialized: {}", newServer);
        }
        Bot.Instance.getPluginManager().events().callEvent(event);
    }
}
