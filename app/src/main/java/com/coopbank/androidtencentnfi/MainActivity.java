package com.coopbank.androidtencentnfi;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // support Toolbar
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniApp;
import com.tencent.tmf.mini.api.bean.MiniCode;
import com.tencent.tmf.mini.api.bean.SearchOptions;
import android.view.View;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
public class MainActivity extends AppCompatActivity {

    private RecyclerView categoryRecyclerView;
    private CategoryAdapter categoryAdapter;
    private final List<CategoryMiniApps> categoriesList = new ArrayList<>();

    private final String[] categories = {"Public Service", "Tourism"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Toolbar and other UI setup as you have already

        categoryRecyclerView = findViewById(R.id.categoryRecyclerView);
        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        categoryAdapter = new CategoryAdapter(this, categoriesList);
        categoryRecyclerView.setAdapter(categoryAdapter);

        loadAllCategories();
    }

    private void loadAllCategories() {
        categoriesList.clear();
        fetchCategoryApps(0);
    }

    private void fetchCategoryApps(int index) {
        if (index >= categories.length) {
            categoryAdapter.notifyDataSetChanged();
            return;
        }

        String category = categories[index];
        SearchOptions options = new SearchOptions("", category,"");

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
                    category.substring(0,1).toUpperCase() + category.substring(1), // Capitalize
                    miniApps
            ));
            fetchCategoryApps(index + 1);
        }));
    }
}
