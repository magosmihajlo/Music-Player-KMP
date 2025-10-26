# Architecture Documentation

Technical documentation of the Music Player architecture, design patterns, and implementation details.

---

## Table of Contents

- [Architecture Overview](#architecture-overview)
- [Layer Details](#layer-details)
- [Platform Implementations](#platform-implementations)
- [State Management](#state-management)
- [Concurrency Model](#concurrency-model)
- [Design Patterns](#design-patterns)
- [Error Handling](#error-handling)

---

## Architecture Overview

The application follows **Clean Architecture** with three distinct layers and strict dependency rules.

### Architecture Diagram

```
┌─────────────────────────────────────┐
│      Presentation Layer             │
│  ┌──────────────────────────────┐   │
│  │   MusicPlayerScreen (UI)     │   │
│  └──────────┬───────────────────┘   │
│             │                       │
│  ┌──────────▼───────────────────┐   │
│  │   MusicPlayerViewModel       │   │
│  │   (MVI Pattern)              │   │
│  └──────────┬───────────────────┘   │
└─────────────┼───────────────────────┘
              │
┌─────────────▼───────────────────────┐
│        Domain Layer                 │
│  ┌──────────────────────────────┐   │
│  │   Use Cases                  │   │
│  │   - LoadTrack                │   │
│  │   - Play/Pause/Stop          │   │
│  │   - Seek                     │   │
│  └──────────┬───────────────────┘   │
│             │                       │
│  ┌──────────▼───────────────────┐   │
│  │   Domain Models              │   │
│  │   - Track, PlayerState, etc  │   │
│  └──────────────────────────────┘   │
└─────────────┼───────────────────────┘
              │
┌─────────────▼───────────────────────┐
│         Data Layer                  │
│  ┌──────────────────────────────┐   │
│  │   AudioPlayerRepository      │   │
│  └──────────┬───────────────────┘   │
│             │                       │
│  ┌──────────▼───────────────────┐   │
│  │   AudioPlayer (expect/actual)│   │
│  │   ┌──────────────────────┐   │   │
│  │   │ Android: MediaPlayer │   │   │
│  │   │ iOS: AVPlayer        │   │   │
│  │   │ Web: HTML5 Audio     │   │   │
│  │   └──────────────────────┘   │   │
│  └──────────────────────────────┘   │
└─────────────────────────────────────┘
```

### Dependency Rules

**Key Principle**: Dependencies flow inward. Outer layers depend on inner layers, never the reverse.

- **Presentation** depends on → **Domain**
- **Data** depends on → **Domain**
- **Domain** depends on → Nothing

Benefits:
- Domain layer is pure Kotlin with zero dependencies
- Business logic is platform-agnostic
- Easy testing without mocks
- UI/platform changes don't affect business rules

---

## Layer Details

### Presentation Layer

**Location**: `commonMain/presentation/`, `commonMain/ui/`

**Components**:

**MusicPlayerViewModel**
- Processes user intents (sealed class MusicPlayerIntent)
- Maintains UI state (data class MusicPlayerState)
- Coordinates use case execution
- Handles error mapping
- Manages coroutine lifecycle

**MusicPlayerState** (Immutable)
- Single source of truth for UI
- Properties: currentTrack, playerState, playbackPosition, error, loading
- Computed properties: canPlay, canPause, isPlaying, progress
- Thread-safe updates with .copy()

**MusicPlayerIntent** (Sealed Class)
- SelectTrack, Play, Pause, Stop, Seek
- DismissError, RetryLastAction, LoadTracks
- Unidirectional flow: Intent → ViewModel → State → UI

**UI Components** (Compose)
- MusicPlayerScreen - Main screen
- PlayerControls - Play/pause/stop, slider
- TrackList - Scrollable track list
- ErrorBanner - Error display with actions

**Pattern**: MVI (Model-View-Intent)

---

### Domain Layer

**Location**: `commonMain/domain/`

**Use Cases** (Single Responsibility):
- LoadTrackUseCase - Validates and loads track
- PlayTrackUseCase - Initiates playback
- PauseTrackUseCase - Pauses playback
- StopTrackUseCase - Stops and resets
- SeekToPositionUseCase - Seeks to position
- GetAvailableTracksUseCase - Fetches tracks

All use cases return `Result<T>` for error handling.

**Domain Models**:

**Track**
- Properties: id, title, artist, sourceUrl, durationMs, artworkUrl
- Immutable data class

**PlayerState** (Sealed Class)
- Idle, Loading, Ready, Playing, Paused, Stopped, Error
- Methods: canPlay(), canPause(), canStop(), canSeek()

**PlaybackPosition**
- currentPositionMs, durationMs
- progress (computed property)

**MusicPlayerError** (Sealed Class Hierarchy)
- NetworkError, TrackError, PlayerError, PlatformError, PermissionError, Unknown
- Mapped to UIError for user-friendly messages

**Repository Interfaces**:
- AudioPlayerRepository
- TrackRepository
- ErrorMapperRepository

---

### Data Layer

**Location**: `commonMain/data/`, platform-specific folders

**AudioPlayerRepository**
- Wraps platform-specific AudioPlayer
- Exposes StateFlow<PlayerState> and StateFlow<PlaybackPosition>
- Implements domain repository interface

**AudioPlayer (Expect/Actual)**

Common interface (expect):
- playerState: StateFlow<PlayerState>
- playbackPosition: StateFlow<PlaybackPosition>
- suspend fun prepare(), play(), pause(), stop(), seekTo()
- fun release()

Platform implementations:
- Android: MediaPlayer
- iOS: AVPlayer
- Web: HTML5 Audio

**TrackRepository**
- Current: SampleTrackRepositoryImpl with hardcoded URLs
- Easily replaceable with an API/local/user library

**ErrorMapperRepository**
- Maps MusicPlayerError to UIError
- Provides contextual messages and actions

---

## Platform Implementations

### Android Implementation

**File**: `androidMain/data/player/AudioPlayer.android.kt`

**Technology**: android.media.MediaPlayer

**Threading**:
- MediaPlayer operations: `Dispatchers.IO`
- StateFlow emissions: `Dispatchers.Main`

**Key Details**:
- Async preparation with `prepareAsync()`
- Callback-based (OnPreparedListener, OnCompletionListener, OnErrorListener)
- Position updates: Coroutine polling at 250ms
- New instance per track, always call `release()`

**Lifecycle**:
1. Create MediaPlayer
2. setDataSource(url)
3. setOnPreparedListener
4. prepareAsync()
5. start() / pause() / stop()
6. release()

---

### iOS Implementation

**File**: `iosMain/data/player/AudioPlayer.ios.kt`

**Technology**: AVFoundation. AVPlayer

**Threading**:
- All operations: `Dispatchers.Main` (UIKit requirement)

**Key Details**:
- Item-based: AVPlayerItem wraps URL
- KVO-based state observation
- Time observer: 0.25s interval (CMTime)
- Notification for completion
- Audio session configured for the playback category

**Lifecycle**:
1. Create AVPlayerItem from URL
2. Create AVPlayer with an item
3. Observe item status (ReadyToPlay/Failed)
4. Add a periodic time observer
5. play() / pause()
6. Remove observers on cleanup

---

### Web Implementation

**File**: `wasmJsMain/data/player/AudioPlayer.wasmJs.kt`

**Technology**: HTML5 Audio API

**Threading**:
- Single-threaded event loop
- All operations: `Dispatchers.Main`

**Key Details**:
- Event-driven (canplaythrough, play, pause, ended, error)
- Position updates: Coroutine polling at 250ms
- isSeeking flag during user drag
- CORS-compliant URLs required
- Detailed error code mapping

**Lifecycle**:
1. Create Audio(url) element
2. Set preload = "auto"
3. Setup event listeners
4. load()
5. play() / pause()
6. Cleanup listeners

---

### Platform Comparison

| Feature          | Android        | iOS                 | Web                  |
|------------------|----------------|---------------------|----------------------|
| **API**          | MediaPlayer    | AVPlayer            | HTML5 Audio          |
| **Threading**    | IO + Main      | Main only           | Main only            |
| **State Source** | Callbacks      | KVO + Notifications | Events               |
| **Position**     | Poll (250ms)   | Observer (0.25s)    | Poll (250ms)         |
| **Preparation**  | prepareAsync() | Status observation  | canplaythrough event |
| **Seeking**      | seekTo() async | seekToTime() async  | currentTime property |
| **Cleanup**      | release()      | Remove observers    | Null handlers        |

---

## State Management

### StateFlow Architecture

**Flow Hierarchy**:

1. **AudioPlayer** (Platform) → Emits PlayerState, PlaybackPosition
2. **AudioPlayerRepository** → Exposes StateFlows
3. **MusicPlayerViewModel** → Transforms to MusicPlayerState
4. **UI (Compose)** → Collects with collectAsState()

**State Update Flow**:
```
User Action (Intent)
    ↓
ViewModel.processIntent()
    ↓
Use Case Execution
    ↓
Repository Method
    ↓
AudioPlayer Operation
    ↓
Platform Callback/Event
    ↓
StateFlow Emission
    ↓
UI Recomposition
```

**Why StateFlow?**
- Hot flow with current value
- Thread-safe
- Multiplatform compatible
- Lifecycle-aware via Compose
- Conflation (only the latest value matters)

### State Immutability

All state objects are immutable data classes:

```
// Correct: Immutable update
_state.value = _state.value.copy(currentTrack = newTrack)
```

Benefits:
- Thread-safe by default
- Compose optimizes recomposition
- Easy undo/redo
- No shared mutable state bugs

---

## Concurrency Model

### Coroutine Structure

**ViewModel Scope**:
- Created: `CoroutineScope(Dispatchers.Main + Job())`
- Cancelled: In onCleared()
- Children: All intent processing coroutines

**AudioPlayer Scope**:
- Created: `CoroutineScope(Dispatchers.Main + Job())`
- Cancelled: In release()
- Children: Position updates jobs

**Structured Concurrency**:
- Parent cancellation propagates to children
- No orphaned coroutines
- Resource cleanup guaranteed

### Dispatcher Usage

**Dispatchers.Main**:
- StateFlow emissions
- UI operations
- iOS AVPlayer (UIKit requirement)
- Web operations

**Dispatchers.IO**:
- Android MediaPlayer operations
- Blocking I/O

### Position Update Pattern

```
while (isActive && isPlaying) {
    read position from platform
    emit to StateFlow
    delay(250ms)
}
```

Android/Web: Custom polling  
iOS: Native time observer

---

## Design Patterns

### Clean Architecture
**Purpose**: Separate concerns into layers  
**Benefit**: Testable, maintainable, scalable

### MVI (Model-View-Intent)
**Purpose**: Unidirectional data flow  
**Benefit**: Predictable, debuggable, testable

### Repository Pattern
**Purpose**: Abstract data sources  
**Benefit**: Business logic independent of data source

### Use Case Pattern
**Purpose**: Single-responsibility operations  
**Benefit**: Testable, reusable, clear

### Expect/Actual
**Purpose**: Platform-specific implementations  
**Benefit**: Type-safe, compile-time verified

### Observer Pattern
**Purpose**: Reactive state updates  
**Benefit**: Automatic UI updates, decoupled

---

## Error Handling

### Error Flow

```
Technical Error (Platform)
    ↓
MusicPlayerError (Domain)
    ↓
UIError (User-friendly)
    ↓
Error Banner (Visual)
```

### Error Categories

**NetworkError**: NoConnection, Timeout, ServerError, LoadFailed  
**TrackError**: InvalidUrl, UnsupportedFormat, CorruptedFile  
**PlayerError**: NoTrackLoaded, InvalidState, NotInitialized  
**PlatformError**: AndroidMediaPlayerError, IOSAVPlayerError, WebAudioError  
**PermissionError**: StoragePermissionDenied, AudioPermissionDenied

### Error Mapping

ErrorMapperRepository converts technical errors to user-friendly UIError:

- Title, message, icon, suggested action
- Recoverable vs non-recoverable
- Context-aware error messages

**Example**:  
`NetworkError.NoConnection` → UIError with "Check your internet connection" message

### Error Recovery

**Recoverable Errors**:
- Store last failed intent
- Retry button available
- Re-executes operation

**Non-Recoverable**:
- Dismiss only
- Manual action required

---

## Performance Considerations

### Memory Management
- Object pooling where possible
- Lazy initialization
- Always call release()
- StateFlow prevents leaks

### CPU Optimization
- 250ms update interval (balanced)
- State conflation
- Immutable state for Compose
- Structured concurrency

### Battery Impact
- Platform-optimized dispatchers
- Updates stop when paused
- Efficient time observers (iOS)

### Network Optimization
- Progressive streaming
- Platform handles buffering
- HTTPS for security
- CDN for fast delivery

---

## Scalability

The architecture supports easy extension:

**Adding Volume Control**:
1. Add volume to PlaybackPosition
2. Add setVolume() to AudioPlayer
3. Create SetVolumeUseCase
4. Add intent and UI

**Adding Playlists**:
1. Add a Playlist domain model
2. Create a playlist use cases
3. Update ViewModel state
4. Add playlist UI

**Adding Caching**:
1. Create CacheRepository
2. Wrap AudioPlayer
3. No changes to domain/presentation

**Multi-Module** (for large apps):
- :domain - Pure Kotlin
- :data - Implementations
- :presentation - ViewModels
- :ui - Compose components
- :android, :ios, :web - Platform apps

---

## Key Architectural Decisions

### Why Clean Architecture?
- Business logic testable in isolation
- Platform changes don't affect domain
- Easy to add features
- Clear boundaries

### Why MVI over MVVM?
- Explicit state changes
- Easy to trace bugs
- Single source of truth
- Time-travel debugging possible

### Why Expect/Actual?
- Compile-time verification
- Zero runtimes overhead
- Native API access
- Type-safe

### Why StateFlow over LiveData?
- Multiplatform compatible
- Coroutine-native
- Always has value
- Rich Flow operators

### Why Koin?
- KMP-compatible
- Simple setup
- No code generation
- Lazy initialization

### Why 250ms Updates?
- Smooth UI feedback
- Battery efficient
- No perceptible benefit faster
- Tested sweet spot

---

This architecture demonstrates production-quality Kotlin Multiplatform development with ~85% code sharing, platform-specific optimizations, and maintainable structure suitable for scaling to larger applications.