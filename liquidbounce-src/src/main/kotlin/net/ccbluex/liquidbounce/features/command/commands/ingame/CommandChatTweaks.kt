/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
 *
 * LiquidBounce is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * LiquidBounce is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with LiquidBounce. If not, see <https://www.gnu.org/licenses/>.
 */
package net.ccbluex.liquidbounce.features.command.commands.ingame

import com.mojang.brigadier.CommandDispatcher
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import net.ccbluex.liquidbounce.features.command.CommandException
import net.ccbluex.liquidbounce.features.command.CommandRegistrar
import net.ccbluex.liquidbounce.features.command.arguments.ClientStringArgumentType
import net.ccbluex.liquidbounce.features.command.brigadier.ClientCommandSource
import net.ccbluex.liquidbounce.features.command.brigadier.get
import net.ccbluex.liquidbounce.features.command.brigadier.register
import net.ccbluex.liquidbounce.features.module.modules.misc.chattweaks.ChatTweaksControl
import net.ccbluex.liquidbounce.utils.client.chat

/**
 * Confirms or rejects ChatTweaks moderation cases and shows the punishment history.
 */
object CommandChatTweaks : CommandRegistrar {

    override fun register(dispatcher: CommandDispatcher<ClientCommandSource>) {
        dispatcher.register("chattweaks", aliases = listOf("ct")) {
            literal("yes") {
                argument("id", ClientStringArgumentType.word()) { id ->
                    exec { ctx ->
                        ChatTweaksControl.approve(ctx.get(id))
                        1
                    }
                }
            }
            literal("no") {
                argument("id", ClientStringArgumentType.word()) { id ->
                    optional("reason", StringArgumentType.greedyString(), default = "") { reason ->
                        exec { ctx ->
                            ChatTweaksControl.reject(ctx.get(id), ctx.get(reason))
                            1
                        }
                    }
                }
            }
            literal("history") {
                optional("count", IntegerArgumentType.integer(1, 50), default = 10) { count ->
                    exec { ctx ->
                        val lines = ChatTweaksControl.history(ctx.get(count))
                        if (lines.isEmpty()) {
                            throw CommandException(t("history.empty"))
                        }
                        lines.forEach(::chat)
                        1
                    }
                }
            }
            literal("import") {
                optional("path", StringArgumentType.greedyString(), default = "") { path ->
                    exec { ctx ->
                        ChatTweaksControl.import(ctx.get(path))
                        1
                    }
                }
            }
        }
    }

}
