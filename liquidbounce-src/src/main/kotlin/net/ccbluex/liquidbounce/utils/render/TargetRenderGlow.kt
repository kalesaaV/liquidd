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
package net.ccbluex.liquidbounce.utils.render

import com.mojang.math.Axis
import net.ccbluex.liquidbounce.config.types.group.ModeValueGroup
import net.ccbluex.liquidbounce.render.BuiltinParticle
import net.ccbluex.liquidbounce.render.ClientRenderPipelines
import net.ccbluex.liquidbounce.render.WorldRenderEnvironment
import net.ccbluex.liquidbounce.render.drawBillboards
import net.ccbluex.liquidbounce.render.drawBox
import net.ccbluex.liquidbounce.render.drawGradientRing
import net.ccbluex.liquidbounce.render.engine.type.Color4b
import net.ccbluex.liquidbounce.render.withPositionRelativeToCamera
import net.ccbluex.liquidbounce.utils.entity.hurtProgress
import net.ccbluex.liquidbounce.utils.entity.interpolateCurrentPosition
import net.minecraft.util.Mth
import net.minecraft.world.entity.Entity
import net.minecraft.world.phys.AABB
import org.joml.Vector3f
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal class TargetGhosts(override val parent: ModeValueGroup<*>) : TargetRenderAppearance.World("Ghost") {

    private val color by color("Color", Color4b.LIQUID_BOUNCE)
    private val size by float("Size", 0.5f, 0.2f..0.8f)
    private val length by int("Length", 25, 15..40)
    private val count by int("Count", 3, 1..5)
    private val canBeCovered by boolean("CanBeCovered", false)

    override fun WorldRenderEnvironment.render(entity: Entity, partialTicks: Float) {
        val squeeze = 1f - 0.45f * sin(entity.hurtProgress(partialTicks) * Mth.PI)
        val radius = (entity.bbWidth / 2 + 0.35f) * squeeze
        val time = entity.tickCount + partialTicks

        withPositionRelativeToCamera(entity.interpolateCurrentPosition(partialTicks)) {
            drawBillboards(BuiltinParticle.ORBIZ.texture, ClientRenderPipelines.glowTexQuads(!canBeCovered)) {
                repeat(count) { ghost ->
                    val phase = Mth.TWO_PI * ghost / count
                    repeat(length) { step ->
                        val past = time - step * 0.45f
                        val angle = past * 0.22f + phase
                        val fade = 1f - step / length.toFloat()
                        add(
                            cos(angle) * radius,
                            entity.bbHeight * (0.5f + 0.4f * sin(past * 0.11f + phase)),
                            sin(angle) * radius,
                            size * (0.35f + 0.65f * fade),
                            color.fade(fade * sqrt(fade) * 0.3f).argb,
                        )
                    }
                }
            }
        }
    }
}

internal class TargetRing(override val parent: ModeValueGroup<*>) : TargetRenderAppearance.World("Ring") {

    private val color by color("Color", Color4b.LIQUID_BOUNCE)
    private val speed by float("Speed", 0.12f, 0.02f..0.5f)
    private val trail by float("Trail", 0.7f, 0.1f..1.5f)
    private val canBeCovered by boolean("CanBeCovered", false)

    override fun WorldRenderEnvironment.render(entity: Entity, partialTicks: Float) {
        val phase = (entity.tickCount + partialTicks) * speed
        val height = heightAt(entity, phase)
        val radius = entity.bbWidth / 2 + 0.3f
        val pipeline = ClientRenderPipelines.glowTriangleStrip(!canBeCovered)
        val glow = color.interpolateTo(Color4b.WHITE, entity.hurtProgress(partialTicks))
        val clear = color.alpha(0).argb
        val bands = floatArrayOf(heightAt(entity, phase - trail) - height, 0.06f, -0.06f)

        withPositionRelativeToCamera(entity.interpolateCurrentPosition(partialTicks).add(0.0, height.toDouble(), 0.0)) {
            bands.forEachIndexed { band, edge ->
                val argb = (if (band == 0) glow.fade(0.6f) else glow).argb
                drawGradientRing(pipeline, radius, radius, Vector3f(0f, edge, 0f)) { _, outer ->
                    if (outer) argb else clear
                }
            }
        }
    }

    private fun heightAt(entity: Entity, phase: Float) = entity.bbHeight * (0.5f - 0.5f * cos(phase))
}

internal class TargetCube(override val parent: ModeValueGroup<*>) : TargetRenderAppearance.World("Cube") {

    private val color by color("Color", Color4b.LIQUID_BOUNCE)
    private val speed by float("Speed", 4f, -20f..20f, "deg/tick")
    private val canBeCovered by boolean("CanBeCovered", false)

    override fun WorldRenderEnvironment.render(entity: Entity, partialTicks: Float) {
        val hurt = entity.hurtProgress(partialTicks)
        val flash = color.interpolateTo(Color4b.WHITE, hurt)
        val half = entity.bbWidth / 2 + 0.2 + 0.15 * hurt

        withPositionRelativeToCamera(entity.interpolateCurrentPosition(partialTicks)) {
            poseStack.rotate(Axis.YP.rotationDegrees((entity.tickCount + partialTicks) * speed))
            drawBox(
                AABB(-half, -0.1, -half, half, entity.bbHeight + 0.1, half),
                faceColor = flash.fade(0.1f + 0.25f * hurt),
                outlineColor = flash,
                noDepthTest = !canBeCovered,
            )
        }
    }
}

internal class TargetPoints(override val parent: ModeValueGroup<*>) : TargetRenderAppearance.World("Points") {

    private val color by color("Color", Color4b.LIQUID_BOUNCE)
    private val count by int("Count", 14, 4..40)
    private val size by float("Size", 0.22f, 0.05f..0.6f)
    private val canBeCovered by boolean("CanBeCovered", false)

    override fun WorldRenderEnvironment.render(entity: Entity, partialTicks: Float) {
        val hurt = entity.hurtProgress(partialTicks)
        val flash = color.interpolateTo(Color4b.WHITE, hurt).argb
        val radius = entity.bbWidth / 2 + 0.35f
        val time = entity.tickCount + partialTicks

        withPositionRelativeToCamera(entity.interpolateCurrentPosition(partialTicks)) {
            drawBillboards(BuiltinParticle.ORBIZ.texture, ClientRenderPipelines.glowTexQuads(!canBeCovered)) {
                repeat(count) { point ->
                    val angle = point * 2.3999631f + time * 0.08f
                    add(
                        cos(angle) * radius,
                        entity.bbHeight * (point + 0.5f) / count + 0.08f * sin(time * 0.15f + point),
                        sin(angle) * radius,
                        size * (1f + 1.5f * hurt),
                        flash,
                    )
                }
            }
        }
    }
}
