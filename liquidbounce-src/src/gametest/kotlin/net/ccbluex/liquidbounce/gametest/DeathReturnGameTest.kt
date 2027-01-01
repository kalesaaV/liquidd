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
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

class DeathReturnGameTest : SingleplayerGameTest({
    fun dieAndRespawn() {
        run("kill $playerName")
        awaitClient("the death screen") { it.gui.screen() is DeathScreen }
        client { mc ->
            checkNotNull(mc.player).respawn()
            mc.gui.setScreen(null)
        }
        awaitClient("the respawn") { checkNotNull(it.player).isAlive }
    }

    fun awaitReturn(death: Vec3) {
        awaitClient("the return", timeout = 400) { mc ->
            checkNotNull(mc.player).let { it.onGround() && it.position().closerThan(death, 0.1) }
        }
        check(health() == 20f) { "The way back cost ${20f - health()} health" }
    }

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
        dieAndRespawn()
        check(!context.playerPosition().closerThan(death, 20.0)) { "Respawned where the player died" }
        awaitReturn(death)
        awaitServerAt(death)

        val netherDeath = Vec3(40.5, 200.0, 0.5)
        val portal = Vec3(0.5, 200.0, 0.5)
        val nether = "execute in minecraft:the_nether run"
        run("$nether forceload add 0 0 47 15")
        run("$nether fill 0 199 0 44 199 2 minecraft:stone")
        run("$nether fill 20 200 0 21 210 15 minecraft:stone")
        run("$nether tp $playerName ${netherDeath.x} ${netherDeath.y} ${netherDeath.z}")
        awaitClient("the nether") { mc ->
            checkNotNull(mc.level).dimension() == Level.NETHER && checkNotNull(mc.player).onGround()
        }

        dieAndRespawn()
        awaitClient("the overworld") { checkNotNull(it.level).dimension() == Level.OVERWORLD }
        context.waitTicks(20)
        run("$nether tp $playerName ${portal.x} ${portal.y} ${portal.z}")
        awaitReturn(netherDeath)
        check(context.fromClient { checkNotNull(it.level).dimension() } == Level.NETHER) { "Returned to another world" }
    }
})
