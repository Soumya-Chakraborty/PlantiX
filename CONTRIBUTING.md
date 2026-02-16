# Contributing Guide

## Development setup
1. Install Android Studio (latest stable) and Android SDK 36.
2. Clone the repo.
3. Open in Android Studio and allow Gradle sync.
4. Use a physical device or emulator (API 24+).

## Branching
- Create feature branches from `main`.
- Keep commits focused and atomic.
- Use clear commit messages.

## Local quality gates
Run before opening a PR:

```bash
./gradlew --no-daemon --stacktrace :app:lintDebug :app:testDebugUnitTest :app:assembleRelease
```

## Pull requests
- Fill in `.github/pull_request_template.md`.
- Attach screenshots for UI changes.
- Mention any behavior changes and migration impact.

## Coding standards
- Kotlin style: official style (`kotlin.code.style=official`).
- Prefer small composables and testable ViewModel logic.
- Avoid logging sensitive user data.

## Security
If your change touches authentication, storage, permissions, or dependencies,
include a short security impact note in the PR description.
