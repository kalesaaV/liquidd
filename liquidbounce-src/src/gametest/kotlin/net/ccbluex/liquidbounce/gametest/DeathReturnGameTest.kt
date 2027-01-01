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

import net.ccbluex.gametest.harness.SingleplayerGameTest
import net.ccbluex.gametest.harness.action.fill
import net.ccbluex.liquidbounce.features.module.modules.player.deathreturn.ModuleDeathReturn
import net.ccbluex.liquidbounce.gametest.harness.configure
import net.ccbluex.liquidbounce.gametest.harness.enable
import net.minecraft.client.gui.screens.DeathScreen
import net.minecraft.core.BlockPos
import net.minecraft.world.phys.Vec3

class DeathReturnGameTest : SingleplayerGameTest({
    context.restoring(ModuleDeathReturn) {
        val y = origin.y
        val death = Vec3(40.5, y.toDouble(), 0.5)
        run("gamemode survival $playerName")
        run("setworldspawn 0 $y 0")
        fill(BlockPos(20, y, -4), BlockPos(20, y + 11, 4), "minecraft:stone")
        run("tp $playerName ${death.x} ${death.y} ${death.z}")
        awaitServerAt(death)

        configure(ModuleDeathReturn, "Command" to "")
        enable(ModuleDeathReturn)
        run("kill $playerName")
        awaitClient("the death screen") { it.gui.screen() is DeathScreen }
        client { mc ->
            checkNotNull(mc.player).respawn()
            mc.gui.setScreen(null)
        }
        awaitClient("the respawn") { checkNotNull(it.player).isAlive }
        check(!context.playerPosition().closerThan(death, 20.0)) { "Respawned where the player died" }

        awaitServerAt(death, timeout = 400)
        awaitClient("the landing") { checkNotNull(it.player).onGround() }
        check(health() == 20f) { "The way back cost ${20f - health()} health" }
    }
})
