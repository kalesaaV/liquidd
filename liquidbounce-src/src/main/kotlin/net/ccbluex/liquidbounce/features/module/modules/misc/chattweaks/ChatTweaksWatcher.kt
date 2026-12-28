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

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import net.ccbluex.liquidbounce.api.core.ioScope
import net.ccbluex.liquidbounce.features.module.modules.misc.chattweaks.ChatTweaksParser.isKnown
import net.ccbluex.liquidbounce.utils.client.logger
import net.ccbluex.liquidbounce.utils.client.mc
import net.minecraft.client.Screenshot
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Suppress("TooManyFunctions")
internal object ChatTweaksWatcher {

    private const val MAX_CHECKS = 8
    private const val ALERT_COOLDOWN_MS = 35_000L
    private const val FILTER_DEDUPE_MS = 15_000L

    private val staffPunishment =
        Regex("(?iu)\\b(?:кикнул[аи]?|замутил[аи]?)\\s+(?:игрока\\s+)?([A-Za-z0-9_]{2,16})\\b")
    private val screenshotTime = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss")

    private val filterDedupe = HashMap<String, Long>()
    private val lastAlerts = LinkedHashMap<String, Long>()
    private var generation = 0L
    private var checks = 0

    fun reset() {
        generation++
        checks = 0
        lastAlerts.clear()
        ChatTweaksCases.clear()
    }

    fun observe(message: String) {
        val clean = ChatTweaksParser.sanitize(message)
        if (clean.isEmpty() || ChatTweaksRealNames.consumeReply(clean)) {
            return
        }

        val tilde = ChatTweaksParser.tildeSubject(clean)
        if (tilde != null && !ChatTweaksRealNames.isKnown(tilde)) {
            ChatTweaksRealNames.lookup(tilde, clean, ::observe)
            return
        }

        if (!ChatTweaksParser.isPlayerOrFilterChat(clean)) {
            staffPunishment.find(ChatTweaksParser.stripFormatting(clean))
                ?.let { ChatTweaksCases.notePunishedByStaff(it.groupValues[1]) }
            return
        }

        if (isRepeatedFilterNotice(clean) || ChatTweaksParser.isStaffChat(clean)) {
            return
        }

        val player = author(clean)
        ChatTweaksHistory.record(clean, player, content(clean, player))
        ChatTweaksAfk.observe(clean)
        if (shouldCheck(clean)) {
            check(clean)
        }
    }

    private fun isFilterOrLocal(message: String) =
        ChatTweaksParser.isChatFilterNotice(message) || ChatTweaksParser.isLocalChat(message)

    private fun author(message: String): String {
        val player = ChatTweaksParser.author(message)
        return if (isFilterOrLocal(message)) player else ChatTweaksRealNames.of(player)
    }

    private fun content(message: String, player: String) = when {
        ChatTweaksParser.isChatFilterSign(message) -> ChatTweaksParser.chatFilterBody(message)
        ChatTweaksParser.isChatFilterNotice(message) -> ChatTweaksParser.chatFilterInlineBody(message)
        else -> ChatTweaksParser.content(message, player)
    }

    private fun isRepeatedFilterNotice(message: String): Boolean {
        if (ChatTweaksParser.isChatFilterSign(message) || !isFilterOrLocal(message)) {
            return false
        }

        val player = author(message)
        val key = player.lowercase(Locale.ROOT) + "|" +
            content(message, player).lowercase(Locale.ROOT).replace(Regex("\\s+"), " ").trim()
        val now = System.currentTimeMillis()
        val previous = filterDedupe[key]
        if (previous != null && now - previous < FILTER_DEDUPE_MS) {
            return true
        }

        if (filterDedupe.size > 200) {
            filterDedupe.clear()
        }
        filterDedupe[key] = now
        return false
    }

    private fun shouldCheck(message: String): Boolean {
        val systemOnly = ChatTweaksParser.isSystemOnly(message) && !isFilterOrLocal(message) &&
            !ChatTweaksHistory.isReportCandidate(message)
        return ModuleChatTweaks.aiWatcher && ModuleChatTweaks.hasApiKey && !systemOnly && checks < MAX_CHECKS
    }

    private fun check(message: String) {
        val startedIn = generation
        val system = ChatTweaksPrompts.classify(
            ModuleChatTweaks.serverName,
            ChatTweaksCases.moderator,
            ChatTweaksRules.all.keys.toString(),
            ChatTweaksRules.text,
        )
        val user = userPrompt(message)
        checks++
        ioScope.launch {
            val answer = runCatching { ModuleChatTweaks.ask(system, user) }
                .onFailure { logger.error("ChatTweaks AI check failed", it) }
                .getOrNull()
            withContext(Dispatchers.Main) {
                checks--
                if (answer != null && startedIn == generation && ModuleChatTweaks.running) {
                    detection(message, answer)?.let { handle(message, it) }
                }
            }
        }
    }

    private fun userPrompt(message: String) = buildString {
        append("Moderator: ").append(ChatTweaksCases.moderator)
        append("\nRules:\n").append(ChatTweaksRules.text)
        append("\nFeedback from rejected detections:\n").append(ChatTweaksArchive.feedbackText(4))
        append("\nPer-player stats (last 60s):\n").append(ChatTweaksHistory.stats())
        append("\nNewest message diagnostics:\n").append(ChatTweaksParser.diagnostics(message))
        append("\nReport context when newest message is a report/reason line:\n")
        append(ChatTweaksHistory.reportContext(message))
        append("\nRecent chat (with timestamps):\n").append(ChatTweaksHistory.text(16))
        append("\nParsed author: ").append(ChatTweaksRealNames.of(ChatTweaksParser.author(message)))
        append("\nNewest message:\n").append(ChatTweaksParser.normalizeForAi(message))
    }

