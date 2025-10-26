# Complete Setup Guide

Step-by-step instructions to set up and run the Kotlin Multiplatform Music Player from scratch.

---

## Table of Contents

- [Prerequisites](#prerequisites)
- [Project Setup](#project-setup)
- [Running Android](#running-on-android)
- [Running iOS](#running-on-ios-mac-only)
- [Running Web](#running-on-web)
- [Troubleshooting](#troubleshooting)
- [Verification Checklist](#verification-checklist)

---

## Prerequisites

### Required for All Platforms

**1. Java Development Kit (JDK)**

- Download JDK 11 or newer (JDK 17 recommended)
- [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [Adoptium OpenJDK](https://adoptium.net/)
- Install and verify:
  ```bash
  java -version
  ```
- Should display version 11 or higher

**2. IntelliJ IDEA or Android Studio**

**Option A: IntelliJ IDEA** (Recommended)
- Download from [JetBrains](https://www.jetbrains.com/idea/download/)
- Community Edition (free) or Ultimate
- During installation, select the Kotlin plugin

**Option B: Android Studio**
- Download from [Android Developer](https://developer.android.com/studio)
- Version Hedgehog (2023.1.1) or newer
- Includes Android SDK and build tools

**3. Git** (Optional, for version control)

- Download from [git-scm.com](https://git-scm.com/downloads)
- Verify: `git --version`

---

### Additional Prerequisites for iOS (Mac Only)

**4. Xcode**

- Open App Store on Mac
- Search for "Xcode"
- Download and install (large file, ~15GB)
- Launch Xcode and accept license agreement
- Wait for additional components to install

**5. Xcode Command Line Tools**

```bash
xcode-select --install
```

- Click "Install" in the popup
- Verify:
  ```bash
  xcode-select -p
  ```
- Should output: `/Applications/Xcode.app/Contents/Developer`

**6. CocoaPods**

```bash
sudo gem install cocoapods
```

- Enter Mac password when prompted
- Verify:
  ```bash
  pod --version
  ```
- Should show a version like "1.14.x"

---

## Project Setup

### Step 1: Create a Project Structure

**Option A: Using KMP Wizard (Recommended)**

1. Open the browser and go to [https://kmp.jetbrains.com/](https://kmp.jetbrains.com/)
2. Configure:
    - **Project name**: `MusicPlayer`
    - **Project ID**: `com.musicplayer`
    - **Platforms**: ☑️ Android, ☑️ iOS, ☑️ Web
    - **UI Framework**: Compose Multiplatform
3. Click "Download"
4. Extract ZIP to your workspace
5. Rename folder to `MusicPlayer` if needed

**Option B: Using IntelliJ**

1. File → New → Project
2. Select "Kotlin Multiplatform"
3. Choose "Kotlin Multiplatform App"
4. Set name, location, and platforms
5. Click "Create"

---

### Step 2: Open in IDE

1. Launch IntelliJ IDEA / Android Studio
2. Click "Open" on the welcome screen
3. Navigate to the MusicPlayer folder
4. Click "OK"
5. When prompted "Trust Gradle project?", click "Trust"
6. Wait for Gradle sync (3-10 minutes first time)
7. **Do not interrupt** this process

---

### Step 3: Configure Gradle (only if needed)

**Edit `gradle.properties`** (in project root):

```properties
kotlin.code.style=official
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
org.gradle.caching=true
org.gradle.parallel=true
android.useAndroidX=true
android.nonTransitiveRClass=true
kotlin.mpp.androidSourceSetLayoutVersion=2
kotlin.mpp.enableCInteropCommonization=true
```

Save the file.

---

### Step 4: Add Project Code

Cloning the repository will automatically create the project structure. But if for some reason you need to create the project from scratch, follow these steps. Create the following directory structure and add code files:

```
MusicPlayer/
└── composeApp/
    └── src/
        ├── commonMain/
        │   └── kotlin/com/musicplayer/
        │       ├── domain/
        │       │   ├── models/
        │       │   │   ├── Track.kt
        │       │   │   ├── PlayerState.kt
        │       │   │   ├── PlaybackPosition.kt
        │       │   │   ├── MusicPlayerError.kt
        │       │   │   └── UIError.kt
        │       │   ├── repository/
        │       │   │   ├── AudioPlayerRepository.kt
        │       │   │   ├── TrackRepository.kt
        │       │   │   └── ErrorMapperRepository.kt
        │       │   └── usecases/
        │       │       └── UseCases.kt
        │       ├── data/
        │       │   ├── player/
        │       │   │   └── AudioPlayer.kt (expect)
        │       │   ├── repository/
        │       │   │   ├── AudioPlayerRepositoryImpl.kt
        │       │   │   └── ErrorMapperRepositoryImpl.kt
        │       │   └── source/
        │       │       └── SampleTrackRepositoryImpl.kt
        │       ├── presentation/
        │       │   ├── MusicPlayerViewModel.kt
        │       │   ├── MusicPlayerState.kt
        │       │   ├── MusicPlayerIntent.kt
        │       │   └── PlaybackPositionFormatter.kt
        │       ├── ui/
        │       │   ├── MusicPlayerScreen.kt
        │       │   └── components/
        │       │       ├── ErrorBanner.kt
        │       │       ├── PlayerControls.kt
        │       │       ├── TrackItem.kt
        │       │       └── TrackList.kt
        │       ├── di/
        │       │   └── KoinModules.kt
        │       └── App.kt
        ├── androidMain/
        │   ├── kotlin/com/musicplayer/
        │   │   ├── musicplayer/
        │   │   │   └── MainActivity.kt
        │   │   └── data/player/
        │   │       └── AudioPlayer.android.kt
        │   └── AndroidManifest.xml
        ├── iosMain/
        │   └── kotlin/com/musicplayer/
        │       ├── musicplayer/
        │       │   └── MainViewController.kt
        │       └── data/player/
        │           └── AudioPlayer.ios.kt
        └── wasmJsMain/
            ├── kotlin/com/musicplayer/
            │   ├── musicplayer/
            │   │   └── main.kt
            │   └── data/player/
            │       └── AudioPlayer.wasmJs.kt
            └── resources/
                └── index.html
```

**Important**: Copy all code files into their respective locations. Ensure package names match: `com.musicplayer`

---

### Step 5: Configure AndroidManifest

**Edit `androidMain/AndroidManifest.xml`**:

Ensure it contains the following permissions:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
```

This is required for streaming audio from remote URLs.

---

### Step 6: Sync and Build

1. Click "File" → "Sync Project with Gradle Files"
2. Wait for sync to complete (2-3 minutes)
3. Check the "Build" panel at the bottom for a success message
4. If errors appear, read carefully and fix package mismatches
5. Click "Build" → "Rebuild Project"
6. Wait for the build to complete (3-5 minutes first time)
7. Verify "BUILD SUCCESSFUL" in a Build panel

**If sync fails:**
- File → Invalidate Caches → Invalidate and Restart
- Delete `.gradle` and `.idea` folders, then reopen a project
- Ensure JDK 11+ is configured: File → Project Structure → SDK

---

## Running the App (IntelliJ + Simulator or Web Recommended.)

## Running on Android

### Option 1: Android Emulator

**Step 1: Create a Virtual Device**

1. Tools → Device Manager
2. Click "Create Device"
3. Select device (e.g., Pixel 5)
4. Click "Next"
5. Select system image:
    - Recommended: API 33 (Android 13) or API 34 (Android 14)
    - Click "Download" if not already downloaded
    - Wait for download to complete
6. Click "Next"
7. Name: Can keep default or name it "MusicPlayer_Test"
8. Click "Finish"

**Step 2: Start Emulator**

1. In Device Manager, click ▶️ next to your device
2. Wait for the emulator to boot (1-2 minutes)
3. Emulator window opens

**Step 3: Run App**

1. In IDE, select your emulator from the device dropdown (top toolbar)
2. Click the ▶ ️ Run button or press Shift+F10
3. Wait for build and install (30-60 seconds)
4. App launches automatically

---

### Option 2: Physical Android Device

**Step 1: Enable Developer Mode**

1. On Android device:
    - Open Settings
    - Scroll to "About Phone"
    - Find "Build Number"
    - Tap "Build Number" 7 times rapidly
    - Message appears: "You are now a developer"

**Step 2: Enable USB Debugging**

1. Go back to main Settings
2. Find "Developer Options" (usually in a System section)
3. Enable "Developer Options" toggle
4. Enable "USB Debugging"

**Step 3: Connect and Run**

1. Connect a device to a computer with a USB cable
2. On a device, tap "Allow" when a USB debugging prompt appears
3. In IDE, a device should appear in device dropdown
4. Select your device
5. Click ▶️ Run button
6. App installs and launches on a device

**If the device isn't detected:**
- Try a different USB cable
- Enable "File Transfer" mode on device
- Install device drivers (Windows)
- Verify with: `adb devices` in terminal

---

### Expected Android Result

✅ App launches with dark theme  
✅ Three tracks listed: Ambient Dreams, Electronic Waves, Jazz Fusion  
✅ Player controls visible at bottom  
✅ Tap track → state shows "Loading" then "Ready"  
✅ Tap Play → music plays, progress slider moves  
✅ Tap Pause → music pauses, slider stops  
✅ Tap Stop → music stops, position resets to 0:00  
✅ Drag slider → seeks to new position

---

## Running on iOS (Mac Only)

### Step 1: Build Kotlin Framework

Open the Terminal and navigate to the project:

```bash
cd /path/to/MusicPlayer
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

Wait for the build to complete (2-4 minutes first time).

**If this command fails:**
- Ensure you're on Mac (iOS build requires macOS)
- Verify Xcode is installed
- Check Xcode Command Line Tools are installed

---

### Step 2: Install CocoaPods Dependencies

```bash
cd iosApp
pod install
```

Wait for installation (1-2 minutes).

You should see: "Pod installation complete!"

---

### Step 3: Open an iOS Project

**IMPORTANT: Open workspace, NOT project file**

```bash
open iosApp.xcworkspace
```

Xcode launches with the project loaded.

**Do NOT open** `iosApp.xcodeproj` - always use `.xcworkspace`

---

### Step 4: Configure Signing

1. In the Xcode project navigator (left), click "iosApp" (blue icon)
2. Select "iosApp" target under TARGETS
3. Go to "Signing & Capabilities" tab
4. Check "Automatically manage signing"
5. In "Team" dropdown:
    - Select your Apple Developer team if available
    - Or select your Apple ID (shows as "Personal Team")
    - If no teams: Click "Add an Account" and sign in with Apple ID

**Bundle Identifier**: Leave as `com.musicplayer.iosApp` or change to unique ID

---

### Step 5: Run on Simulator

**Select Simulator:**

1. At the top of Xcode, find the device selector (next to the "iosApp" scheme)
2. Click to open a device list
3. Select any iPhone simulator (e.g., "iPhone 15 Pro")

**Run:**

1. Click ▶️ Play button at top left of Xcode
2. Wait for build (1-3 minutes first time)
3. Simulator launches automatically
4. App appears in simulator

**Note**: Audio may not work reliably in a simulator. Use a physical device for audio testing.

---

### Step 6: Run on a Physical Device

**Connect iPhone/iPad:**

1. Connect a device to Mac with USB cable
2. Unlock device
3. If prompted on a device: Tap "Trust This Computer"
4. In Xcode device selector, your device name appears
5. Select your device

**Run:**

1. Click ▶️ Play button
2. **First time**: On a device, you'll see "Untrusted Developer"
    - Go to Settings → General → VPN & Device Management
    - Tap your developer profile
    - Tap "Trust [Your Name]"
    - Return to the home screen
3. In Xcode, click ▶️ again
4. App launches on device

---

### iOS Troubleshooting

**"No such module 'composeApp'"**

```bash
# From project root
./gradlew clean
./gradlew :composeApp:linkDebugFrameworkIosArm64
```

Then rebuild in Xcode.

**Signing errors**

- Ensure Apple ID is added in Xcode → Preferences → Accounts
- Change Bundle Identifier to unique value: `com.yourname.musicplayer`
- Use a personal team (free) for testing

**Build fails with "Command PhaseScriptExecution failed"**

```bash
cd iosApp
pod deintegrate
pod install
```

Then clean the build folder in Xcode (Product → Clean Build Folder).

---

### Expected iOS Result

✅ App launches with identical interface to Android  
✅ Three tracks listed  
✅ Tap track → loads  
✅ Tap Play → music plays through device speakers  
✅ All controls work as expected  
✅ Progress slider updates smoothly

---

## Running on Web

### Development Mode (Hot Reload)

**Terminal in IDE:**

```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```

**What happens:**
1. Kotlin compiles to WebAssembly (1-3 minutes first time)
2. Development server starts
3. Message appears: "Application started on http://localhost:8080"
4. Browser opens automatically
5. WebAssembly loads (5-10 seconds)
6. App appears in browser

**Keep terminal open** for hot reload. Code changes trigger automatic recompilation.

**Stop server**: Press Ctrl+C in the terminal

---

### Production Build

**Build for deployment:**

```bash
./gradlew :composeApp:wasmJsBrowserDistribution
```

**Output location:**

```
composeApp/build/dist/wasmJs/productionExecutable/
```

**Test locally:**

```bash
cd composeApp/build/dist/wasmJs/productionExecutable/
python3 -m http.server 8000
```

Open browser to `http://localhost:8000`

---

### Deploy to Web Hosting

**Files to upload:**

Copy entire contents of `productionExecutable/` folder to your web host:
- index.html (entry point)
- .wasm files
- .js files
- Other assets

**Hosting options:**
- Firebase Hosting
- Netlify
- Vercel
- GitHub Pages
- Any static web host

**Ensure** index.html is configured as the default page.

---

### Browser Compatibility

**Fully Supported:**
- ✅ Chrome 119+
- ✅ Edge 119+
- ✅ Firefox 120+

**Limited Support:**
- ⚠️ Safari 17.4+ (requires WebAssembly GC flag)

**Recommended**: Use Chrome or Edge for the best experience.

**Enable Safari support:**
1. Safari → Preferences → Advanced
2. Check "Show Develop menu in the menu bar"
3. Develop → Experimental Features
4. Check "WebAssembly GC"
5. Restart Safari

---

### Expected Web Result

✅ Browser loads app (may take 5-10 seconds first load)  
✅ Identical UI to Android/iOS  
✅ Click track → loads  
✅ Click Play → audio streams and plays  
✅ All controls functional  
✅ Works in incognito/private mode  
✅ Subsequent loads faster (caching)

---

## Troubleshooting

### Common Issues

**Issue: Gradle sync fails**

```bash
# Clear Gradle caches
rm -rf ~/.gradle/caches/
./gradlew --refresh-dependencies
```

Or in IDE: File → Invalidate Caches → Invalidate and Restart

---

**Issue: "AudioPlayer not found" error**

**Cause**: Platform-specific implementation not compiled

**Fix**:
1. Verify files exist:
    - `androidMain/data/player/AudioPlayer.android.kt`
    - `iosMain/data/player/AudioPlayer.ios.kt`
    - `wasmJsMain/data/player/AudioPlayer.wasmJs.kt`
2. Clean and rebuild: Build → Clean Project → Rebuild Project

---

**Issue: Network error when loading track**

**Cause**: No internet connection or URL blocked

**Fix**:
1. Check internet connection
2. Verify URLs work in browser:
    - https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3
3. Check firewall/antivirus isn't blocking
4. Try different network (mobile hotspot)

---

**Issue: iOS audio doesn't work**

**Cause**: iOS Simulator has limited audio support

**Fix**: Use a physical iOS device for audio testing

---

**Issue: Web audio not playing**

**Cause**: Browser compatibility or CORS

**Fix**:
1. Use Chrome/Edge (the best compatibility)
2. Check the browser console for errors (F12)
3. Ensure the browser supports WebAssembly GC
4. Try incognito mode to rule out extensions

---

**Issue: Android app crashes on launch**

**Cause**: Missing permission or configuration error

**Fix**:
1. Check Logcat: View → Tool Windows → Logcat
2. Verify AndroidManifest.xml has INTERNET permission
3. Check the MainActivity path is correct
4. Clean and rebuild the project

---

**Issue: iOS build fails with signing error**

**Fix**:
1. Xcode → Preferences → Accounts
2. Add Apple ID if not present
3. In project settings, change Bundle Identifier to a unique value
4. Select your personal team for signing

---

**Issue: Web build takes forever**

**Cause**: Large WebAssembly compilation

**Fix**:
1. The first build always takes longest (3-5 minutes)
2. Subsequent builds faster (incremental)
3. Ensure 8GB+ RAM available
4. Close other applications

---

**Issue: Kotlin version mismatch**

**Cause**: Gradle and IDE using different Kotlin versions

**Fix**:
1. Check `gradle/libs.versions.toml` for a Kotlin version
2. File → Settings → Languages & Frameworks → Kotlin
3. Ensure IDE Kotlin plugin matches a project version
4. Update the plugin if needed
5. Restart IDE

---

**Issue: CocoaPods installation fails**

**Cause**: Ruby/Gem issues on Mac

**Fix**:
```bash
# Update RubyGems
sudo gem update --system

# Reinstall CocoaPods
sudo gem uninstall cocoapods
sudo gem install cocoapods

# Clear CocoaPods cache
pod cache clean --all
```

---

**Issue: Emulator is slow/laggy**

**Fix**:
1. Enable hardware acceleration (HAXM/WHPX)
2. Allocate more RAM in AVD settings (4GB+)
3. Use x86_64 system image instead of ARM
4. Close other applications
5. Try a newer/simpler device profile (Pixel 5)

---

## Verification Checklist

After setup, verify on each platform:

### Functional Tests

- [ ] App launches without crashes
- [ ] Three tracks are displayed
- [ ] Track selection highlights the chosen track
- [ ] Clicking the track shows "Loading" then "Ready"
- [ ] Play button starts playback
- [ ] Audio plays through speakers/headphones
- [ ] Progress slider moves during playback
- [ ] Time displays update (MM:SS format)
- [ ] Pause button pauses playback
- [ ] Resume works after a pause
- [ ] The stop button resets position to 0:00
- [ ] Dragging slider seeks to position
- [ ] Switching tracks works correctly
- [ ] State indicator shows the correct status
- [ ] Error handling works (disconnect internet, see error)

### Performance Tests

- [ ] UI is responsive (no lag)
- [ ] Audio plays smoothly without stuttering
- [ ] Seeking is quick (< 1 second)
- [ ] Track loading is reasonable (< 5 seconds)
- [ ] No memory leaks (app doesn't slow down over time)

### Platform-Specific

**Android:**
- [ ] Works on emulator
- [ ] Works on a physical device
- [ ] Rotation doesn't break the app

**iOS:**
- [ ] Works on simulator (UI only)
- [ ] Audio works on a physical device
- [ ] Background doesn't crash app

**Web:**
- [ ] Works in Chrome
- [ ] Works in Firefox
- [ ] Mobile browser works (responsive)

---

## Next Steps

Once setup is complete:

1. **Explore the code** - Understand the architecture
2. **Make changes** - Try modifying UI colors or adding features
3. **Test thoroughly** - Ensure everything works on all platforms
4. **Add screenshots** - Capture app in action for README
5. **Record demos** - Create video walkthrough for each platform
6. **Deploy** - Share a web version or distribute to testers

---

## Additional Resources

**Documentation:**
- [Readme](readme.md) - Project overview
- [Architecture](architecture.md) - Technical details

**Kotlin Multiplatform:**
- [Official Docs](https://kotlinlang.org/docs/multiplatform.html)
- [KMP Wizard](https://kmp.jetbrains.com/)

**Compose Multiplatform:**
- [Documentation](https://www.jetbrains.com/lp/compose-multiplatform/)
- [Samples](https://github.com/JetBrains/compose-multiplatform)

**Community:**
- [Kotlin Slack](https://surveys.jetbrains.com/s3/kotlin-slack-sign-up)
- [Stack Overflow](https://stackoverflow.com/questions/tagged/kotlin-multiplatform)

---

## Success Criteria

✅ **You've successfully completed setup when:**

- All three platforms build without errors
- Android app runs and plays music
- iOS app runs (Mac users) and plays music
- Web app runs and plays music
- All controls work as expected
- You understand the project structure
- You can make simple modifications

**Congratulations! Your Kotlin Multiplatform Music Player is ready! 🎉**