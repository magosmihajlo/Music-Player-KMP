# Kotlin Multiplatform Music Player

A cross-platform music player built with Kotlin Multiplatform supporting Android, iOS, and Web platforms.

> **Created for**: JetBrains Fleet Mobile Porting Internship Application

---

## 📋 Overview

This music player demonstrates production-quality Kotlin Multiplatform development with **~85% code sharing** across three platforms. It features native audio playback, modern UI, and Clean Architecture principles.

**What it does:**
- Browse and select from available tracks
- Play, pause, and stop audio playback
- Scrub through tracks with an interactive slider
- Real-time position updates
- Comprehensive error handling

---

## 🎬 Demo Videos

**Android Demo:**  
https://youtube.com/shorts/20WUsL22zFc


**Web Demo:**  
https://youtu.be/yYLUgwyp4Yc

---

## 📸 Screenshots

### Main Interface
<p align="center">
  <img src="screenshots/MainInterface.png" alt="Main Player Interface" width="300">
</p>
<p align="center"><em>Dark-themed interface with track list and player controls</em></p>

---

### Track Selection
<p align="center">
  <img src="screenshots/TrackSelect.png" alt="Track Selection" width="300">
</p>
<p align="center"><em>Selecting a track highlights it with a green accent</em></p>

---

### Playing State
<p align="center">
  <img src="screenshots/Play.png" alt="Playing State" width="300">
</p>
<p align="center"><em>Player in action with progress slider moving</em></p>

---

### Pause State
<p align="center">
  <img src="screenshots/Pause.png" alt="Pause State" width="300">
</p>
<p align="center"><em>Paused playback with position maintained</em></p>


---

## 🛠️ Tech Stack

### Core Technologies

**Kotlin Multiplatform**  
Enables code sharing across platforms while allowing platform-specific optimizations. Chosen for maximum code reuse and native performance.

**Compose Multiplatform**  
Declarative UI framework providing a single codebase for all platform UIs. Offers better performance than web-based solutions with native-like experience.

**Kotlin Coroutines & Flow**  
Native concurrency framework for asynchronous operations. Provides structured concurrency, automatic cancellation, and reactive programming.

**Koin**  
Lightweight dependency injection supporting all KMP targets. Chosen over Dagger/Hilt due to iOS/Web compatibility.

### Architecture Patterns

- **Clean Architecture** - Clear layer separation with domain-driven design
- **MVI Pattern** - Unidirectional data flow for predictable state management
- **Repository Pattern** - Abstraction between data sources and business logic
- **Expect/Actual** - Platform-specific implementations with shared interfaces

### Platform Audio APIs

- **Android**: MediaPlayer API for native audio streaming
- **iOS**: AVFoundation (AVPlayer) for Apple ecosystem integration
- **Web**: HTML5 Audio API via Kotlin/Wasm interop

---

## 🏗️ Architecture

The application follows **Clean Architecture** with three distinct layers:

**Presentation Layer** (`presentation/`, `ui/`)
- MusicPlayerViewModel with MVI pattern
- Compose UI components
- State management with StateFlow

**Domain Layer** (`domain/`)
- Business logic use cases
- Domain models (Track, PlayerState, PlaybackPosition)
- Repository interfaces

**Data Layer** (`data/`)
- Repository implementations
- Platform-specific AudioPlayer (expect/actual)
- Native audio API integrations

**For detailed architecture documentation, see [ARCHITECTURE.md](ARCHITECTURE.md)**

---

## ✨ Features

### Playback Control
- **Play/Pause/Stop** - Full playback control with visual feedback
- **Track Selection** - Browse and load tracks from a list
- **Progress Tracking** - Real-time position display (updates 4x/second)
- **Seeking** - Interactive slider for scrubbing through tracks

### State Management
- Seven player states: Idle, Loading, Ready, Playing, Paused, Stopped, Error
- Visual indicators with color-coded status dots
- Smooth state transitions

### Error Handling
- User-friendly error messages with icons
- Categorized errors: Network, Track, Player, Platform
- Retry/Dismiss actions for recoverable errors
- Automatic error mapping from technical to user-facing messages

### UI/UX
- Modern dark theme with Spotify-inspired design
- Smooth animations and transitions
- Responsive feedback for all interactions
- Accessibility-focused design

---

## 📱 Platform Implementations

### Android
**Technology**: MediaPlayer API  
**Threading**: Dispatchers.IO for audio operations  
**Updates**: Coroutine polling at 250ms intervals  
**Features**: Hardware acceleration, automatic buffering

### iOS
**Technology**: AVFoundation (AVPlayer)  
**Threading**: Dispatchers.Main (UIKit requirement)  
**Updates**: Native periodic time observers (CMTime)  
**Features**: Background playback support, audio session management

### Web
**Technology**: HTML5 Audio API  
**Threading**: Main thread (browser event loop)  
**Updates**: Coroutine polling at 250ms intervals  
**Features**: Progressive streaming, CORS-compliant

**Platform comparison and implementation details in [ARCHITECTURE.md](ARCHITECTURE.md)**

---

## 🚀 Quick Start

### Prerequisites
- IntelliJ IDEA 2023.3+ or Android Studio Hedgehog+
- JDK 11+
- For iOS: Mac with Xcode 14+ and CocoaPods

