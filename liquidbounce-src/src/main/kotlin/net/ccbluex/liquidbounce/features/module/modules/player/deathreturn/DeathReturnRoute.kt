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

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import net.ccbluex.liquidbounce.utils.block.AStarSearch
import net.ccbluex.liquidbounce.utils.block.WeightedEdge
import net.ccbluex.liquidbounce.utils.client.player
import net.ccbluex.liquidbounce.utils.client.world
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.SectionPos
import net.minecraft.tags.FluidTags
import net.minecraft.world.phys.Vec3
import java.util.function.LongPredicate
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Searches a way through the air to [target], or to the edge of the loaded chunks on the way there. Servers do not
 * check vertical movement for blocks in between, so it may lead through up to [maxClip] blocks of floor or ceiling.
 */
class DeathReturnRoute(private val from: Vec3, private val target: Vec3, val maxClip: Int) {

    private val free = Long2BooleanOpenHashMap()
    private val search = AStarSearch(feetBlock(from), ::isGoal, ::neighbors, ::estimate)

    val isFinished get() = search.isFinished || search.iterations >= MAX_ITERATIONS
    val isComplete get() = search.result != null

    fun advance() {
        search.advance(ITERATIONS_PER_TICK)
    }

    /** Positions to go through one after another, as close to [target] as the search got. */
    fun positions(step: Double): List<Vec3> {
        val nodes = (search.result ?: search.closestPath())?.nodes.orEmpty()
        val path = nodes.mapTo(ArrayList(), Vec3::atBottomCenterOf)
        if (path.isNotEmpty() && reachesTarget(path.last())) {
            path += target
        }

        val positions = ArrayList<Vec3>()
        var position = from
        var index = 0
        while (index < path.size) {
            val last = (index..<path.size)
                .takeWhile { path[it].closerThan(position, step) && isFree(position, path[it].subtract(position)) }
                .lastOrNull() ?: index
            position = path[last]
            positions += position
            index = last + 1
        }
        return positions
    }

    private fun isGoal(pos: BlockPos) = reachesTarget(Vec3.atBottomCenterOf(pos)) || leadsToUnloadedChunk(pos)

    private fun reachesTarget(position: Vec3) =
        position.closerThan(target, 2.0) && isFree(position, target.subtract(position))

    private fun leadsToUnloadedChunk(pos: BlockPos) = Direction.Plane.HORIZONTAL.any {
        val next = pos.relative(it)
        horizontalDistance(next) < horizontalDistance(pos) && !isLoaded(next)
    }

    private fun neighbors(pos: BlockPos) = Direction.entries.mapNotNull { direction ->
        val next = pos.relative(direction)
        when {
            isFree(next) -> WeightedEdge(next, 1.0)
            direction.axis.isVertical -> (2..maxClip).map { pos.relative(direction, it) }
                .firstOrNull(::isFree)?.let { WeightedEdge(it, CLIP_COST) }
            else -> null
        }
    }

    /** The walking distance, overestimated for a fast search, with a preference for diagonals over corners. */
    private fun estimate(pos: BlockPos): Double {
        val offset = target.subtract(Vec3.atBottomCenterOf(pos))
        return (abs(offset.x) + abs(offset.y) + abs(offset.z)) * 1.2 + offset.length() * 0.1
    }

    private fun horizontalDistance(pos: BlockPos) = sqrt(pos.distToCenterSqr(target.x, pos.y + 0.5, target.z))

    private fun isFree(pos: BlockPos) = free.computeIfAbsent(pos.asLong(), LongPredicate {
        pos.y in world.minY..world.maxY && isLoaded(pos) && isFree(Vec3.atBottomCenterOf(pos))
    })

    companion object {
        private const val CLIP_COST = 4.0
        private const val ITERATIONS_PER_TICK = 2_000
        private const val MAX_ITERATIONS = 100_000
    }

}

/** Whether the player would fit at [position] and could move on by [movement] without touching blocks or lava. */
private fun isFree(position: Vec3, movement: Vec3 = Vec3.ZERO): Boolean {
    val space = player.boundingBox.move(position.subtract(player.position())).expandTowards(movement)
    return world.noCollision(player, space) &&
        BlockPos.betweenClosed(space).none { world.getFluidState(it).`is`(FluidTags.LAVA) }
}

private fun isLoaded(pos: BlockPos) =
    world.chunkSource.hasChunk(SectionPos.blockToSectionCoord(pos.x), SectionPos.blockToSectionCoord(pos.z))

/** The block of someone who stands at [position], also on a block that is not a full one. */
private fun feetBlock(position: Vec3) = BlockPos.containing(position.x, ceil(position.y - 0.1), position.z)
