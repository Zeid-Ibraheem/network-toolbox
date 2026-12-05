package io.github.zeid_ibraheem.networktoolbox.ui;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;

import io.github.zeid_ibraheem.networktoolbox.R;
import io.github.zeid_ibraheem.networktoolbox.storage.History;
import io.github.zeid_ibraheem.networktoolbox.storage.Settings;

/** API keys, language, clearing the history. */
public class SettingsActivity extends AppCompatActivity {

    private Settings settings;
    private EditText openCellIdKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        settings = new Settings(this);
        openCellIdKey = findViewById(R.id.settings_opencellid);
        if (savedInstanceState == null) openCellIdKey.setText(settings.openCellIdKey());

        RadioGroup language = findViewById(R.id.settings_language);
        language.check(currentLanguageButton());
        language.setOnCheckedChangeListener((group, checkedId) -> applyLanguage(checkedId));

        findViewById(R.id.settings_clear_history).setOnClickListener(v -> confirmClear());
    }

    @Override
    protected void onPause() {
        super.onPause();
        settings.setOpenCellIdKey(openCellIdKey.getText().toString());
    }

    private static int currentLanguageButton() {
        String tags = AppCompatDelegate.getApplicationLocales().toLanguageTags();
        if (tags.startsWith("fr")) return R.id.settings_language_fr;
        if (tags.startsWith("en")) return R.id.settings_language_en;
        return R.id.settings_language_system;
    }

    private void applyLanguage(int checkedId) {
        LocaleListCompat locales;
        if (checkedId == R.id.settings_language_fr) {
            locales = LocaleListCompat.forLanguageTags("fr");
        } else if (checkedId == R.id.settings_language_en) {
            locales = LocaleListCompat.forLanguageTags("en");
        } else {
            locales = LocaleListCompat.getEmptyLocaleList();
        }
        // Save the key first: changing the language recreates the screen.
        settings.setOpenCellIdKey(openCellIdKey.getText().toString());
        AppCompatDelegate.setApplicationLocales(locales);
    }

    private void confirmClear() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.clear_history_confirm)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    new History(this).clear();
                    Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
