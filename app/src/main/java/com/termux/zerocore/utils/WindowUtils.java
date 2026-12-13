package com.termux.zerocore.utils;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.WindowManager;

import com.gyf.immersionbar.ImmersionBar;
import com.termux.app.TermuxActivity;

public class WindowUtils {


    /**
     *
     * 设置状态栏
     */
    public static void setImmersionBar(Activity mActivity, float status2navigationBarAlpha) {
        ImmersionBar.with(mActivity)
            .transparentStatusBar()  //透明状态栏，不写默认透明色
            .transparentNavigationBar()  //透明导航栏，不写默认黑色(设置此方法，fullScreen()方法自动为true)
            .statusBarAlpha(status2navigationBarAlpha)  //状态栏透明度，不写默认0.0f
            .navigationBarAlpha(status2navigationBarAlpha)  //导航栏透明度，不写默认0.0F
            .transparentBar().init();
    }

    public static void setStatus2navigationBarAlpha(Activity mActivity, float status2navigationBarAlpha) {
        ImmersionBar.with(mActivity)
            .statusBarAlpha(status2navigationBarAlpha)  //状态栏透明度，不写默认0.0f
            .navigationBarAlpha(status2navigationBarAlpha)  //导航栏透明度，不写默认0.0F
            .transparentBar().init();
    }
}
