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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.ccbluex.liquidbounce.api.core.renderScope
import net.ccbluex.liquidbounce.features.command.CommandRegistrar
import net.ccbluex.liquidbounce.features.command.arguments.ClientStringArgumentType
import net.ccbluex.liquidbounce.features.command.brigadier.ClientCommandSource
import net.ccbluex.liquidbounce.features.command.brigadier.get
import net.ccbluex.liquidbounce.features.command.brigadier.register
import net.ccbluex.liquidbounce.features.module.modules.misc.chattweaks.ModuleChatTweaks
import net.ccbluex.liquidbounce.utils.client.mc
import net.ccbluex.liquidbounce.utils.client.network
import kotlin.time.Duration.Companion.seconds

/**
 * Calls a player for an anti-cheat check: teleports and freezes them, then posts the check notice.
 */
object CommandProv : CommandRegistrar {

    override fun register(dispatcher: CommandDispatcher<ClientCommandSource>) {
        dispatcher.register("prov") {
            requires { it.isIngame }
            literal("release") {
                argument("player", ClientStringArgumentType.word()) { player ->
                    exec { ctx ->
                        network.sendCommand("unfreeze ${ctx.get(player)}")
                        1
                    }
                }
            }
            literal("bminfo") {
                argument("player", ClientStringArgumentType.word()) { player ->
                    exec { ctx ->
                        network.sendCommand("bminfo ${ctx.get(player)}")
                        1
                    }
                }
            }
            argument("player", ClientStringArgumentType.word()) { player ->
                exec { ctx ->
                    call(ctx.get(player))
                    1
                }
            }
        }
    }

    private fun call(nick: String) {
        val own = mc.player?.gameProfile?.name ?: mc.user.name
        network.sendCommand("tp $nick $own")
        network.sendCommand("freeze $nick")
        renderScope.launch {
            delay(2.seconds)
            mc.connection?.sendChat(ModuleChatTweaks.provNotice.replace("%s", nick))
        }
    }

}
