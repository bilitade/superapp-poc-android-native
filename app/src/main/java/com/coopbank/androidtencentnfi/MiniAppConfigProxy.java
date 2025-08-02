package com.coopbank.androidtencentnfi;

import android.app.Application;
import android.util.Log;


import com.tencent.tmf.mini.api.bean.MiniInitConfig;
import com.tencent.tmf.mini.api.proxy.MiniConfigProxy;
import com.tencent.tmfmini.sdk.annotation.ProxyService;

@ProxyService(proxy = MiniConfigProxy.class)
public class MiniAppConfigProxy extends MiniConfigProxy {

    private static final String TAG = "MiniAppConfigProxy";

    @Override
    public Application getApp() {
        Log.d(TAG, "getApp(): Returning application instance");
        return MyApplication.getInstance();
    }

    @Override
    public MiniInitConfig buildConfig() {
        Log.d(TAG, "buildConfig(): Creating MiniInitConfig");

        MiniInitConfig.Builder builder = new MiniInitConfig.Builder();
        MiniInitConfig config = builder
                .configAssetName("tcsas-android-configurations.json")
                .autoRequestPermission(true)
                .debug(true)
                .build();

        Log.d(TAG, "MiniInitConfig built: " + config);
        return config;
    }
}