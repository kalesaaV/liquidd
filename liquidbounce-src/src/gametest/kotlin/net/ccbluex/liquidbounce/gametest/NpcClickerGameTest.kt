/*
 * This file is part of LiquidBounce (https://github.com/CCBlueX/LiquidBounce)
 *
 * Copyright (c) 2015 - 2026 CCBlueX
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
import net.ccbluex.liquidbounce.features.module.modules.exploit.ModuleNpcClicker
import net.ccbluex.liquidbounce.gametest.harness.configure
import net.ccbluex.liquidbounce.gametest.harness.enable
import net.ccbluex.liquidbounce.utils.network.entityIdC2SInteractOrAttack
import net.ccbluex.liquidbounce.utils.world.createLocalEntity
import net.minecraft.network.protocol.game.ServerboundInteractPacket
import net.minecraft.world.entity.EntityTypes

private val KEY = InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_NUMPAD7)

class NpcClickerGameTest : SingleplayerGameTest({
    context.restoring(ModuleNpcClicker) {
        val y = origin.y.toDouble()
        run("gamemode creative $playerName")
        run("tp $playerName 0.5 $y 0.5 0 0")
        awaitServerAt(net.minecraft.world.phys.Vec3(0.5, y, 0.5))

        // A fake player three blocks north, like the server NPCs this module clicks.
        val npcId = client { mc ->
            val level = checkNotNull(mc.level)
            val npc = checkNotNull(level.createLocalEntity(EntityTypes.PLAYER))
            npc.setPos(0.5, y, -2.5)
            level.addEntity(npc)
            npc.id
        }
        awaitClient("the npc") { mc -> checkNotNull(mc.level).players().any { it.id == npcId } }

        // Angle 180 and the player facing away (south) prove it clicks without aiming.
        configure(
            ModuleNpcClicker,
            "Key" to KEY, "Angle" to 180f, "Range" to 6f, "Interactions" to 2,
            "Interact" to true, "Attack" to false,
        )
        enable(ModuleNpcClicker)
        input.lookAt(0f, 0f)
        ticks(2)

        countingPackets({ it is ServerboundInteractPacket && it.entityId == npcId }) { clicks ->
            input.pressKey(KEY)
            ticks(2)
            check(clicks.get() >= 2) { "Sent ${clicks.get()} interact packets for 2 presses of one" }
        }

        // Out of range: nothing is sent.
        configure(ModuleNpcClicker, "Range" to 1f)
        countingPackets({ it is ServerboundInteractPacket && it.entityId == npcId }) { clicks ->
            input.pressKey(KEY)
            ticks(2)
            check(clicks.get() == 0) { "Clicked an npc out of range ${clicks.get()} times" }
        }

        // Attack mode sends attack packets instead.
        configure(ModuleNpcClicker, "Range" to 6f, "Interact" to false, "Attack" to true)
        countingPackets({ it.entityIdC2SInteractOrAttack == npcId }) { clicks ->
            input.pressKey(KEY)
            ticks(2)
            check(clicks.get() >= 2) { "Sent ${clicks.get()} attack packets for 2 presses of one" }
        }
    }
})