    private fun detection(message: String, answer: String): ChatTweaksDetection? {
        val json = parseJson(answer) ?: return null
        if (runCatching { json["violation"].asBoolean }.getOrDefault(false).not()) {
            return null
        }

        val sign = ChatTweaksParser.isChatFilterSign(message)
        val reported = ChatTweaksRules.normalizeHashtag(json.string("hashtag"))
        val hashtag = if (sign && reported.isNotEmpty() && reported != ChatTweaksRules.PERSONAL_DATA) {
            ChatTweaksRules.SIGN
        } else {
            reported
        }
        val rule = ChatTweaksRules.all[hashtag]?.takeIf { hashtag != ChatTweaksRules.PERSONAL_DATA } ?: return null
        val confidence = confidence(json, sign, hashtag)
        val player = detectedPlayer(message, json, sign)
        val evidence = json.string("evidence").ifEmpty { if (sign) ChatTweaksParser.chatFilterBody(message) else "" }
        if (confidence < ChatTweaksRules.minConfidence(hashtag) || !isKnown(player) || evidence.isEmpty()) {
            return null
        }

        return ChatTweaksDetection(
            player = player,
            hashtag = hashtag,
            confidence = confidence,
            evidence = evidence,
            duration = if (sign) {
                rule.commandDuration
            } else {
                ChatTweaksRules.normalizeDuration(json.string("duration"), rule)
            },
            where = if (sign) {
                "chat-filter sign/book"
            } else {
                json.string("where").ifEmpty { ChatTweaksParser.where(message) }
            },
            extraHashtags = if (sign) emptyList() else extraHashtags(json, hashtag),
        )
    }

    private fun confidence(json: JsonObject, sign: Boolean, hashtag: String): Double {
        val reported = runCatching { json["confidence"].asDouble }.getOrDefault(0.0)
        val signFloor = ChatTweaksRules.minConfidence(ChatTweaksRules.SIGN)
        return if (sign && hashtag == ChatTweaksRules.SIGN && reported >= ChatTweaksRules.minConfidence("#мат")) {
            maxOf(reported, signFloor)
        } else {
            reported
        }
    }

    private fun detectedPlayer(message: String, json: JsonObject, sign: Boolean): String {
        val parsed = if (sign) ChatTweaksParser.chatFilterPlayer(message) else ChatTweaksParser.player(message)
        if (sign) {
            return parsed
        }

        val player = ChatTweaksRealNames.of(if (isKnown(parsed)) parsed else json.string("player").ifEmpty { parsed })
        return if (!isKnown(player) && ChatTweaksHistory.isReportCandidate(message)) {
            ChatTweaksHistory.reportAuthor()
        } else {
            player
        }
    }

    private fun extraHashtags(json: JsonObject, primary: String): List<String> {
        val array = runCatching { json["extraHashtags"].asJsonArray }.getOrNull() ?: return emptyList()
        return array.mapNotNull { runCatching { ChatTweaksRules.normalizeHashtag(it.asString) }.getOrNull() }
            .filter {
                it.isNotEmpty() && it != ChatTweaksRules.PERSONAL_DATA && !it.equals(primary, ignoreCase = true) &&
                    it in ChatTweaksRules.all
            }
            .distinctBy { it.lowercase(Locale.ROOT) }
    }

    private fun parseJson(answer: String): JsonObject? {
        val start = answer.indexOf('{')
        val end = answer.lastIndexOf('}')
        val json = if (start >= 0 && end >= start) answer.substring(start, end + 1) else answer
        return runCatching { JsonParser.parseString(json).asJsonObject }.getOrNull()
    }

    private fun handle(message: String, found: ChatTweaksDetection) {
        val enriched = ChatTweaksDetections.enrich(found) ?: return
        val detection = if (ChatTweaksParser.isPrivateMessageContext(message, enriched.where)) {
            ChatTweaksDetections.without(enriched, "#мат") ?: return
        } else {
            enriched
        }
        val rule = ChatTweaksRules.all[detection.hashtag] ?: return
        if (!ChatTweaksDetections.isAcceptable(message, detection) || !startCooldown(detection)) {
            return
        }

        if (ModuleChatTweaks.screenshots) {
            screenshot(detection)
        }

        val case = ChatTweaksCases.open(message, detection, rule)
        val applied = ModuleChatTweaks.autoApply && rule.punishment != ChatTweaksPunishment.REVIEW &&
            ChatTweaksCases.approve(case.id) == null
        when {
            applied -> ChatTweaksCases.notify(ChatTweaksCases.applied(case))
            ModuleChatTweaks.aiChatNotices -> ChatTweaksCases.propose(case)
        }
    }

    private fun startCooldown(detection: ChatTweaksDetection): Boolean {
        val key = "${detection.player.lowercase(Locale.ROOT)}|${detection.hashtag}"
        val now = System.currentTimeMillis()
        val last = lastAlerts[key]
        if (last != null && now - last < ALERT_COOLDOWN_MS) {
            return false
        }

        lastAlerts[key] = now
        if (lastAlerts.size > 128) {
            lastAlerts.remove(lastAlerts.keys.first())
        }
        return true
    }

    private fun screenshot(detection: ChatTweaksDetection) {
        val tag = "${detection.player}_${detection.hashtag.removePrefix("#")}"
            .filter { it.isLetterOrDigit() || it in "_-." }
            .take(60)
        val name = "${LocalDateTime.now().format(screenshotTime)}_$tag.png"
        Screenshot.grab(mc.gameDirectory, name, mc.gameRenderer.mainRenderTarget(), 1) { text ->
            mc.execute { ChatTweaksCases.notify(text) }
        }
    }

}
