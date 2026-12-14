# Contributing to LoopCount

Thank you for your interest in contributing to **LoopCount**! Whether you're fixing a bug, designing icons, writing unit tests, or building new modules, your contributions are welcome.

## Join the Community

Have questions, want to discuss architecture before opening a PR, or simply want to connect with other contributors?

- **Discord:** [Join the LoopCount Discord Server](https://discord.gg/wHvUZPZah)
- **Issues:** Browse [`good first issue`](https://github.com/arghadwip23/LoopCount/labels/good%20first%20issue) tickets to find beginner-friendly tasks.

---

## Core Project Principles

Before contributing code, please respect LoopCount's non-negotiable principles:

1. **100% Offline:** Never add `android.permission.INTERNET` or third-party analytics/network SDKs.
2. **Zero Content Scraping:** Never read, log, or store Instagram usernames, captions, DMs, or media content.
3. **Clean Module Boundaries:** Keep pure Kotlin business logic isolated from Android framework APIs whenever possible.

---

## Project Structure

```text
LoopCount/
├── app/        # UI layer, onboarding, accessibility disclosures, and settings
├── tracker/    # Scoped AccessibilityService and Instagram UI node detection
├── core/       # (Planned) Pure Kotlin counting state machine and debounce logic
└── data/       # (Planned) Local persistence layer powered by Room
```

---

## Getting Started

Follow these steps to set up your local development environment.

### 1. Fork and Clone

Fork the repository on GitHub, then clone your fork:

```bash
git clone https://github.com/<your-username>/LoopCount.git
cd LoopCount
```

### 2. Open in Android Studio

- Open the project in the latest stable version of Android Studio.
- Ensure JDK 17 or later is configured.
- Allow Gradle to sync successfully.
- Build the debug APK:

```bash
./gradlew assembleDebug
```

### 3. Create a Feature Branch

Create a separate branch for your changes:

```bash
git checkout -b feat/your-feature-name
```

---

## Pull Request Guidelines

To keep contributions easy to review and maintain, please follow these guidelines:

- **Small and Focused:** Keep pull requests focused on a single issue or feature.
- **Discuss Before Major Changes:** For larger architectural changes, comment on the relevant issue or discuss your proposal in Discord before implementation.
- **Include Screenshots or GIFs:** If your PR modifies the UI, settings, or floating overlay, attach before-and-after screenshots or a short screen recording.
- **Clear Commit Messages:** Use descriptive commit messages that explain the purpose of your changes.

Examples:

```text
feat: add emoji mood preview slider
fix: handle rapid scroll debounce
docs: update setup instructions
```

---

## License

By contributing to LoopCount, you agree that your contributions will be licensed under the **GNU General Public License v3.0 (GPL-3.0)**.

Thank you for helping make LoopCount better!