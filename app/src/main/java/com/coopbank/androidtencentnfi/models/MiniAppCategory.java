package com.coopbank.androidtencentnfi.models;

import java.util.List;

public class MiniAppCategory {
    private String categoryName;
    private List<MiniApp> miniApps;

    public MiniAppCategory(String categoryName, List<MiniApp> miniApps) {
        this.categoryName = categoryName;
        this.miniApps = miniApps;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public List<MiniApp> getMiniApps() {
        return miniApps;
    }
}
