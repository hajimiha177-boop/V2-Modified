package com.v2ray.ang.handler

import android.content.Context
import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.RulesetItem
import com.v2ray.ang.enums.QuickRoutingMode
import com.v2ray.ang.enums.RoutingType
import com.v2ray.ang.util.JsonUtil
import com.v2ray.ang.util.LogUtil

internal fun buildQuickRoutingRules(
    mode: QuickRoutingMode,
    lockedRules: List<RulesetItem>,
    restoredRules: List<RulesetItem>?,
    whiteRules: List<RulesetItem>,
    globalRules: List<RulesetItem>,
): MutableList<RulesetItem> = when (mode) {
    QuickRoutingMode.DIRECT -> (lockedRules + RulesetItem(
        id = "home_quick_direct_default",
        remarks = "Home quick mode: direct default route",
        outboundTag = AppConfig.TAG_DIRECT,
        port = "0-65535",
    )).toMutableList()

    QuickRoutingMode.GLOBAL -> (lockedRules + globalRules).toMutableList()
    QuickRoutingMode.RULES -> restoredRules?.toMutableList() ?: (lockedRules + whiteRules).toMutableList()
}

object HomeRoutingModeManager {
    fun currentMode(): QuickRoutingMode = QuickRoutingMode.fromStorageValue(
        MmkvManager.decodeSettingsString(AppConfig.PREF_HOME_ROUTING_MODE)
    )

    fun apply(context: Context, mode: QuickRoutingMode): Boolean {
        val previousMode = currentMode()
        if (previousMode == mode) return true

        val previousRulesJson = MmkvManager.decodeSettingsString(AppConfig.PREF_ROUTING_RULESET)
        val previousBackup = MmkvManager.decodeSettingsString(AppConfig.PREF_HOME_ROUTING_BACKUP)
        val currentRules = MmkvManager.decodeRoutingRulesets().orEmpty()
        val lockedRules = currentRules.filter { it.locked == true }
        val backupForWrite = if (previousMode == QuickRoutingMode.RULES && mode != QuickRoutingMode.RULES) {
            JsonUtil.toJson(currentRules)
        } else {
            previousBackup
        }

        return try {
            val restoredRules = if (mode == QuickRoutingMode.RULES && !previousBackup.isNullOrBlank()) {
                JsonUtil.fromJsonSafe(previousBackup, Array<RulesetItem>::class.java)?.toList()
                    ?: error("Saved routing rules backup is invalid")
            } else {
                null
            }
            val whiteRules = readPreset(context, RoutingType.WHITE)
            val globalRules = readPreset(context, RoutingType.GLOBAL)
            val nextRules = buildQuickRoutingRules(
                mode = mode,
                lockedRules = lockedRules,
                restoredRules = restoredRules,
                whiteRules = whiteRules,
                globalRules = globalRules,
            )

            val nextBackup = if (mode == QuickRoutingMode.RULES) "" else backupForWrite.orEmpty()
            val rulesWritten = MmkvManager.encodeSettings(
                AppConfig.PREF_ROUTING_RULESET,
                JsonUtil.toJson(nextRules),
            )
            val backupWritten = rulesWritten && MmkvManager.encodeSettings(
                AppConfig.PREF_HOME_ROUTING_BACKUP,
                nextBackup,
            )
            val modeWritten = backupWritten && MmkvManager.encodeSettings(
                AppConfig.PREF_HOME_ROUTING_MODE,
                mode.storageValue,
            )
            if (modeWritten) return true

            restoreSetting(AppConfig.PREF_ROUTING_RULESET, previousRulesJson)
            restoreSetting(AppConfig.PREF_HOME_ROUTING_BACKUP, previousBackup)
            restoreSetting(AppConfig.PREF_HOME_ROUTING_MODE, previousMode.storageValue)
            false
        } catch (error: Exception) {
            LogUtil.e(AppConfig.TAG, "Failed to apply home routing mode '${mode.storageValue}'", error)
            restoreSetting(AppConfig.PREF_ROUTING_RULESET, previousRulesJson)
            restoreSetting(AppConfig.PREF_HOME_ROUTING_BACKUP, previousBackup)
            restoreSetting(AppConfig.PREF_HOME_ROUTING_MODE, previousMode.storageValue)
            false
        }
    }

    private fun readPreset(context: Context, type: RoutingType): List<RulesetItem> {
        val content = context.assets.open(type.fileName).bufferedReader().use { it.readText() }
        return JsonUtil.fromJsonSafe(content, Array<RulesetItem>::class.java)?.toList()
            ?: error("Routing preset '${type.name}' is invalid")
    }

    private fun restoreSetting(key: String, value: String?) {
        runCatching { MmkvManager.encodeSettings(key, value) }
            .onFailure { LogUtil.e(AppConfig.TAG, "Failed to roll back routing preference '$key'", it) }
    }
}
