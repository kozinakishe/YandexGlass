# Yandex Glass

Android home-screen music widget for Yandex Music, designed around a 2×2 launcher footprint.

## Features
- Album artwork and current track/artist from Android media session metadata.
- Previous, play/pause and next controls through `MediaController`.
- Active-session and playback/metadata callbacks update the widget when the track changes.
- Dark translucent glass-inspired background, iridescent gradient highlights and rounded controls.
- Widget tap opens Yandex Music when installed.

## Install/build
This repository builds a debug APK with GitHub Actions:
1. Create a GitHub repository and upload the contents of this folder.
2. Open **Actions** and run **Build Android APK** (or push to `main`).
3. Download the `YandexGlass-debug-apk` artifact from the completed workflow run.
4. Install `app-debug.apk` on the phone. If Android asks, allow installs from the app used to open the APK.

For a local build, use Android Studio with JDK 17, Android SDK 35, Android Gradle Plugin 8.7.3 and Gradle 8.9; run `gradle assembleDebug`.

## First launch on OnePlus
1. Open Yandex Glass.
2. Tap **Разрешить доступ к уведомлениям** and enable Yandex Glass in Android's notification access screen.
3. Start Yandex Music and play a track.
4. Long-press the home screen → Widgets → Yandex Glass. Add the 2×2 widget.

If the widget is blank, confirm notification access is enabled and that Yandex Music is actively playing. OxygenOS battery restrictions may delay background callbacks; allow Yandex Glass to run in the background if the system offers that setting.

## Visual/technical notes
Android home-screen widgets use `RemoteViews`, which restricts rendering to a fixed set of native views. This build uses layered translucent gradients, highlights and rounded surfaces to create a glass-like look. It does not implement true real-time background blur or continuous animated color transitions; those effects require a live custom view/launcher surface rather than a standard Android app widget.
