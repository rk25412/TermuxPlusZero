package com.termux.zerocore.beautify

import com.example.xh_lib.utils.SaveData

/** Saved terminal font and background colors, as set by the beautify dialog. */
object ZtBeautifyColorHelper {

    const val KEY_FONT_COLOR = "font_color"
    const val KEY_FONT_COLOR_PROGRESS = "font_color_progress"
    const val KEY_BACK_COLOR = "back_color"
    const val KEY_BACK_COLOR_PROGRESS = "back_color_progress"

    fun readFontColorProgress(): Int? = readProgress(KEY_FONT_COLOR_PROGRESS)

    fun readBackColorProgress(): Int? = readProgress(KEY_BACK_COLOR_PROGRESS)

    /** UI：ColorSeekBar 拖动时写入。 */
    fun saveFontColorFromUi(color: Int, progress: Int) {
        persistColorPair(KEY_FONT_COLOR, KEY_FONT_COLOR_PROGRESS, color, progress)
    }

    fun saveBackColorFromUi(color: Int, progress: Int) {
        persistColorPair(KEY_BACK_COLOR, KEY_BACK_COLOR_PROGRESS, color, progress)
        ZtBeautifyUiEffects.reloadColors()
    }

    private fun persistColorPair(colorKey: String, progressKey: String, color: Int, progress: Int) {
        SaveData.saveStringOther(colorKey, color.toString())
        SaveData.saveStringOther(progressKey, progress.toString())
    }

    private fun readProgress(key: String): Int? {
        val raw = SaveData.getStringOther(key) ?: return null
        if (raw.isEmpty() || raw == "def") return null
        return raw.toIntOrNull()
    }

}
