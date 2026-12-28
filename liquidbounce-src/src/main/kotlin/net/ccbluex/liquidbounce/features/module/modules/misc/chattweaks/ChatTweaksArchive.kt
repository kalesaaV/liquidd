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

import com.google.gson.GsonBuilder
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.ccbluex.liquidbounce.api.core.withScope
import net.ccbluex.liquidbounce.config.ConfigSystem
import net.ccbluex.liquidbounce.utils.client.logger
import net.fabricmc.loader.api.FabricLoader
import java.io.File
import java.time.LocalDateTime

internal fun JsonObject.string(key: String): String =
    runCatching { get(key)?.asString?.trim() }.getOrNull().orEmpty()

internal class ChatTweaksCase(
    val id: String,
    val message: String,
    val detection: ChatTweaksDetection,
    val rule: ChatTweaksRule,
    val moderator: String,
)

internal object ChatTweaksArchive {

    private const val MUTE_HISTORY = "mute_history.json"
    private const val FEEDBACK = "moderation_feedback.json"

    private val folder by lazy { ConfigSystem.rootFolder.resolve("chattweaks") }
    private val gson = GsonBuilder().setPrettyPrinting().create()

    private val mutes by lazy {
        read(folder.resolve(MUTE_HISTORY))
            ?: read(FabricLoader.getInstance().configDir.resolve("minecrafter").resolve(MUTE_HISTORY).toFile())
            ?: mutableListOf()
    }
    private val feedback by lazy { read(folder.resolve(FEEDBACK)) ?: mutableListOf() }

    fun recordPunishment(case: ChatTweaksCase, command: String, duration: String) {
        mutes += JsonObject().apply {
            addProperty("timestamp", System.currentTimeMillis())
            addProperty("moderator", case.moderator)
            addProperty("player", case.detection.player)
            addProperty("action", case.rule.punishment.tag)
            addProperty("hashtag", case.detection.reasonText)
            addProperty("duration", duration)
            addProperty("where", case.detection.where)
            addProperty("evidence", ChatTweaksParser.truncate(case.detection.evidence, 200))
            addProperty("message", ChatTweaksParser.truncate(case.message, 200))
            addProperty("command", command)
        }
        trimAndWrite(mutes, 200, MUTE_HISTORY)
    }

    fun recentPunishments(limit: Int): List<JsonObject> = mutes.takeLast(limit)

    val punishmentCount: Int
        get() = mutes.size

    fun rememberFeedback(case: ChatTweaksCase, reason: String) {
        feedback += JsonObject().apply {
            addProperty("time", LocalDateTime.now().toString())
            addProperty("caseId", case.id)
            addProperty("moderator", case.moderator)
            addProperty("player", case.detection.player)
            addProperty("hashtag", case.detection.reasonText)
            addProperty("message", ChatTweaksParser.truncate(case.message, 400))
            addProperty("reason", reason)
        }
        trimAndWrite(feedback, 80, FEEDBACK)
    }

    fun feedbackText(maxItems: Int): String {
        if (feedback.isEmpty()) {
            return "none\n"
        }

        return feedback.takeLast(maxItems).joinToString("") {
            "- ${it.string("hashtag")}: ${it.string("reason")} | msg: " +
                "${ChatTweaksParser.truncate(it.string("message"), 120)}\n"
        }
    }

    private fun trimAndWrite(records: MutableList<JsonObject>, limit: Int, name: String) {
        while (records.size > limit) {
            records.removeFirst()
        }

        val json = gson.toJson(JsonArray().apply { records.forEach(::add) })
        withScope {
            runCatching {
                folder.mkdirs()
                folder.resolve(name).writeText(json)
            }.onFailure { logger.error("Failed to write ChatTweaks $name", it) }
        }
    }

    private fun read(file: File): MutableList<JsonObject>? {
        if (!file.isFile) {
            return null
        }

        return runCatching {
            JsonParser.parseString(file.readText()).asJsonArray.filter { it.isJsonObject }.map { it.asJsonObject }
        }.getOrNull()?.toMutableList()
    }

}
