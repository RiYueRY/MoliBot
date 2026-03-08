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

package dev.selume.molibot;

import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.network.ProxyInfo;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.DisconnectedEvent;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.event.session.SessionListener;
import org.geysermc.mcprotocollib.network.tcp.TcpClientSession;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.jline.reader.EndOfFileException;
import org.jline.reader.UserInterruptException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import dev.selume.molibot.jLine.CLI;
import dev.selume.molibot.auth.AccountLoader;
import dev.selume.molibot.config.BotConfig;
import dev.selume.molibot.events.DisconnectEvent;
import dev.selume.molibot.listeners.*;
import dev.selume.molibot.plugin.Plugin;
import dev.selume.molibot.plugin.PluginManager;
import dev.selume.molibot.servers.ServerHandler;
import dev.selume.molibot.servers.ServerHandlerFactory;

import java.util.*;

public class Bot {
    private static final Logger log = LoggerFactory.getLogger(Bot.class.getSimpleName());
    @Getter
    private volatile boolean running = false;
    @Getter
    private MinecraftProtocol protocol;
    @Getter
    private Session session;
    private final Thread inputThread = new Thread(this::getInput);
    private Thread mainThread;
    @Getter
    private BotConfig config;
    @Getter
    private final PluginManager pluginManager;
    @Getter
    private ProxyInfo proxyInfo;

    public final ArrayList<String> to_be_sent_messages = new ArrayList<>();
    public final static Bot Instance = new Bot();
    @Getter
    @Setter
    private Server server = null;
    public boolean login = false;
    public final Map<UUID, GameProfile> players = new HashMap<>();
    private final ErrorHandlingPacketListener packetListener = new ErrorHandlingPacketListener();
    private final DisconnectReasonPrinter disconnectReasonPrinter = new DisconnectReasonPrinter();
    private final ServerRecorder serverRecorder = new ServerRecorder();
    private final ChatMessagePrinter chatMessagePrinter = new ChatMessagePrinter();
    private final MessageSender messageSender = new MessageSender();
    private final AutoLoginListener autoLoginListener = new AutoLoginListener();
    @Getter
    @Setter
    private String serverHost = "localhost";
    @Getter
    @Setter
    private int serverPort = 25565;
    @Getter
    private ServerHandler serverHandler;

    private Bot() {
        this.pluginManager = new PluginManager();
    }

    public void init(BotConfig config) {
        this.config = config;
        this.pluginManager.loadPlugin(new MoliBotPlugin());
        this.pluginManager.loadPlugins(this.config.getConfigData().getPlugin().getDirectory());
    }

    public void start() {
        mainThread = Thread.currentThread();
        running = true;
        protocol = AccountLoader.getProtocol();
        if (config.getConfigData().getProxy().isEnable()) {
            proxyInfo = config.getConfigData().getProxy().getInfo().toMcProtocolLibProxyInfo();
        }
        // 从配置文件读取服务器地址和端口
        if (config.getConfigData().getServer() != null) {
            this.serverHost = config.getConfigData().getServer().getHost();
            this.serverPort = config.getConfigData().getServer().getPort();
        }
        login = false;
        log.info("Starting bot with username: {}", protocol.getProfile().getName());
        log.info("Connecting to server: {}:{}", serverHost, serverPort);
        connect();
        getInput();
    }

    public void stop() {
        try {
            running = false;
            disconnect("Bot stopped.");
            pluginManager.unloadPlugins();
        }
        catch (Exception e) {
            log.error("An error occurred while stopping bot", e);
        }
        finally {
            inputThread.interrupt();
            mainThread.interrupt();
        }
    }

    private void getInput() {
        while (!Thread.currentThread().isInterrupted() && running && CLI.getLineReader() != null) {
            String input = null;
            try {
                input = CLI.getLineReader().readLine("> ");
            }
            catch (UserInterruptException | EndOfFileException e) {
                this.stop();
                break;
            }
            catch (Exception e) {
                log.error(e.getMessage(), e);
            }
            if (input == null || input.isEmpty()) continue;
            this.getPluginManager().commands().callCommand(input);
        }
    }

