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

package xin.bbtt.mcbot.servers._2b2t_xin;

import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xin.bbtt.mcbot.servers.ServerHandler;

public class _2B2TServerHandler implements ServerHandler {
    private static final Logger log = LoggerFactory.getLogger(_2B2TServerHandler.class.getSimpleName());
    
    private Session session;
    private int containerId = -1;
    
    @Override
    public void initialize() {
        log.info("Initializing 2B2T server handler");
    }
    
    @Override
    public void setSession(Session session) {
        this.session = session;
    }
    
    // 用于AnswerQuestionListener的静态变量
    private static final com.google.gson.JsonObject questions;
    
    static {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(
                java.util.Objects.requireNonNull(_2B2TServerHandler.class.getClassLoader().getResourceAsStream("questions.json")),
                java.nio.charset.StandardCharsets.UTF_8))) {
            String content = reader.lines().collect(java.util.stream.Collectors.joining("\n"));
            questions = com.google.gson.JsonParser.parseString(content).getAsJsonObject();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load questions.json", e);
        }
    }
    
    @Override
    public void handlePacket(Session session, Packet packet) {
        // 2B2T服务器特殊处理逻辑
        // 处理加入游戏按钮
        if (packet instanceof org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetSlotPacket containerSetSlotPacket) {
            if (containerSetSlotPacket.toString().contains("加入游戏")) {
                xin.bbtt.mcbot.listeners.AutoLoginListener.join_button_slot = containerSetSlotPacket.getSlot() % 9;
            }
        }
        
        // 处理自动加入游戏
        if (packet instanceof org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundOpenScreenPacket openScreenPacket) {
            recordContainer(openScreenPacket);
        }
        if (packet instanceof org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetContentPacket containerSetContentPacket) {
            clickButton(containerSetContentPacket, session);
        }
        
        // 处理队列位置
        if (packet instanceof org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket systemChatPacket) {
            if (systemChatPacket.isOverlay()) {
                if (xin.bbtt.mcbot.Utils.toString(systemChatPacket.getContent()).startsWith("§0§lPosition in queue: §6§l")) {
                    xin.bbtt.mcbot.listeners.AutoLoginListener.last_action_time = System.currentTimeMillis();
                }
            } else {
                // 处理问答验证
                handleAnswerQuestion(systemChatPacket, session);
                // 处理验证码
                handleCaptcha(systemChatPacket, session);
            }
        }
    }
    
    // 处理问答验证
    private void handleAnswerQuestion(org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket systemChatPacket, Session session) {
        String fullQuestion = xin.bbtt.mcbot.Utils.toString(systemChatPacket.getContent());
        if (!fullQuestion.contains("丨")) return;
        String[] parts = fullQuestion.split("丨");
        if (parts.length != 2) return;
        String question = parts[0];
        String options = parts[1];
        if (!questions.has(question)) return;
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(questions.get(question).getAsString());
        java.util.regex.Matcher matcher = pattern.matcher(options);

        if (!matcher.find()) return;
        String answer = matcher.group(1);
        xin.bbtt.mcbot.servers._2b2t_xin.events.AnswerQuestionEvent answerQuestionEvent = new xin.bbtt.mcbot.servers._2b2t_xin.events.AnswerQuestionEvent(question, answer);

        if (!answerQuestionEvent.isDefaultActionCancelled())
            xin.bbtt.mcbot.Bot.Instance.sendChatMessage(answerQuestionEvent.getAnswer());
    }
    
    // 处理验证码
    private void handleCaptcha(org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundSystemChatPacket systemChatPacket, Session session) {
        String message = xin.bbtt.mcbot.Utils.toString(systemChatPacket.getContent());
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("请先输入：(.*) 完成人机验证！");
        java.util.regex.Matcher matcher = pattern.matcher(message);

        if (!matcher.find()) return;

        String captchaMessage = matcher.group(1);

        xin.bbtt.mcbot.Bot.Instance.sendChatMessage(captchaMessage);

        log.debug(captchaMessage);
    }
    
    private void recordContainer(org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundOpenScreenPacket openScreenPacket) {
        if (!(openScreenPacket.getTitle() instanceof net.kyori.adventure.text.TextComponent title)) return;
        if (!title.content().contains("Game") && !title.content().contains("戏") && !title.content().contains("队") && !title.content().contains("入")) return;
        containerId = openScreenPacket.getContainerId();
        log.debug("Recorded container id {}", containerId);
    }
    
    private void clickButton(org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.inventory.ClientboundContainerSetContentPacket containerSetContentPacket, Session session) {
        if (!(containerSetContentPacket.getContainerId() == containerId)) return;
        org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack[] items = containerSetContentPacket.getItems();
        for (int slot = 0; slot < items.length; slot++) {
            org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack itemStack = items[slot];
            if (itemStack == null) continue;
            if (!itemStack.toString().contains("Game") && !itemStack.toString().contains("戏") && !itemStack.toString().contains("队") && !itemStack.toString().contains("入")) continue;
            it.unimi.dsi.fastutil.ints.Int2ObjectMap<org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack> changedSlots = new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>();
            changedSlots.put(slot, null);
            xin.bbtt.mcbot.servers._2b2t_xin.events.ClickJoinItemEvent clickJoinItemEvent = new xin.bbtt.mcbot.servers._2b2t_xin.events.ClickJoinItemEvent();
            xin.bbtt.mcbot.Bot.Instance.getPluginManager().events().callEvent(clickJoinItemEvent);
            if (clickJoinItemEvent.isDefaultActionCancelled()) return;
            session.send(new org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundContainerClickPacket(
                    containerId,
                    containerSetContentPacket.getStateId(),
                    slot,
                    org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerActionType.CLICK_ITEM,
                    org.geysermc.mcprotocollib.protocol.data.game.inventory.ClickItemAction.LEFT_CLICK,
                    itemStack,
                    changedSlots
            ));
            containerId = -1;
            return;
        }
    }
    
    @Override
    public void onConnected() {
        log.info("Connected to 2B2T server");
    }
    
    @Override
    public void onDisconnected() {
        log.info("Disconnected from 2B2T server");
    }
    
    @Override
    public String getServerName() {
        return "2B2T Server";
    }
}
