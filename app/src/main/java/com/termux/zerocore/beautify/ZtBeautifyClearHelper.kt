package com.termux.zerocore.beautify

import android.graphics.Color
import com.example.xh_lib.utils.UUtils
import com.termux.shared.termux.extrakeys.ExtraKeysView
import com.termux.view.TerminalRenderer
import com.termux.zerocore.config.ztcommand.navigation.ZtForegroundActivityHolder
import com.termux.zerocore.utils.FileIOUtils

/** Clears saved beautify settings and background files, then resets the terminal UI. */
object ZtBeautifyClearHelper {

    fun clearAndApplyUi() {
        FileIOUtils.clearStyle()
        UUtils.getHandler().post { applyUiReset() }
    }

    private fun applyUiReset() {
        val activity = ZtForegroundActivityHolder.getTermuxActivity()
        if (activity != null) {
            activity.clearBeautifyStyle()
            return
        }
        TerminalRenderer.COLOR_TEXT = Color.WHITE
        TerminalRenderer.TEXT_SHADOW_PROGRESS = 0
        ExtraKeysView.DEFAULT_BUTTON_TEXT_COLOR = Color.WHITE
        ZtBeautifyUiEffects.reloadColors()
    }
}
