# PrivacyAppFilter v2.2.0 - Stable Release

## Release v2.2.0 (Optimized)

**File**: `privacy_app_filter-v2.2.0.zip`
**Size**: ~720 KB
**Status**: 🟢 Stable & Optimized

### Key Features
- **System-Level Enforcement**: Hooks `com.android.server.wm.Session` in `system_server`.
- **High Performance**: Optimized reflection caching and minimal overhead.
- **Reliable Configuration**: Config file relocated to `/data/system/privacy_app_filter_target.txt` for proper access.
- **Stealth**: Minimal logging.

### Installation

1. **Flash in KernelSU/Magisk Manager**:
   - Install `privacy_app_filter-v2.2.0.zip`
   - **Reboot**

2. **LSPosed Setup**:
   - Open **LSPosed Manager**
   - Enable **Privacy App Filter**
   - Check scope: **System Framework** (android)
   - **Reboot** (Required for system hooks)

### Upgrading from v2.1.0
- Flashing this zip will automatically migrate your `target.txt` to the new system location.
- **You do not need to uninstall the old version.**
- Just flash and reboot!
