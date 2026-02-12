#!/system/bin/sh
# KernelSU Module Service Script

MODPATH="/data/adb/modules/privacy_app_filter"
APK_PATH="$MODPATH/PrivacyAppFilter.apk"
PACKAGE_NAME="com.android.content.privacy.filter"
FLAG_FILE="$MODPATH/.apk_installed"

# Wait for boot to complete
while [ "$(getprop sys.boot_completed)" != "1" ]; do
    sleep 1
done

# Additional wait for system stability
sleep 5

# Check if already installed (via flag or package manager)
if [ -f "$FLAG_FILE" ] || pm list packages | grep -q "$PACKAGE_NAME"; then
    exit 0
fi



# Migrate/Create target file in /data/system (accessible by system_server)
TARGET_FILE="/data/system/privacy_app_filter_target.txt"
OLD_TARGET="$MODPATH/target.txt"

if [ ! -f "$TARGET_FILE" ]; then
    if [ -f "$OLD_TARGET" ]; then
        cp "$OLD_TARGET" "$TARGET_FILE"
    else
        touch "$TARGET_FILE"
    fi
fi

# Ensure permissions and ownership for system_server access
chown system:system "$TARGET_FILE"
chmod 644 "$TARGET_FILE"
# /data/system usually has system_data_file context, which system_server can read
restorecon "$TARGET_FILE"

# Install APK
pm install -r "$APK_PATH" 2>&1

if [ $? -eq 0 ]; then
    touch "$FLAG_FILE"
fi
