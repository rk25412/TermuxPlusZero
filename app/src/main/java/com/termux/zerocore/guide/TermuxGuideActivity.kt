package com.termux.zerocore.guide

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.cardview.widget.CardView
import com.example.xh_lib.utils.LogUtils
import com.example.xh_lib.utils.UUtils
import com.hjq.permissions.OnPermissionCallback
import com.hjq.permissions.Permission
import com.hjq.permissions.XXPermissions
import com.termux.R
import com.termux.app.TermuxActivity
import com.termux.zerocore.ftp.utils.UserSetManage
import com.termux.zerocore.settings.BaseTitleActivity
import com.termux.zerocore.utils.FileIOUtils
import com.termux.zerocore.utils.XinhaoStoragePath
import com.termux.zerocore.utils.FileIOUtils.HTML_PATH
import com.termux.zerocore.utils.FileIOUtils.XINHAO_PATH
import com.termux.zerocore.utils.FileIOUtils.getHomePath
import java.io.File

/**
 * Launcher entry. Normally goes straight to [TermuxActivity]; the first launch also applies the
 * default preferences and creates the storage folders. Opened with [GUIDE_EXTRA_JUMP_OTHER] it
 * shows the storage folder screen instead (used by settings).
 */
class TermuxGuideActivity: BaseTitleActivity() {
    companion object {
        public val TAG = TermuxGuideActivity::class.simpleName
        public const val GUIDE_EXTRA_JUMP_OTHER = "zt_guide_jump"
    }
    private var mIsFoldAndroid = false
    private var mPreviousCardView: CardView? = null
    private var mPreviousTextView: TextView? = null

    private var mNextCardView: CardView? = null
    private var mNextTextView: TextView? = null

    // 创建文件夹
    private var mCreateFolderSdcard: CardView? = null
    private var mCreateFolderSdcardAndroid: CardView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val isFirstRun = !UserSetManage.get().getZTUserBean().isJumpGuide
        android.util.Log.i(
            "ZT_NAV",
            "TermuxGuideActivity onCreate jumpOther=${getGuideJumpOther()} isFirstRun=$isFirstRun"
        )
        if (!getGuideJumpOther()) {
            setContentView(R.layout.termux_loading)
            if (isFirstRun) {
                applyFirstRunDefaults()
            } else {
                createMissingFolders()
                openTermux()
            }
            return
        }
        //创建文件夹
        setContentView(R.layout.activity_zt_guide_main_create_folder)
        setBaseTitle(UUtils.getString(R.string.guide_zerotermux_create_folder))
        mPreviousCardView = findViewById<CardView>(R.id.previous)
        mPreviousTextView = findViewById<TextView>(R.id.previous_tv)

        mNextCardView = findViewById<CardView>(R.id.next)
        mNextTextView = findViewById<TextView>(R.id.next_tv)

