# LoopCount

An open-source, privacy-first Android application that tracks how many Instagram Reels you watch—running 100% locally on your device.

> **Disclaimer:** LoopCount is an independent open-source project and is not affiliated with, endorsed by, or connected to Instagram or Meta.

## The Problem
Short-form video feeds are engineered to be endless, making it effortless to lose track of time and consumption. LoopCount brings awareness back to your scrolling habits by counting your watched Reels in real time without relying on invasive tracking.

## Project Goals
- **Accurate Counting:** Reliably detect and count watched Reels while filtering out accidental swipes and home-feed scrolling.
- **Mindful Nudges (Optional):** Allow users to set a daily Reel limit with a non-intrusive floating emoji indicator that reacts to their progress.
- **Open-Source Ecosystem:** Maintain a clean, modular Kotlin architecture that welcomes community contributions and new features.

## How It Works
Because Android sandboxes apps from reading each other's internal state, LoopCount uses a scoped `AccessibilityService` restricted strictly to `com.instagram.android`. It monitors scroll events inside Instagram's full-screen Reels pager (`clips_viewer_view_pager`) and applies a debounce timer so only Reels you actually pause to watch are counted.

```mermaid
flowchart TD
    A[Scroll event from Instagram] --> B{Inside Reels viewer?}
    B -- No --> X[Ignore]
    B -- Yes --> C{New Reel index?}
    C -- No --> X
    C -- Yes --> D[Start / restart 2s watch timer]
    D --> E{Timer completed?}
    E -- "No (swiped away)" --> X
    E -- Yes --> F{Already counted in session?}
    F -- Yes --> X
    F -- No --> G[Increment Reel Count +1]
```

*Note: A viewing session automatically resets after 5 minutes of inactivity.*

## Modular Architecture
The project is structured into isolated Gradle modules to separate pure business logic from Android framework dependencies:

```mermaid
flowchart LR
    app[":app<br/>Jetpack Compose UI & Onboarding"] --> core[":core<br/>Domain Models & Counting Rules"]
    app --> data[":data<br/>Room Local Database"]
    app --> tracker[":tracker<br/>AccessibilityService & Overlay"]
    data --> core
    tracker --> core
```

## Roadmap & Status
| Feature | Status |
|---|---|
| Reels scroll detection & debounce counting (Logcat) | **Working Prototype** |
| Decouple counting state machine into `:core` | Planned |
| Local persistence with Room (`:data`) | Planned |
| Usage dashboard & daily target configuration | Planned |
| Prominent in-app Accessibility disclosure & onboarding | Planned |
| Opt-in floating emoji progress indicator | Planned |

## Floating Emoji Indicator (Proposed)
When enabled, a lightweight overlay drawn via `TYPE_ACCESSIBILITY_OVERLAY` (requiring no extra `SYSTEM_ALERT_WINDOW` permission) updates dynamically based on your daily limit:

| Daily Target Progress | Indicator |
|---|---|
| Below 50% | 😊 |
| 50% – 79% | 🙂 |
| 80% – 99% | 😬 |
| 100% or more | 🥵 |

## Privacy Guarantees
- **Zero Network Access:** The app does not request the `INTERNET` permission—your data never leaves your phone.
- **No Content Scraping:** Captions, usernames, videos, and messages are never read or stored.
- **Minimal Footprint:** Only timestamps and aggregated Reel counts are persisted locally.

## Getting Started

### Prerequisites
- **Android Studio** (Ladybug or newer recommended) with **JDK 17+**
- **Android SDK 37** installed via SDK Manager
- A physical Android device running **Android 8.0 (API 26)+** with **USB Debugging** enabled

### 1. Clone and Build via CLI
```bash
# Clone the repository
git clone [https://github.com/](https://github.com/)<your-username>/LoopCount.git
cd LoopCount

# Build the debug APK using the Gradle wrapper
./gradlew assembleDebug
```

### 2. Install & Run on Your Device
Connect your phone via USB and install the debug build:
```bash
# Install the debug APK directly via ADB
./gradlew installDebug

# Optional: Monitor live Reel counting logs in your terminal
adb logcat -s ReelLog
```
*(Alternatively, open the project in Android Studio, wait for Gradle sync to finish, and click **Run ▶**.)*

### 3. Enable the Accessibility Service
1. On your phone, open **Settings → Accessibility → Installed apps** (or **Downloaded apps**).
2. Select **LoopCount** and toggle the service **On**.
    - *Android 13+ Sideload Note:* If the toggle is restricted, go to **Settings → Apps → LoopCount → ⋮ (top-right menu) → Allow restricted settings**, then return to Accessibility settings.
3. Open Instagram, navigate to the **Reels** tab, and swipe through a few videos while watching `ReelLog` in Logcat.

## Known Limitations
- **Initial Reel:** The very first Reel loaded before any swipe gesture occurs is not currently counted.
- **Rapid Re-entry:** Closing and reopening Reels within the 5-minute session window may undercount if Instagram resets pager indexes.
- **Quick Exit:** Exiting the Reels tab within 2 seconds of swiping may still register the final Reel.
- **Upstream UI Changes:** Future Instagram updates may rename `clips_viewer_view_pager`, requiring a view ID update.

## Contributing
Contributions are welcome! Whether it's fixing bugs, improving detection edge cases, or building UI features from the roadmap:

1. **Discuss First:** Open an issue to propose your change or report a bug (especially for changes involving permissions).
2. **Fork & Branch:**
   ```bash
   git checkout -b feat/your-feature-name
   ```
3. **Follow Conventions:** Keep PRs focused, include unit tests for `:core` logic, and review `AGENTS.md` for architecture guidelines.
4. **Commit Format:** Use Conventional Commits (`feat:`, `fix:`, `docs:`, `refactor:`, `test:`).

## License
To be decided (evaluating **GPL-3.0** or **Apache-2.0**).