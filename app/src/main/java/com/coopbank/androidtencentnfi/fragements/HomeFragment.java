package com.coopbank.androidtencentnfi.fragements;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.adapters.MiniAppCategoryAdapter;
import com.coopbank.androidtencentnfi.models.MiniApp;
import com.coopbank.androidtencentnfi.models.MiniAppCategory;
import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniCode;
import com.tencent.tmf.mini.api.bean.SearchOptions;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";

    private MiniAppCategoryAdapter categoryAdapter;
    private final List<MiniAppCategory> categoriesList = new ArrayList<>();

    // Cache fields
    private long lastFetchTime = 0L;
    private static final long CACHE_DURATION_MS = 10_000; // 10 seconds cache
    private List<MiniAppCategory> cachedCategories = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.categoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        categoryAdapter = new MiniAppCategoryAdapter(requireContext(), categoriesList);
        recyclerView.setAdapter(categoryAdapter);

        loadAllCategories();

        // 👁️ Balance toggle UI setup
        View accountCardView = view.findViewById(R.id.account_card);
        TextView balanceAmount = accountCardView.findViewById(R.id.balanceAmount);
        TextView currencyLabel = accountCardView.findViewById(R.id.currencyLabel);
        ImageView toggleVisibility = accountCardView.findViewById(R.id.toggleVisibility);

        balanceAmount.setText("••••••");
        currencyLabel.setText("");
        toggleVisibility.setImageResource(R.drawable.icon_eye_show);

        final boolean[] isVisible = {false};
        toggleVisibility.setOnClickListener(v -> {
            if (isVisible[0]) {
                balanceAmount.setText("••••••");
                currencyLabel.setText("");
                toggleVisibility.setImageResource(R.drawable.icon_eye_show);
            } else {
                balanceAmount.setText("12,345.67"); // Replace with real balance dynamically
                currencyLabel.setText("ETB");
                toggleVisibility.setImageResource(R.drawable.icon_eye_hide);
            }
            isVisible[0] = !isVisible[0];
        });

        return view;
    }

    private void loadAllCategories() {
        long now = System.currentTimeMillis();

        if (now - lastFetchTime < CACHE_DURATION_MS && !cachedCategories.isEmpty()) {
            // Use cached data
            updateCategoriesList(cachedCategories);
            Log.d(TAG, "Loaded categories from cache");
            return;
        }

        // Fetch fresh data and update cache
        TmfMiniSDK.getRecentList(recentList -> requireActivity().runOnUiThread(() -> {
            List<MiniApp> recentApps = new ArrayList<>();
            for (com.tencent.tmf.mini.api.bean.MiniApp app : recentList) {
                recentApps.add(new MiniApp(app.appId, app.name, app.iconUrl, app.appCategory));
            }

            // Keep top 6 recent apps
            if (recentApps.size() > 6) {
                recentApps = recentApps.subList(0, 6);
            }

            List<MiniAppCategory> newCategories = new ArrayList<>();

            if (!recentApps.isEmpty()) {
                newCategories.add(new MiniAppCategory("Recent Apps", recentApps));
            }

            SearchOptions options = new SearchOptions("", "", "");
            TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> requireActivity().runOnUiThread(() -> {
                List<MiniApp> miniApps = new ArrayList<>();
                if (code == MiniCode.CODE_OK && data != null) {
                    for (com.tencent.tmf.mini.api.bean.MiniApp app : data) {
                        miniApps.add(new MiniApp(app.appId, app.name, app.iconUrl, app.appCategory));
                    }
                }

                Log.d(TAG, "Fetched " + miniApps.size() + " apps");
                List<MiniAppCategory> groupedCategories = groupAppsByCustomCategories(miniApps, newCategories);
                cachedCategories = groupedCategories;
                lastFetchTime = System.currentTimeMillis();

                updateCategoriesList(groupedCategories);
            }));
        }));
    }

    private List<MiniAppCategory> groupAppsByCustomCategories(List<MiniApp> allApps, List<MiniAppCategory> baseCategories) {
        Map<String, List<String>> customCategoryMapping = new HashMap<>();
        customCategoryMapping.put("Payments", List.of("Finance"));
        customCategoryMapping.put("Games", List.of("action", "adventure"));
        customCategoryMapping.put("Transportation", List.of("airline", "bus", "ride"));
        customCategoryMapping.put("Ecommerce", List.of("ecommerce"));
        customCategoryMapping.put("Others", new ArrayList<>());

        Map<String, List<MiniApp>> groupedApps = new HashMap<>();
        for (String cat : customCategoryMapping.keySet()) {
            groupedApps.put(cat, new ArrayList<>());
        }

        // Gather recent apps so we avoid duplicates
        List<MiniApp> recentApps = new ArrayList<>();
        for (MiniAppCategory cat : baseCategories) {
            if ("Recent Apps".equals(cat.getCategoryName())) {
                recentApps.addAll(cat.getMiniApps());
                break;
            }
        }

        for (MiniApp app : allApps) {
            if (recentApps.contains(app)) continue;

            boolean matched = false;
            String appCategory = app.getAppCategory() != null ? app.getAppCategory().toLowerCase() : "";

            for (Map.Entry<String, List<String>> entry : customCategoryMapping.entrySet()) {
                String customCat = entry.getKey();
                List<String> backendCats = entry.getValue();

                for (String backendCat : backendCats) {
                    if (appCategory.contains(backendCat.toLowerCase())) {
                        groupedApps.get(customCat).add(app);
                        matched = true;
                        break;
                    }
                }
                if (matched) break;
            }

            if (!matched) {
                groupedApps.get("Others").add(app);
            }
        }

        // Build final list, preserving recent apps at top if present
        List<MiniAppCategory> categories = new ArrayList<>(baseCategories);

        for (String categoryName : List.of("Payments", "Games", "Transportation", "Ecommerce", "Others")) {
            List<MiniApp> apps = groupedApps.get(categoryName);
            if (apps != null && !apps.isEmpty()) {
                categories.add(new MiniAppCategory(categoryName, apps));
            }
        }
        return categories;
    }

    private void updateCategoriesList(List<MiniAppCategory> newCategories) {
        categoriesList.clear();
        categoriesList.addAll(newCategories);
        categoryAdapter.notifyDataSetChanged();
    }
}
