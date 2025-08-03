package com.coopbank.androidtencentnfi;

import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // support Toolbar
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
        setContentView(R.layout.activity_main);

        // Setup toolbar
        Toolbar toolbar = findViewById(R.id.topAppBar);
        setSupportActionBar(toolbar);

        // Find custom toolbar buttons and set listeners
        ImageButton menuDrawer = findViewById(R.id.menuDrawer);
        ImageButton modeToggle = findViewById(R.id.modeToggle);
        ImageButton notificationIcon = findViewById(R.id.notificationIcon);

        menuDrawer.setOnClickListener(v -> {
            Toast.makeText(this, "Menu clicked", Toast.LENGTH_SHORT).show();
            // TODO: Open navigation drawer here
        });

        modeToggle.setOnClickListener(v -> {
            Toast.makeText(this, "Mode toggle clicked", Toast.LENGTH_SHORT).show();
            // TODO: Implement dark/light mode toggle here
        });

        notificationIcon.setOnClickListener(v -> {
            Toast.makeText(this, "Notifications clicked", Toast.LENGTH_SHORT).show();
            // TODO: Open notifications screen here
        });

        // Setup RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        adapter = new MiniAppAdapter(this, miniAppList);
        recyclerView.setAdapter(adapter);

        fetchMiniApps();
    }

    @Override
    public boolean onCreateOptionsMenu(android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.top_app_bar_menu, menu);
        return true;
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
