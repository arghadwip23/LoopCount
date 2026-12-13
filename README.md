<div align="center">

# LoopCount

**An open-source, privacy-first Android application that tracks how many Instagram Reels you watch—running 100% locally on your device.**

[![License: GPL v3](https://img.shields.io/badge/License-GPLv3-blue.svg?style=for-the-badge)](https://www.gnu.org/licenses/gpl-3.0)
[![Platform](https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026)-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com)
[![Language](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Release](https://img.shields.io/github/v/release/arghadwip23/LoopCount?include_prereleases&style=for-the-badge&color=orange)](https://github.com/arghadwip23/LoopCount/releases)
[![PRs Welcome](https://img.shields.io/badge/PRs-Welcome-brightgreen.svg?style=for-the-badge)](https://github.com/arghadwip23/LoopCount/pulls)

[![GitHub Stars](https://img.shields.io/github/stars/arghadwip23/LoopCount?style=social)](https://github.com/arghadwip23/LoopCount/stargazers)
[![GitHub Forks](https://img.shields.io/github/forks/arghadwip23/LoopCount?style=social)](https://github.com/arghadwip23/LoopCount/network/members)
[![GitHub Issues](https://img.shields.io/github/issues/arghadwip23/LoopCount?style=social)](https://github.com/arghadwip23/LoopCount/issues)

</div>

> **Disclaimer:** LoopCount is an independent open-source project and is not affiliated with, endorsed by, or connected to Instagram or Meta.

---

## Table of Contents
- [Why LoopCount?](#why-loopcount)
- [Privacy Guarantees](#privacy-guarantees)
- [How It Works](#how-it-works)
- [Project Architecture](#project-architecture)
- [Roadmap & Status](#roadmap--status)
- [Getting Started](#getting-started)
- [Known Limitations](#known-limitations)
- [Contributing](#contributing)
- [License](#license)

---

## Why LoopCount?

Short-form video feeds are engineered to be endless, making it effortless to lose track of time. **LoopCount** brings awareness back to your scrolling habits by counting watched Reels in real time without invasive permissions, analytics SDKs, or cloud syncing.

* **Accurate Counting:** Filters out accidental swipes and home-feed scrolling using debounce logic.
* **Mindful Nudges:** Optional daily Reel limits paired with a reactive floating emoji overlay.
* **Modular Codebase:** Built as a multi-module Kotlin project separating Android framework dependencies from core business logic.

---

## Privacy Guarantees

| Guarantee | Implementation Detail |
| :--- | :--- |
| **Zero Network Access** | Does **not** declare `android.permission.INTERNET` in `AndroidManifest.xml`. Data never leaves your device. |
| **No Content Scraping** | Captions, usernames, video content, and DMs are never read, parsed, or stored. |
| **Minimal Footprint** | Only timestamps and aggregated Reel counts are persisted locally. |

---

## How It Works

Because Android sandboxes applications from inspecting each other's internal state, LoopCount uses a scoped `AccessibilityService` restricted strictly to `com.instagram.android`:

1. **View Pager Detection:** Listens for scroll events exclusively inside Instagram's full-screen Reels container (`clips_viewer_view_pager`).
2. **Debounce Filtering:** Applies a dwell-time threshold so rapid skips are ignored and only Reels you pause to watch are incremented.
3. **Session Management:** Automatically resets an active viewing session after **5 minutes** of inactivity.

### Floating Emoji Indicator (In Development)
When enabled, a lightweight overlay drawn via `TYPE_ACCESSIBILITY_OVERLAY` (requiring **no** extra `SYSTEM_ALERT_WINDOW` permission) reacts dynamically to your daily target:

| Daily Target Progress | Indicator |
| :--- | :---: |
| Below 50% | 😊 |
| 50% – 79% | 🙂 |
| 80% – 99% | 😬 |
| 100% or more | 🥵 |

---

## Project Architecture

LoopCount separates Android framework dependencies from pure business logic across isolated Gradle modules:

```text
LoopCount/
├── app/        # UI layer, onboarding, accessibility disclosures, and settings
├── tracker/    # Scoped AccessibilityService and Instagram UI node detection
├── core/       # (Planned) Pure Kotlin counting state machine & debounce logic
└── data/       # (Planned) Local persistence layer powered by Room