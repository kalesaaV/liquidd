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
package net.ccbluex.liquidbounce.features.module.modules.misc.chattweaks

import net.ccbluex.liquidbounce.utils.client.regular
import net.ccbluex.liquidbounce.utils.client.variable
import net.ccbluex.liquidbounce.utils.client.warning
import net.minecraft.network.chat.Component
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ChatTweaksControl {

    private val historyTime = DateTimeFormatter.ofPattern("dd.MM HH:mm").withZone(ZoneId.systemDefault())

    fun approve(id: String) {
        val case = ChatTweaksCases.find(id)
        val failure = ChatTweaksCases.approve(id)
        when {
            failure != null -> ChatTweaksCases.error(failure)
            case != null -> ChatTweaksCases.notify(ChatTweaksCases.applied(case))
        }
    }

    fun reject(id: String, reason: String) {
        ChatTweaksCases.notify(ChatTweaksCases.reject(id, reason))
    }

    fun history(count: Int): List<Component> = ChatTweaksArchive.recentPunishments(count).map { entry ->
        val time = entry.string("timestamp").toLongOrNull()
            ?.let { historyTime.format(Instant.ofEpochMilli(it)) }
            .orEmpty()
        regular("[$time] ")
            .append(variable(entry.string("player")))
            .append(regular(" ${entry.string("action")} ${entry.string("duration")} "))
            .append(warning(entry.string("hashtag")))
    }

    fun import(path: String) = ModuleChatTweaks.importConfig(ChatTweaksImport.resolve(path))

}
