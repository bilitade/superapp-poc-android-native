package com.coopbank.androidtencentnfi.screens;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.coopbank.androidtencentnfi.R;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.Locale;

public class AuthActivity extends AppCompatActivity {

    private MaterialToolbar authToolbar;
    private SharedPreferences prefs;
    private boolean darkMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        prefs = getSharedPreferences("settings", MODE_PRIVATE);
        darkMode = prefs.getBoolean("dark_mode", false);

        // Find the MaterialToolbar
        authToolbar = findViewById(R.id.authToolbar);

        // Set as ActionBar
        setSupportActionBar(authToolbar);
        // Hide the default title
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.intro_appbar_menu, menu);

        // Update dark/light mode icon
        MenuItem toggleItem = menu.findItem(R.id.action_mode_toggle);
        if (toggleItem != null) {
            toggleItem.setIcon(darkMode ? R.drawable.ic_sun : R.drawable.ic_moon);
        }

        // Update language abbreviation
        MenuItem i18nItem = menu.findItem(R.id.i18n);
        if (i18nItem != null) {
            String lang = prefs.getString("language", "en");
            String abbrev;
            switch (lang) {
                case "am": abbrev = "አማ"; break;
                case "om": abbrev = "OR"; break;
                case "ar": abbrev = "AR"; break;
                default: abbrev = "ENG"; break;
            }
            i18nItem.setTitle(abbrev);
            i18nItem.setIcon(null);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_mode_toggle) {
            toggleDarkMode();
            return true;
        } else if (id == R.id.i18n) {
            showLanguagePopup();
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

    private void toggleDarkMode() {
        boolean isDark = prefs.getBoolean("dark_mode", false);
        prefs.edit().putBoolean("dark_mode", !isDark).apply();

        AppCompatDelegate.setDefaultNightMode(
                !isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        Toast.makeText(this, !isDark ? "Switched to Dark Mode" : "Switched to Light Mode", Toast.LENGTH_SHORT).show();
        recreate();
    }

    private void showLanguagePopup() {
        PopupMenu popup = new PopupMenu(this, authToolbar, Gravity.END);
        popup.getMenu().add("English").setOnMenuItemClickListener(item -> {
            switchLanguage("en");
            return true;
        });
        popup.getMenu().add("አማርኛ").setOnMenuItemClickListener(item -> {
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

    @Override
    protected void onResume() {
        super.onResume();
        invalidateOptionsMenu(); // Refresh menu icons and language abbreviation
    }
}
