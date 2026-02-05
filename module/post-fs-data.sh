#!/system/bin/sh
# KernelSU Module Post-FS-Data Script
# Auto-installs the LSPosed module APK

MODPATH=${0%/*}
APK_PATH="$MODPATH/PrivacyAppFilter.apk"
PACKAGE_NAME="com.android.content.privacy.filter"

# Run installation in background to avoid blocking boot
(
    # Wait for package manager to be ready (with timeout)
    TIMEOUT=30
    COUNTER=0
    while [ $COUNTER -lt $TIMEOUT ]; do
        if pm list packages >/dev/null 2>&1; then
            break
        fi
        sleep 1
        COUNTER=$((COUNTER + 1))
    done
    
    # Check if APK is already installed
    if ! pm list packages | grep -q "$PACKAGE_NAME"; then
        # Install the APK
        pm install -r "$APK_PATH" 2>&1
        
        if [ $? -eq 0 ]; then
            echo "Privacy App Filter APK installed successfully"
        else
            echo "Failed to install Privacy App Filter APK"
        fi
    else
        echo "Privacy App Filter APK already installed"
    fi
) &
