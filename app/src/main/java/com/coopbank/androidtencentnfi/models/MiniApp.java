package com.coopbank.androidtencentnfi.models;

public class MiniApp {
    public String appId;
    public String name;
    public String iconUrl;
    private String appCategory;  // add this

    public MiniApp(String appId, String name, String iconUrl, String appCategory) {
        this.appId = appId;
        this.name = name;
        this.iconUrl = iconUrl;
        this.appCategory = appCategory;
    }

    public String getAppCategory() {
        return appCategory;
    }
}