    private void onDisconnect(Component reason) {
        DisconnectEvent event = new DisconnectEvent(reason);
        getPluginManager().events().callEvent(event);
        players.clear();
        pluginManager.disableAll();
        session.removeListener(packetListener);
        session.removeListener(disconnectReasonPrinter);
        session.removeListener(serverRecorder);
        session.removeListener(chatMessagePrinter);
        session.removeListener(messageSender);
        session.removeListener(autoLoginListener);
        // 调用服务器处理器的断开连接方法
        if (serverHandler != null) {
            serverHandler.onDisconnected();
        }
        server = null;
        if (!running) return;
        connect();
    }

    private int reconnectAttempts = 0;
    private static final int MAX_RECONNECT_ATTEMPTS = 5;
    
    private void connect(){
        if (reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
            log.error("Max reconnect attempts reached ({}/{}). Stopping reconnection attempts.", reconnectAttempts, MAX_RECONNECT_ATTEMPTS);
            return;
        }
        
        try {
            // 每次连接都创建一个新的Session对象
            session = new TcpClientSession(serverHost, serverPort, protocol, proxyInfo);
            session.addListener(new SessionAdapter() {
                @Override
                public void disconnected(DisconnectedEvent event) {
                    onDisconnect(event.getReason());
                }
            });
            session.addListener(packetListener);
            session.addListener(disconnectReasonPrinter);
            session.addListener(serverRecorder);
            session.addListener(chatMessagePrinter);
            session.addListener(messageSender);
            session.addListener(autoLoginListener);
            // 创建服务器处理器
            serverHandler = ServerHandlerFactory.createServerHandler(serverHost);
            serverHandler.initialize();
            serverHandler.setSession(session);
            serverHandler.onConnected();
            pluginManager.enableAll();
            
            if (reconnectAttempts > 0) {
                log.info("Attempting to connect ({} of {}): {}:{}", reconnectAttempts + 1, MAX_RECONNECT_ATTEMPTS, serverHost, serverPort);
            } else {
                log.info("Connecting to {}:{}", serverHost, serverPort);
            }
            
            session.connect();
            long start_time = System.currentTimeMillis();
            while (server == null && running){
                if (System.currentTimeMillis() - start_time > 30000) { // 增加到30秒超时
                    log.warn("Connection timed out after 30 seconds");
                    if (session != null && session.isConnected()) {
                        log.debug("Session is still connected, continuing to wait for server initialization");
                        // 不立即断开连接，而是继续等待
                        // 但为了防止无限等待，我们仍然需要一个最终的超时
                        if (System.currentTimeMillis() - start_time > 60000) { // 最终60秒超时
                            log.error("Final connection timeout after 60 seconds");
                            if (session != null && session.isConnected()) {
                                disconnect("Connection timed out.");
                            }
                            break;
                        }
                    } else {
                        log.warn("Session disconnected while waiting for server initialization");
                        break;
                    }
                }
                Thread.sleep(1000); // 增加睡眠时间，减少CPU占用和日志频率
            }
            if (server != null) {
                log.info("Connection completed. Server initialized: {}", server);
                reconnectAttempts = 0; // 重置重连计数器
            } else {
                log.warn("Connection failed: server not initialized");
                // 即使server为null，也不要立即断开连接，让服务器处理器继续工作
                log.debug("Continuing with connection even if server not initialized");
            }
        } catch (Exception e) {
            log.error("Error during connection: {}", e.getMessage(), e);
            if (running) {
                reconnectAttempts++;
                // 延迟后尝试重连，随尝试次数增加延迟时间
                int delay = 3000 + (reconnectAttempts * 2000);
                log.info("Retrying in {} seconds... ({} of {})\n", delay / 1000, reconnectAttempts, MAX_RECONNECT_ATTEMPTS);
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                connect();
            }
        }
    }

    public void disconnect(String reason){
        session.disconnect(reason);
    }

    public void addPacketListener(SessionListener listener, Plugin plugin){
        getPluginManager().addListener(listener, plugin);
    }

    @SuppressWarnings("unused")
    public void removePacketListener(SessionListener listener, Plugin plugin){
        getPluginManager().removeListener(listener, plugin);
    }

    public void sendCommand(String command) {
        to_be_sent_messages.add("/" + command);
    }

    public void sendChatMessage(String message) {
        if (message.startsWith("/")) {
            message = "\\" + message;
        }
        to_be_sent_messages.add(message);
    }
}
