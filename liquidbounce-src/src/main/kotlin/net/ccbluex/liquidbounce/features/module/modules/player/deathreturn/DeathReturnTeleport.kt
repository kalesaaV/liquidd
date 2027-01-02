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
import net.ccbluex.liquidbounce.utils.navigation.teleport.SteppedTeleport
import net.minecraft.world.phys.Vec3

object DeathReturnTeleport : ToggleableValueGroup(ModuleDeathReturn, "Teleport", true) {

    private val step by float("Step", SteppedTeleport.DEFAULT_STEP, 1f..SteppedTeleport.MAX_STEP, "blocks")

    private val teleport = SteppedTeleport(this) { step.toDouble() }

    suspend fun travelTo(target: Vec3) = teleport.travelTo(target)

}
