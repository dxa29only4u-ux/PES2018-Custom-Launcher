# PES 2018 Custom Hub

An independently written Android companion app for the installed PES 2018 JP package `com.pes2018.purple`.

## Features

- Detects the installed PES 2018 JP package and shows its app version.
- Opens the game's exported official launcher. It does not try to start the private `PesActivity` directly.
- Imports a URL shared from a browser or pasted from the clipboard.
- Validates direct HTTPS URLs and queues downloads with Android's system `DownloadManager`.
- Shows the latest download's progress/result and opens the Android Downloads screen.
- Builds a debug APK through GitHub Actions.

## Important URL-capture limitation

This app does **not** silently intercept or decrypt the original game's HTTPS network traffic. Android apps cannot read another app's private HTTPS request contents. To use the downloader, share the URL from the browser to **PES 2018 Custom Hub**, or copy the direct HTTPS link and use **Paste Link from Clipboard**. A web page that only triggers an app deep-link after verification may not expose its final file URL through Share; in that case this companion cannot recover the hidden URL by itself.

The downloader accepts direct HTTPS URLs. It does not bypass browser verification, authentication, access controls, or signed-link expiry. Downloads are saved to the public Android Downloads directory.

## Launch limitation

The supplied game APK declares `com.pes2018.port.PesActivity` as `android:exported="false"` in process `:game`. Android blocks a separate app from starting that activity directly. This companion therefore opens the official exported launcher and leaves game validation, save backup, patch preparation, and gameplay startup to the original app.

This project does not modify, bundle, or redistribute the original game APK or game assets.

## Build

Requires JDK 17, Android SDK Platform 35, Build Tools 35.0.0, and Gradle 8.9.

```bash
gradle --no-daemon clean assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## GitHub Actions

Open **Actions → Android build**. Download `pes2018-custom-launcher-debug-apk` from a completed run.

See [analysis/reverse-engineering.md](analysis/reverse-engineering.md) for static-analysis notes.

Independent community project; not affiliated with KONAMI or the original app authors.
