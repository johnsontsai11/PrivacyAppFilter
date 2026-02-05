# Deployment Guide

## Build Results

✅ **Both APKs built successfully!**

### Release APK (Obfuscated)
- **Location**: `LSPosedModule/build/outputs/apk/release/LSPosedModule-release-unsigned.apk`
- **Size**: 15 KB
- **ProGuard**: Enabled (code obfuscated, debug logs removed)
- **Package**: `com.android.systemui.display.utils`

### Debug APK
- **Location**: `LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk`
- **Size**: ~20 KB
- **ProGuard**: Disabled (for debugging)
- **Package**: `com.android.systemui.display.utils`

## Installation

### 1. Install the APK

```bash
# Via ADB
adb install LSPosedModule/build/outputs/apk/release/LSPosedModule-release-unsigned.apk

# Or copy to device
adb push LSPosedModule/build/outputs/apk/release/LSPosedModule-release-unsigned.apk /sdcard/
# Then install from file manager on device
```

### 2. Enable in ReLSPosed Manager

1. Open **ReLSPosed Manager** app
2. Go to **Modules** tab
3. Find "Display Config Provider"
4. Enable the module
5. Tap on the module name
6. **Scope**: Select "System Framework (android)"
7. **Reboot** your device

### 3. Configure Target Apps

#### Via WebUI (Recommended)

1. Open **KernelSU Manager**
2. Go to **Modules** tab
3. Find "Display Config Provider"
4. Tap to open WebUI
5. Toggle apps where you want FLAG_SECURE enforced
6. Tap **Save Configuration**
7. Force-stop or reboot target apps

#### Manual Configuration

Edit `/data/adb/modules/systemui_display_utils/webroot/config.json`:

```json
{
  "enabled_apps": [
    "com.android.chrome",
    "com.example.app"
  ],
  "last_updated": "2026-02-05T00:00:00.000Z"
}
```

Then reboot or force-stop apps.

### 4. Configure Root Hiding (CRITICAL)

Follow the complete guide in [`docs/root_hiding_guide.md`](docs/root_hiding_guide.md).

**Quick setup**:

1. **Install Hide My Applist** (LSPosed module)
   ```
   - Add to blacklist: com.android.systemui.display.utils
   - Apply to banking apps
   ```

2. **Configure SUSFS**
   ```bash
   echo "/data/adb/modules/systemui_display_utils" > /data/adb/susfs4ksu/config/sus_path.txt
   susfs4ksu enable_sus_path
   ```

3. **Install Shamiko/Treat Wheel** (for ReZygisk)

4. **Install NoHello** (LSPosed module)

5. **Reboot**

## Verification

### Test FLAG_SECURE Enforcement

1. Enable FLAG_SECURE for Chrome via WebUI
2. Open Chrome
3. Try to take a screenshot (Power + Volume Down)
4. **Expected**: "Can't take screenshot due to security policy"

### Test Root Detection Bypass

1. Install a banking app with root detection
2. Configure all 6 hiding layers
3. Clear banking app data
4. Open banking app
5. **Expected**: App works normally, no root warnings

### Check Module is Hidden

```bash
# Package query (should be blocked by Hide My Applist)
pm list packages | grep systemui.display.utils

# File scan (should be blocked by SUSFS)
ls -la /data/adb/modules/systemui_display_utils
# Expected: "No such file or directory"
```

## Rebuilding

### For Development

```bash
# Set Java 17
export JAVA_HOME=$HOME/.sdkman/candidates/java/17.0.17-amzn

# Debug build (no obfuscation)
./gradlew :LSPosedModule:assembleDebug

# Release build (obfuscated)
./gradlew :LSPosedModule:assembleRelease
```

### Clean Build

```bash
./gradlew clean
./gradlew :LSPosedModule:assembleRelease
```

## Troubleshooting

### Module Not Appearing in LSPosed

- Verify APK is installed: `pm list packages | grep systemui.display.utils`
- Check LSPosed logs in Manager
- Reinstall the APK
- Reboot device

### FLAG_SECURE Not Working

- Verify module is enabled in LSPosed Manager
- Check app is in enabled list: `cat /data/adb/modules/systemui_display_utils/webroot/config.json`
- Force-stop the target app
- Check LSPosed logs for errors

### Module Detected by Root Detection

- Verify Hide My Applist is configured
- Check SUSFS paths are hidden
- Ensure Shamiko/Treat Wheel is active
- Clear detecting app's data
- See [`docs/root_hiding_guide.md`](docs/root_hiding_guide.md)

### Build Errors

**Java version issues**:
- Use Java 17: `export JAVA_HOME=$HOME/.sdkman/candidates/java/17.0.17-amzn`
- Stop Gradle daemons: `./gradlew --stop`

**SDK not found**:
- Check `local.properties` has correct SDK path
- Verify SDK exists: `ls -la /Volumes/DevDisk/Library/Android/sdk`

## Next Steps

1. ✅ Install the release APK on your device
2. ✅ Enable in ReLSPosed Manager
3. ✅ Configure target apps via WebUI
4. ✅ Set up all 6 root hiding layers
5. ✅ Test with banking apps
6. ✅ Verify FLAG_SECURE enforcement

## Files Reference

- **Release APK**: `LSPosedModule/build/outputs/apk/release/LSPosedModule-release-unsigned.apk`
- **Debug APK**: `LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk`
- **Root Hiding Guide**: [`docs/root_hiding_guide.md`](docs/root_hiding_guide.md)
- **SUSFS Config**: [`docs/SUSFS_CONFIG.md`](docs/SUSFS_CONFIG.md)
- **README**: [`README.md`](README.md)
