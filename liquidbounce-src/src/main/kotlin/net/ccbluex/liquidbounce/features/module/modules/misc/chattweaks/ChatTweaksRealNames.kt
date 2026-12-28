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

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import net.ccbluex.liquidbounce.api.core.renderScope
import net.ccbluex.liquidbounce.utils.client.logger
import java.util.Locale
import kotlin.time.Duration.Companion.seconds

internal object ChatTweaksRealNames {

    private val stopWords = setOf(
        "realname", "nickname", "nick", "player", "players", "online", "offline", "staff", "moderator", "minecraft",
        "true", "false", "none", "null",
    )
    private val nickToken = Regex("[A-Za-z0-9_]{3,16}")

    private val known = HashMap<String, String>()
    private val pending = HashMap<String, String>()
    private val waiting = HashMap<String, MutableList<String>>()

    fun isKnown(nick: String) = nick.lowercase(Locale.ROOT) in known

    fun of(player: String?): String {
        val clean = ChatTweaksParser.cleanPlayer(player)
        return known[clean.lowercase(Locale.ROOT)]?.ifEmpty { null } ?: clean
    }

    fun clear() {
        known.clear()
        pending.clear()
        waiting.clear()
    }

    fun consumeReply(message: String): Boolean {
        if (pending.isEmpty()) {
            return false
        }

        val stripped = ChatTweaksParser.stripFormatting(message)
        if ("»" in stripped || "СШ]" in stripped || ChatTweaksParser.isChatFilterNotice(stripped)) {
            return false
        }

        val lower = stripped.lowercase(Locale.ROOT)
        val key = pending.keys.firstOrNull { it in lower } ?: return false
        val found = nickToken.findAll(stripped).map { it.value }
            .lastOrNull { !it.equals(key, ignoreCase = true) && it.lowercase(Locale.ROOT) !in stopWords }
            ?: return false

        known[key] = found
        logger.info("ChatTweaks real name ${pending.remove(key)} -> $found")
        return true
    }

    fun lookup(nick: String, message: String, observe: (String) -> Unit) {
        val key = nick.lowercase(Locale.ROOT)
        waiting.getOrPut(key, ::mutableListOf) += message
        if (key in pending) {
            return
        }

        pending[key] = nick
        ChatTweaksCases.send("/realname $nick")
        renderScope.launch {
            delay(4.seconds)
            pending.remove(key)
            known.putIfAbsent(key, nick)
            waiting.remove(key)?.forEach(observe)
        }
    }

}
