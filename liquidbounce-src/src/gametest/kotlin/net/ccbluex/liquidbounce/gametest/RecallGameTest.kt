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
package net.ccbluex.liquidbounce.gametest

import com.mojang.blaze3d.platform.InputConstants
import net.ccbluex.gametest.harness.SingleplayerGameTest
import net.ccbluex.gametest.harness.action.fill
import net.ccbluex.liquidbounce.features.module.modules.exploit.ModuleRecall
import net.ccbluex.liquidbounce.gametest.harness.configure
import net.ccbluex.liquidbounce.gametest.harness.enable
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

private val SET_KEY = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_NUMPAD7)
private val RETURN_KEY = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_NUMPAD9)

class RecallGameTest : SingleplayerGameTest({
    context.restoring(ModuleRecall) {
        val y = origin.y
        val point = Vec3(40.5, y.toDouble(), 0.5)
        val away = Vec3(0.5, y.toDouble(), 0.5)
        run("gamemode survival $playerName")
        fill(BlockPos(20, y, -4), BlockPos(20, y + 11, 4), "minecraft:stone")
        run("tp $playerName ${point.x} ${point.y} ${point.z}")
        awaitServerAt(point)

        configure(ModuleRecall, "Set" to SET_KEY, "Return" to RETURN_KEY)
        enable(ModuleRecall)
        input.pressKey(SET_KEY)
        run("tp $playerName ${away.x} ${away.y} ${away.z}")
        awaitServerAt(away)

        input.pressKey(RETURN_KEY)
        awaitClient("the return", timeout = 400) { mc ->
            checkNotNull(mc.player).let { it.onGround() && it.position().closerThan(point, 0.1) }
        }
        awaitServerAt(point)
        check(health() == 20f) { "The way back cost ${20f - health()} health" }
    }
})
