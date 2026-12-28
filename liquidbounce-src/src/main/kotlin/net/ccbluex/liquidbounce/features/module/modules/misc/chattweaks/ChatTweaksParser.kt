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

@Suppress("TooManyFunctions")
internal object ChatTweaksParser {

    const val UNKNOWN = "unknown"

    private val playerPattern = Regex("(?s)(?:^|\\s)([~A-Za-z0-9_]{3,17})\\s*(?:»|:|>)\\s*(.+)$")
    private val chatFilterPlayerPattern = Regex("(?iu)\\(чат-фильтр\\)\\s*([~A-Za-z0-9_]{3,17})\\s*:")
    private val privateMessagePattern =
        Regex("(?s)\\[СШ\\]\\s*\\[\\s*(~?[A-Za-z0-9_]{3,16})\\s*(?:->|→)\\s*~?[A-Za-z0-9_]{3,16}\\s*\\]\\s*(.*)$")
    private val nickTokenPattern = Regex("^~?([A-Za-z0-9_]{3,16})$")
    private val tildeNickPattern = Regex("(?:^|\\s)~([A-Za-z0-9_]{3,16})(?=\\s|»|$)")
    private val formattingPattern = Regex("(?i)§[0-9a-fk-or]")
    private val timestampPattern = Regex("\\[\\d{2}\\.\\d{2}(?:\\.\\d{4})?\\s+\\d{2}:\\d{2}(?::\\d{2})?\\]\\s*")
    private val bracketPattern = Regex("\\[[^\\]]*\\]")
    private val whitespace = Regex("\\s+")
    private val signLinePattern = Regex("(?i)line[1-4]\\s*:")
    private val privateCommandPattern = Regex("(?s)(^|.*\\s)/(m|msg|tell|w|r)\\b.*")
    private val staffChatCommandPattern = Regex(".*(^|\\s)/cc(\\s|$).*")

    private val staffChatMarkers =
        listOf("стафф-чат", "стафф чат", "(staff-chat)", "staff-chat", "staff chat", "[staff]", "[sc]")
    private val characterMarkers =
        listOf("персонаж", "перса", "персу", "персом", "персе", "игровой перс", "скин", "модельк")
    private val systemMarkers = listOf(
        "имеет ip уже забаненных игроков", "кикнул игрока", "elementac", "чат-игра", "зашёл на сервер",
        "присоединился с клиента", "снимок экрана",
    )

    fun stripFormatting(value: String?) = value.orEmpty().replace(formattingPattern, "")

    fun sanitize(value: String?) = value.orEmpty().replace('\r', ' ').replace(whitespace, " ").trim()

    fun lower(value: String?) = stripFormatting(value).lowercase(Locale.ROOT)

    fun cleanPlayer(player: String?) = player.orEmpty().trim().trimStart('~').ifEmpty { UNKNOWN }

    fun isKnown(player: String) = !player.equals(UNKNOWN, ignoreCase = true) && player.isNotEmpty()

    fun isChatFilterNotice(message: String?) = "чат-фильтр" in lower(message)

    fun isChatFilterSign(message: String?) =
        isChatFilterNotice(message) && lower(message).matches(Regex("(?s).*line\\s*[1-4]\\s*:.*"))

    fun isStaffChat(message: String?): Boolean {
        val lower = lower(message)
        return lower.matches(staffChatCommandPattern) || staffChatMarkers.any { it in lower }
    }

    fun isCharacterOnlyTalk(text: String?) = lower(text).let { lower -> characterMarkers.any { it in lower } }

    fun isLocalChat(message: String?): Boolean {
        val stripped = stripFormatting(message).trim()
        return "[ʟ]" in stripped || stripped.startsWith("[l]") || stripped.startsWith("[Л]")
    }

    fun isSystemOnly(message: String?): Boolean {
        val lower = lower(message).trim()
        return lower.startsWith("внимание:") || lower.startsWith("причина:") || systemMarkers.any { it in lower }
    }

