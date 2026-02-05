# KernelSU WebUI Module Installation

## What is KsuWebUIProvider?

KsuWebUIProvider allows KernelSU modules to have a web-based configuration interface accessible directly from KernelSU Manager. Our module is **already built with full KsuWebUI support**!

## Installation

### Method 1: Flash the Module ZIP (Recommended)

1. **Download the module ZIP**:
   - Transfer `DisplayConfigProvider-v1.0.0.zip` to your device

2. **Install via KernelSU Manager**:
   - Open **KernelSU Manager**
   - Go to **Modules** tab
   - Tap the **+** button
   - Select `DisplayConfigProvider-v1.0.0.zip`
   - Wait for installation to complete
   - **Reboot** your device

3. **Access WebUI**:
   - Open **KernelSU Manager**
   - Go to **Modules** tab
   - Find "Display Config Provider"
   - Tap on it to open the **WebUI**
   - You'll see the app list with toggle switches
   - Select apps and tap **Save**

### Method 2: Manual Installation

```bash
# Push module to device
adb push DisplayConfigProvider-v1.0.0.zip /sdcard/

# Install via KernelSU Manager as described above
```

## WebUI Features

The WebUI provides:

✅ **App List**: All installed user apps  
✅ **Search**: Filter apps by name or package  
✅ **Toggle Switches**: Enable/disable FLAG_SECURE per app  
✅ **Save Configuration**: Persists to `/data/adb/modules/systemui_display_utils/webroot/config.json`  
✅ **Dark Mode**: Automatic dark mode support  
✅ **Material Design**: Modern, responsive interface  

## Module Structure

```
/data/adb/modules/systemui_display_utils/
├── module.prop                          # Module metadata
├── customize.sh                         # Installation script
├── webroot/                             # WebUI files (KsuWebUIProvider)
│   ├── index.html                       # Main interface
│   ├── styles.css                       # Material Design styling
│   ├── app.js                           # KernelSU API integration
│   └── config.json                      # App configuration
└── system/framework/
    └── DisplayConfigProvider.apk        # LSPosed module
```

## How It Works

1. **KernelSU Manager** detects the `webroot/` directory
2. When you tap the module, it opens `webroot/index.html` in a WebView
3. The WebUI uses **KernelSU JavaScript API** to:
   - List installed apps (`pm list packages`)
   - Read/write configuration files
   - Execute shell commands
4. Configuration is saved to `config.json`
5. The LSPosed module reads `config.json` and enforces FLAG_SECURE

## Configuration File

Location: `/data/adb/modules/systemui_display_utils/webroot/config.json`

```json
{
  "enabled_apps": [
    "com.android.chrome",
    "com.google.android.apps.photos"
  ],
  "last_updated": "2026-02-05T00:00:00.000Z"
}
```

## Enabling in LSPosed

After installing the module:

1. Open **ReLSPosed Manager**
2. Go to **Modules** tab
3. Enable "Display Config Provider"
4. Scope to **System Framework (android)**
5. **Reboot**

## Verification

### Check WebUI is Accessible

1. Open KernelSU Manager
2. Tap on "Display Config Provider" module
3. WebUI should load with app list

### Check FLAG_SECURE Works

1. Enable FLAG_SECURE for Chrome via WebUI
2. Open Chrome
3. Try screenshot (Power + Volume Down)
4. Should show: "Can't take screenshot due to security policy"

### Check Module Files

```bash
# Check module is installed
adb shell su -c "ls -la /data/adb/modules/systemui_display_utils"

# Check WebUI files
adb shell su -c "ls -la /data/adb/modules/systemui_display_utils/webroot"

# Check config
adb shell su -c "cat /data/adb/modules/systemui_display_utils/webroot/config.json"
```

## Troubleshooting

### WebUI Not Loading

- Verify module is installed: `ls /data/adb/modules/systemui_display_utils`
- Check webroot files exist: `ls /data/adb/modules/systemui_display_utils/webroot`
- Reinstall the module ZIP
- Update KernelSU Manager to latest version

### Apps Not Listed in WebUI

- Check KernelSU permissions
- View browser console for errors
- Verify `pm list packages` works in terminal

### Configuration Not Saving

- Check file permissions: `ls -la /data/adb/modules/systemui_display_utils/webroot/config.json`
- Verify KernelSU has write access
- Check storage space

## Building from Source

```bash
# Build the APK
export JAVA_HOME=$HOME/.sdkman/candidates/java/17.0.17-amzn
./gradlew :LSPosedModule:assembleDebug

# Create module structure
mkdir -p module/webroot module/system/framework
cp LSPosedModule/webroot/* module/webroot/
cp LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk module/system/framework/DisplayConfigProvider.apk

# Create module ZIP
cd module && zip -r ../DisplayConfigProvider-v1.0.0.zip . && cd ..
```

## Next Steps

1. ✅ Flash `DisplayConfigProvider-v1.0.0.zip` in KernelSU Manager
2. ✅ Reboot device
3. ✅ Enable module in ReLSPosed Manager
4. ✅ Access WebUI from KernelSU Manager
5. ✅ Configure target apps
6. ✅ Set up root hiding (see `docs/root_hiding_guide.md`)
