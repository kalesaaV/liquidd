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

package net.ccbluex.liquidbounce.features.module.modules.combat

import net.ccbluex.liquidbounce.config.types.group.ToggleableValueGroup
import net.ccbluex.liquidbounce.config.types.list.Tagged
import net.ccbluex.liquidbounce.event.events.MovementInputEvent
import net.ccbluex.liquidbounce.event.events.RotationUpdateEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.event.tickHandler
import net.ccbluex.liquidbounce.event.waitTicks
import net.ccbluex.liquidbounce.features.module.ClientModule
import net.ccbluex.liquidbounce.features.module.ModuleCategories
import net.ccbluex.liquidbounce.utils.aiming.RotationManager
import net.ccbluex.liquidbounce.utils.aiming.RotationsValueGroup
import net.ccbluex.liquidbounce.utils.aiming.data.Rotation
import net.ccbluex.liquidbounce.utils.block.SwingMode
import net.ccbluex.liquidbounce.utils.client.SilentHotbar
import net.ccbluex.liquidbounce.utils.combat.TargetPriority
import net.ccbluex.liquidbounce.utils.combat.TargetTracker
import net.ccbluex.liquidbounce.utils.kotlin.Priority
import net.ccbluex.liquidbounce.utils.kotlin.random
import net.ccbluex.liquidbounce.utils.math.sq
import net.ccbluex.liquidbounce.utils.render.TargetRenderer
import net.minecraft.world.entity.LivingEntity

object ModuleAutoCast : ClientModule("AutoCast", ModuleCategories.COMBAT) {

    private val clickSlots by multiEnumChoice("ClickSlots", AbilitySlot.SLOT_1)
    private val sneakSlots by multiEnumChoice<AbilitySlot>("SneakSlots")
    private val sneakTicks by int("SneakTicks", 2, 1..60, "ticks")
    private val delay by intRange("Delay", 5..8, 0..60, "ticks")
    private val swingMode by enumChoice("SwingMode", SwingMode.DO_NOT_HIDE)

    private object Aim : ToggleableValueGroup(this, "Aim", true) {
        val range by float("Range", 12f, 1f..40f)
        val aimOffThreshold by float("AimOffThreshold", 6f, 1f..45f)
        val targetTracker = tree(TargetTracker(TargetPriority.DISTANCE))
        val rotations = tree(RotationsValueGroup(this))

        init {
            tree(TargetRenderer(this, targetTracker))
        }
    }

    init {
        tree(Aim)
    }

    private var slotIndex = 0
    private var isSneaking = false

    override fun onDisabled() {
        slotIndex = 0
        isSneaking = false
        Aim.targetTracker.reset()
        SilentHotbar.resetSlot(this)
    }

    @Suppress("unused")
    private val inputHandler = handler<MovementInputEvent> { event ->
        if (isSneaking) {
            event.sneak = true
        }
    }

    @Suppress("unused")
    private val rotationUpdateHandler = handler<RotationUpdateEvent> {
        if (!Aim.enabled) {
            return@handler
        }

        val target = Aim.targetTracker.selectFirst { enemy ->
            player.distanceToSqr(enemy) <= Aim.range.sq() && player.hasLineOfSight(enemy)
        } ?: return@handler

        Aim.rotations.rotateTo(rotationTo(target), Priority.IMPORTANT_FOR_USAGE_1)
    }

    @Suppress("unused")
    private val castHandler = tickHandler {
        if (mc.gui.screen() != null || player.isUsingItem) {
            return@tickHandler
        }

        val slots = AbilitySlot.entries.filter { it in clickSlots || it in sneakSlots }
        if (slots.isEmpty()) {
            return@tickHandler
        }

        if (Aim.enabled) {
            val target = Aim.targetTracker.target ?: return@tickHandler
            if (RotationManager.serverRotation.directionAngleTo(rotationTo(target)) > Aim.aimOffThreshold) {
                return@tickHandler
            }
        }

        val slot = slots[slotIndex++ % slots.size]
        val isSneakCast = slot in sneakSlots

        SilentHotbar.selectSlotSilently(this@ModuleAutoCast, slot.ordinal, if (isSneakCast) sneakTicks + 1 else 1)
        interaction.ensureHasSentCarriedItem()

        if (isSneakCast) {
            isSneaking = true
            waitTicks(sneakTicks)
            isSneaking = false
        } else {
            swingMode.attackSwing()
        }

        waitTicks(delay.random())
    }

    private fun rotationTo(target: LivingEntity) =
        Rotation.lookingAt(target.boundingBox.center, player.eyePosition)

    private enum class AbilitySlot(override val tag: String) : Tagged {
        SLOT_1("1"),
        SLOT_2("2"),
        SLOT_3("3"),
        SLOT_4("4"),
        SLOT_5("5"),
        SLOT_6("6"),
        SLOT_7("7"),
        SLOT_8("8"),
        SLOT_9("9"),
    }

}
