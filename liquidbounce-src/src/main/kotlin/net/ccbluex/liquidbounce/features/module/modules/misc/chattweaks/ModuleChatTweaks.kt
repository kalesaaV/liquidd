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

import net.ccbluex.liquidbounce.api.thirdparty.ai.AiChatClient
import net.ccbluex.liquidbounce.api.thirdparty.ai.AiProtocol
import net.ccbluex.liquidbounce.event.events.ChatReceiveEvent
import net.ccbluex.liquidbounce.event.handler
import net.ccbluex.liquidbounce.features.module.ClientModule
import net.ccbluex.liquidbounce.features.module.ModuleCategories
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.Component
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * AI chat moderation, screenshots and chat timestamps ported from the MineCrafter mod.
 */
object ModuleChatTweaks : ClientModule("ChatTweaks", ModuleCategories.MISC) {

    init {
        doNotIncludeAlways()
    }

    private const val DEFAULT_PROV_NOTICE = "%s вызван на проверку наличия стороннего ПО, у тебя 5 минут, " +
        "чтобы дать свой дискорд. За выход с сервера, отказ, или игнорирование данного сообщения -- блокировка"

    private val timestampPattern = Regex("^\\[\\d{2}\\.\\d{2} \\d{2}:\\d{2}]\\s+.*", RegexOption.DOT_MATCHES_ALL)
    private val timestampFormat = DateTimeFormatter.ofPattern("dd.MM HH:mm")

    private var timestamps by boolean("Timestamps", true)
    var aiWatcher by boolean("AiWatcher", true)
        private set
    var screenshots by boolean("Screenshots", true)
        private set
    var aiChatNotices by boolean("AiChatNotices", true)
        private set
    val autoApply by boolean("AutoApply", true)
    var afkKick by boolean("AfkKick", false)
    private val aliasesText by text("Aliases", "")
    val serverName by text("ServerName", "ElementCraft")
    val provNotice by text("ProvNotice", DEFAULT_PROV_NOTICE)

    private val protocol by enumChoice("Protocol", AiProtocol.OPENAI_COMPATIBLE)
    private var baseUrl by text("BaseUrl", "")
    private var apiKey by text("ApiKey", "")
    private var model by text("Model", "gpt-4.1-mini")

    val hasApiKey: Boolean
        get() = apiKey.isNotBlank() || baseUrl.isNotBlank()

    val ownAliases: List<String>
        get() = aliasesText.split(',').map { it.trim().lowercase(Locale.ROOT) }.filter(String::isNotEmpty)

    override fun onEnabled() {
        if (apiKey.isBlank()) {
            importConfig(ChatTweaksImport.defaultFile, quiet = true)
        }
    }

    override fun onDisabled() {
        ChatTweaksWatcher.reset()
        ChatTweaksAfk.reset()
        ChatTweaksHistory.clear()
        ChatTweaksRealNames.clear()
    }

    fun importConfig(file: File, quiet: Boolean = false): Boolean {
        val imported = ChatTweaksImport.read(file)
        if (imported == null) {
            if (!quiet) {
                ChatTweaksCases.error(message("importFailed", file.path))
            }
            return false
        }

        baseUrl = imported.baseUrl
        apiKey = imported.apiKey
        model = imported.model
        imported.toggles["Timestamps"]?.let { timestamps = it }
        imported.toggles["AI Watcher"]?.let { aiWatcher = it }
        imported.toggles["Screenshots"]?.let { screenshots = it }
        imported.toggles["AI Chat Notices"]?.let { aiChatNotices = it }
        ChatTweaksCases.notify(message("imported", file.path, model))
        return true
    }

    suspend fun ask(systemPrompt: String, question: String): String =
        AiChatClient(protocol, baseUrl, apiKey, model, systemPrompt).requestNewAnswer(question)

    fun timestamped(text: Component): Component {
        if (!running || !timestamps || timestampPattern.matches(text.string)) {
            return text
        }

        val stamp = "[${LocalDateTime.now().format(timestampFormat)}] "
        return Component.literal(stamp).withStyle(ChatFormatting.DARK_GRAY).append(text)
    }

    @Suppress("unused")
    private val chatHandler = handler<ChatReceiveEvent> { event ->
        val text = event.applyChatDecoration.apply(event.textData).string
        ChatTweaksWatcher.observe(text)
    }

}
