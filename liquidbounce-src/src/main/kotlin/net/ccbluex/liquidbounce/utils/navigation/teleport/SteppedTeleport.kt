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
package net.ccbluex.liquidbounce.utils.navigation.teleport

import net.ccbluex.liquidbounce.event.EventListener
import net.ccbluex.liquidbounce.event.EventState
import net.ccbluex.liquidbounce.event.events.PlayerNetworkMovementTickEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.event.waitTicks
import net.ccbluex.liquidbounce.features.global.GlobalSettingsTeleport
import net.ccbluex.liquidbounce.utils.client.network
import net.ccbluex.liquidbounce.utils.client.player
import net.ccbluex.liquidbounce.utils.client.world
import net.ccbluex.liquidbounce.utils.network.MovePacketType
import net.minecraft.world.phys.Vec3
import java.util.function.BooleanSupplier
import java.util.function.DoubleSupplier
import kotlin.math.min

/**
 * Takes the player any distance with position packets of up to [step] blocks, one per tick, along a [SteppedRoute].
 * It runs while [owner] does and has to be called from one of its tick handlers.
 */
class SteppedTeleport(private val owner: EventListener, private val step: DoubleSupplier) : EventListener {

    private var next: Vec3? = null
    private var isLifted = false
    private var maxClip = PAPER_CLIP

    override fun parent() = owner

    @Suppress("unused")
    private val networkMoveHandler = handler<PlayerNetworkMovementTickEvent> { event ->
        val position = next ?: return@handler
        if (event.state != EventState.PRE) {
            return@handler
        }

        val extraPackets = (player.position().distanceToSqr(position) / 100.0).toInt()
        repeat(extraPackets.coerceAtMost(MAX_EXTRA_PACKETS)) {
            network.send(MovePacketType.ON_GROUND_ONLY.generatePacket())
        }

        GlobalSettingsTeleport.teleportPlayer(position.x, position.y, position.z, resetMotion = true)
        event.x = position.x
        event.y = position.y
        event.z = position.z
        event.ground = false
    }

    /**
     * Returns whether the player got to [target]. Gives up when the server keeps setting the player back, when there
     * is no way on, when [isStopped] says so or when another of these teleports is on its way.
     */
    suspend fun travelTo(target: Vec3, isStopped: BooleanSupplier = BooleanSupplier { false }): Boolean {
        if (active != null) {
            return false
        }

        var setbacks = 0
        var idleTicks = 0
        var nearest = Double.MAX_VALUE
        maxClip = PAPER_CLIP
        isLifted = false
        active = this

        try {
            while (!isStopped.asBoolean && setbacks <= MAX_SETBACKS && idleTicks <= MAX_IDLE_TICKS) {
                val start = player.position()
                val route = findRoute(target)
                val positions = route.positions(step.asDouble)
                val destination = positions.lastOrNull() ?: break

                val isAccepted = follow(route, positions, target)
                if (isAccepted && destination == target) {
                    break
                }
                if (!isAccepted) {
                    val distance = player.position().distanceTo(target)
                    setbacks = if (distance < nearest) 0 else setbacks + 1
                    nearest = min(nearest, distance)
                }
                idleTicks = if (player.position().closerThan(start, 1.0)) idleTicks + 1 else 0
            }

            val isThere = player.position().closerThan(target, 1.0)
            land()
            return isThere
        } finally {
            next = null
            active = null
        }
    }

    /** Returns whether the server let the player through all [positions] of [route]. */
    private suspend fun follow(route: SteppedRoute, positions: List<Vec3>, target: Vec3): Boolean {
        val isAccepted = positions.all { moveTo(it) } && (positions.last() != target || settle())
        if (!isAccepted && route.maxClip > VANILLA_CLIP) {
            maxClip = VANILLA_CLIP
        }
        return isAccepted
    }

    private suspend fun findRoute(target: Vec3): SteppedRoute {
        val route = search(target, VANILLA_CLIP)
        if (route.isComplete || maxClip == VANILLA_CLIP) {
            return route
        }

        return search(target, maxClip).takeIf { it.isComplete } ?: route
    }

    private suspend fun search(target: Vec3, clip: Int): SteppedRoute {
        val route = SteppedRoute(player.position(), target, clip)
        route.advance()
        while (!route.isFinished) {
            hover()
            route.advance()
        }
        return route
    }

    /** Returns whether the server left the player there. Going up every other tick avoids fall damage and fly kicks. */
    private suspend fun moveTo(position: Vec3): Boolean {
        isLifted = !isLifted
        val destination = if (isLifted) position.add(0.0, HOP, 0.0) else position
        next = destination
        waitTicks(1)

        val isThere = player.position().closerThan(destination, HOP / 2)
        if (!isThere) {
            isLifted = false
        }
        return isThere
    }

    private suspend fun hover() =
        moveTo(if (isLifted) player.position().subtract(0.0, HOP, 0.0) else player.position())

    /** Leaves the server time to object to the last positions. */
    private suspend fun settle() = (1..SETTLE_TICKS).all { hover() }

    private suspend fun land() {
        for (drop in listOf(step.asDouble, 2.0, 0.5)) {
            while (player.y - drop > world.minY &&
                world.noCollision(player, player.boundingBox.expandTowards(0.0, -drop, 0.0)) &&
                moveTo(player.position().subtract(0.0, drop, 0.0))
            ) {
                // Keeps going down until the ground is closer than this drop
            }
        }
        repeat(2) { hover() }
    }

    companion object {
        const val DEFAULT_STEP = 7f
        const val MAX_STEP = 9.5f

        private const val MAX_SETBACKS = 20
        private const val MAX_IDLE_TICKS = 100
        private const val SETTLE_TICKS = 10
        private const val HOP = 0.05

        /** A server takes up to 10 blocks per packet, for at most 5 packets in one tick: vanilla 22, Paper 50. */
        private const val MAX_EXTRA_PACKETS = 4
        private const val VANILLA_CLIP = 22
        private const val PAPER_CLIP = 49

        /** The one that is on its way, since two of them would set each other back. */
        private var active: SteppedTeleport? = null

        val isBusy get() = active != null
    }

}
