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

import net.ccbluex.liquidbounce.config.types.group.ValueGroup
import net.minecraft.world.level.Level
import net.minecraft.world.level.dimension.BuiltinDimensionTypes

/**
 * Commands that lead to the world the player died in, for servers whose return command stays in one world.
 */
object DeathReturnWorldCommands : ValueGroup("WorldCommands") {

    private val overworld by text("Overworld", "")
    private val nether by text("Nether", "")
    private val end by text("End", "")

    fun commandTo(level: Level): String? {
        val type = level.dimensionTypeRegistration()
        val command = when {
            type.`is`(BuiltinDimensionTypes.NETHER) -> nether
            type.`is`(BuiltinDimensionTypes.END) -> end
            else -> overworld
        }
        return command.takeIf(String::isNotBlank)
    }

}
