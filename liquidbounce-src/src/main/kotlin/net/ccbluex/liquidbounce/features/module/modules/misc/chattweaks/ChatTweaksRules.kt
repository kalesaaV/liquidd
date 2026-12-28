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

import java.util.Locale

internal enum class ChatTweaksPunishment(val tag: String) {
    MUTE("mute"),
    KICK("kick"),
    BAN("ban"),
    REVIEW("review"),
}

internal class ChatTweaksRule(
    val hashtag: String,
    val title: String,
    val punishment: ChatTweaksPunishment,
    val duration: String,
    val commandDuration: String,
)

internal class ChatTweaksDetection(
    player: String,
    val hashtag: String,
    val confidence: Double,
    val evidence: String,
    val duration: String,
    val where: String,
    val extraHashtags: List<String> = emptyList(),
) {

    val player = ChatTweaksParser.cleanPlayer(player)

    val reasons: List<String>
        get() = (listOf(hashtag) + extraHashtags)
            .map(ChatTweaksRules::normalizeHashtag)
            .filter(String::isNotEmpty)
            .distinctBy { it.lowercase(Locale.ROOT) }

    val reasonText: String
        get() = reasons.joinToString(" + ").ifEmpty { hashtag }

    fun with(
        hashtag: String = this.hashtag,
        duration: String = this.duration,
        extraHashtags: List<String> = this.extraHashtags,
    ) = ChatTweaksDetection(player, hashtag, confidence, evidence, duration, where, extraHashtags)

}

internal object ChatTweaksRules {

    const val PERSONAL_DATA = "2.16"
    const val SIGN = "#таб"

    private val durationPattern = Regex("^(?:\\d+[smhd]){1,4}$", RegexOption.IGNORE_CASE)
    private val durationPart = Regex("(\\d+)([smhd])")

    val all: Map<String, ChatTweaksRule> = listOf(
        rule("#мат", "2.1 Mat", ChatTweaksPunishment.MUTE, "30m"),
        rule("#спам", "2.2 Spam/Flood/Caps", ChatTweaksPunishment.MUTE, "15m"),
        rule("#оск", "2.3 Insults", ChatTweaksPunishment.MUTE, "2h"),
        rule("#оскрод", "2.4 Family insults", ChatTweaksPunishment.MUTE, "6h"),
        rule("#оскпр", "2.5 Project/staff insults", ChatTweaksPunishment.BAN, "14d"),
        rule("#критика", "2.6 Public project criticism", ChatTweaksPunishment.BAN, "8h"),
        rule("#диск", "2.7 Hate/political conflict", ChatTweaksPunishment.BAN, "48h"),
        rule("#амор", "2.8 18+ topics", ChatTweaksPunishment.MUTE, "24h"),
        rule("#фейк", "2.9 False info", ChatTweaksPunishment.MUTE, "12h"),
        rule("#рекл", "2.10 Advertising", ChatTweaksPunishment.BAN, "permanent", "30d"),
        rule("#упом", "2.11 External resources", ChatTweaksPunishment.BAN, "3d"),
        rule("#выдадм", "2.12 Staff impersonation", ChatTweaksPunishment.BAN, "7d"),
        rule("#выдадам", "2.12 Staff impersonation", ChatTweaksPunishment.BAN, "7d"),
        rule("#обсчит", "2.13 Cheats/bugs discussion", ChatTweaksPunishment.BAN, "24h"),
        rule("#зазыв", "2.14 Server invitation", ChatTweaksPunishment.BAN, "6h"),
        rule("#склон", "2.15 Encouraging violations", ChatTweaksPunishment.BAN, "15m-48h", "15m"),
        rule(PERSONAL_DATA, "2.16 Personal data", ChatTweaksPunishment.REVIEW, "manual", "30d"),
        rule("#твинк", "3.1.2 Ban evasion alt", ChatTweaksPunishment.BAN, "permanent", "30d"),
        rule("#дюп", "3.2 Duping", ChatTweaksPunishment.REVIEW, "manual", "30d"),
        rule("#лагоюз", "3.3 Lag machines/performance abuse", ChatTweaksPunishment.REVIEW, "manual", "14d"),
        rule(SIGN, "3.4 Bad sign/book text", ChatTweaksPunishment.BAN, "1d-7d", "1d"),
        rule("#петклан", "3.5 Bad clan/warp/pet/item name", ChatTweaksPunishment.REVIEW, "manual", "7d"),
        rule("#сделка", "3.6 Real-money trade", ChatTweaksPunishment.BAN, "30d-permanent", "30d"),
        rule("#передача", "3.7 Account sale/transfer/hack", ChatTweaksPunishment.BAN, "30d-permanent", "30d"),
        rule("#флудком", "3.8 Command flood", ChatTweaksPunishment.REVIEW, "manual", "3h"),
        rule("#ник", "3.9 Bad nickname", ChatTweaksPunishment.BAN, "permanent", "30d"),
        rule("#реп", "3.10 False reports", ChatTweaksPunishment.MUTE, "12h"),
        rule("#некник", "3.11 Staff-like nickname", ChatTweaksPunishment.BAN, "7d"),
        rule("#багоюз", "3.12 Bug abuse", ChatTweaksPunishment.REVIEW, "manual", "30d"),
        rule("#постройки", "3.13 Forbidden builds", ChatTweaksPunishment.BAN, "7d"),
        rule("#спамлс", "3.14 Private message spam", ChatTweaksPunishment.KICK, "kick", "15m"),
    ).associateBy(ChatTweaksRule::hashtag)

    val text: String
        get() = all.values.joinToString("") {
            "${it.hashtag} - ${it.title}, ${it.punishment.tag}, ${it.duration}\n"
        }

    private fun rule(
        hashtag: String,
        title: String,
        punishment: ChatTweaksPunishment,
        duration: String,
        commandDuration: String = duration,
    ) = ChatTweaksRule(hashtag, title, punishment, duration, commandDuration)

    fun minConfidence(hashtag: String) = when (hashtag) {
        "#мат" -> 0.82
        "#спам" -> 0.86
        SIGN -> 0.88
        PERSONAL_DATA -> 0.94
        else -> 0.9
    }

    fun normalizeHashtag(hashtag: String?): String {
        val normalized = hashtag?.trim()?.lowercase(Locale.ROOT) ?: return ""
        return when {
            normalized.isEmpty() || normalized.matches(Regex("\\d+\\.\\d+")) || normalized.startsWith("#") ->
                normalized
            else -> "#$normalized"
        }
    }

    fun normalizeDuration(duration: String, rule: ChatTweaksRule): String {
        val clean = duration.trim().lowercase(Locale.ROOT).replace(" ", "")
        return if (durationPattern.matches(clean)) clean else rule.commandDuration
    }

    fun durationSeconds(duration: String): Long {
        val clean = duration.trim().lowercase(Locale.ROOT).replace(" ", "")
        if (!durationPattern.matches(clean)) {
            return 0L
        }

        return durationPart.findAll(clean).sumOf { match ->
            val value = match.groupValues[1].toLongOrNull() ?: 0L
            when (match.groupValues[2]) {
                "m" -> value * 60L
                "h" -> value * 3600L
                "d" -> value * 86400L
                else -> value
            }
        }
    }

    fun formatDuration(seconds: Long): String {
        val parts = listOf(
            seconds / 86400L to 'd',
            seconds % 86400L / 3600L to 'h',
            seconds % 3600L / 60L to 'm',
            seconds % 60L to 's',
        )
        return parts.filter { it.first > 0 }.joinToString("") { "${it.first}${it.second}" }.ifEmpty { "0s" }
    }

}