    fun isPlayerOrFilterChat(message: String?): Boolean {
        val stripped = stripFormatting(message)
        if (isChatFilterNotice(stripped) || isLocalChat(stripped) || privateMessagePattern.containsMatchIn(stripped)) {
            return true
        }

        val arrow = stripped.indexOf('»')
        return arrow > 0 && authorTokens(stripped.substring(0, arrow)).any(nickTokenPattern::matches)
    }

    fun isPrivateMessageContext(message: String?, where: String): Boolean {
        val lower = lower(message)
        return when {
            "private" in where.lowercase(Locale.ROOT) -> true
            " -> " in lower || "[лс]" in lower || "[pm]" in lower -> true
            isChatFilterNotice(message) && !isChatFilterSign(message) ->
                chatFilterInlineBody(message).lowercase(Locale.ROOT).trim().matches(privateCommandPattern)
            else -> false
        }
    }

    fun chatFilterPlayer(message: String?): String =
        chatFilterPlayerPattern.find(stripFormatting(message))?.let { cleanPlayer(it.groupValues[1]) }
            ?: player(message)

    fun chatFilterInlineBody(message: String?): String {
        val clean = stripFormatting(message)
        val match = chatFilterPlayerPattern.find(clean)
        val body = when {
            match != null -> clean.substring(match.range.last + 1)
            clean.indexOf(':') in 0 until clean.length - 1 -> clean.substring(clean.indexOf(':') + 1)
            else -> clean
        }
        return body.replace(whitespace, " ").trim()
    }

    fun chatFilterBody(message: String?): String {
        val clean = stripFormatting(message)
        val parts = clean.split(signLinePattern)
        if (parts.size <= 1) {
            return clean
        }

        return parts.drop(1).joinToString(" ") { it.trim() }.replace(whitespace, " ").trim()
    }

    fun player(message: String?): String {
        val stripped = stripFormatting(message)
        if (isChatFilterNotice(stripped)) {
            return chatFilterPlayerPattern.find(stripped)?.let { cleanPlayer(it.groupValues[1]) }
                ?: playerPattern.find(stripped)?.let { cleanPlayer(it.groupValues[1]) }
                ?: UNKNOWN
        }

        privateMessagePattern.find(stripped)?.let { return cleanPlayer(it.groupValues[1]) }

        val arrow = stripped.indexOf('»')
        val token = if (arrow > 0) {
            authorTokens(stripped.substring(0, arrow)).firstNotNullOfOrNull { nickTokenPattern.matchEntire(it) }
        } else {
            null
        }
        token?.let { return cleanPlayer(it.groupValues[1]) }

        return playerPattern.find(stripped)?.let { cleanPlayer(it.groupValues[1]) } ?: UNKNOWN
    }

    fun tildeSubject(message: String?): String? {
        val stripped = stripFormatting(message)
        val nick = chatFilterPlayerPattern.find(stripped)?.groupValues?.get(1)
            ?: privateMessagePattern.find(stripped)?.groupValues?.get(1)
        if (nick != null) {
            return nick.takeIf { it.startsWith("~") }?.substring(1)
        }

        return tildeNickPattern.find(stripped)?.groupValues?.get(1)
    }

    fun content(message: String?, player: String?): String {
        val stripped = stripFormatting(message)
        val arrow = stripped.indexOf('»')
        if (arrow >= 0) {
            return stripped.substring(arrow + 1).trim()
        }

        privateMessagePattern.find(stripped)?.let { return it.groupValues[2].trim() }

        if (player == null || !isKnown(player)) {
            return stripped
        }

        val index = stripped.lowercase(Locale.ROOT).indexOf(player.lowercase(Locale.ROOT))
        if (index < 0) {
            return stripped
        }

        var after = index + player.length
        while (after < stripped.length && stripped[after] in " :>»-~][") {
            after++
        }
        return stripped.substring(after).trim()
    }

