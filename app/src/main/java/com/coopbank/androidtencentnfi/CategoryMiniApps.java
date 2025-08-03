package com.coopbank.androidtencentnfi;

import java.util.List;

public class CategoryMiniApps {
    public String categoryName;
    public List<MiniAppModel> miniApps;

    public CategoryMiniApps(String categoryName, List<MiniAppModel> miniApps) {
        this.categoryName = categoryName;
        this.miniApps = miniApps;
    }
}
