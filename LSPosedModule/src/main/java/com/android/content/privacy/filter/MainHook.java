package com.android.content.privacy.filter;

import android.view.WindowManager;

import java.lang.reflect.Field;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * LSPosed module for system framework hooks.
 * Hooks system_server (WindowManagerService via Session) to enforce FLAG_SECURE.
 */
public class MainHook implements IXposedHookLoadPackage {

    private static final String SYSTEM_FRAMEWORK = "android";
    private static final String SYSTEM_SERVER = "system_server";
    
    // Cache reflection field for performance
    private static Field mPackageNameField;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) throws Throwable {
        // Only hook system_server
        if (!SYSTEM_FRAMEWORK.equals(lpparam.processName) && 
            !SYSTEM_SERVER.equals(lpparam.processName)) {
            return;
        }

        // Load configuration
        ConfigManager.loadConfig();
        
        hookSystemServer(lpparam);
    }

    /**
     * Hook Window Manager Service Session to enforce FLAG_SECURE.
     */
    private void hookSystemServer(XC_LoadPackage.LoadPackageParam lpparam) {
        try {
            // Find the Session class
            final Class<?> sessionClass = XposedHelpers.findClass("com.android.server.wm.Session", lpparam.classLoader);
            
            // Cache the field
            mPackageNameField = XposedHelpers.findField(sessionClass, "mPackageName");
            if (mPackageNameField != null) {
                mPackageNameField.setAccessible(true);
            }

            // Hook method to enforce flags
            XC_MethodHook flagEnforcer = new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                    try {
                        // Fast path: get package name directly from cached field
                        String packageName;
                        if (mPackageNameField != null) {
                            packageName = (String) mPackageNameField.get(param.thisObject);
                        } else {
                            // Fallback if field not cached (should rarely happen)
                            packageName = (String) XposedHelpers.getObjectField(param.thisObject, "mPackageName");
                        }
                        
                        if (packageName == null) return;

                        // Check if target
                        if (ConfigManager.isTargetPackage(packageName)) {
                            // Find and modify LayoutParams in arguments
                            for (Object arg : param.args) {
                                if (arg instanceof WindowManager.LayoutParams) {
                                    WindowManager.LayoutParams attrs = (WindowManager.LayoutParams) arg;
                                    
                                    // Set FLAG_SECURE efficiently
                                    if ((attrs.flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
                                        attrs.flags |= WindowManager.LayoutParams.FLAG_SECURE;
                                    }
                                    // No break, in case multiple LayoutParams (unlikely but safe)
                                }
                            }
                        }
                    } catch (Throwable t) {
                        // Silent fail in production to avoid log spam
                    }
                }
            };

            // Hook all methods that might change window flags
            XposedBridge.hookAllMethods(sessionClass, "addToDisplay", flagEnforcer);
            XposedBridge.hookAllMethods(sessionClass, "addToDisplayAsUser", flagEnforcer);
            XposedBridge.hookAllMethods(sessionClass, "relayout", flagEnforcer);

        } catch (Throwable t) {
            XposedBridge.log("PrivacyAppFilter: Failed to hook system_server: " + t.getMessage());
        }
    }
}

