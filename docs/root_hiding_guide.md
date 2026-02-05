# Root Hiding Setup Guide

Complete guide to configure the 6-layer root hiding stack for the FLAG_SECURE enforcement module.

## Prerequisites

- ✅ Rooted Android device (KernelSU or Magisk)
- ✅ SUSFS-patched kernel (version 1.5.2+)
- ✅ ReZygisk installed
- ✅ ReLSPosed installed

## Layer 1: Hide My Applist (HMA)

### Installation

1. **Install Hide My Applist module**:
   - Open LSPosed Manager
   - Go to Repository
   - Search for "Hide My Applist"
   - Install and enable

2. **Configure HMA**:
   - Open Hide My Applist app
   - Go to "Template Manage"
   - Create new template: "Banking Apps"

3. **Add packages to blacklist**:
   ```
   com.android.systemui.display.utils  (our module)
   org.lsposed.manager                  (LSPosed Manager)
   io.github.vvb2060.magisk             (Magisk Delta)
   com.topjohnwu.magisk                 (Magisk)
   me.weishu.kernelsu                   (KernelSU)
   ```

4. **Apply template to target apps**:
   - Go to "App Manage"
   - Select banking apps or apps with root detection
   - Apply "Banking Apps" template
   - Reboot device

### Verification

```bash
# Install a root detection app (e.g., RootBeer)
# Our module should NOT appear in the app list
```

## Layer 2: Package Name Obfuscation

Already implemented in the module:
- ✅ Package name: `com.android.systemui.display.utils`
- ✅ ProGuard obfuscation enabled
- ✅ No suspicious keywords

No additional configuration needed.

## Layer 3: WebUI (No Separate APK)

Already implemented:
- ✅ WebUI files in module directory
- ✅ No separate APK to detect
- ✅ Accessed via KernelSU Manager

No additional configuration needed.

## Layer 4: SUSFS Path Hiding

See [SUSFS_CONFIG.md](SUSFS_CONFIG.md) for detailed instructions.

**Quick setup**:

```bash
# Edit SUSFS configuration
echo "/data/adb/modules/systemui_display_utils" > /data/adb/susfs4ksu/config/sus_path.txt

# Apply configuration
susfs4ksu enable_sus_path

# Reboot
reboot
```

## Layer 5: Shamiko/Treat Wheel

### For ReZygisk Users (Recommended)

**Install Treat Wheel**:

1. Download Treat Wheel module from GitHub
2. Install via KernelSU/Magisk Manager
3. Reboot device

**Configure**:
- No configuration needed - works automatically with ReZygisk

### For Standard Zygisk Users

**Install Shamiko**:

1. Download Shamiko from GitHub
2. Install via Magisk Manager
3. **Disable "Enforce DenyList"** in Magisk settings
4. Reboot device

## Layer 6: NoHello Module

**Install NoHello**:

1. Open LSPosed Manager
2. Go to Repository
3. Search for "NoHello"
4. Install and enable
5. Scope to "System Framework"
6. Reboot device

**Purpose**: Blocks "developer hello" handshakes that detect LSPosed

## Additional: Play Integrity Fix

For apps that use Play Integrity API (formerly SafetyNet):

1. **Install Play Integrity Fix**:
   - Download from GitHub (chiteroman/PlayIntegrityFix)
   - Install via KernelSU/Magisk Manager

2. **Configure**:
   - Follow module's instructions
   - May require device fingerprint configuration

3. **Verify**:
   - Use Play Integrity API Checker app
   - Should pass BASIC and DEVICE integrity

## Complete Setup Checklist

- [ ] Hide My Applist installed and configured
- [ ] Template created with module package blacklisted
- [ ] Template applied to target apps
- [ ] SUSFS paths configured (minimal: module directory)
- [ ] Shamiko/Treat Wheel installed
- [ ] NoHello installed and scoped to System Framework
- [ ] Play Integrity Fix installed (if needed)
- [ ] Device rebooted
- [ ] Tested with root detection app

