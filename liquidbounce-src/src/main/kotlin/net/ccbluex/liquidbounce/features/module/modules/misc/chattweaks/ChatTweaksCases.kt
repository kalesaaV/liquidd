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

import net.ccbluex.liquidbounce.utils.client.MessageMetadata
import net.ccbluex.liquidbounce.utils.client.chat
import net.ccbluex.liquidbounce.utils.client.markAsError
import net.ccbluex.liquidbounce.utils.client.mc
import net.ccbluex.liquidbounce.utils.client.onClickRun
import net.ccbluex.liquidbounce.utils.client.regular
import net.ccbluex.liquidbounce.utils.client.variable
import net.ccbluex.liquidbounce.utils.client.warning
import net.ccbluex.liquidbounce.utils.text.asText
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import java.util.Locale
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

@Suppress("TooManyFunctions")
internal object ChatTweaksCases {

    private const val PRE_MUTE = "#предмут"
    private const val MAP_LIMIT = 256

    private val proposalSuppression = 15.seconds.inWholeMilliseconds
    private val rejectSuppression = 6.hours.inWholeMilliseconds
    private val preMuteWindow = 3.hours.inWholeMilliseconds

    private val pending = LinkedHashMap<String, ChatTweaksCase>()
    private val proposed = LinkedHashMap<String, Long>()
    private val rejected = LinkedHashMap<String, Long>()
    private val preMutes = LinkedHashMap<String, Long>()
    private var nextId = 1

    val moderator: String
        get() = mc.player?.gameProfile?.name ?: mc.user.name

    fun isOwn(player: String) = player.equals(moderator, ignoreCase = true)

    fun clear() {
        pending.clear()
    }

    fun send(command: String) {
        val connection = mc.connection ?: return
        if (command.startsWith("/")) {
            connection.sendCommand(command.substring(1))
        } else {
            connection.sendChat(command)
        }
    }

    fun find(id: String) = pending[id.trim().lowercase(Locale.ROOT)]

    fun open(message: String, detection: ChatTweaksDetection, rule: ChatTweaksRule): ChatTweaksCase {
        val case = ChatTweaksCase("A${nextId++}", message, detection, rule, moderator)
        pending[case.id.lowercase(Locale.ROOT)] = case
        while (pending.size > 24) {
            pending.remove(pending.keys.first())
        }
        suppress(proposed, case.detection, case.message, proposalSuppression)
        return case
    }

    fun approve(id: String): Component? {
        val case = pending.remove(id.trim().lowercase(Locale.ROOT))
            ?: return ModuleChatTweaks.message("caseNotFound", id)
        if (case.rule.punishment == ChatTweaksPunishment.REVIEW) {
            ChatTweaksArchive.rememberFeedback(case, "approved, but automatic command is disabled for review action")
            return ModuleChatTweaks.message("manualReview", case.id, case.detection.reasonText)
        }

        val command = command(case, markPreMute = true)
        send(command)
        ChatTweaksArchive.recordPunishment(case, command, duration(case))
        return null
    }

    fun reject(id: String, reason: String): Component {
        val case = pending.remove(id.trim().lowercase(Locale.ROOT))
            ?: return ModuleChatTweaks.message("caseNotFound", id)
        suppress(rejected, case.detection, case.message, rejectSuppression)
        val cleanReason = ChatTweaksParser.sanitize(reason)
        if (cleanReason.isNotEmpty()) {
            ChatTweaksArchive.rememberFeedback(case, cleanReason)
        }
        return ModuleChatTweaks.message("rejected", case.id)
    }

    fun isSuppressed(detection: ChatTweaksDetection, message: String): Boolean {
        val now = System.currentTimeMillis()
        val keys = suppressionKeys(detection, message)
        return listOf(rejected, proposed).any { map ->
            map.values.removeIf { it <= now }
            keys.any { (map[it] ?: 0L) > now }
        } || pending.values.any { other -> suppressionKeys(other.detection, other.message).any(keys::contains) }
    }

    fun notePunishedByStaff(player: String) {
        if (!isOwn(player)) {
            put(preMutes, player.lowercase(Locale.ROOT), System.currentTimeMillis())
        }
    }

