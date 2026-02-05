# PrivacyAppFilter Module - Quick Start

## What is PrivacyAppFilter?

A stealth LSPosed module that enforces `FLAG_SECURE` on targeted Android applications to prevent screenshots, screen recording, and screen mirroring. Designed with a 6-layer root hiding strategy.

**Package**: `com.android.content.privacy.filter`  
**Module ID**: `privacy_app_filter`  
**Module Name**: Privacy App Filter

## Installation

### 1. Flash the Module ZIP

**Download**: `PrivacyAppFilter-v1.0.0.zip` (718 KB)

1. Transfer ZIP to your device
2. Open **KernelSU Manager** → **Modules** → tap **+**
3. Select `PrivacyAppFilter-v1.0.0.zip`
4. Wait for installation
5. **Reboot**

### 2. Enable in ReLSPosed

1. Open **ReLSPosed Manager**
2. Go to **Modules** tab
3. Enable "Privacy App Filter"
4. Scope to **System Framework (android)**
5. **Reboot**

### 3. Configure via WebUI

1. Open **KernelSU Manager** → **Modules**
2. Tap on "Privacy App Filter"
3. **WebUI opens** with app list
4. Toggle apps to enable FLAG_SECURE
5. Tap **Save Configuration**
6. Force-stop or reboot target apps

## WebUI Features

✅ Search and filter apps  
✅ Toggle FLAG_SECURE per app  
✅ Material Design with dark mode  
✅ Saves to `/data/adb/modules/privacy_app_filter/webroot/config.json`

## Root Hiding (CRITICAL)

See [`docs/root_hiding_guide.md`](docs/root_hiding_guide.md) for complete setup.

**Quick setup**:
1. Install **Hide My Applist** (blacklist: `com.android.content.privacy.filter`)
2. Configure **SUSFS**: `echo "/data/adb/modules/privacy_app_filter" > /data/adb/susfs4ksu/config/sus_path.txt`
3. Install **Shamiko/Treat Wheel**
4. Install **NoHello**
5. Reboot

## Verification

### Test FLAG_SECURE
1. Enable for Chrome via WebUI
2. Open Chrome
3. Try screenshot → Should be blocked

### Test Root Hiding
```bash
# Package query (should fail)
pm list packages | grep privacy.filter

# File scan (should fail with SUSFS)
ls -la /data/adb/modules/privacy_app_filter
```

## Files

- **Module ZIP**: `PrivacyAppFilter-v1.0.0.zip`
- **APK**: `LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk`
- **Config**: `/data/adb/modules/privacy_app_filter/webroot/config.json`

## Documentation

- [`KERNELSU_WEBUI.md`](KERNELSU_WEBUI.md) - WebUI setup
- [`docs/root_hiding_guide.md`](docs/root_hiding_guide.md) - Complete hiding guide
- [`docs/SUSFS_CONFIG.md`](docs/SUSFS_CONFIG.md) - SUSFS configuration
- [`DEPLOYMENT.md`](DEPLOYMENT.md) - Detailed deployment guide

## Building from Source

```bash
export JAVA_HOME=$HOME/.sdkman/candidates/java/17.0.17-amzn
./gradlew :LSPosedModule:assembleDebug
```

## Support

- Package: `com.android.content.privacy.filter`
- Module: `privacy_app_filter`
- Config: `/data/adb/modules/privacy_app_filter/webroot/config.json`
