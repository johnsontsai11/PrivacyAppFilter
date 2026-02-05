package com.android.content.privacy.filter;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashSet;
import java.util.Set;

/**
 * Manages configuration for target packages.
 * Reads from WebUI config file in module directory.
 */
public class ConfigManager {

    private static final String CONFIG_PATH = "/data/adb/modules/privacy_app_filter/webroot/config.json";
    private static final Set<String> targetPackages = new HashSet<>();
    private static boolean configLoaded = false;

    /**
     * Load configuration from JSON file
     */
    public static void loadConfig() {
        if (configLoaded) {
            return;
        }

        try {
            File configFile = new File(CONFIG_PATH);
            if (!configFile.exists()) {
                // Use default configuration if file doesn't exist
                loadDefaultConfig();
                configLoaded = true;
                return;
            }

            // Read JSON file
            StringBuilder jsonBuilder = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(configFile));
            String line;
            while ((line = reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
            reader.close();

            // Parse JSON
            JSONObject config = new JSONObject(jsonBuilder.toString());
            JSONArray enabledApps = config.optJSONArray("enabled_apps");

            if (enabledApps != null) {
                targetPackages.clear();
                for (int i = 0; i < enabledApps.length(); i++) {
                    String packageName = enabledApps.getString(i);
                    targetPackages.add(packageName);
                }
            }

            configLoaded = true;

        } catch (Exception e) {
            // Fallback to default config on error
            loadDefaultConfig();
            configLoaded = true;
        }
    }

    /**
     * Load default configuration
     */
    private static void loadDefaultConfig() {
        targetPackages.clear();
        // Add default packages here if needed
        // targetPackages.add("com.example.app");
    }

    /**
     * Check if a package should have FLAG_SECURE enforced
     */
    public static boolean isTargetPackage(String packageName) {
        return targetPackages.contains(packageName);
    }

    /**
     * Get all target packages (for debugging)
     */
    public static Set<String> getTargetPackages() {
        return new HashSet<>(targetPackages);
    }

    /**
     * Reload configuration from file
     */
    public static void reloadConfig() {
        configLoaded = false;
        loadConfig();
    }
}
