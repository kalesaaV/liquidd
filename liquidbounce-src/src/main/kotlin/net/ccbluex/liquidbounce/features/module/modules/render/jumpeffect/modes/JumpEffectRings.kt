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

package net.ccbluex.liquidbounce.features.module.modules.render.jumpeffect.modes

import net.ccbluex.liquidbounce.features.module.modules.render.jumpeffect.JumpEffectMode
import net.ccbluex.liquidbounce.render.BuiltinParticle
import net.ccbluex.liquidbounce.render.ClientRenderPipelines
import net.ccbluex.liquidbounce.render.WorldRenderEnvironment
import net.ccbluex.liquidbounce.render.drawBillboards
import net.ccbluex.liquidbounce.render.drawGradientRing
import net.ccbluex.liquidbounce.render.engine.type.Color4b
import net.ccbluex.liquidbounce.render.utils.UnitCircle
import net.ccbluex.liquidbounce.utils.math.Easing
import net.ccbluex.liquidbounce.utils.math.toRadians
import net.minecraft.util.Mth
import org.joml.Vector3f
import kotlin.math.cos
import kotlin.math.sin

internal object JumpEffectRings : JumpEffectMode("Rings", Easing.QUART_OUT, hueOffset = 0) {

    private val color by color("Color", Color4b.LIQUID_BOUNCE)
    private val count by int("Count", 3, 2..3)
    private val rotationSpeed by int("RotationSpeed", 6, -360..360)
    private val sparks by int("Sparks", 12, 0..32)

    override fun WorldRenderEnvironment.drawJumpEffect(progress: Float, age: Float) {
        val faded = animateColor(color, age)
        val rotation = (rotationSpeed * age).toRadians()
        val pipeline = ClientRenderPipelines.glowTriangleStrip(!canBeCovered)

        repeat(count) { ring ->
            val radius = endRadius.endInclusive * (1f - ring * 0.3f) * ringProgress(age - ring * 2f)
            val swirl = rotation + ring * Mth.HALF_PI
            for (edge in floatArrayOf(radius * 0.72f, radius * 1.06f)) {
                drawGradientRing(pipeline, radius, edge, Vector3f()) { segment, outer ->
                    if (outer) {
                        val angle = Mth.TWO_PI * segment / UnitCircle.CIRCLE_RES
                        faded.fade(0.6f + 0.4f * sin(3f * angle + swirl)).argb
                    } else {
                        faded.alpha(0).argb
                    }
                }
            }
        }

        drawSparks(faded, progress, rotation)
    }

    private fun ringProgress(age: Float) = animCurve.transform((age / lifetime.first).coerceIn(0f, 1f))

    private fun WorldRenderEnvironment.drawSparks(faded: Color4b, progress: Float, rotation: Float) {
        drawBillboards(BuiltinParticle.SPARK.texture, ClientRenderPipelines.glowTexQuads(!canBeCovered)) {
            repeat(sparks) { spark ->
                val angle = spark * 2.3999631f + rotation
                val radius = endRadius.endInclusive * progress * (0.65f + 0.35f * Mth.frac(spark * 0.618f))
                add(
                    cos(angle) * radius,
                    progress * (0.2f + 0.5f * Mth.frac(spark * 0.381f)),
                    sin(angle) * radius,
                    0.2f * (1f - 0.5f * progress),
                    faded.argb,
                )
            }
        }
    }
}
