package com.android.content.privacy.filter;

import android.app.Activity;
import android.app.Dialog;
import android.os.Build;
import android.view.Window;
import android.view.WindowManager;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import java.util.HashSet;
import java.util.Set;

/**
 * Main entry point for the LSPosed module.
 * Enforces FLAG_SECURE on targeted applications to prevent screenshots and screen recording.
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String TAG = "DisplayConfigProvider";
    private static final boolean DEBUG = false; // Set to false in production

    // Target apps where FLAG_SECURE should be enforced
    // This will be populated from WebUI configuration
    private static final Set<String> targetPackages = new HashSet<>();

    static {
        // Default target packages (can be configured via WebUI)
        // Add your target apps here or load from config file
        targetPackages.add("com.android.chrome");
        targetPackages.add("com.google.android.apps.photos");
        // More packages will be loaded from /data/adb/modules/systemui_display_utils/webroot/config.json
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // Load configuration from file
        ConfigManager.loadConfig();
        
        // Check if this package should have FLAG_SECURE enforced
        if (!ConfigManager.isTargetPackage(lpparam.packageName)) {
            return;
        }

        if (DEBUG) {
            XposedBridge.log(TAG + ": Hooking package: " + lpparam.packageName);
        }

        // Hook Activity lifecycle to enforce FLAG_SECURE
        hookActivity(lpparam);
        
        // Hook Dialog to enforce FLAG_SECURE on dialogs
        hookDialog(lpparam);
        
        // Hook Window.setFlags to prevent FLAG_SECURE removal
        hookWindowSetFlags(lpparam);
    }

    /**
     * Hook Activity.onCreate and Activity.onResume to add FLAG_SECURE
     */
    private void hookActivity(XC_LoadPackage.LoadPackageParam lpparam) {
        // Hook Activity.onCreate
        XposedHelpers.findAndHookMethod(Activity.class, "onCreate",
                android.os.Bundle.class, new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        Activity activity = (Activity) param.thisObject;
                        enforceSecureFlag(activity.getWindow());
                    }
                });

        // Hook Activity.onResume to re-enforce FLAG_SECURE
        XposedHelpers.findAndHookMethod(Activity.class, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                Activity activity = (Activity) param.thisObject;
                enforceSecureFlag(activity.getWindow());
            }
        });
    }

    /**
     * Hook Dialog.onCreate to add FLAG_SECURE to dialogs
     */
    private void hookDialog(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(Dialog.class, "onCreate",
                    android.os.Bundle.class, new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            Dialog dialog = (Dialog) param.thisObject;
                            Window window = dialog.getWindow();
                            if (window != null) {
                                enforceSecureFlag(window);
                            }
                        }
                    });
        } catch (Throwable t) {
            if (DEBUG) {
                XposedBridge.log(TAG + ": Failed to hook Dialog: " + t.getMessage());
            }
        }
    }

    /**
     * Hook Window.setFlags to prevent apps from removing FLAG_SECURE
     */
    private void hookWindowSetFlags(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            XposedHelpers.findAndHookMethod(Window.class, "setFlags",
                    int.class, int.class, new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            int flags = (int) param.args[0];
                            int mask = (int) param.args[1];

                            // Always add FLAG_SECURE to flags
                            flags |= WindowManager.LayoutParams.FLAG_SECURE;
                            
                            // Ensure FLAG_SECURE is in the mask
                            mask |= WindowManager.LayoutParams.FLAG_SECURE;

                            param.args[0] = flags;
                            param.args[1] = mask;
                        }
                    });
        } catch (Throwable t) {
            if (DEBUG) {
                XposedBridge.log(TAG + ": Failed to hook Window.setFlags: " + t.getMessage());
            }
        }
    }

    /**
     * Enforce FLAG_SECURE on a window
     */
    private void enforceSecureFlag(Window window) {
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            
            if (DEBUG) {
                XposedBridge.log(TAG + ": FLAG_SECURE enforced on window");
            }
        }
    }
}
