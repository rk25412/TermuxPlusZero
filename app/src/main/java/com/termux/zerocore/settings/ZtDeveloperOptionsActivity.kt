package com.termux.zerocore.settings

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import androidx.cardview.widget.CardView
import com.example.xh_lib.utils.UUtils
import com.termux.R
import com.termux.zerocore.crashhistory.ZtCrashHistoryActivity
import com.termux.zerocore.ftp.utils.UserSetManage
import com.termux.zerocore.utils.FileHttpUtils.Companion.get
import com.termux.zerocore.workstation.ZtWorkstationSettingsActivity
import com.zp.z_file.util.LogUtils

class ZtDeveloperOptionsActivity : BaseTitleActivity() {

    private val ztDownloadServicesSwitch by lazy { findViewById<SwitchCompat>(R.id.zt_download_services_switch) }
    private val ztDownloadServicesLl by lazy { findViewById<LinearLayout>(R.id.zt_download_services_ll) }

    private val ztWorkstationLl by lazy { findViewById<CardView>(R.id.zt_workstation_cv) }
    private val ztWorkstationStatus by lazy { findViewById<TextView>(R.id.zt_workstation_status) }

    private val logOutputSwitch by lazy { findViewById<SwitchCompat>(R.id.log_output_switch) }
    private val logOutputLl by lazy { findViewById<LinearLayout>(R.id.log_output_ll) }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_zt_developer_options)
        setBaseTitle(UUtils.getString(R.string.zt_developer_options_title))
        initView()
        initStatus()
    }

    private fun initView() {
        ztDownloadServicesLl.setOnClickListener {
            ztDownloadServicesSwitch.isChecked = !ztDownloadServicesSwitch.isChecked
        }
        ztDownloadServicesSwitch.setOnCheckedChangeListener { _, isChecked ->
            val ztUserBean = UserSetManage.get().getZTUserBean()
            ztUserBean.isOpenDownloadFileServices = isChecked
            Thread {
                if (isChecked) {
                    if (!get().isServicesRun()) {
                        get().bootHttp()
                    }
                } else {
                    get().stopServer()
                }
            }.start()
            UserSetManage.get().setZTUserBean(ztUserBean)
        }

        ztWorkstationLl.setOnClickListener {
            startActivity(Intent(this, ZtWorkstationSettingsActivity::class.java))
        }

        logOutputLl.setOnClickListener {
            logOutputSwitch.isChecked = !logOutputSwitch.isChecked
        }
        logOutputSwitch.setOnCheckedChangeListener { _, isChecked ->
            val ztUserBean = UserSetManage.get().getZTUserBean()
            ztUserBean.isOutputLOG = isChecked
            LogUtils.isShow = isChecked
            UserSetManage.get().setZTUserBean(ztUserBean)
        }

        findViewById<CardView>(R.id.crash_history_settings_card).setOnClickListener {
            startActivity(Intent(this, ZtCrashHistoryActivity::class.java))
        }

    }

    override fun onResume() {
        super.onResume()
        refreshWorkstationStatus()
    }

    private fun refreshWorkstationStatus() {
        val enabled = UserSetManage.get().getZTUserBean().isZtWorkstationEnabled
        ztWorkstationStatus.text = if (enabled) {
            UUtils.getString(R.string.zt_workstation_status_on)
        } else {
            UUtils.getString(R.string.zt_workstation_status_off)
        }
    }

    private fun initStatus() {
        val ztUserBean = UserSetManage.get().getZTUserBean()
        ztDownloadServicesSwitch.isChecked = ztUserBean.isOpenDownloadFileServices
        refreshWorkstationStatus()
        logOutputSwitch.isChecked = ztUserBean.isOutputLOG
    }
}
