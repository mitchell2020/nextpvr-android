# NextPVR Guide (NextPVRApp)

A lightweight, modern Android companion application for **NextPVR**, providing a streamlined TV guide and interface wrapped in a native Android shell.

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Language-Kotlin-7F52FF?logo=kotlin&logoColor=white)
![Build Status](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=github-actions&logoColor=white)

## 📱 Overview

NextPVR Guide (`com.nextpvr.guide`) is designed as a hybrid Android application. It pairs a native Kotlin wrapper (`MainActivity.kt`) with a rich, self-contained HTML5/JavaScript frontend (`app/src/main/assets/index.html`) to deliver a fast, responsive TV guide experience without the overhead of heavy cross-platform frameworks.

## ✨ Features

- **Integrated TV Guide:** Browse and interact with your NextPVR guide through an embedded web interface.
- **Lightweight Native Shell:** Fast startup and minimal footprint powered by Kotlin.
- **Automated CI/CD:** Pre-configured GitHub Actions workflows for building the APK and generating release keystores.
- **Adaptive App Icon:** Includes adaptive mipmap icons (`ic_launcher`) and custom theming for modern Android versions.

## 📂 Project Structure

```text
NextPVRApp/
├── .github/
│   └── workflows/
│       ├── build.yml                # Automated Android build pipeline
│       └── create-keystore.yml      # Workflow to generate a release keystore
├── app/
│   ├── build.gradle.kts             # App-level Gradle configuration
│   └── src/main/
│       ├── AndroidManifest.xml      # App permissions & activity declarations
│       ├── assets/
│       │   └── index.html           # Embedded TV Guide frontend
│       ├── java/com/nextpvr/guide/
│       │   └── MainActivity.kt      # Native WebView host & Android lifecycle
│       └── res/                     # Adaptive icons, strings, colors, & themes
├── build.gradle.kts                 # Root Gradle build script
├── gradle.properties                # Project-wide Gradle settings
└── settings.gradle.kts              # Module definitions
```

## 🚀 Getting Started

### Prerequisites

- [Android Studio](https://developer.android.com/studio) (Iguana or newer recommended)
- JDK 17+
- An active **NextPVR** server on your network (or accessible remotely)

### Building Locally

1. **Clone the repository:**
   ```bash
   git clone https://github.com/<your-username>/NextPVRApp.git
   cd NextPVRApp
   ```

2. **Open in Android Studio:**
   Open the root `NextPVRApp` directory in Android Studio and allow Gradle to sync automatically.

3. **Run on a Device or Emulator:**
   Select your target Android device/emulator and click **Run** (`Shift + F10`), or build from the command line:
   ```bash
   ./gradlew assembleDebug
   ```
   The compiled debug APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

## ⚙️ CI/CD & Signing

This repository includes two GitHub Actions workflows in `.github/workflows/`:

- **`build.yml`**: Automatically compiles the Android project on push/pull request.
- **`create-keystore.yml`**: A utility workflow to help generate a signing keystore for creating signed release builds.

## 🤝 Contributing

Contributions are welcome! If you'd like to improve the UI in `index.html` or enhance the native capabilities in `MainActivity.kt`:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is open source. Please add a `LICENSE` file (such as MIT or Apache 2.0) to specify how others may use and distribute this software.