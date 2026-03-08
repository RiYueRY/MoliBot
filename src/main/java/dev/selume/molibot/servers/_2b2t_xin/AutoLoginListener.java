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

package dev.selume.molibot.servers._2b2t_xin;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.Bot;
import dev.selume.molibot.Utils;

public class AutoLoginListener extends SessionAdapter {
    private static final Logger log = LoggerFactory.getLogger(AutoLoginListener.class.getSimpleName());
    private boolean loggedIn = false;
    
    // 静态变量，供其他监听器使用
    public static int join_button_slot = -1;
    public static long last_action_time = 0;
    
    @Override
    public void packetReceived(Session session, Packet packet) {
        if (!(packet instanceof ClientboundSystemChatPacket systemChatPacket)) return;
        
        String message = Utils.toString(systemChatPacket.getContent()).toLowerCase();
        
        // 检查是否需要登录
        if (!loggedIn && (message.contains("login") || message.contains("登录"))) {
            String password = Bot.Instance.getConfig().getConfigData().getAccount().getPassword();
            if (password != null && !password.isEmpty()) {
                log.info("自动登录中...");
                Bot.Instance.sendCommand("login " + password);
                loggedIn = true;
            } else {
                log.warn("未设置密码，无法自动登录");
            }
        }
        
        // 检查登录成功
        if (message.contains("success") || message.contains("成功") || message.contains("logged in")) {
            loggedIn = true;
            log.info("登录成功！");
        }
        
        // 检查登录失败
        if (message.contains("failed") || message.contains("失败") || message.contains("invalid password")) {
            loggedIn = false;
            log.warn("登录失败，请检查密码是否正确");
        }
    }
}
