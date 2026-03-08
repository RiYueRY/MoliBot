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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.Bot;
import dev.selume.molibot.servers.ServerHandler;

public class ErrorHandlingPacketListener extends SessionAdapter {
    private static final Logger log = LoggerFactory.getLogger(ErrorHandlingPacketListener.class.getSimpleName());
    private final PacketListener packetListener = new PacketListener();
    
    @Override
    public void packetReceived(Session session, Packet packet) {
        try {
            // 尝试处理数据包
            packetListener.packetReceived(session, packet);
            
            // 调用服务器处理器的数据包处理方法
            if (Bot.Instance != null) {
                ServerHandler serverHandler = Bot.Instance.getServerHandler();
                if (serverHandler != null) {
                    serverHandler.handlePacket(session, packet);
                }
            }
        } catch (ArrayIndexOutOfBoundsException e) {
            // 捕获实体事件ID超出范围的异常
            if (e.getMessage().contains("Index ") && e.getMessage().contains("out of bounds for length")) {
                log.warn("Received entity event with invalid ID, ignoring: {}", e.getMessage());
            } else {
                // 其他数组越界异常仍然抛出
                throw e;
            }
        } catch (IllegalArgumentException e) {
            // 捕获Collection is empty异常
            if (e.getMessage().contains("Collection is empty")) {
                log.debug("Received packet with empty collection, ignoring: {}", e.getMessage());
            } else {
                // 其他IllegalArgumentException仍然抛出
                throw e;
            }
        } catch (Exception e) {
            // 捕获其他异常，避免机器人崩溃
            log.error("Error handling packet: {}", e.getMessage(), e);
        }
    }
    
    @Override
    public void packetError(org.geysermc.mcprotocollib.network.event.session.PacketErrorEvent event) {
        // 捕获并处理数据包错误
        Throwable cause = event.getCause();
        
        if (cause instanceof ArrayIndexOutOfBoundsException e) {
            if (e.getMessage().contains("Index ") && e.getMessage().contains("out of bounds for length")) {
                // 尝试获取实体事件的详细信息
                String eventId = e.getMessage().replaceAll(".*Index (\\d+).*", "$1");
                log.warn("Caught entity event with invalid ID: {}, ignoring", eventId);
                

                
                // 抑制错误，防止会话断开
                event.setSuppress(true);
                return;
            }
        }
        if (cause instanceof IllegalArgumentException e) {
            if (e.getMessage().contains("Collection is empty")) {
                log.debug("Caught packet with empty collection, ignoring: {}", e.getMessage());
                
                // 抑制错误，防止会话断开
                event.setSuppress(true);
                return;
            }
        }
        // 检查是否是DecoderException包装的异常
        if (cause instanceof io.netty.handler.codec.DecoderException decoderException) {
            Throwable cause1 = decoderException.getCause();
            if (cause1 instanceof ArrayIndexOutOfBoundsException e) {
                if (e.getMessage().contains("Index ") && e.getMessage().contains("out of bounds for length")) {
                    // 尝试获取实体事件的详细信息
                    String eventId = e.getMessage().replaceAll(".*Index (\\d+).*", "$1");
                    log.warn("Caught entity event with invalid ID: {}, ignoring", eventId);
                    

                    
                    // 抑制错误，防止会话断开
                    event.setSuppress(true);
                    return;
                }
            }
            if (cause1 instanceof IllegalArgumentException e) {
                if (e.getMessage().contains("Collection is empty")) {
                    log.debug("Caught packet with empty collection, ignoring: {}", e.getMessage());
                    
                    // 抑制错误，防止会话断开
                    event.setSuppress(true);
                    return;
                }
            }
        }
        // 其他异常不抑制，让会话正常处理
        log.error("Packet error caught: {}", cause.getMessage(), cause);
    }
}
