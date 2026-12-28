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

import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.ccbluex.liquidbounce.api.core.ioScope
import net.ccbluex.liquidbounce.utils.client.logger
import net.ccbluex.liquidbounce.utils.client.mc
import net.ccbluex.liquidbounce.utils.text.asText
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import java.util.Locale

internal object ChatTweaksAfk {

    private const val MIN_CONFIDENCE = 0.75

    private val afkPhrases = listOf(
        "афк", "ты тут", "тут?", "на месте", "ответь", "ответишь", "слышишь", "уснул", "пропал", "ты где",
        "живой", " ау", "ауу", "afk", "are you there", "are you here", "ping",
    )
    private val addressedMarkers = listOf("->", "[staff]", "[sc]", "[стафф]", "[спл]", "[помощь]", "лс")
    private val ownActions = listOf(
        " замутил ", " размутил ", " кикнул ", " забанил ", " разбанил ", " выдал ", " снял ",
    )

    private var deciding = false

    fun reset() {
        deciding = false
    }

    fun observe(message: String) {
        if (!ModuleChatTweaks.afkKick || deciding) {
            return
        }

        val own = ChatTweaksCases.moderator
        val author = ChatTweaksRealNames.of(ChatTweaksParser.author(message))
        if (author.equals(own, ignoreCase = true) || !isAddressed(message, own)) {
            return
        }

        if (!ModuleChatTweaks.hasApiKey) {
            kick(message, "direct address")
            return
        }

        deciding = true
        val user = "Current account: $own\nRecent chat:\n${ChatTweaksHistory.text(35)}\n" +
            "Parsed author: $author\nNewest message:\n$message"
        ioScope.launch {
            val answer = runCatching { ModuleChatTweaks.ask(ChatTweaksPrompts.selfKick, user) }
                .onFailure { logger.error("ChatTweaks AFK decision failed", it) }
                .getOrNull()
            withContext(Dispatchers.Main) {
                deciding = false
                val reason = answer?.let(::reason)
                if (reason != null && ModuleChatTweaks.running && ModuleChatTweaks.afkKick) {
                    kick(message, reason)
                }
            }
        }
    }

    private fun reason(answer: String): String? {
        val start = answer.indexOf('{')
        val end = answer.lastIndexOf('}')
        if (start < 0 || end < start) {
            return null
        }

        val json = runCatching { JsonParser.parseString(answer.substring(start, end + 1)).asJsonObject }
            .getOrNull() ?: return null
        val selfKick = runCatching { json["selfKick"].asBoolean }.getOrDefault(false)
        val confidence = runCatching { json["confidence"].asDouble }.getOrDefault(0.0)
        return if (selfKick && confidence >= MIN_CONFIDENCE) {
            json.string("reason").ifEmpty { "direct address" }
        } else {
            null
        }
    }

    private fun isAddressed(message: String, own: String): Boolean {
        val lower = ChatTweaksParser.lower(message)
        val ownLower = own.lowercase(Locale.ROOT)
        if (ownLower.isEmpty() || ownActions.any { "$ownLower$it" in lower }) {
            return false
        }

        val names = listOf(ownLower) + ModuleChatTweaks.ownAliases
        return names.any { it in lower } ||
            addressedMarkers.any { it in lower } && afkPhrases.any { it in lower }
    }

    private fun kick(message: String, reason: String) {
        ModuleChatTweaks.afkKick = false
        ChatTweaksCases.notify(ModuleChatTweaks.message("afkKicked", ChatTweaksParser.truncate(reason, 120)))
        val text = Component.empty()
            .append("ChatTweaks AFK\n".asText().withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD))
            .append("Tag: ".asText().withStyle(ChatFormatting.GRAY))
            .append("relog\n".asText().withStyle(ChatFormatting.YELLOW))
            .append("Why: ".asText().withStyle(ChatFormatting.GRAY))
            .append("${ChatTweaksParser.truncate(reason, 260)}\n\n".asText())
            .append("Trigger: ".asText().withStyle(ChatFormatting.GRAY))
            .append(ChatTweaksParser.truncate(message, 220).asText())
        mc.level?.disconnect(text)
    }

}
