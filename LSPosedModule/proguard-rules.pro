# Keep Xposed module entry points
-keep class com.android.content.privacy.filter.MainHook {
    public *;
}

# Keep LSPosed/Xposed interfaces
-keep class * implements de.robv.android.xposed.IXposedHookLoadPackage {
    public *;
}
-keep class * implements de.robv.android.xposed.IXposedHookZygoteInit {
    public *;
}

# Obfuscate everything else
-repackageclasses 'a'
-allowaccessmodification
-overloadaggressively

# Remove logging in release builds
-assumenosideeffects class android.util.Log {
    public static *** d(...);
    public static *** v(...);
    public static *** i(...);
    public static *** w(...);
    public static *** e(...);
}

# Optimize
-optimizationpasses 5
-dontusemixedcaseclassnames
-dontskipnonpubliclibraryclasses
-verbose
