# Mari Launcher

[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A lightweight, privacy-focused Android home screen for multimedia tablets, inspired by Gran Canaria. No ads, tracking or Internet permission in the launcher itself.

[Documentación en español](LEEME.md)

## Real device preview

![Mari running on a Samsung Galaxy Tab A7](capturas/Tablet-real.jpg)

## Features

- Landscape-first interface, four customizable favorites and an app drawer.
- Custom wallpaper, clock, battery and Wi-Fi indicators.
- Touch, keyboard and directional remote navigation.
- Native Java; Android 10+; no root or bootloader unlocking required.
- Tested on a Galaxy Tab A7 SM-T500 running Android 12. One memory snapshot measured approximately 55 MiB PSS.

## Installation

Download the APK from Releases once published, install it, then select Mari as your default home app in Android settings. Keep the original launcher available as a fallback.

## Build

Use Android Studio with JDK 17, Gradle 8.9 and Android SDK 35, or run `gradle :app:assembleDebug` with those tools installed. The debug package uses the `.dev` suffix. On Linux, `bash compilar.sh` provides a direct build with Android Build Tools 35.0.0, JDK 17/21, zip and OpenSSL. Keep signing keys private. See the Spanish documentation for details.

## Privacy and streaming

Mari launches installed apps; it does not stream content itself or change DRM. Streaming availability, quality and subscriptions depend on each provider. Third-party names and marks identify their respective apps and are not licensed under MIT. The landscape was generated for this project.

## License

Source code and project documentation: [MIT](LICENSE). Third-party trademarks remain the property of their respective owners. Contributions are welcome.
