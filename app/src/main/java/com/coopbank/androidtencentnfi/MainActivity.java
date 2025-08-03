package com.coopbank.androidtencentnfi;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniApp;
import com.tencent.tmf.mini.api.bean.MiniCode;
import com.tencent.tmf.mini.api.bean.SearchOptions;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private CategoryAdapter categoryAdapter;
    private final List<CategoryMiniApps> categoriesList = new ArrayList<>();

    // Empty array will trigger "All Apps" logic
//    private final String[] categories = {
//            "Action", "Public Service", "Entertainment",
//            "Cross-border E-commerce", "Merchant self-operated", "Logistics Services"
//    };
        private final String[] categories = {
              };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryAdapter(this, categoriesList);
        categoryRecyclerView.setAdapter(categoryAdapter);

        loadAllCategories();
    }

    private void loadAllCategories() {
        categoriesList.clear();

        if (categories == null || categories.length == 0) {
            // No categories: fetch all apps under "All Apps"
            SearchOptions options = new SearchOptions("", "", "");  // Fetch all apps

            TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> runOnUiThread(() -> {
                List<MiniAppModel> miniApps = new ArrayList<>();
                if (code == MiniCode.CODE_OK && data != null) {
                    for (MiniApp app : data) {
                        miniApps.add(new MiniAppModel(
                                app.appId,
                                app.name != null ? app.name : "Unnamed",
                                app.iconUrl != null ? app.iconUrl : ""
                        ));
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Failed to load apps: " + msg, Toast.LENGTH_SHORT).show();
                }

                categoriesList.add(new CategoryMiniApps("All Apps", miniApps));
                categoryAdapter.notifyDataSetChanged();
            }));
        } else {
            // Categories exist: fetch by category
            fetchCategoryApps(0);
        }
    }

    private void fetchCategoryApps(int index) {
        if (index >= categories.length) {
            categoryAdapter.notifyDataSetChanged();
            return;
        }

        String category = categories[index];
        SearchOptions options = new SearchOptions("", category, "");

        TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> runOnUiThread(() -> {
            List<MiniAppModel> miniApps = new ArrayList<>();
            if (code == MiniCode.CODE_OK && data != null) {
                for (MiniApp app : data) {
                    miniApps.add(new MiniAppModel(
                            app.appId,
                            app.name != null ? app.name : "Unnamed",
                            app.iconUrl != null ? app.iconUrl : ""
                    ));
                }
            } else {
                Toast.makeText(MainActivity.this, "Failed to load " + category + ": " + msg, Toast.LENGTH_SHORT).show();
            }

            categoriesList.add(new CategoryMiniApps(
                    category.substring(0, 1).toUpperCase() + category.substring(1),
                    miniApps
            ));

            fetchCategoryApps(index + 1);
        }));
    }
}