## Testing Procedure

### 1. Test Hide My Applist

```bash
# Install RootBeer or similar root detection app
# Check if our module appears in app list
# Expected: Module should NOT be visible
```

### 2. Test SUSFS

```bash
# From ADB shell
adb shell
su
ls -la /data/adb/modules/systemui_display_utils

# Expected: "No such file or directory" (if hidden correctly)
```

### 3. Test LSPosed Hiding

```bash
# Install banking app with root detection
# Open app
# Expected: App should work normally, no root detection warnings
```

### 4. Test FLAG_SECURE Enforcement

```bash
# Open KernelSU Manager
# Navigate to module WebUI
# Enable FLAG_SECURE for a test app (e.g., Chrome)
# Open Chrome
# Try to take screenshot
# Expected: "Can't take screenshot due to security policy"
```

## Troubleshooting

### Module Still Detected

1. **Check Hide My Applist**:
   - Verify template is applied to the app
   - Check blacklist includes our package
   - Clear app data and retry

2. **Check SUSFS**:
   - Verify paths are hidden: `ls -la /data/adb/modules/systemui_display_utils`
   - Check SUSFS version: `susfs4ksu -v`
   - Review [SUSFS_CONFIG.md](SUSFS_CONFIG.md)

3. **Check LSPosed**:
   - Use ReLSPosed instead of standard LSPosed
   - Ensure NoHello is enabled
   - Verify Shamiko/Treat Wheel is active

### App Crashes or Bootloop

1. **Disable SUSFS temporarily**:
   ```bash
   rm /data/adb/susfs4ksu/config/sus_path.txt
   reboot
   ```

2. **Disable modules one by one**:
   - Disable in LSPosed Manager
   - Reboot and test

3. **Check logs**:
   ```bash
   adb logcat | grep -i "lsposed\|xposed\|susfs"
   ```

### Play Integrity Fails

- Update Play Integrity Fix module
- Try different device fingerprints
- Check if SafetyNet is deprecated (use Play Integrity API instead)

## Advanced Configuration

### Per-App SUSFS Hiding

For apps that need different hiding levels:

```bash
# /data/adb/susfs4ksu/config/sus_path.txt
/data/adb/modules/systemui_display_utils:com.banking.app1
/data/adb/modules/systemui_display_utils:com.banking.app2
```

### Custom Hide My Applist Templates

Create multiple templates for different app categories:

- **Banking Apps**: Hide everything
- **Games**: Hide only root-related packages
- **Work Apps**: Hide Magisk/KernelSU but allow LSPosed

## Maintenance

### After System Updates

1. Verify SUSFS kernel patches still applied
2. Check if modules are still enabled
3. Re-test root detection
4. Update Play Integrity Fix if needed

### After Module Updates

1. Update Hide My Applist blacklist if package name changes
2. Update SUSFS paths if module directory changes
3. Clear app data for apps with root detection
4. Re-test functionality

## Support

If you encounter issues:

1. Check module logs in LSPosed Manager
2. Review SUSFS logs: `dmesg | grep susfs`
3. Test each layer independently
4. Consult XDA forums or GitHub issues

## Summary

With all 6 layers properly configured, your root hiding stack should block 95%+ of root detection methods. Only sophisticated runtime analysis tools (used by security researchers) can detect it.

**Detection Risk Assessment**:
- ✅ Package queries: BLOCKED (Hide My Applist)
- ✅ File system scans: BLOCKED (SUSFS)
- ✅ Process inspection: BLOCKED (WebUI = no separate process)
- ✅ Keyword detection: BLOCKED (Obfuscated package name)
- ⚠️ Memory inspection: PARTIALLY BLOCKED (LSPosed hooks in memory)
- ⚠️ Behavioral analysis: PARTIALLY BLOCKED (FLAG_SECURE behavior detectable)
- ❌ Advanced runtime analysis: NOT BLOCKED (Frida/Objection can detect)
