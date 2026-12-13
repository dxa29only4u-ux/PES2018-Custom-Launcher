# PES 2018 Custom Hub

An independently written Android companion launcher for the PES 2018 JP package `com.pes2018.purple`.

## Features
- Detects whether PES 2018 JP is installed and displays its version.
- Opens the game's exported launcher entry point.
- Opens Android App Info and copies the package name.
- GitHub Actions builds a debug APK on pushes, pull requests, and manual runs.

## Launch limitation
The supplied APK declares `com.pes2018.port.PesActivity` as `android:exported="false"` in process `:game`. Android blocks a separate app from starting that activity directly. This companion therefore opens the official exported launcher and leaves validation, save backup, patch preparation, and gameplay startup to the original app.

This project does not modify, bundle, or redistribute the original game APK or game assets.

## Build
Requires JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Gradle 8.7.

```bash
gradle --no-daemon clean assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions
Open **Actions → Android build**. Download the artifact named `pes2018-custom-launcher-debug-apk` from a completed run.

See [analysis/reverse-engineering.md](analysis/reverse-engineering.md) for static-analysis notes.

Independent community project; not affiliated with KONAMI or the original app authors.