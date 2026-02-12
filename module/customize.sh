#!/system/bin/sh

# Privacy App Filter - Seamless Installation Script
# Runs during module flashing in KernelSU/Magisk Manager

SKIPUNZIP=1

# Output helper
print_log() {
    ui_print "- $1"
}

# Extract files
print_log "Extracting module files..."
unzip -o "$ZIPFILE" -d "$MODPATH" >&2

# Check if we can install APK immediately (Manager/Android environment)
if [ -x "/system/bin/pm" ]; then
    PACKAGE_NAME="com.android.content.privacy.filter"
    APK_PATH="$MODPATH/PrivacyAppFilter.apk"
    
    # helper: get installed version code
    get_installed_ver() {
        # dumpsys usually outputs "versionCode=123 minSdk=..."
        dumpsys package $PACKAGE_NAME | grep "versionCode=" | head -n 1 | sed 's/.*versionCode=\([0-9]*\).*/\1/' | tr -d '\r '
    }
    
    # helper: get module version code
    get_module_ver() {
        grep "versionCode=" "$MODPATH/module.prop" | cut -d'=' -f2 | tr -d '\r '
    }

    if [ -f "$APK_PATH" ]; then
        INSTALLED_VER=$(get_installed_ver)
        MODULE_VER=$(get_module_ver)
        
        should_install=0
        if [ -z "$INSTALLED_VER" ]; then
            print_log "App not installed. Installing..."
            should_install=1
        elif [ "$MODULE_VER" -gt "$INSTALLED_VER" ]; then
            print_log "Updating app (v$INSTALLED_VER -> v$MODULE_VER)..."
            should_install=1
        else
            print_log "App is up-to-date (v$INSTALLED_VER >= v$MODULE_VER). Skipping install."
            should_install=0
        fi

        if [ "$should_install" -eq 1 ]; then
            INSTALL_RESULT=$(pm install -r "$APK_PATH" 2>&1)
            
            if echo "$INSTALL_RESULT" | grep -q "Success"; then
                print_log "APK Installed Successfully!"
                touch "$MODPATH/.apk_installed"
            else
                print_log "APK Install Failed: $INSTALL_RESULT"
                print_log "Will attempt install at next boot via service.sh"
            fi
        fi
    else
        print_log "APK file not found in module!"
    fi
else
    print_log "Recovery environment detected. Skipping APK install."
fi

# Config Migration (Immediate)
TARGET_FILE="/data/system/privacy_app_filter_target.txt"
OLD_TARGET_ADB="/data/adb/modules/privacy_app_filter/target.txt"

# Ensure target file directory exists (it's /data/system, usually exists)
if [ ! -f "$TARGET_FILE" ]; then
    if [ -f "$OLD_TARGET_ADB" ]; then
        print_log "Migrating config from old location..."
        cp "$OLD_TARGET_ADB" "$TARGET_FILE"
    else
        print_log "Creating new config file..."
        touch "$TARGET_FILE"
    fi
fi

# Fix permissions immediately
if [ -f "$TARGET_FILE" ]; then
    chown system:system "$TARGET_FILE"
    chmod 644 "$TARGET_FILE"
    # chcon/restorecon if available
    if [ -x "/system/bin/restorecon" ]; then
        restorecon "$TARGET_FILE"
    fi
    print_log "Config permissions fixed."
fi

# Set permissions for module scripts
set_perm_recursive "$MODPATH" 0 0 0755 0644
set_perm "$MODPATH/service.sh" 0 0 0755
set_perm "$MODPATH/install_apk.sh" 0 0 0755
set_perm "$MODPATH/customize.sh" 0 0 0755