    fun author(message: String) = if (isChatFilterNotice(message)) chatFilterPlayer(message) else player(message)

    fun newestContent(message: String): String = when {
        isChatFilterSign(message) -> chatFilterBody(message)
        isChatFilterNotice(message) -> chatFilterInlineBody(message)
        else -> content(message, player(message))
    }

    fun normalizeForAi(message: String?): String {
        val stripped = stripFormatting(message).trim()
        if (isChatFilterNotice(stripped)) {
            val author = chatFilterPlayerPattern.find(stripped)?.groupValues?.get(1) ?: UNKNOWN
            return "(ЧАТ-ФИЛЬТР) $author: ${chatFilterInlineBody(stripped)}"
        }

        privateMessagePattern.find(stripped)?.let { return "[СШ] ${it.groupValues[1]}: ${it.groupValues[2].trim()}" }

        val arrow = stripped.indexOf('»')
        if (arrow <= 0) {
            return stripped
        }

        val channel = if (isLocalChat(stripped.substring(0, arrow))) "[ʟ] " else ""
        val tilde = if (tildeSubject(stripped) != null) "~" else ""
        return "$channel$tilde${player(stripped)} » ${stripped.substring(arrow + 1).trim()}"
    }

    fun where(message: String): String {
        val lower = message.lowercase(Locale.ROOT)
        return when {
            "стафф-чат" in lower -> "staff chat"
            isChatFilterSign(message) -> "chat-filter sign/book"
            "чат-фильтр" in lower -> "chat-filter chat"
            " -> " in lower -> "private message"
            "»" in lower -> "public chat"
            else -> "chat/system"
        }
    }

    fun comparableText(value: String?) = lower(value)
        .replace(timestampPattern, " ")
        .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
        .replace(whitespace, " ")
        .trim()
        .take(180)

    fun messageFingerprint(message: String?) = lower(message)
        .replace(timestampPattern, "")
        .replace(whitespace, " ")
        .trim()
        .take(220)

    fun contentFingerprint(message: String?, player: String?) =
        lower(content(message, cleanPlayer(player))).replace(whitespace, " ").trim().take(180)

    fun maxRepeatedRun(content: String?): Int {
        if (content.isNullOrEmpty()) {
            return 0
        }

        var max = 1
        var run = 1
        for (index in 1 until content.length) {
            run = if (content[index] == content[index - 1]) run + 1 else 1
            max = maxOf(max, run)
        }
        return max
    }

    fun hasRepeatedChars(content: String?) = maxRepeatedRun(content) >= 5

    fun isCapsHeavy(content: String?): Boolean {
        if (content == null || content.length < 10) {
            return false
        }

        val letters = content.filter(Char::isLetter)
        return letters.length >= 8 && letters.count(Char::isUpperCase).toFloat() / letters.length > 0.7f
    }

    fun diagnostics(message: String): String {
        val text = newestContent(message).ifBlank { stripFormatting(message) }
        val run = maxRepeatedRun(text)
        val author = author(message).ifEmpty { UNKNOWN }
        return buildString {
            append("author: ").append(author).append('\n')
            append("chatFilterSign: ").append(isChatFilterSign(message)).append('\n')
            append("maxRepeatedRun: ").append(run)
            if (run >= 10) {
                append(" (10+ identical characters: YES, #спам criterion)")
            }
            append('\n')
            append("capsHeavy: ").append(isCapsHeavy(text)).append('\n')
            append("content: \"").append(truncate(text, 160)).append("\"\n")
        }
    }

    fun truncate(text: String?, max: Int): String {
        val value = text.orEmpty()
        return if (value.length <= max) value else value.take(maxOf(0, max - 3)) + "..."
    }

    private fun authorTokens(left: String) = left.replace(bracketPattern, " ").trim().split(whitespace)

}