### Setup
1. Clone or download the project
2. Open in IntelliJ IDEA / Android Studio
3. Wait for Gradle sync to complete
4. Run on your target platform

**For detailed setup instructions, see [Setup Guide](setup_guide.md)**

---

## ▶️ Running the Application

### Android
```bash
./gradlew :composeApp:installDebug
```
Or use the Run button in the IDE with an Android emulator / device selected.

### iOS (Mac only)
```bash
cd iosApp
pod install
open iosApp.xcworkspace
```
Then run from Xcode.

### Web
```bash
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```
Opens automatically at `http://localhost:8080`

**Detailed platform-specific instructions in [SETUP_GUIDE.md](SETUP_GUIDE.md)**

---

## 🎵 Music Source

The app streams audio from remote URLs hosted on [SoundHelix](https://www.soundhelix.com/) - a royalty-free algorithmic music generator.

**Included Tracks:**
1. Ambient Dreams (5:48)
2. Electronic Waves (5:21)
3. Jazz Fusion (5:55)

**Why Remote Streaming?**
- Minimal app size (no bundled assets)
- Demonstrates real-world streaming capability
- Easy to update without app redeployment
- Works identically across all platforms

**Architecture supports alternative sources:**
- Bundled assets
- User's music library (with permissions)
- Backend API with user accounts
- Cached streaming (hybrid approach)

Simply implement a different `TrackRepository` to switch sources - no changes needed to business logic or UI.

---

## 🧪 Testing

The application is designed with testability as a core principle.

**Testing Strategy:**
- **Domain Layer**: Unit tests for business logic (use cases, models)
- **Presentation Layer**: ViewModel tests with mocked repositories
- **Data Layer**: Integration tests with mocked AudioPlayer
- **Platform Tests**: Native tests for each AudioPlayer implementation

**Manual Testing:**
- ✅ Functional testing on all platforms
- ✅ State transition verification
- ✅ Edge case handling
- ✅ Cross-platform consistency checks

---

## 🎯 Design Decisions

### Why Clean Architecture?
Ensures testability, maintainability, and scalability. Business logic is completely independent of UI and platform code.

### Why MVI over MVVM?
Unidirectional data flow makes debugging easier. Single state source eliminates inconsistent UI states.

### Why Expect/Actual?
Compile-time verification of platform implementations. Zero runtime overhead with native API access.

### Why StateFlow over LiveData?
Multiplatform-compatible, coroutine-native, and works identically on Android/iOS/Web.

### Why Koin?
Only a mature DI framework supports all KMP targets. Dagger/Hilt are Android-only.

### Why 250ms Updates?
Sweet spot between smooth UI feedback and battery efficiency. Faster provides no perceptible benefit.

---

## 🔮 Future Enhancements

**Features:**
- Playlist management
- Shuffle and repeat modes
- Volume control
- Equalizer
- Background playback
- Lock screen controls
- Playback speed control

**Technical:**
- Comprehensive unit test suite
- CI/CD pipeline
- Audio caching
- Offline support
- Performance profiling

---

## ⚠️ Known Limitations

- **iOS Simulator**: Audio may not work reliably (use a physical device)
- **Web CORS**: Some URLs require proper CORS headers
- **Network Required**: No offline playback in the current implementation
- **No Persistence**: Playback position not saved between sessions
- **Safari Support**: Requires WebAssembly GC flag enabled

---

## 📁 Project Structure

```
MusicPlayer/
├── composeApp/src/
│   ├── commonMain/          # Shared code (~85%)
│   │   ├── domain/          # Business logic
│   │   ├── data/            # Repository implementations
│   │   ├── presentation/    # ViewModels & state
│   │   └── ui/              # Compose UI
│   ├── androidMain/         # Android-specific
│   ├── iosMain/             # iOS-specific
│   └── wasmJsMain/          # Web-specific
├── iosApp/                  # iOS application wrapper
└── gradle/                  # Gradle configuration
```

---

## 👤 Author

**Developed by**: Mihajlo Magoš
**For**: JetBrains Fleet Mobile Porting Internship Application  
**Date**: October 2025

---

## 📚 Documentation

- **[Setup Guide](setup_guide.md)** - Complete step-by-step setup instructions
- **[Architecture](architecture.md)** - Detailed architecture documentation

---

## 📖 Resources

**Kotlin Multiplatform:**
- [Official Documentation](https://kotlinlang.org/docs/multiplatform.html)
- [Compose Multiplatform](https://www.jetbrains.com/lp/compose-multiplatform/)

**Architecture:**
- [Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
- [MVI Pattern](https://hannesdorfmann.com/android/model-view-intent/)

**Kotlin:**
- [Coroutines Guide](https://kotlinlang.org/docs/coroutines-guide.html)
- [Flow Documentation](https://kotlinlang.org/docs/flow.html)

---

## 📄 License

This project is for educational and demonstration purposes as part of a job application.

Music samples provided by [SoundHelix](https://www.soundhelix.com/) (royalty-free).

---

## 🙏 Acknowledgments

- JetBrains for Kotlin Multiplatform and Compose Multiplatform
- SoundHelix for royalty-free music samples
- Clean Architecture principles by Robert C. Martin

---