        mCreateFolderSdcard = findViewById(R.id.sdcard)
        mCreateFolderSdcardAndroid = findViewById(R.id.sdcard_android)
        setButtonClickListener()
    }

    /** ZeroTermux usage habits and internal storage folders, without asking. */
    private fun applyFirstRunDefaults() {
        val ztUserBean = UserSetManage.get().getZTUserBean()
        ztUserBean.isToolShow = false
        ztUserBean.isResetVolume = false
        UserSetManage.get().setZTUserBean(ztUserBean)
        saveFolderChoice(false)
    }

    /** Creates the storage folders if they are gone, without asking for permission. */
    private fun createMissingFolders() {
        if (XinhaoStoragePath.isAndroidDataMode()) {
            XinhaoStoragePath.createAndroidDataModeFolders(applicationContext)
        } else if (XXPermissions.isGranted(this, Permission.WRITE_EXTERNAL_STORAGE) && !isXinhaoFold()) {
            createXinhaoFolders()
        }
    }

    private fun openTermux() {
        startActivity(Intent(this@TermuxGuideActivity, TermuxActivity::class.java))
        finish()
    }

    private fun setButtonClickListener() {
        switchPath(UserSetManage.get().getZTUserBean().isCreateFolderForSdcardAndroid)
        mCreateFolderSdcard?.setOnClickListener { switchPath(false) }
        mCreateFolderSdcardAndroid?.setOnClickListener { switchPath(true) }
        mPreviousTextView?.text = UUtils.getString(R.string.取消)
        mNextTextView?.text = UUtils.getString(R.string.editor_symbol_customize_save)
        mPreviousCardView?.setOnClickListener { finish() }
        mNextCardView?.setOnClickListener { saveFolderChoice(mIsFoldAndroid) }
    }

    private fun saveFolderChoice(isAndroidData: Boolean) {
        val ztUserBean = UserSetManage.get().getZTUserBean()
        ztUserBean.isCreateFolderForSdcardAndroid = isAndroidData
        UserSetManage.get().setZTUserBean(ztUserBean)
        val deleteXinhaoFile = File(getHomePath(UUtils.getContext()), XINHAO_PATH)
        val deleteHtmlFile = File(getHomePath(UUtils.getContext()), HTML_PATH)
        LogUtils.i(TAG, "saveFolderChoice delete ${deleteXinhaoFile.absolutePath}: ${deleteXinhaoFile.delete()}")
        LogUtils.i(TAG, "saveFolderChoice delete ${deleteHtmlFile.absolutePath}: ${deleteHtmlFile.delete()}")
        FileIOUtils.createWebConfig()
        if (isAndroidData) {
            createSdcardAndroidFiles()
        } else {
            createSdcardFiles()
        }
    }

    private fun switchPath(isCreateFolderForSdcardAndroid: Boolean) {
        mCreateFolderSdcard?.setCardBackgroundColor(getColor(R.color.color_55000000))
        mCreateFolderSdcardAndroid?.setCardBackgroundColor(getColor(R.color.color_55000000))
        mIsFoldAndroid = isCreateFolderForSdcardAndroid
        if (isCreateFolderForSdcardAndroid) {
            mCreateFolderSdcardAndroid?.setCardBackgroundColor(getColor(R.color.color_5548baf3))
        } else {
            mCreateFolderSdcard?.setCardBackgroundColor(getColor(R.color.color_5548baf3))
        }
    }

    private fun getGuideJumpOther(): Boolean {
        if (intent == null) {
            return false
        }
        return intent.getBooleanExtra(GUIDE_EXTRA_JUMP_OTHER, false)
    }
    // 创建 Android/data/com.termux/files/TermuxPlusZero 目录
    private fun createSdcardAndroidFiles() {
        if (XinhaoStoragePath.createAndroidDataModeFolders(applicationContext)) {
            UUtils.showMsg(UUtils.getString(R.string.guide_zerotermux_create_toast_ok))
        } else {
            UUtils.showMsg(UUtils.getString(R.string.guide_zerotermux_create_toast_no))
        }
        foldJumpActivity()
    }

    private fun foldJumpActivity() {
        if (getGuideJumpOther()) {
            finish()
        } else {
            val ztUserBean = UserSetManage.get().getZTUserBean()
            ztUserBean.isJumpGuide = true
            UserSetManage.get().setZTUserBean(ztUserBean)
            openTermux()
        }
    }
    // 创建 Sdcard 目录
    private fun createSdcardFiles() {
        if (!isXinhaoFold()) {
            XXPermissions.with(this@TermuxGuideActivity)
                .permission(Permission.WRITE_EXTERNAL_STORAGE)
                .permission(Permission.READ_EXTERNAL_STORAGE)
                .request(object : OnPermissionCallback {
                    override fun onGranted(permissions: MutableList<String?>?, all: Boolean) {
                        if (all) {
                            createXinhaoFolders()
                            UUtils.showMsg(UUtils.getString(R.string.guide_zerotermux_create_toast_ok))
                        } else {
                            UUtils.showMsg(UUtils.getString(R.string.guide_zerotermux_create_toast_no))
                        }
                        foldJumpActivity()
                    }

                    override fun onDenied(permissions: MutableList<String?>?, never: Boolean) {
                        val msg = UUtils.getString(R.string.guide_zerotermux_create_toast_no)
                        if (never && getGuideJumpOther()) {
                            UUtils.showMsg(msg)
                            XXPermissions.startPermissionActivity(
                                this@TermuxGuideActivity,
                                permissions
                            )
                        } else {
                            UUtils.showMsg(msg)
                        }
                        foldJumpActivity()
                    }
                })
        } else {
            UUtils.showMsg(UUtils.getString(R.string.guide_zerotermux_create_toast_ok))
            foldJumpActivity()
        }
    }

    private fun createXinhaoFolders() {
        XinhaoStoragePath.createSdcardModeFolders(applicationContext)
    }

    private fun isXinhaoFold(): Boolean {
        return XinhaoStoragePath.getSdcardModeFolders(applicationContext).all { it.exists() }
    }
}
