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
import net.fabricmc.loader.api.FabricLoader
import java.io.File
import java.util.Locale

internal class ChatTweaksImported(
    val baseUrl: String,
    val apiKey: String,
    val model: String,
    val toggles: Map<String, Boolean>,
)

internal object ChatTweaksImport {

    private class Provider(val name: String, val baseUrl: String, val defaultModel: String)

    private val providers = listOf(
        Provider("custom", "https://proxy.gen-api.ru/v1", "mistral-large-4"),
        Provider("groq", "https://api.groq.com/openai/v1", "openai/gpt-oss-20b"),
        Provider("openai", "https://api.openai.com/v1", "gpt-4.1-mini"),
        Provider("deepseek", "https://api.deepseek.com", "deepseek-chat"),
    )

    private val toggleNames = listOf("Timestamps", "AI Watcher", "Screenshots", "AI Chat Notices")

    val defaultFile: File
        get() = FabricLoader.getInstance().configDir.resolve("minecrafter/config.json").toFile()

    fun resolve(path: String?): File {
        val file = path?.trim()?.takeIf(String::isNotEmpty)?.let(::File) ?: return defaultFile
        return if (file.isDirectory) file.resolve("config.json") else file
    }

    fun read(file: File): ChatTweaksImported? {
        val root = runCatching { JsonParser.parseString(file.readText()).asJsonObject }.getOrNull() ?: return null
        val provider = provider(root) ?: return null
        val key = root.string("${provider.name}ApiKey")
        val baseUrl = if (provider.name == "custom") {
            root.string("customBaseUrl").ifEmpty { provider.baseUrl }.trimEnd('/').removeSuffix("/chat/completions")
        } else {
            provider.baseUrl
        }

        return ChatTweaksImported(
            baseUrl = baseUrl,
            apiKey = key,
            model = root.string("${provider.name}Model").ifEmpty { provider.defaultModel },
            toggles = toggles(root),
        )
    }

    private fun provider(root: JsonObject): Provider? {
        val configured = root.string("aiProvider").lowercase(Locale.ROOT)
        val withKey = providers.filter { root.string("${it.name}ApiKey").isNotEmpty() }
        return withKey.firstOrNull { it.name == configured } ?: withKey.firstOrNull()
    }

    private fun toggles(root: JsonObject): Map<String, Boolean> {
        val settings = runCatching {
            root.getAsJsonObject("modules").getAsJsonObject("Chat Tweaks").getAsJsonObject("settings")
        }.getOrNull() ?: return emptyMap()

        return toggleNames.mapNotNull { name ->
            runCatching { name to settings[name].asBoolean }.getOrNull()
        }.toMap()
    }

}
