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

internal object ChatTweaksDetections {

    private val announcementVerbs = listOf(
        " замутил ", " размутил ", " кикнул ", " забанил ", " разбанил ", " выдал ", " снял ",
    )

    fun enrich(detection: ChatTweaksDetection): ChatTweaksDetection? {
        if (detection.hashtag == ChatTweaksRules.PERSONAL_DATA) {
            return null
        }

        val extras = detection.extraHashtags.map(ChatTweaksRules::normalizeHashtag)
            .filter {
                it.isNotEmpty() && it != ChatTweaksRules.PERSONAL_DATA &&
                    !it.equals(detection.hashtag, ignoreCase = true) && it in ChatTweaksRules.all
            }
            .distinctBy { it.lowercase(Locale.ROOT) }
        val (banExtras, otherExtras) = extras.partition { isBan(it) }
        if (isBan(detection.hashtag)) {
            return detection.with(extraHashtags = banExtras)
        }

        val promoted = banExtras.firstOrNull() ?: return detection.with(extraHashtags = otherExtras)
        return detection.with(
            hashtag = promoted,
            duration = ChatTweaksRules.all[promoted]?.commandDuration ?: detection.duration,
            extraHashtags = banExtras.drop(1),
        )
    }

    fun without(detection: ChatTweaksDetection, hashtag: String): ChatTweaksDetection? {
        val target = ChatTweaksRules.normalizeHashtag(hashtag)
        val extras = detection.extraHashtags.map(ChatTweaksRules::normalizeHashtag)
            .filter { it.isNotEmpty() && !it.equals(target, ignoreCase = true) && it in ChatTweaksRules.all }
        if (!detection.hashtag.equals(target, ignoreCase = true)) {
            return detection.with(extraHashtags = extras)
        }

        val primary = extras.firstOrNull() ?: return null
        return detection.with(
            hashtag = primary,
            duration = ChatTweaksRules.all[primary]?.commandDuration ?: detection.duration,
            extraHashtags = extras.drop(1),
        )
    }

    fun isAcceptable(message: String, detection: ChatTweaksDetection): Boolean {
        val sign = ChatTweaksParser.isChatFilterSign(message)
        val content = ChatTweaksParser.content(message, ChatTweaksParser.player(message))
        val systemOnly = ChatTweaksParser.isSystemOnly(message) && !ChatTweaksHistory.isReportCandidate(message)
        val rejected = ChatTweaksParser.isStaffChat(message) ||
            detection.hashtag == ChatTweaksRules.SIGN && !sign ||
            ChatTweaksParser.isCharacterOnlyTalk(content) ||
            ChatTweaksCases.isOwn(detection.player) ||
            systemOnly ||
            isOwnAnnouncement(message)
        return !rejected && isAboutNewest(message, detection) && !ChatTweaksCases.isSuppressed(detection, message)
    }

    private fun isBan(hashtag: String) = ChatTweaksRules.all[hashtag]?.punishment == ChatTweaksPunishment.BAN

    private fun isOwnAnnouncement(message: String): Boolean {
        val own = ChatTweaksCases.moderator.lowercase(Locale.ROOT)
        val lower = ChatTweaksParser.lower(message)
        if (own.isEmpty() || own !in lower) {
            return false
        }

        return announcementVerbs.any { "$own$it" in lower } || "причина:" in lower && "срок:" in lower
    }

    private fun isAboutNewest(message: String, detection: ChatTweaksDetection): Boolean {
        if (detection.hashtag == ChatTweaksRules.SIGN && ChatTweaksParser.isChatFilterSign(message)) {
            return true
        }

        val newestPlayer = ChatTweaksRealNames.of(ChatTweaksParser.player(message))
        val detectedPlayer = ChatTweaksRealNames.of(detection.player)
        if (ChatTweaksParser.isKnown(newestPlayer) && ChatTweaksParser.isKnown(detectedPlayer) &&
            !newestPlayer.equals(detectedPlayer, ignoreCase = true)
        ) {
            return false
        }

        val newestContent = ChatTweaksParser.comparableText(ChatTweaksParser.content(message, newestPlayer))
        val newestFull = ChatTweaksParser.comparableText(message)
        val evidence = ChatTweaksParser.comparableText(detection.evidence)
        val matches = evidence.isNotEmpty() &&
            (evidence in newestFull || evidence in newestContent || newestContent in evidence)
        return matches || detection.hashtag == "#спам" && spamSupportsNewest(detectedPlayer, newestContent)
    }

    private fun spamSupportsNewest(player: String, content: String) = content.isNotEmpty() && (
        ChatTweaksParser.isCapsHeavy(content) || ChatTweaksParser.hasRepeatedChars(content) ||
            ChatTweaksHistory.hasSameContent(player, content) >= 3
        )

}
