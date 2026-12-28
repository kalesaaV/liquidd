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

import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object ChatTweaksHistory {

    private const val LIMIT = 60
    private const val STATS_WINDOW_MS = 60_000L

    private class Entry(val timestamp: Long, val player: String, val content: String)

    private val lineFormat = DateTimeFormatter.ofPattern("HH:mm:ss")
    private val reportAuthorPatterns = listOf(
        Regex("(?iu)(?:репорт|жалоб[\\p{L}\\p{N}_]*)\\s*(?:от|from)?\\s*([~A-Za-z0-9_]{3,17})"),
        Regex("(?iu)([~A-Za-z0-9_]{3,17})\\s+(?:отправил|sent|filed|created|подал).*?(?:репорт|жалоб)"),
        Regex("(?iu)(?:игрок|player)\\s+([~A-Za-z0-9_]{3,17}).*?(?:репорт|жалоб)"),
    )

    private val lines = ArrayDeque<String>()
    private val entries = ArrayDeque<Entry>()

    fun record(message: String, player: String, content: String) {
        lines.addLast("[${LocalTime.now().format(lineFormat)}] $message")
        entries.addLast(Entry(System.currentTimeMillis(), player, content))
        while (lines.size > LIMIT) {
            lines.removeFirst()
        }
        while (entries.size > LIMIT) {
            entries.removeFirst()
        }
    }

    fun clear() {
        lines.clear()
        entries.clear()
    }

    fun text(maxLines: Int) = lines.takeLast(maxLines).joinToString("") { line ->
        val prefixEnd = if (line.startsWith("[")) line.indexOf("] ") else -1
        if (prefixEnd > 0) {
            line.take(prefixEnd + 2) + ChatTweaksParser.normalizeForAi(line.substring(prefixEnd + 2)) + "\n"
        } else {
            ChatTweaksParser.normalizeForAi(line) + "\n"
        }
    }

    fun isReportCandidate(message: String): Boolean {
        val lower = ChatTweaksParser.lower(message).trim()
        return when {
            isReportLine(lower) -> true
            lower.startsWith("причина:") -> lines.takeLast(8).any { isReportLine(ChatTweaksParser.lower(it)) }
            else -> false
        }
    }

    fun reportContext(message: String): String {
        if (!isReportCandidate(message)) {
            return "none\n"
        }

        val reporter = reportAuthor()
        return lines.takeLast(8).joinToString("") { "$it\n" } +
            if (reporter.isNotEmpty()) "Parsed report sender: $reporter\n" else ""
    }

    fun reportAuthor(): String = lines.takeLast(10).asReversed()
        .map(ChatTweaksParser::stripFormatting)
        .filter { isReportLine(it.lowercase(Locale.ROOT)) }
        .firstNotNullOfOrNull { line -> reportAuthorPatterns.firstNotNullOfOrNull { it.find(line) } }
        ?.let { ChatTweaksParser.cleanPlayer(it.groupValues[1]) }
        .orEmpty()

    fun hasSameContent(player: String, content: String, now: Long = System.currentTimeMillis()) = entries.count {
        now - it.timestamp <= STATS_WINDOW_MS && it.player.equals(player, ignoreCase = true) &&
            ChatTweaksParser.comparableText(it.content) == content
    }

    fun stats(): String {
        val now = System.currentTimeMillis()
        val perPlayer = entries
            .filter { ChatTweaksParser.isKnown(it.player) && now - it.timestamp <= STATS_WINDOW_MS }
            .groupBy { it.player.lowercase(Locale.ROOT) }
        if (perPlayer.isEmpty()) {
            return "no chat in last 60s\n"
        }

        return perPlayer.values.joinToString("") { statsLine(it, now) }
    }

    private fun statsLine(list: List<Entry>, now: Long) = buildString {
        val caps = list.count { ChatTweaksParser.isCapsHeavy(it.content) }
        val repeated = list.count { ChatTweaksParser.hasRepeatedChars(it.content) }
        val peak = list.map { it.content.lowercase(Locale.ROOT).trim() }
            .filter(String::isNotEmpty)
            .groupingBy { it }
            .eachCount()
            .maxByOrNull { it.value }

        append("- ").append(list.first().player).append(": ").append(list.size).append(" msgs/60s")
        append(" (10s:").append(list.count { now - it.timestamp <= 10_000L })
        append(", 30s:").append(list.count { now - it.timestamp <= 30_000L }).append(")")
        if (caps > 0) {
            append(", caps:").append(caps)
        }
        if (repeated > 0) {
            append(", charRepeat:").append(repeated)
        }
        if (peak != null && peak.value >= 2) {
            append(", same content x").append(peak.value)
                .append(" \"").append(ChatTweaksParser.truncate(peak.key, 40)).append("\"")
        }
        append(", last:\"").append(ChatTweaksParser.truncate(list.last().content, 60)).append("\"\n")
    }

    private fun isReportLine(lower: String) = "репорт" in lower || "жалоб" in lower

}
