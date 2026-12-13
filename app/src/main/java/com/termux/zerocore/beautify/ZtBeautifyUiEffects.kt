package com.termux.zerocore.beautify

import android.content.Intent
import android.view.View
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.example.xh_lib.utils.UUtils
import com.termux.app.TermuxActivity
import com.termux.zerocore.config.mainmenu.config.SnowflakeClickConfig
import com.termux.zerocore.config.ztcommand.ZTSocketService
import com.termux.zerocore.config.ztcommand.navigation.ZtForegroundActivityHolder
import com.termux.zerocore.ftp.utils.UserSetManage

/** Applies saved beautify settings to the terminal UI. */
object ZtBeautifyUiEffects {

    /** LocalBroadcast -> TermuxActivity.messageReceiver -> initColorConfig() */
    const val RELOAD_BEAUTIFY_MESSAGE = "reload_beautify"

    fun reloadColors() {
        UUtils.getHandler().post {
            val activity = ZtForegroundActivityHolder.get()
            if (activity is TermuxActivity) {
                activity.initColorConfig()
                activity.getTerminalView()?.invalidate()
            }
            val intent = Intent(ZTSocketService.ZT_COMMAND_ACTIVITY_ACTION)
            intent.putExtra("message", RELOAD_BEAUTIFY_MESSAGE)
            LocalBroadcastManager.getInstance(UUtils.getContext()).sendBroadcast(intent)
        }
    }

    @JvmStatic
    fun syncBeautifyUiFromBean(activity: TermuxActivity) {
        val bean = UserSetManage.get().getZTUserBean()
        if (bean.isRainShow && bean.isSnowflakeShow) {
            bean.isSnowflakeShow = false
            UserSetManage.get().setZTUserBean(bean)
        }
        if (bean.isRainShow) {
            activity.xue_fragment?.removeAllViews()
            setFireworkVisible(activity, true)
        } else {
            setFireworkVisible(activity, false)
            if (bean.isSnowflakeShow) {
                SnowflakeClickConfig().initViewStatus(activity)
            } else {
                activity.xue_fragment?.removeAllViews()
            }
        }
    }

    private fun setFireworkVisible(activity: TermuxActivity, visible: Boolean) {
        val firework = activity.firework_view ?: return
        if (visible) {
            firework.visibility = View.VISIBLE
            firework.onResume()
        } else {
            firework.onPause()
            firework.visibility = View.GONE
        }
    }
}
