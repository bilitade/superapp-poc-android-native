package com.coopbank.androidtencentnfi.fragments.Dashboard;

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

    // Cache fields: increased cache duration for better UX, avoid frequent fetching on theme change etc.
    private long lastFetchTime = 0L;
    private static final long CACHE_DURATION_MS = 5 * 60 * 1000; // 5 minutes cache
    private List<MiniAppCategory> cachedCategories = new ArrayList<>();

    private boolean isFetching = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        RecyclerView recyclerView = view.findViewById(R.id.categoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));

        if (categoryAdapter == null) {
            categoryAdapter = new MiniAppCategoryAdapter(requireContext(), categoriesList);
        }
        recyclerView.setAdapter(categoryAdapter);

        setupBalanceToggle(view);

        // Load categories with cache check & prevent multiple concurrent fetches
        loadAllCategories();

        return view;
    }

    private void setupBalanceToggle(View view) {
        View accountCardView = view.findViewById(R.id.account_card);
        TextView balanceAmount = accountCardView.findViewById(R.id.balanceAmount);
        TextView currencyLabel = accountCardView.findViewById(R.id.currencyLabel);
        ImageView toggleVisibility = accountCardView.findViewById(R.id.toggleVisibility);

        balanceAmount.setText("XXXXXXX");
        currencyLabel.setText("ETB");
        toggleVisibility.setImageResource(R.drawable.ic_eye_show);

        final boolean[] isVisible = {false};
        toggleVisibility.setOnClickListener(v -> {
            if (isVisible[0]) {
                balanceAmount.setText("XXXXXXX");
                currencyLabel.setText("ETB");
                toggleVisibility.setImageResource(R.drawable.ic_eye_show);
            } else {
                balanceAmount.setText("12,345.67"); // Replace with real balance dynamically
                currencyLabel.setText("ETB");
                toggleVisibility.setImageResource(R.drawable.ic_eye_hide);
            }
            isVisible[0] = !isVisible[0];
        });
    }

    private void loadAllCategories() {
        long now = System.currentTimeMillis();

        // If cache valid, update UI and return early
        if (!cachedCategories.isEmpty() && (now - lastFetchTime) < CACHE_DURATION_MS) {
            Log.d(TAG, "Loaded categories from cache");
            updateCategoriesList(cachedCategories);
            return;
        }

        // Prevent multiple fetches if one is in progress
        if (isFetching) {
            Log.d(TAG, "Fetch already in progress, skipping");
            return;
        }
        isFetching = true;

        try {
            // Fetch recent list async, run on UI thread safely
            TmfMiniSDK.getRecentList(recentList -> {
                if (!isAdded()) { // Fragment might be detached
                    isFetching = false;
                    return;
                }
                requireActivity().runOnUiThread(() -> {
                    List<MiniApp> recentApps = new ArrayList<>();
                    for (com.tencent.tmf.mini.api.bean.MiniApp app : recentList) {
                        recentApps.add(new MiniApp(app.appId, app.name, app.iconUrl, app.appCategory));
                    }

                    if (recentApps.size() > 3) {
                        recentApps = recentApps.subList(0, 3);
                    }

                    List<MiniAppCategory> newCategories = new ArrayList<>();
                    if (!recentApps.isEmpty()) {
                        newCategories.add(new MiniAppCategory("Recent Apps", recentApps));
                    }

                    SearchOptions options = new SearchOptions("", "", "");
                    TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> {
                        if (!isAdded()) {
                            isFetching = false;
                            return;
                        }
                        requireActivity().runOnUiThread(() -> {
                            List<MiniApp> miniApps = new ArrayList<>();
                            if (code == MiniCode.CODE_OK && data != null) {
                                for (com.tencent.tmf.mini.api.bean.MiniApp app : data) {
                                    miniApps.add(new MiniApp(app.appId, app.name, app.iconUrl, app.appCategory));
                                }
                            } else {
                                Log.w(TAG, "Failed to fetch mini apps: " + msg);
                            }

                            Log.d(TAG, "Fetched " + miniApps.size() + " apps");

                            List<MiniAppCategory> groupedCategories = groupAppsByCustomCategories(miniApps, newCategories);
                            cachedCategories = groupedCategories;
                            lastFetchTime = System.currentTimeMillis();
                            isFetching = false;

                            updateCategoriesList(groupedCategories);
                        });
                    });
                });
            });
        } catch (Exception e) {
            Log.e(TAG, "Error fetching mini apps", e);
            isFetching = false;
        }
    }

    private List<MiniAppCategory> groupAppsByCustomCategories(List<MiniApp> allApps, List<MiniAppCategory> baseCategories) {
        Map<String, List<String>> customCategoryMapping = new HashMap<>();
        customCategoryMapping.put("Banking Services", List.of(
                "Finance",
                "Business Services"
        ));

        customCategoryMapping.put("Games", List.of(
                "Sports",
                "Action",
                "Adventure",
                "Casual",
                "Role-playing"
        ));

        customCategoryMapping.put("Travel and Tourism", List.of(
                "Transportation Services",
                "Travel Service",
                "Travel & Transportation",
                "Tourism",
                "Logistics Services",
                "Express & Postal",
                "Automotive"
        ));

        customCategoryMapping.put("Ecommerce", List.of(
                "Electronic Business Platform",
                "Merchant Self-operated",
                "Cross-border E-commerce",
                "Local Services"
        ));

        customCategoryMapping.put("Real Estate", List.of(
                "Real Estate Services",
                "Real Estate"
        ));

        customCategoryMapping.put("Medical", List.of(
                "Medical Service"
        ));

        customCategoryMapping.put("Social", List.of(
                "Social",
                "Public Service",
                "Life Service",
                "Politics and People's Livelihood"
        ));

        customCategoryMapping.put("IT Technology", List.of(
                "IT Technology",
                "Tools",
                "Information"
        ));

        customCategoryMapping.put("Education", List.of(
                "Education Services",
                "Education"
        ));

        customCategoryMapping.put("Catering", List.of(
                "Catering Services",
                "Catering"
        ));

        customCategoryMapping.put("Current Affairs", List.of(
                "Current Affairs"
        ));

        customCategoryMapping.put("Others", new ArrayList<>());

        Map<String, List<MiniApp>> groupedApps = new HashMap<>();
        for (String cat : customCategoryMapping.keySet()) {
            groupedApps.put(cat, new ArrayList<>());
        }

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

        List<MiniAppCategory> categories = new ArrayList<>(baseCategories);

        List<String> orderedCategoryNames = List.of(
                "Recent Apps",
                "Banking Services",
                "Games",
                "Travel and Tourism",
                "Ecommerce",
                "Real Estate",
                "Medical",
                "Social",
                "IT Technology",
                "Education",
                "Catering",
                "Current Affairs",
                "Others"
        );

        for (String categoryName : orderedCategoryNames) {
            if ("Recent Apps".equals(categoryName)) continue;
            List<MiniApp> apps = groupedApps.get(categoryName);
            if (apps != null && !apps.isEmpty()) {
                categories.add(new MiniAppCategory(categoryName, apps));
            }
        }
        return categories;
    }

    private void updateCategoriesList(List<MiniAppCategory> newCategories) {
        if (categoryAdapter != null) {
            categoriesList.clear();
            categoriesList.addAll(newCategories);
            categoryAdapter.notifyDataSetChanged();
        }
    }
}
