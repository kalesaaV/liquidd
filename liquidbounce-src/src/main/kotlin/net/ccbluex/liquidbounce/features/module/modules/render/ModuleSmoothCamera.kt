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

package net.ccbluex.liquidbounce.features.module.modules.render

import net.ccbluex.liquidbounce.config.types.group.ToggleableValueGroup
import net.ccbluex.liquidbounce.event.events.MouseRotationEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.features.module.ClientModule
import net.ccbluex.liquidbounce.features.module.ModuleCategories
import net.ccbluex.liquidbounce.utils.kotlin.EventPriorityConvention.CRITICAL_MODIFICATION
import net.ccbluex.liquidbounce.utils.math.isLikelyZero
import net.minecraft.world.phys.Vec3
import kotlin.math.abs

/**
 * SmoothCamera module
 *
 * Makes your camera move smoother.
 */
object ModuleSmoothCamera : ClientModule("SmoothCamera", ModuleCategories.RENDER) {

    private val enableFirstPOV by boolean("EnableFirstPOV", default = false)
    private val resetOnPerspectiveChange by boolean("ResetOnPerspectiveChange", default = true)

    private val factorH by float("HorizontalFactor", 0.9f, 0f..1f)
    private val factorV by float("VerticalFactor", 0.93f, 0f..1f)

    init {
        tree(Rotation)
    }

    var smoothPos: Vec3 = Vec3.ZERO
        private set

    private val perspective
        get () = mc.options.cameraType

    private var lastPerspective = perspective

    override fun onDisabled() {
        smoothPos = Vec3.ZERO
    }

    @JvmStatic
    fun cameraUpdate(pos: Vec3) {
        if (!running) {
            lastPerspective = perspective
            return
        }
        // This provides better responsiveness when switching perspectives
        if (resetOnPerspectiveChange && lastPerspective != perspective) {
            smoothPos = pos
            lastPerspective = perspective
            return
        }
        lastPerspective = perspective
        // Don't smooth for first person since it looks weird
        if (!enableFirstPOV && perspective.isFirstPerson) {
            smoothPos = pos
            return
        }

        if (smoothPos.isLikelyZero) {
            smoothPos = pos
        }

        smoothPos = Vec3(
            smoothPos.x * factorH + pos.x * (1 - factorH),
            smoothPos.y * factorV + pos.y * (1 - factorV),
            smoothPos.z * factorH + pos.z * (1 - factorH)
        )
    }

    @JvmStatic
    fun shouldApplyChanges(): Boolean = running

    private object Rotation : ToggleableValueGroup(ModuleSmoothCamera, "Rotation", false) {

        private val yawFactor by float("YawFactor", 0.8f, 0f..0.99f)
        private val pitchFactor by float("PitchFactor", 0.8f, 0f..0.99f)

        private var pendingX = 0.0
        private var pendingY = 0.0

        override fun onDisabled() {
            pendingX = 0.0
            pendingY = 0.0
        }

        @Suppress("unused")
        private val mouseRotationHandler = handler<MouseRotationEvent>(CRITICAL_MODIFICATION) { event ->
            pendingX += event.cursorDeltaX
            pendingY += event.cursorDeltaY

            val appliedX = release(pendingX, yawFactor)
            val appliedY = release(pendingY, pitchFactor)

            pendingX -= appliedX
            pendingY -= appliedY

            event.cursorDeltaX = appliedX
            event.cursorDeltaY = appliedY
        }

        private fun release(pending: Double, factor: Float) =
            if (abs(pending) < 0.01) pending else pending * (1f - factor)

    }

}
