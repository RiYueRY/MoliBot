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

package dev.selume.molibot.servers._2b2t_xin.events;

import lombok.Getter;
import lombok.Setter;
import dev.selume.molibot.event.Event;
import dev.selume.molibot.event.HandlerList;
import dev.selume.molibot.event.HasDefaultAction;

public class SendRegisterCommandEvent extends Event implements HasDefaultAction {
    private static final HandlerList HANDLERS = new HandlerList();
    @Getter
    @Setter
    private String command;


    private boolean cancelDefault;

    public SendRegisterCommandEvent(String command) {
        this.command = command;
    }

    @Override public boolean isDefaultActionCancelled() { return cancelDefault; }
    @Override public void setDefaultActionCancelled(boolean c) { this.cancelDefault = c; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
