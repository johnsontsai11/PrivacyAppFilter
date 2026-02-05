# Android SDK Setup Required

The module build requires the Android SDK to be configured.

## Finding Your Android SDK Location

### Method 1: Android Studio
1. Open Android Studio
2. Go to: **Preferences** → **Appearance & Behavior** → **System Settings** → **Android SDK**
3. Copy the "Android SDK Location" path

### Method 2: Command Line
```bash
# Check if adb is in PATH
which adb

# If found, SDK is usually the parent directory
# Example: /Users/username/Library/Android/sdk/platform-tools/adb
# SDK location: /Users/username/Library/Android/sdk
```

### Common Locations
- **macOS**: `~/Library/Android/sdk`
- **Linux**: `~/Android/Sdk`
- **Windows**: `C:\Users\<username>\AppData\Local\Android\Sdk`

## Configuration

Once you have the SDK path, create `local.properties`:

```bash
# Replace with your actual SDK path
echo "sdk.dir=/Users/johnsontsai/Library/Android/sdk" > local.properties
```

Then rebuild:
```bash
export JAVA_HOME=$HOME/.sdkman/candidates/java/21.0.9-amzn
./gradlew :LSPosedModule:assembleDebug
```

## Alternative: Install Android SDK

If you don't have Android SDK installed:

### Via Android Studio (Recommended)
1. Download Android Studio from https://developer.android.com/studio
2. Install and run the setup wizard
3. It will install the SDK automatically

### Via Command Line Tools
```bash
# Download command line tools
# https://developer.android.com/studio#command-line-tools-only

# Extract and install
mkdir -p ~/Android/Sdk/cmdline-tools
unzip commandlinetools-mac-*.zip -d ~/Android/Sdk/cmdline-tools

# Accept licenses
~/Android/Sdk/cmdline-tools/bin/sdkmanager --licenses

# Install required packages
~/Android/Sdk/cmdline-tools/bin/sdkmanager "platform-tools" "platforms;android-34" "build-tools;34.0.0"
```
