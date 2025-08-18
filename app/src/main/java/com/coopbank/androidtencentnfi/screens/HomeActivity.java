package com.coopbank.androidtencentnfi.screens;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.coopbank.androidtencentnfi.R;
import com.coopbank.androidtencentnfi.fragements.HomeFragment;
import com.coopbank.androidtencentnfi.fragements.NotificationFragment;
import com.coopbank.androidtencentnfi.fragements.TransactionFragment;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.tencent.tmf.mini.api.TmfMiniSDK;

import org.json.JSONObject;

import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private MaterialToolbar topAppBar;
    private SharedPreferences prefs;
    private boolean darkMode;

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Initialize SharedPreferences and dark mode
        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        darkMode = prefs.getBoolean("dark_mode", false);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        topAppBar = findViewById(R.id.topAppBar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);

        // Default fragment
        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        // Bottom navigation setup
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_qr) {
                TmfMiniSDK.scan(this);
                return true;
            } else if (id == R.id.nav_transactions) {
                loadFragment(new TransactionFragment());
                return true;
            }
            return false;
        });

        // Set toggle icon for dark mode
        topAppBar.getMenu().findItem(R.id.action_mode_toggle).setIcon(
                darkMode ? R.drawable.ic_sun : R.drawable.ic_moon
        );

        // App bar menu click handlers
        topAppBar.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();

            if (id == R.id.action_notifications) {
                loadFragment(new NotificationFragment());
                return true;

            } else if (id == R.id.action_mode_toggle) {
                toggleDarkMode();
                return true;

            } else if (id == R.id.i18n) {
                showLanguagePopup(); // Fixed: no duplicate popup
                return true;
            }

            return false;
        });

        // Setup ActionBarDrawerToggle
        toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                topAppBar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_edit_profile) {
                Toast.makeText(this, "Edit Profile clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_security) {
                Toast.makeText(this, "Security clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_privacy) {
                Toast.makeText(this, "Privacy clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_terms) {
                Toast.makeText(this, "Terms & Conditions clicked", Toast.LENGTH_SHORT).show();
            } else if (id == R.id.nav_version) {
                Toast.makeText(this, "Version info clicked", Toast.LENGTH_SHORT).show();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    // Load fragment into container
    private void loadFragment(@NonNull Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.nav_host_fragment, fragment)
                .commit();
    }

    // Handle QR scan result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        JSONObject scanResult = TmfMiniSDK.getScanResult(requestCode, data);
        if (scanResult != null) {
            String result = scanResult.optString("result");
            if (result != null && !result.isEmpty()) {
                TmfMiniSDK.startMiniAppByLink(this, result, null);
            }
        }
    }

    // Toggle dark mode
    private void toggleDarkMode() {
        boolean isDark = prefs.getBoolean("dark_mode", false);
        prefs.edit().putBoolean("dark_mode", !isDark).apply();

        AppCompatDelegate.setDefaultNightMode(
                !isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        Toast.makeText(this, !isDark ? "Switched to Dark Mode" : "Switched to Light Mode", Toast.LENGTH_SHORT).show();
        recreate();
    }

    // Show language popup menu under the icon
    private void showLanguagePopup() {
        PopupMenu popup = new PopupMenu(this, topAppBar, Gravity.END);
        popup.getMenu().add("English").setOnMenuItemClickListener(item -> {
            switchLanguage("en");
            return true;
        });
        popup.getMenu().add("Amharic").setOnMenuItemClickListener(item -> {
            switchLanguage("am");
            return true;
        });
        popup.getMenu().add("Afaan Oromo").setOnMenuItemClickListener(item -> {
            switchLanguage("om");
            return true;
        });
        popup.getMenu().add("Arabic").setOnMenuItemClickListener(item -> {
            switchLanguage("ar");
            return true;
        });
        popup.show();
    }

    // Change app language dynamically
    private void switchLanguage(String langCode) {
        prefs.edit().putString("language", langCode).apply();

        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        android.content.res.Configuration config = getResources().getConfiguration();
        config.setLocale(locale);
        getResources().updateConfiguration(config, getResources().getDisplayMetrics());

        Toast.makeText(this, "Language changed to " + langCode, Toast.LENGTH_SHORT).show();
        recreate();
    }
}
