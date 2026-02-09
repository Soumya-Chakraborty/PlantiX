# PlantiX

PlantiX is an Android application designed to detect plant diseases using machine learning. It leverages an on-device TensorFlow Lite model to classify plant health status in real-time.

## Features

- **Real-time Disease Detection**: Capture or select images of plant leaves to instantly analyze their health.
- **Offline Capability**: Uses an embedded TFLite model, requiring no internet connection for inference.
- **Simple UI**: Easy-to-use interface for quick diagnosis.

## Supported Classes

The current model is trained to detect the following conditions:
- **Early Blight**
- **Late Blight**
- **Healthy**

## Tech Stack

- **Language**: Kotlin
- **ML Framework**: TensorFlow Lite
- **UI**: Android XML / Jetpack Compose (Inferred)
- **Architecture**: MVVM (Inferred)

## Setup

1. Clone the repository:
   ```bash
   git clone https://github.com/Soumya-Chakraborty/PlantiX.git
   ```
2. Open the project in **Android Studio**.
3. Let Gradle sync and build the project.
4. Run the app on an Android device or emulator.

## License

[Add License Here]
