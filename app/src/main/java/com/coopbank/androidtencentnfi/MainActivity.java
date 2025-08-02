// MainActivity.java
package com.coopbank.androidtencentnfi;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.tencent.tmf.mini.api.TmfMiniSDK;
import com.tencent.tmf.mini.api.bean.MiniApp;
import com.tencent.tmf.mini.api.bean.MiniCode;
import com.tencent.tmf.mini.api.bean.SearchOptions;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MiniAppAdapter adapter;
    private List<MiniAppModel> miniAppList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        recyclerView = new RecyclerView(this);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2)); // 2 columns
        setContentView(recyclerView);

        adapter = new MiniAppAdapter(this, miniAppList);
        recyclerView.setAdapter(adapter);

        fetchMiniApps();
    }

    private void fetchMiniApps() {
        SearchOptions options = new SearchOptions("");
        TmfMiniSDK.searchMiniApp(options, (code, msg, data) -> {
            runOnUiThread(() -> {
                if (code == MiniCode.CODE_OK && data != null) {
                    for (MiniApp app : data) {
                        miniAppList.add(new MiniAppModel(
                                app.appId,
                                app.name != null ? app.name : "Unnamed",
                                app.iconUrl != null ? app.iconUrl : ""
                        ));
                    }
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(this, "Failed to load mini-apps: " + msg, Toast.LENGTH_LONG).show();
                    Log.e("MainActivity", "Error: " + msg);
                }
            });
        });
    }
}
