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
package net.ccbluex.liquidbounce.render

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.Camera
import net.minecraft.client.renderer.texture.AbstractTexture
import org.joml.Vector3f

class Billboards(private val consumer: VertexConsumer, private val pose: PoseStack.Pose, camera: Camera) {

    private val right = Vector3f(1f, 0f, 0f).rotate(camera.rotation())
    private val up = Vector3f(0f, 1f, 0f).rotate(camera.rotation())

    fun add(x: Float, y: Float, z: Float, size: Float, argb: Int) {
        val half = size / 2
        corner(x, y, z, -half, -half).setUv(0f, 1f).setColor(argb)
        corner(x, y, z, -half, half).setUv(0f, 0f).setColor(argb)
        corner(x, y, z, half, half).setUv(1f, 0f).setColor(argb)
        corner(x, y, z, half, -half).setUv(1f, 1f).setColor(argb)
    }

    private fun corner(x: Float, y: Float, z: Float, alongRight: Float, alongUp: Float) = consumer.addVertex(
        pose,
        x + right.x * alongRight + up.x * alongUp,
        y + right.y * alongRight + up.y * alongUp,
        z + right.z * alongRight + up.z * alongUp,
    )
}

inline fun WorldRenderEnvironment.drawBillboards(
    sampler0: AbstractTexture,
    pipeline: RenderPipeline,
    draw: Billboards.() -> Unit,
) = drawCustomMeshTextured(sampler0, pipeline) { pose -> Billboards(this, pose, camera).draw() }
