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

import dev.selume.molibot.commands.command.*;
import dev.selume.molibot.commands.executor.*;
import dev.selume.molibot.eventListeners.PositonInQueueOverlayListener;
import dev.selume.molibot.eventListeners.PrivateChatMessageListener;
import dev.selume.molibot.eventListeners.PublicChatMessageListener;
import dev.selume.molibot.plugin.Plugin;
import dev.selume.molibot.listeners.*;

public class MoliBotPlugin implements Plugin {

    @Override
    public void onLoad() {
    }

    @Override
    public void onUnload() {
    }

    @Override
    public void onEnable() {
        // Packet listeners
        Bot.Instance.addPacketListener(new AutoLoginListener(), this);
        Bot.Instance.addPacketListener(new ServerMembersChangedMessagePrinter(), this);
        Bot.Instance.addPacketListener(new CommandsRecorder(), this);

        // Commands
        Bot.Instance.getPluginManager().registerCommand(new SayCommand(), new SayCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new CommandCommand(), new CommandCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new StopCommand(), new StopCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new HelpCommand(), new HelpCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new DisconnectCommand(), new DisconnectExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new ListCommand(), new ListCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new PluginManagerCommand(), new PluginManagerCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new PluginsCommand(), new PluginsCommandExecutor(), this);
        Bot.Instance.getPluginManager().registerCommand(new LicenseCommand(), new LicenseExecutor(), this);

        // Event listeners
        Bot.Instance.getPluginManager().registerEvents(new PositonInQueueOverlayListener(), this);
        Bot.Instance.getPluginManager().registerEvents(new PrivateChatMessageListener(), this);
        Bot.Instance.getPluginManager().registerEvents(new PublicChatMessageListener(), this);
    }

    @Override
    public void onDisable() {
    }
}