    fun propose(case: ChatTweaksCase) {
        val detection = case.detection
        val evidence = detection.evidence.ifEmpty { case.message }
        val confidence = "${(detection.confidence * 100).toInt()}%"
        val yes = ModuleChatTweaks.message("yes").withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD)
            .onClickRun { ChatTweaksControl.approve(case.id) }
        val no = ModuleChatTweaks.message("no").withStyle(ChatFormatting.RED, ChatFormatting.BOLD)
            .onClickRun { notify(reject(case.id, "")) }

        notify(
            ModuleChatTweaks.message(
                "proposal", variable(detection.player), warning(detection.reasonText), detection.where, confidence,
            ),
            regular(ModuleChatTweaks.message("evidence", ChatTweaksParser.truncate(evidence, 100))),
            regular(ModuleChatTweaks.message("apply", command(case, markPreMute = false).asText()))
                .append(" ").append(yes).append(" ").append(no)
                .append(regular(" ${case.id}")),
        )
    }

    fun applied(case: ChatTweaksCase): Component =
        ModuleChatTweaks.message("applied", variable(case.detection.player), warning(case.detection.reasonText))

    fun notify(vararg lines: Component) {
        lines.forEach { chat(it, metadata = MessageMetadata(remove = false)) }
    }

    fun error(text: Component) = notify(markAsError(text.copy()))

    private fun command(case: ChatTweaksCase, markPreMute: Boolean): String {
        val player = case.detection.player
        val reasons = case.detection.reasonText
        if (case.rule.punishment == ChatTweaksPunishment.MUTE && shouldPreMute(player)) {
            if (markPreMute) {
                put(preMutes, player.lowercase(Locale.ROOT), System.currentTimeMillis())
            }
            return "/kick $player $PRE_MUTE + $reasons"
        }

        return when (case.rule.punishment) {
            ChatTweaksPunishment.KICK -> "/kick $player $reasons"
            ChatTweaksPunishment.MUTE -> "/tempmute $player ${duration(case)} $reasons"
            ChatTweaksPunishment.BAN -> "/tempban $player ${duration(case)} $reasons"
            ChatTweaksPunishment.REVIEW -> "manual review: $reasons"
        }
    }

    private fun duration(case: ChatTweaksCase): String {
        if (case.rule.punishment != ChatTweaksPunishment.MUTE) {
            return case.rule.commandDuration
        }

        val seconds = case.detection.reasons
            .mapNotNull(ChatTweaksRules.all::get)
            .filter { it.punishment == ChatTweaksPunishment.MUTE }
            .sumOf { ChatTweaksRules.durationSeconds(it.commandDuration) }
        return if (seconds > 0) ChatTweaksRules.formatDuration(seconds) else case.rule.commandDuration
    }

    private fun shouldPreMute(player: String): Boolean {
        val last = preMutes[player.lowercase(Locale.ROOT)] ?: return true
        return System.currentTimeMillis() - last > preMuteWindow
    }

    private fun suppress(map: LinkedHashMap<String, Long>, detection: ChatTweaksDetection, message: String, ms: Long) {
        val until = System.currentTimeMillis() + ms
        suppressionKeys(detection, message).forEach { put(map, it, until) }
    }

    private fun put(map: LinkedHashMap<String, Long>, key: String, value: Long) {
        map[key] = value
        while (map.size > MAP_LIMIT) {
            map.remove(map.keys.first())
        }
    }

    private fun suppressionKeys(detection: ChatTweaksDetection, message: String): List<String> {
        val player = detection.player.lowercase(Locale.ROOT)
        val messageKey = ChatTweaksParser.messageFingerprint(message)
        val evidence = ChatTweaksParser.messageFingerprint(detection.evidence)
        val tags = "${detection.hashtag}|${detection.reasonText}".lowercase(Locale.ROOT)
        return listOfNotNull(
            "exact|$player|$tags|$messageKey",
            "player-msg|$player|$messageKey",
            "player-content|$player|${ChatTweaksParser.contentFingerprint(message, detection.player)}",
            if (evidence.isNotEmpty()) "player-evidence|$player|$evidence" else null,
        )
    }

}
