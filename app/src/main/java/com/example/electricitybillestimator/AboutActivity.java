
package com.example.electricitybillestimator;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.switchmaterial.SwitchMaterial;

public class AboutActivity extends AppCompatActivity {

    private SwitchMaterial switchTheme;
    private TextView tvThemeLabel;
    private SharedPreferences preferences;

    private static final String PREF_NAME = "WattSnapSettings";
    private static final String THEME_KEY = "DarkMode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load saved theme preference
        preferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);

        boolean isDarkMode = preferences.getBoolean(THEME_KEY, false);

        // Apply saved theme
        AppCompatDelegate.setDefaultNightMode(
                isDarkMode
                        ? AppCompatDelegate.MODE_NIGHT_YES
                        : AppCompatDelegate.MODE_NIGHT_NO
        );

        setContentView(R.layout.activity_about);

        // Connect XML components
        switchTheme = findViewById(R.id.switchTheme);
        tvThemeLabel = findViewById(R.id.tvThemeLabel);

        // Display current theme status
        switchTheme.setChecked(isDarkMode);

        tvThemeLabel.setText(
                isDarkMode ? "Dark Mode" : "Light Mode"
        );

        // Handle theme switching
        switchTheme.setOnCheckedChangeListener((buttonView, isChecked) -> {

            // Save selected theme
            preferences.edit()
                    .putBoolean(THEME_KEY, isChecked)
                    .apply();

            // Update theme label
            tvThemeLabel.setText(
                    isChecked ? "Dark Mode" : "Light Mode"
            );

            // Apply selected theme
            AppCompatDelegate.setDefaultNightMode(
                    isChecked
                            ? AppCompatDelegate.MODE_NIGHT_YES
                            : AppCompatDelegate.MODE_NIGHT_NO
            );

            Toast.makeText(
                    AboutActivity.this,
                    isChecked ? "Dark Mode Enabled" : "Light Mode Enabled",
                    Toast.LENGTH_SHORT
            ).show();

        });
    }
}
