package com.termux.zerocore.workstation

import com.google.gson.Gson
import com.termux.zerocore.bean.ZTUserBean
import com.termux.zerocore.ftp.utils.UserSetManage

object ZtWorkstationSettingsHelper {

    private val gson = Gson()

    data class SettingItem(
        val key: String,
        val title: String,
        val type: String,
        val value: Any?,
        val group: String
    )

    data class SettingPage(val id: String, val title: String, val description: String)

    private data class BoolSetting(
        val key: String,
        val title: String,
        val getter: (ZTUserBean) -> Boolean,
        val setter: (ZTUserBean, Boolean) -> Unit,
        val group: String
    )

    private val booleanSettings = listOf(
        BoolSetting("isOpenDownloadFileServices", "ZT download server", { it.isOpenDownloadFileServices }, { b, v -> b.isOpenDownloadFileServices = v }, "ZeroTermux"),
        BoolSetting("inputMethodTriggerClose", "Sidebar closes automatically", { it.isInputMethodTriggerClose }, { b, v -> b.isInputMethodTriggerClose = v }, "ZeroTermux"),
        BoolSetting("isToolShow", "Disable toolbox display", { it.isToolShow }, { b, v -> b.isToolShow = v }, "ZeroTermux"),
        BoolSetting("forceUseNumpad", "Force numpad rules", { it.isForceUseNumpad }, { b, v -> b.isForceUseNumpad = v }, "ZeroTermux"),
        BoolSetting("isOutputLOG", "Output LOG to memory card", { it.isOutputLOG }, { b, v -> b.isOutputLOG = v }, "ZeroTermux"),
        BoolSetting("isResetVolume", "Restore volume +- keys", { it.isResetVolume }, { b, v -> b.isResetVolume = v }, "ZeroTermux"),
        BoolSetting("isCloseFoldMenu", "Disable folding feature", { it.isCloseFoldMenu }, { b, v -> b.isCloseFoldMenu = v }, "ZeroTermux"),
        BoolSetting("isEditorWordWrap", "Editor word wrap", { it.isEditorWordWrap }, { b, v -> b.isEditorWordWrap = v }, "ZeroTermux"),
        BoolSetting("isCreateFolderForSdcardAndroid", "Create files in Android/data", { it.isCreateFolderForSdcardAndroid }, { b, v -> b.isCreateFolderForSdcardAndroid = v }, "ZeroTermux"),
        BoolSetting("isJumpGuide", "Skip the guide page", { it.isJumpGuide }, { b, v -> b.isJumpGuide = v }, "ZeroTermux")
    )

    private val settingPages = listOf(
        SettingPage("termux", "Termux settings", "Core Termux preferences (open in the app)"),
        SettingPage("zt", "ZeroTermux settings", "Change ZeroTermux switches remotely from this page"),
        SettingPage("left_menu", "Left menu settings", "Menu layout and style (open in the app)"),
        SettingPage("install", "Installation manager", "Plugins and installed items (open in the app)"),
        SettingPage("save_path", "Storage path", "TermuxPlusZero storage path (open in the app)")
    )

    fun listPages(): String = gson.toJson(mapOf("pages" to settingPages))

    fun listSettings(): String {
        val bean = UserSetManage.get().getZTUserBean()
        val items = booleanSettings.map {
            SettingItem(it.key, it.title, "boolean", it.getter(bean), it.group)
        }
        return gson.toJson(mapOf("settings" to items))
    }

    fun updateSetting(key: String, value: String): String {
        val bean = UserSetManage.get().getZTUserBean()
        val setting = booleanSettings.find { it.key == key }
            ?: return gson.toJson(mapOf("ok" to false, "error" to "unknown key"))
        val boolValue = value.equals("true", ignoreCase = true) || value == "1"
        setting.setter(bean, boolValue)
        UserSetManage.get().setZTUserBean(bean)
        return gson.toJson(mapOf("ok" to true))
    }
}
