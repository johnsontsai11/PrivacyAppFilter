# PrivacyAppFilter - System Framework Hooks

## What's New

Your LSPosed module now exclusively uses **System Framework Hooks** (like HMA-OSS) for maximum ReLSPosed compatibility and root hiding effectiveness.

## Quick Start

### 1. Install the Module

```bash
adb install -r LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk
```

### 2. Enable in LSPosed

⚠️ **CRITICAL**: You MUST enable the module for **"System Framework"** (android/system_server)

1. Open LSPosed Manager
2. Enable "Privacy App Filter" module  
3. Tap the module → Configure scope
4. **Enable "System Framework"** ✓
5. Reboot

### 3. Configure Target Apps

Add package names to target.txt:

```bash
adb shell
su
echo "com.example.app" >> /data/adb/modules/privacy_app_filter/target.txt
```

Or use the WebUI to manage targets.

### 4. Test

- Launch a target app
- Try taking a screenshot (should be blocked)
- Check logs: `adb logcat | grep PrivacyAppFilter`

## How It Works

Hooks `system_server` process globally:
- Intercepts `PhoneWindow.setFlags()` to force FLAG_SECURE on target apps
- Intercepts `PhoneWindow.clearFlags()` to prevent apps from clearing FLAG_SECURE
- Works at the Android framework level (harder for apps to detect)
- ✅ Fully compatible with ReLSPosed root hiding

## Build Info

- **APK Size**: ~720 KB
- **Location**: `LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk`
- **Version**: 2.1.0
- **Min SDK**: 26 (Android 8.0+)

## Compatibility

✅ LSPosed / ReLSPosed  
✅ KernelSU + SUSFS  
✅ ReZygisk + TreatWheel  
✅ Root hiding stack

---

📖 See [walkthrough.md](file:///Users/johnsontsai/.gemini/antigravity/brain/29701634-d973-42de-abc7-3806adec2e8a/walkthrough.md) for detailed documentation.

