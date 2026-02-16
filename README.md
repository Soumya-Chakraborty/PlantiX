# PlantiX

[![Android CI](https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/android-ci.yml/badge.svg)](https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/android-ci.yml)
[![CodeQL](https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/codeql.yml/badge.svg)](https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/codeql.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android-3DDC84)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-7F52FF)](https://kotlinlang.org)
[![Min SDK](https://img.shields.io/badge/Min%20SDK-24-blue)](app/build.gradle.kts)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-36-blue)](app/build.gradle.kts)

Production-ready Android app for on-device plant disease detection using TensorFlow Lite and Jetpack Compose.

## Why PlantiX
- Real-time leaf disease analysis from camera or gallery
- Fully offline inference (no network required for prediction)
- Production-hardened release configuration (minification, resource shrinking, lint gates)
- Repository-grade engineering standards (CI, templates, security policy, contribution workflow)

## Supported Disease Classes
- Early Blight
- Late Blight
- Healthy

## Tech Stack
- Kotlin
- Jetpack Compose (UI)
- AndroidX Navigation
- CameraX
- TensorFlow Lite (on-device inference)
- Gradle Kotlin DSL

## Project Structure
- `app/src/main/java/com/example/plantix` app source
- `app/src/main/assets` TensorFlow Lite models and labels
- `.github/workflows` CI and security workflows
- `app/proguard-rules.pro` release shrinker rules

## Quick Start
1. Clone the repository.
2. Open it in Android Studio.
3. Let Gradle sync finish.
4. Run on Android device/emulator (API 24+).

```bash
git clone https://github.com/Soumya-Chakraborty/PlantiX.git
cd PlantiX
./gradlew --no-daemon --stacktrace :app:assembleDebug
```

## Quality Gates
Run before opening a pull request:

```bash
./gradlew --no-daemon --stacktrace :app:lintDebug :app:testDebugUnitTest :app:assembleRelease
```

## Production Build Notes
- `release` build type uses:
  - `minifyEnabled=true`
  - `shrinkResources=true`
  - `debuggable=false`
- Cleartext traffic is disabled in manifest.
- Backup/data extraction behavior is explicitly restricted.
- Runtime logging is gated for release safety.

## Repository Standards
This repository includes:
- CI pipeline: `.github/workflows/android-ci.yml`
- Code scanning: `.github/workflows/codeql.yml`
- Dependency automation: `.github/dependabot.yml`
- Contribution process: `CONTRIBUTING.md`
- Security reporting policy: `SECURITY.md`
- Conduct and collaboration rules: `CODE_OF_CONDUCT.md`
- Changelog discipline: `CHANGELOG.md`

## Contributing
See `CONTRIBUTING.md` for setup, branch flow, and PR requirements.

## Security
See `SECURITY.md` for vulnerability reporting.

## License
MIT License. See `LICENSE`.
