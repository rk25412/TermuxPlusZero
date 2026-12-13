package com.termux.zerocore.aidebug

import android.content.Context
import com.google.gson.Gson

object ZtAiDebugRootGate {

    private val gson = Gson()

    fun isAllowed(context: Context): Boolean {
        return ZtAiDebugRootHelper.isRootModeEnabled() && ZtAiDebugRootHelper.isRootAvailable(context)
    }

    fun denyJson(context: Context, feature: String = "root"): String {
        val rootMode = ZtAiDebugRootHelper.isRootModeEnabled()
        val rooted = ZtAiDebugRootHelper.isRootAvailable(context)
        return gson.toJson(
            mapOf(
                "ok" to false,
                "error" to when {
                    !rootMode -> "root_mode_disabled"
                    !rooted -> "root_unavailable"
                    else -> "root_access_denied"
                },
                "feature" to feature,
                "root_mode_enabled" to rootMode,
                "root_available" to rooted,
                "hint_for_ai" to when {
                    !rootMode ->
                        "Ask user to enable \"Root full debug\" in ZeroTermux Settings → External AI debug. Warn about brick/data loss risks."
                    !rooted ->
                        "Root mode is on but su failed. Ask user to grant ZeroTermux root in Magisk/SU and retry GET /api/root/status."
                    else -> "Root gate blocked unexpectedly."
                },
                "hint_for_user_en" to when {
                    !rootMode ->
                        "Enable「Root full debug」under External AI debug in ZeroTermux Settings. CRITICAL: AI may fully control the device including brick risk."
                    !rooted ->
                        "Root debug is enabled but su is unavailable. Grant ZeroTermux root in Magisk/SU manager."
                    else -> "Root API unavailable; check su access."
                }
            )
        )
    }
}
