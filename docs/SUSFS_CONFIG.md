# SUSFS Configuration Guide

## Overview

This guide explains how to configure SUSFS (Suspicious File System) to hide the FLAG_SECURE enforcement module from root detection.

## Critical Paths to Hide

### Module Directory

The module files must be hidden from file system scans:

```bash
/data/adb/modules/systemui_display_utils
```

### APK Installation Path (if using native app alternative)

If you chose the native Android app instead of WebUI:

```bash
/data/app/~~*/com.android.systemui.display.utils-*
/data/user/0/com.android.systemui.display.utils
```

### LSPosed Configuration

Hide LSPosed module configuration files:

```bash
/data/adb/lspd/config/modules_config.json
/data/adb/lspd/config/scope_config.json
```

## SUSFS Configuration Files

### sus_path.txt

Add these paths to `/data/adb/susfs4ksu/config/sus_path.txt`:

```
# FLAG_SECURE Enforcement Module
/data/adb/modules/systemui_display_utils

# LSPosed configuration (optional, may break other modules)
# /data/adb/lspd/config/modules_config.json

# If using native app instead of WebUI:
# /data/app/~~*/com.android.systemui.display.utils-*
# /data/user/0/com.android.systemui.display.utils
```

### sus_mount.txt

Hide module overlays (if applicable):

```
# Add mount points if your module modifies system files
# Usually not needed for LSPosed modules
```

### try_umount.txt

Attempt to unmount modifications:

```
# Add paths to unmount if needed
# Usually not required for this module
```

## Testing SUSFS Configuration

### Safe Testing Procedure

> [!CAUTION]
> **ALWAYS test SUSFS configuration incrementally to avoid bootloops!**

1. **Start with one path at a time**:
   ```bash
   # Add only the module directory first
   echo "/data/adb/modules/systemui_display_utils" > /data/adb/susfs4ksu/config/sus_path.txt
   ```

2. **Apply configuration**:
   ```bash
   # Use susfs4ksu tool to apply
   susfs4ksu enable_sus_path
   ```

3. **Test immediately**:
   ```bash
   # Try to list the directory
   ls -la /data/adb/modules/systemui_display_utils
   
   # If it's hidden, you should get "No such file or directory"
   # If you can still see it, SUSFS isn't working correctly
   ```

4. **Verify system stability**:
   - Open a few apps
   - Check if system is responsive
   - If everything works, add the next path

5. **Reboot and verify**:
   ```bash
   reboot
   ```

### Verification Commands

Check if paths are hidden:

```bash
# This should return "No such file or directory" if hidden correctly
ls -la /data/adb/modules/systemui_display_utils

# Check from app perspective (requires root)
su -c "ls -la /data/adb/modules/systemui_display_utils"
```

## Troubleshooting

### Bootloop After Adding SUSFS Paths

1. **Boot into recovery mode**
2. **Mount /data partition**
3. **Edit or delete sus_path.txt**:
   ```bash
   rm /data/adb/susfs4ksu/config/sus_path.txt
   ```
4. **Reboot**

### Paths Still Visible

- Check SUSFS version (requires 1.5.2+)
- Verify susfs4ksu tool is working:
  ```bash
  susfs4ksu -h
  ```
- Check kernel has SUSFS patches applied
- Ensure paths are exact (no typos, wildcards may not work)

### Module Stops Working

- SUSFS may be hiding files the module needs to read
- Remove module directory from sus_path.txt
- Only hide from specific apps using Hide My Applist instead

## Best Practices

1. **Use Hide My Applist as primary defense** - it's safer and more targeted
2. **Use SUSFS only for stubborn apps** that scan the filesystem directly
3. **Test incrementally** - add one path, test, then add more
4. **Keep backups** - save working configurations
5. **Monitor logs** - check `logcat` for SUSFS errors

## Advanced Configuration

### Per-App Path Hiding

SUSFS can hide paths from specific apps only (requires SUSFS 1.5.9+):

```bash
# Format: <path>:<package_name>
/data/adb/modules/systemui_display_utils:com.banking.app
/data/adb/modules/systemui_display_utils:com.another.app
```

This is safer than global hiding.

### Wildcard Patterns

Some SUSFS versions support wildcards:

```bash
/data/adb/modules/systemui_*
/data/app/~~*/com.android.systemui.display.utils*
```

Test carefully - wildcards can hide unintended paths.

## Integration with Module

The module automatically works with SUSFS - no code changes needed. SUSFS operates at the kernel level, transparently hiding paths from all apps.

## Recommended Minimal Configuration

For maximum safety, start with this minimal configuration:

```bash
# /data/adb/susfs4ksu/config/sus_path.txt
/data/adb/modules/systemui_display_utils
```

This hides only the module directory. Use Hide My Applist for package hiding.
