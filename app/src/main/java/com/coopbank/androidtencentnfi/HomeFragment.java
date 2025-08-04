package com.coopbank.androidtencentnfi;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniApp;
import com.tencent.tmf.mini.api.bean.MiniCode;
import com.tencent.tmf.mini.api.bean.SearchOptions;

import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;


public class HomeFragment extends Fragment {
    private CategoryAdapter categoryAdapter;
    private final List<CategoryMiniApps> categoriesList = new ArrayList<>();

    private final String[] categories = { };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.categoryRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        categoryAdapter = new CategoryAdapter(requireContext(), categoriesList);
        recyclerView.setAdapter(categoryAdapter);
        loadAllCategories();
        return view;
    }

    private void loadAllCategories() {
        categoriesList.clear();
        if (categories.length == 0) {
            SearchOptions options = new SearchOptions("", "", "");
            TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> requireActivity().runOnUiThread(() -> {
                List<MiniAppModel> miniApps = new ArrayList<>();
                if (code == MiniCode.CODE_OK && data != null) {
                    for (MiniApp app : data) {
                        miniApps.add(new MiniAppModel(app.appId, app.name, app.iconUrl));
                    }
                }
                categoriesList.add(new CategoryMiniApps("All Apps", miniApps));
                categoryAdapter.notifyDataSetChanged();
            }));
        }
    }
}