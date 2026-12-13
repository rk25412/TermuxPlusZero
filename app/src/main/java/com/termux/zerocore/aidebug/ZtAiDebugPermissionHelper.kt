package com.termux.zerocore.aidebug

import android.content.Context
import com.google.gson.Gson
import com.hjq.permissions.Permission
import com.hjq.permissions.XXPermissions

object ZtAiDebugPermissionHelper {

    private val gson = Gson()

    data class FeaturePermission(
        val feature: String,
        val permissions: List<String>,
        val labelEn: String,
        val settingsPath: String
    )

    val FEATURES: List<FeaturePermission> = listOf(
        FeaturePermission(
            "camera",
            listOf(Permission.CAMERA),
            "Camera",
            "System Settings → Apps → ZeroTermux → Permissions → Camera"
        ),
        FeaturePermission(
            "sms",
            listOf(Permission.READ_SMS),
            "SMS read",
            "System Settings → Apps → ZeroTermux → Permissions → SMS"
        ),
        FeaturePermission(
            "contacts",
            listOf(Permission.READ_CONTACTS),
            "Contacts",
            "System Settings → Apps → ZeroTermux → Permissions → Contacts"
        ),
        FeaturePermission(
            "phone",
            listOf(Permission.READ_PHONE_STATE),
            "Phone state",
            "System Settings → Apps → ZeroTermux → Permissions → Phone"
        ),
        FeaturePermission(
            "storage",
            listOf(Permission.READ_EXTERNAL_STORAGE, Permission.WRITE_EXTERNAL_STORAGE),
            "Storage",
            "System Settings → Apps → ZeroTermux → Permissions → Storage"
        )
    )

    fun allPermissions(): Array<String> {
        val list = linkedSetOf<String>()
        FEATURES.forEach { list.addAll(it.permissions) }
        return list.toTypedArray()
    }

    fun isGranted(context: Context, permission: String): Boolean {
        return XXPermissions.isGranted(context, permission)
    }

    fun isFeatureGranted(context: Context, feature: String): Boolean {
        val spec = FEATURES.find { it.feature == feature } ?: return true
        return spec.permissions.all { isGranted(context, it) }
    }

    fun statusJson(context: Context): String {
        val items = FEATURES.map { spec ->
            val granted = spec.permissions.all { isGranted(context, it) }
            mapOf(
                "feature" to spec.feature,
                "granted" to granted,
                "permissions" to spec.permissions.map { perm ->
                    mapOf(
                        "name" to perm,
                        "granted" to isGranted(context, perm)
                    )
                },
                "label_en" to spec.labelEn,
                "settings_hint_en" to spec.settingsPath
            )
        }
        val missing = items.filter { !(it["granted"] as Boolean) }
        val aiReminder = if (missing.isEmpty()) {
            "All optional permissions granted."
        } else {
            "Some permissions denied. Tell the user (in their language) to grant: " +
                missing.joinToString("; ") {
                    "${it["label_en"]} — ${it["settings_hint_en"]}"
                }
        }
        return gson.toJson(
            mapOf(
                "ok" to true,
                "all_granted" to missing.isEmpty(),
                "features" to items,
                "missing_features" to missing.map { it["feature"] },
                "hint_for_ai" to aiReminder
            )
        )
    }

    fun denyJson(context: Context, feature: String): String {
        val spec = FEATURES.find { it.feature == feature }
            ?: return gson.toJson(mapOf("ok" to false, "error" to "unknown feature"))
        val missingPerms = spec.permissions.filterNot { isGranted(context, it) }
        return gson.toJson(
            mapOf(
                "ok" to false,
                "feature" to feature,
                "permission_required" to missingPerms,
                "label_en" to spec.labelEn,
                "hint_for_user_en" to "Grant ZeroTermux permission: ${spec.labelEn} (${spec.settingsPath}).",
                "hint_for_ai" to "Permission denied for $feature. Ask the user to open Android Settings → Apps → ZeroTermux → Permissions and enable ${spec.labelEn}. Then retry GET /api/permissions."
            )
        )
    }
}
