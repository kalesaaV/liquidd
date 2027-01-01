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

    private var body: LocalPlayer? = null
    private var deathPosition: Vec3? = null

    init {
        tree(DeathReturnTeleport)
    }

    override fun onDisabled() {
        body = null
        deathPosition = null
    }

    @Suppress("unused")
    private val packetHandler = handler<PacketEvent> { event ->
        val packet = event.packet
        if (packet is ClientboundPlayerCombatKillPacket && packet.playerId == player.id) {
            deathPosition = player.position()
        }
    }

    @Suppress("unused")
    private val repeatable = tickHandler {
        val previous = body
        body = player
        if (previous == null || previous === player) {
            return@tickHandler
        }

        val target = deathPosition
        deathPosition = null
        if (target == null || previous.connection !== network) {
            return@tickHandler
        }

        requires { player === body && player.isAlive }
        tickUntil { network.hasClientLoaded() }

        if (returnByCommand(previous, target)) {
            notify("success", target, NotificationEvent.Severity.SUCCESS)
        } else if (DeathReturnTeleport.enabled) {
            returnByTeleport(previous, target)
        }
    }

    private suspend fun returnByCommand(previous: LocalPlayer, target: Vec3): Boolean {
        if (command.isBlank()) {
            return false
        }

        network.sendChatOrCommand(command)
        return !tickConditional(wait) {
            world.dimension() == previous.level().dimension() && player.position().closerThan(target, 8.0)
        }
    }

    private suspend fun returnByTeleport(previous: LocalPlayer, target: Vec3) {
        when {
            world.dimension() != previous.level().dimension() -> notify("otherDimension", target)
            previous.isInLava || target.y < world.minY -> notify("unsafe", target)
            DeathReturnTeleport.travelTo(target) -> notify("success", target, NotificationEvent.Severity.SUCCESS)
            else -> notify("failed", target)
        }
    }

    private fun notify(
        key: String,
        position: Vec3,
        severity: NotificationEvent.Severity = NotificationEvent.Severity.ERROR,
    ) {
        val pos = BlockPos.containing(position)
        notification(name, message(key, pos.x, pos.y, pos.z), severity)
    }

}
