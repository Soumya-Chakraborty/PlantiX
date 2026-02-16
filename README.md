<h1 align="center">PlantiX</h1>
<p align="center">
Production-grade Android application for offline plant disease detection using TensorFlow Lite.
</p>

<p align="center">
  <a href="https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/android-ci.yml"><img src="https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/android-ci.yml/badge.svg" alt="Android CI"></a>
  <a href="https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/codeql.yml"><img src="https://github.com/Soumya-Chakraborty/PlantiX/actions/workflows/codeql.yml/badge.svg" alt="CodeQL"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-green.svg" alt="License MIT"></a>
  <a href="https://developer.android.com/"><img src="https://img.shields.io/badge/Platform-Android-3DDC84" alt="Platform Android"></a>
  <a href="https://kotlinlang.org"><img src="https://img.shields.io/badge/Kotlin-2.0.21-7F52FF" alt="Kotlin"></a>
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Min%20SDK-24-0A66C2" alt="Min SDK"></a>
  <a href="app/build.gradle.kts"><img src="https://img.shields.io/badge/Target%20SDK-36-0A66C2" alt="Target SDK"></a>
  <a href=".github/dependabot.yml"><img src="https://img.shields.io/badge/Dependencies-Automated-1f6feb" alt="Dependabot"></a>
</p>

## Overview
PlantiX delivers fast, offline-first disease analysis for plant leaves, combining CameraX capture, on-device ML inference, and a modern Jetpack Compose interface.

## Table of Contents
- [Overview](#overview)
- [Highlights](#highlights)
- [Product Goals](#product-goals)
- [Use Cases](#use-cases)
- [Supported Classes](#supported-classes)
- [Tech Stack](#tech-stack)
- [Architecture Snapshot](#architecture-snapshot)
- [Inference Pipeline](#inference-pipeline)
- [Quick Start](#quick-start)
- [Engineering Quality Gates](#engineering-quality-gates)
- [Production Notes](#production-notes)
- [SNORT Analysis](#snort-analysis)
- [Repository Standards](#repository-standards)
- [Research References](#research-references)
- [Contributing](#contributing)
- [Security](#security)
- [License](#license)

## Highlights
- Offline, on-device TensorFlow Lite inference
- Camera and gallery input support
- Release hardening with minification and resource shrinking
- Security-focused defaults (cleartext off, backup restricted)
- CI quality gates for lint, tests, and release build
- Repository standards with contribution and security workflows

## Product Goals
- Deliver accurate leaf disease detection with low latency on mid-range Android devices
- Keep user data on-device by default and avoid unnecessary network operations
- Maintain a clean release pipeline with repeatable quality gates
- Support maintainable iteration through standards-based repository workflows

## Use Cases
- Farmer captures a leaf image in low-connectivity areas and gets immediate diagnosis support
- Agronomy student uploads gallery images to evaluate common potato leaf conditions
- Developer/researcher iterates on model versions and validates behavior with app UI quickly

## Supported Classes
| Class | Status |
| --- | --- |
| Early Blight | Supported |
| Late Blight | Supported |
| Healthy | Supported |

## Tech Stack
| Layer | Technology |
| --- | --- |
| Language | Kotlin |
| UI | Jetpack Compose |
| Navigation | AndroidX Navigation Compose |
| Camera | CameraX |
| ML | TensorFlow Lite |
| Build | Gradle Kotlin DSL |

## Architecture Snapshot
- `ui/` Compose screens and presentation state
- `ml/` model loading, preprocessing, and inference
- `utils/` bitmap processing and structured logging
- `assets/` TFLite models and label metadata

## Inference Pipeline
1. Acquire image from CameraX capture flow or Android photo picker.
2. Decode and optimize bitmap (sampling/orientation/size controls).
3. Apply leaf-gate model to reject non-plant images where applicable.
4. Run disease classifier ensemble on valid leaf image input.
5. Aggregate predictions and confidence thresholds for final result.
6. Render diagnosis and care guidance in Compose UI.

## Quick Start
```bash
git clone https://github.com/Soumya-Chakraborty/PlantiX.git
cd PlantiX
./gradlew --no-daemon --stacktrace :app:assembleDebug
```

Run on Android API 24+ from Android Studio or CLI.

## Engineering Quality Gates
```bash
./gradlew --no-daemon --stacktrace :app:lintDebug :app:testDebugUnitTest :app:assembleRelease
```

## Production Notes
- `release` is configured with:
  - `minifyEnabled=true`
  - `shrinkResources=true`
  - `debuggable=false`
- Runtime logging is restricted for release safety
- Cleartext traffic is disabled in `AndroidManifest.xml`
- Backup/data extraction paths are explicitly denied

## SNORT Analysis
This repository uses a SNORT-style product/security review lens:

| Dimension | Current State | Action |
| --- | --- | --- |
| **S — Strengths** | Offline inference, release hardening, CI, CodeQL, dependency automation | Keep quality gates mandatory for PR merge |
| **N — Needs** | Broader test depth (UI/instrumentation), release signing automation | Add instrumentation suite and secure signing workflow |
| **O — Opportunities** | Model upgrades, multilingual UX, diagnostics telemetry (privacy-safe) | Versioned model rollout and benchmark tracking |
| **R — Risks** | Dataset domain shift, false positives in real-world images, stale dependencies | Expand real-world validation set and scheduled dependency upgrades |
| **T — Threats** | Supply chain risk, insecure release process, misconfiguration drift | Enforce branch protections, signed releases, periodic security audits |

Operational interpretation:
- The project is production-ready for controlled deployment.
- It still requires release operations maturity (signing/governance/testing depth) for full enterprise-grade scale.

## Repository Standards
- CI workflow: `.github/workflows/android-ci.yml`
- Security scan: `.github/workflows/codeql.yml`
- Dependency automation: `.github/dependabot.yml`
- Contribution guide: `CONTRIBUTING.md`
- Security policy: `SECURITY.md`
- Code of conduct: `CODE_OF_CONDUCT.md`
- Changelog: `CHANGELOG.md`

## Research References
The current implementation and model documentation in `app/src/main/assets/POTATO_DISEASE_DETECTION_ANDROID_GUIDE.md` indicate use of EfficientNetB3 with PlantVillage data, plus ImageNet labels for leaf gating. The core references are:

1. Tan, M., & Le, Q. V. (2019). *EfficientNet: Rethinking Model Scaling for Convolutional Neural Networks*. ICML 2019.  
   Link: https://arxiv.org/abs/1905.11946

2. Hughes, D. P., & Salathé, M. (2015). *An open access repository of images on plant health to enable the development of mobile disease diagnostics*.  
   Link: https://arxiv.org/abs/1511.08060

3. Mohanty, S. P., Hughes, D. P., & Salathé, M. (2016). *Using Deep Learning for Image-Based Plant Disease Detection*. *PLOS ONE*, 11(1): e0146761.  
   DOI: https://doi.org/10.1371/journal.pone.0146761

4. Deng, J., Dong, W., Socher, R., Li, L.-J., Li, K., & Fei-Fei, L. (2009). *ImageNet: A Large-Scale Hierarchical Image Database*. CVPR 2009.  
   DOI: https://doi.org/10.1109/CVPR.2009.5206848

## Contributing
See `CONTRIBUTING.md` before opening pull requests.

## Security
See `SECURITY.md` for responsible vulnerability reporting.

## License
MIT License. See `LICENSE`.
