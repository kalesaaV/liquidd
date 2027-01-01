/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2027 CCBlueX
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
package net.ccbluex.liquidbounce.features.module.modules.player.deathreturn

import net.ccbluex.liquidbounce.event.events.NotificationEvent
import net.ccbluex.liquidbounce.event.events.PacketEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.event.requires
import net.ccbluex.liquidbounce.event.tickConditional
import net.ccbluex.liquidbounce.event.tickHandler
import net.ccbluex.liquidbounce.event.tickUntil
import net.ccbluex.liquidbounce.event.unchanged
import net.ccbluex.liquidbounce.features.module.ClientModule
import net.ccbluex.liquidbounce.features.module.ModuleCategories
import net.ccbluex.liquidbounce.utils.client.notification
import net.ccbluex.liquidbounce.utils.network.sendChatOrCommand
import net.minecraft.client.player.LocalPlayer
import net.minecraft.core.BlockPos
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket
import net.minecraft.world.phys.Vec3

object ModuleDeathReturn : ClientModule("DeathReturn", ModuleCategories.PLAYER) {

    private val command by text("Command", "/back")
    private val wait by int("Wait", 60, 0..200, "ticks")

    @Volatile
    private var lastDeath: Death? = null

    init {
        tree(DeathReturnWorldCommands)
        tree(DeathReturnTeleport)
    }

    override fun onDisabled() {
        lastDeath = null
    }

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet
        if (packet is ClientboundPlayerCombatKillPacket && packet.playerId == player.id) {
            lastDeath = Death(player, player.position())
        }
    }

    @Suppress("unused")
    private val repeatable = tickHandler {
        val death = lastDeath
        if (death == null || death.body === player) {
            return@tickHandler
        }

        lastDeath = null
        requires { lastDeath == null && death.body.connection === network }
        tickUntil { network.hasClientLoaded() }

        if (returnByCommand(death)) {
            notify("success", death, NotificationEvent.Severity.SUCCESS)
            return@tickHandler
        }

        if (!death.isInThisWorld) {
            DeathReturnWorldCommands.commandTo(death.body.level())?.let(network::sendChatOrCommand)
            if (!DeathReturnTeleport.enabled) {
                notify("otherWorld", death)
                return@tickHandler
            }

            notify("waitingForWorld", death, NotificationEvent.Severity.INFO)
            tickUntil { death.isInThisWorld && network.hasClientLoaded() }
        }

        if (DeathReturnTeleport.enabled) {
            returnByTeleport(death)
        }
    }

    private suspend fun returnByCommand(death: Death): Boolean {
        if (command.isBlank()) {
            return false
        }

        network.sendChatOrCommand(command)
        return !tickConditional(wait) {
            death.isInThisWorld && player.position().closerThan(death.position, 8.0)
        }
    }

    private suspend fun returnByTeleport(death: Death) {
        unchanged { player }
        requires { player.isAlive }

        when {
            death.body.isInLava || death.position.y < world.minY -> notify("unsafe", death)
            DeathReturnTeleport.travelTo(death.position) ->
                notify("success", death, NotificationEvent.Severity.SUCCESS)
            else -> notify("failed", death)
        }
    }

    private fun notify(
        key: String,
        death: Death,
        severity: NotificationEvent.Severity = NotificationEvent.Severity.ERROR,
    ) {
        val pos = BlockPos.containing(death.position)
        notification(name, message(key, pos.x, pos.y, pos.z), severity)
    }

    private class Death(val body: LocalPlayer, val position: Vec3) {
        val isInThisWorld get() = world.dimension() == body.level().dimension()
    }

}
