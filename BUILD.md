# Build Instructions

## Java Version Requirement

**Issue**: Gradle 8.2 requires Java 17 or 21, but Java 25 is currently active.

**Solution**: Use SDKMAN to switch to a compatible Java version.

### Option 1: Install Java 21 (Recommended)

```bash
# Install Java 21 via SDKMAN
sdk install java 21.0.1-ms

# Set as default
sdk default java 21.0.1-ms

# Or use for current shell only
sdk use java 21.0.1-ms
```

### Option 2: Use Existing Java 17/21 (if installed)

```bash
# List installed Java versions
sdk list java | grep installed

# Switch to Java 17 or 21
sdk use java <version>
```

### Option 3: Update Gradle to 8.10+ (supports Java 25)

```bash
# Edit gradle/wrapper/gradle-wrapper.properties
# Change: distributionUrl=https\://services.gradle.org/distributions/gradle-8.10-all.zip

# Then rebuild
./gradlew --version
```

## Building the Module

Once Java version is compatible:

### Debug Build

```bash
./gradlew :LSPosedModule:assembleDebug

# Output: LSPosedModule/build/outputs/apk/debug/LSPosedModule-debug.apk
```

### Release Build (Obfuscated)

```bash
./gradlew :LSPosedModule:assembleRelease

# Output: LSPosedModule/build/outputs/apk/release/LSPosedModule-release.apk
```

### Clean Build

```bash
./gradlew clean
./gradlew :LSPosedModule:assembleRelease
```

## Verification

```bash
# Check APK was created
ls -lh LSPosedModule/build/outputs/apk/release/

# Verify package name
aapt dump badging LSPosedModule/build/outputs/apk/release/LSPosedModule-release.apk | grep package

# Expected: package: name='com.android.systemui.display.utils'
```

## Installation

```bash
# Via ADB
adb install LSPosedModule/build/outputs/apk/release/LSPosedModule-release.apk

# Or copy to device and install manually
```
