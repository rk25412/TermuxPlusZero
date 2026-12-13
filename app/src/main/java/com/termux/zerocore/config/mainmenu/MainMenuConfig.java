package com.termux.zerocore.config.mainmenu;

import android.content.Context;

import com.termux.R;
import com.termux.zerocore.config.BaseConfig;
import com.termux.zerocore.config.mainmenu.config.BackupRestoreClickConfig;
import com.termux.zerocore.config.mainmenu.config.ChangStartMsgClickConfig;
import com.termux.zerocore.config.mainmenu.config.CommandDefinitionCLickConfig;
import com.termux.zerocore.config.mainmenu.config.ContainerSwitchClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreateCProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreateJavaProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreateNpmProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreatePhpProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreatePythonProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.CreateVscodeClickConfig;
import com.termux.zerocore.config.mainmenu.config.OpenProjectClickConfig;
import com.termux.zerocore.config.mainmenu.config.DownLoadClickConfig;
import com.termux.zerocore.config.mainmenu.config.FtpDataClickConfig;
import com.termux.zerocore.config.mainmenu.config.MainMenuClickConfig;
import com.termux.zerocore.config.mainmenu.config.PublicWarehouseClickConfig;
import com.termux.zerocore.config.mainmenu.config.ScheduledTaskClickConfig;
import com.termux.zerocore.config.mainmenu.config.VNCClickConfig;
import com.termux.zerocore.config.mainmenu.config.ZTCommandKeyClickConfig;
import com.termux.zerocore.config.mainmenu.config.ZeroFunctionClickConfig;
import com.termux.zerocore.config.mainmenu.data.MainMenuCategoryData;

import java.util.ArrayList;

public class MainMenuConfig implements BaseConfig {
    public static final int CODE_COMMON_FUNCTIONS = 0;
    public static final int CODE_ONLINE_FEATURES = 3;
    public static final int CODE_ZT_FEATURES = 4;
    public static final int CODE_ZT_CONFIG = 7;
    public static final int CODE_CREATE_PROJECT = 8;

    /** Builds the left menu. Each call returns new items, since the adapter releases its items when it is closed. */
    public static ArrayList<MainMenuCategoryData> createMenu(Context context) {
        ArrayList<MainMenuCategoryData> menu = new ArrayList<>();
        // 常用功能
        ArrayList<MainMenuClickConfig> commonClicks = new ArrayList<>();
        commonClicks.add(new ContainerSwitchClickConfig());
        commonClicks.add(new BackupRestoreClickConfig());
        menu.add(new MainMenuCategoryData(context.getString(R.string.common_functions), CODE_COMMON_FUNCTIONS, commonClicks));

        // 创建项目
        ArrayList<MainMenuClickConfig> createProjectClicks = new ArrayList<>();
        createProjectClicks.add(new CreateCProjectClickConfig());
        createProjectClicks.add(new CreateJavaProjectClickConfig());
        createProjectClicks.add(new CreatePythonProjectClickConfig());
        createProjectClicks.add(new CreatePhpProjectClickConfig());
        createProjectClicks.add(new CreateNpmProjectClickConfig());
        createProjectClicks.add(new CreateVscodeClickConfig());
        createProjectClicks.add(new OpenProjectClickConfig());
        menu.add(new MainMenuCategoryData(context.getString(R.string.menu_create_project), CODE_CREATE_PROJECT, createProjectClicks));

        // 线上功能
        ArrayList<MainMenuClickConfig> onlineClicks = new ArrayList<>();
        onlineClicks.add(new DownLoadClickConfig());
        onlineClicks.add(new PublicWarehouseClickConfig());
        menu.add(new MainMenuCategoryData(context.getString(R.string.online_features), CODE_ONLINE_FEATURES, onlineClicks));

        // 配置文件
        ArrayList<MainMenuClickConfig> configClicks = new ArrayList<>();
        configClicks.add(new ZTCommandKeyClickConfig());
        configClicks.add(new ChangStartMsgClickConfig());
        configClicks.add(new CommandDefinitionCLickConfig());
        menu.add(new MainMenuCategoryData(context.getString(R.string.zt_menu_title_config), CODE_ZT_CONFIG, configClicks));

        // ZT功能
        ArrayList<MainMenuClickConfig> ztFeaturesClicks = new ArrayList<>();
        ztFeaturesClicks.add(new FtpDataClickConfig());
        // ztFeaturesClicks.add(new ZeroFunctionClickConfig());
        ztFeaturesClicks.add(new VNCClickConfig());
        ztFeaturesClicks.add(new ScheduledTaskClickConfig());
        // ztFeaturesClicks.add(new ExperimentClickConfig());
        menu.add(new MainMenuCategoryData(context.getString(R.string.zt_features), CODE_ZT_FEATURES, ztFeaturesClicks));
        return menu;
    }
}
