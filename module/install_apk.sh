#!/system/bin/sh
# Manual APK installation script
# Can be called from WebUI or manually

MODPATH="/data/adb/modules/privacy_app_filter"
APK_PATH="$MODPATH/PrivacyAppFilter.apk"
PACKAGE_NAME="com.android.content.privacy.filter"

# Check if already installed
if pm list packages | grep -q "$PACKAGE_NAME"; then
    echo "APK already installed"
    exit 0
fi

# Install APK
pm install -r "$APK_PATH" 2>&1

if [ $? -eq 0 ]; then
    echo "APK installed successfully"
    exit 0
else
    echo "APK installation failed"
    exit 1
fi
