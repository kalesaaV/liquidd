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

import net.ccbluex.liquidbounce.config.types.group.ToggleableValueGroup
import net.ccbluex.liquidbounce.event.EventState
import net.ccbluex.liquidbounce.event.events.PlayerNetworkMovementTickEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.event.waitTicks
import net.ccbluex.liquidbounce.features.global.GlobalSettingsTeleport
import net.minecraft.core.BlockPos
import net.minecraft.world.level.ChunkPos
import net.minecraft.world.phys.Vec3
import kotlin.math.abs
import kotlin.math.min

object DeathReturnTeleport : ToggleableValueGroup(ModuleDeathReturn, "Teleport", true) {

    private const val MAX_STEP = 9.5f
    private const val MAX_SETBACKS = 20
    private const val MAX_CHUNK_TICKS = 100
    private const val HOP = 0.05

    private val step by float("Step", 7f, 1f..MAX_STEP, "blocks")

    private var next: Vec3? = null

    @Suppress("unused")
    private val networkMoveHandler = handler<PlayerNetworkMovementTickEvent> { event ->
        val position = next ?: return@handler
        if (event.state != EventState.PRE) {
            return@handler
        }

        GlobalSettingsTeleport.teleportPlayer(position.x, position.y, position.z, resetMotion = true)
        event.x = position.x
        event.y = position.y
        event.z = position.z
        event.ground = false
    }

    suspend fun travelTo(target: Vec3): Boolean {
        var setbacks = 0
        var nearest = Double.MAX_VALUE
        var chunkTicks = 0
        var hop = HOP

        try {
            while (hop > 0.0 || !isAt(target)) {
                chunkTicks = if (isNextChunkLoaded(target)) 0 else chunkTicks + 1

                val position = nextPosition(target, hop)
                if (position == null || setbacks > MAX_SETBACKS || chunkTicks > MAX_CHUNK_TICKS) {
                    return player.position().closerThan(target, 1.0)
                }

                next = position
                waitTicks(1)
                if (!player.position().closerThan(position, HOP)) {
                    val distance = player.position().distanceTo(target)
                    setbacks = if (distance < nearest) 0 else setbacks + 1
                    nearest = min(nearest, distance)
                }
                hop = -hop
            }
            return true
        } finally {
            next = null
        }
    }

    private fun isAt(target: Vec3) =
        horizontalStep(target) == Vec3.ZERO && abs(target.y - player.y) < HOP * 2

    private fun isNextChunkLoaded(target: Vec3): Boolean {
        val chunkPos = ChunkPos.containing(BlockPos.containing(player.position().add(horizontalStep(target))))
        return world.chunkSource.hasChunk(chunkPos.x, chunkPos.z)
    }

    private fun horizontalStep(target: Vec3): Vec3 {
        val offset = target.subtract(player.position()).horizontal()
        val distance = offset.length()
        return if (distance < HOP) Vec3.ZERO else offset.scale(min(step.toDouble(), distance) / distance)
    }

    private fun nextPosition(target: Vec3, hop: Double): Vec3? {
        val offset = horizontalStep(target)
        val rise = target.y - player.y

        return when {
            !isNextChunkLoaded(target) -> player.position().add(0.0, hop, 0.0)
            offset != Vec3.ZERO -> {
                val movement = offset.add(0.0, hop, 0.0)
                if (world.noCollision(player, player.boundingBox.expandTowards(movement))) {
                    player.position().add(movement)
                } else {
                    verticalPosition(1.0, Double.MAX_VALUE)
                }
            }
            rise > HOP * 2 -> verticalPosition(1.0, rise)
            hop > 0.0 -> player.position().add(0.0, hop, 0.0)
            else -> verticalPosition(-1.0, -rise)
        }
    }

    private fun verticalPosition(direction: Double, limit: Double): Vec3? {
        val distance = min(step.toDouble(), limit)
        val shorter = generateSequence(distance) { it - 0.25 }.takeWhile { it > HOP * 2 }
        val longer = generateSequence(distance) { it + 0.25 }.takeWhile { it <= min(MAX_STEP.toDouble(), limit) }

        return (shorter + longer)
            .map { Vec3(0.0, it * direction, 0.0) }
            .firstOrNull { world.noCollision(player, player.boundingBox.move(it)) }
            ?.let(player.position()::add)
    }

}
