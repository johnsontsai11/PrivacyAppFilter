# PrivacyAppFilter v2.5.2 - Pure Installer Release

## Release v2.5.2

**File**: `privacy_app_filter-v2.5.2.zip`
**Size**: ~720 KB
**Status**: 🟢 Stable & Pure

### Changes
- **Service Script Removed**: Confirmed that `customize.sh` handles all necessary setup (APK installation, config migration, permission fixing).
- **Zero Boot Overhead**: No scripts run at boot time. The module is purely the LSPosed hook + the installed App.
- **Pure Installer Model**: If permissions ever need fixing, simply re-flash the module (dirty flash over existing is fine).

### Installation

1. **Flash in KernelSU/Magisk Manager**:
   - Install `privacy_app_filter-v2.5.2.zip`
   - **Reboot**

### Verification
- **APK**: Installed by `customize.sh` during flash.
- **Module Dir**: No `service.sh` present.
