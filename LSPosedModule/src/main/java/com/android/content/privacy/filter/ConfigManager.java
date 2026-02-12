package com.android.content.privacy.filter;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.XposedBridge;

/**
 * Manages configuration for target packages.
 * Reads package names from a plain text file (one per line).
 * Pattern inspired by TrickyStore.
 */
public class ConfigManager {

    private static final String TAG = "PrivacyAppFilter-Config";
    private static final String TARGET_FILE_PATH = "/data/system/privacy_app_filter_target.txt";
    private static final Set<String> targetPackages = new HashSet<>();
    private static volatile long lastLoadTime = 0;
    private static final long RELOAD_INTERVAL_MS = 10000; // Reload at most every 10 seconds

    /**
     * Load configuration from target.txt file
     */
    public static void loadConfig() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastLoadTime < RELOAD_INTERVAL_MS) {
            return;
        }

        synchronized (targetPackages) {
            if (currentTime - lastLoadTime < RELOAD_INTERVAL_MS) return;

            try {
                File targetFile = new File(TARGET_FILE_PATH);
                if (!targetFile.exists()) {
                    lastLoadTime = currentTime;
                    return;
                }
                
                // Check modified time
                long lastModified = targetFile.lastModified();
                if (lastModified <= lastLoadTime && !targetPackages.isEmpty()) {
                    lastLoadTime = currentTime;
                    return;
                }

                Set<String> newTargets = new HashSet<>();
                try (BufferedReader reader = new BufferedReader(new FileReader(targetFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (!line.isEmpty() && !line.startsWith("#")) {
                            newTargets.add(line);
                        }
                    }
                }

                targetPackages.clear();
                targetPackages.addAll(newTargets);
                
                lastLoadTime = currentTime;
                // Log only on successful reload for transparency (optional, can be removed if strictly silent)
                XposedBridge.log(TAG + ": Loaded " + targetPackages.size() + " targets");

            } catch (Throwable e) {
                lastLoadTime = currentTime;
                XposedBridge.log(TAG + ": Error loading targets: " + e.getMessage());
            }
        }
    }

    /**
     * Check if a package should have FLAG_SECURE enforced
     */
    public static boolean isTargetPackage(String packageName) {
        loadConfig();
        synchronized (targetPackages) {
            return targetPackages.contains(packageName);
        }
    }

    /**
     * Get all target packages (for debugging)
     */
    public static Set<String> getTargetPackages() {
        synchronized (targetPackages) {
            return new HashSet<>(targetPackages);
        }
    }
}
