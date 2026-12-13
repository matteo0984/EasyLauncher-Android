<div align="center">
  <img src="app/src/main/assets/icons/app_icon.png" alt="EasyLauncher Android Logo" width="112" />
  <h1>EasyLauncher Android</h1>
  <p><strong>Open Source Retro Game &amp; Emulator Frontend for Android (Kotlin / Jetpack Compose)</strong></p>
  <p>
    <a href="https://github.com/matteo0984/EasyLauncher-Android/releases/latest">
      <img src="https://img.shields.io/badge/Download-v1.0%20APK-3ddc84?style=for-the-badge&logo=android" alt="Download v1.0 APK" />
    </a>
    <img src="https://img.shields.io/badge/License-MIT%20Open%20Source-3fb950?style=for-the-badge" alt="MIT License" />
    <img src="https://img.shields.io/badge/Platform-Android%208.0%2B%20(API%2026%2B)-3ddc84?style=for-the-badge&logo=android" alt="Android" />
    <a href="https://github.com/matteo0984/EasyLauncher">
      <img src="https://img.shields.io/badge/Desktop-EasyLauncher%20for%20Windows-f58a1f?style=for-the-badge&logo=windows" alt="EasyLauncher Windows" />
    </a>
  </p>
  <p><strong>English</strong> · <a href="README_IT.md">🇮🇹 Italiano</a></p>
</div>

---

> 💻 **Looking for the PC version?** Check out **[EasyLauncher for Windows](https://github.com/matteo0984/EasyLauncher)** (100% portable Python / PySide6 desktop frontend).

---

## What is EasyLauncher Android?

**EasyLauncher Android** is the Android companion/port of **[EasyLauncher](https://github.com/matteo0984/EasyLauncher)**, built natively in **Kotlin** and **Jetpack Compose** (Material 3).  
It lets you organize your retro ROM library by platform, scrape covers and game metadata, manage favorites, and launch your games directly through installed Android emulators.

<div align="center">
  <img src="docs/screenshots/android_platforms.png" alt="Platforms View" width="31%" />
  <img src="docs/screenshots/android_games.png" alt="Game Covers Grid" width="31%" />
  <img src="docs/screenshots/android_detail.png" alt="Game Details" width="31%" />
</div>

## Key Features

- **Native Jetpack Compose UI:** Modern Material 3 interface designed for phones, tablets, and Android handhelds.
- **Platform & ROM Library Management:** Scan ROM folders via Android Storage Access Framework (SAF), organize platforms with built-in console icons, and manage favorite folders.
- **Metadata & Cover Scraping:** Fetch game titles, covers, descriptions, genres, release years, developers, and publishers with built-in description translation.
- **Direct Emulator Launching:** Launch ROMs directly into external Android emulators.
- **Multi-Language Support:** Built-in localization via `AppStrings.kt`.

## Download Pre-Built App (APK)

1. Go to the **[Releases](https://github.com/matteo0984/EasyLauncher-Android/releases)** page.
2. Download **`EasyLauncher.apk`** on your Android device.
3. Open the APK file to install (enable *"Install from unknown sources"* if prompted).

## Build from Source

### Requirements
- **Android Studio** (or JDK 17 + Android SDK 36)

### Build APK
```bash
git clone https://github.com/matteo0984/EasyLauncher-Android.git
cd EasyLauncher-Android
./gradlew assembleDebug
```
On Windows PowerShell:
```powershell
.\gradlew.bat assembleDebug
```
The output APK is copied to `app/build/outputs/apk/debug/EasyLauncher.apk`.

## Project Structure

| File / Folder | Description |
| :--- | :--- |
| `app/src/main/kotlin/com/easylauncher/android/` | Application entry point, navigation, and Compose UI |
| `data/` | Repository, ROM scanning, metadata/cover scraper, and emulator launcher |
| `ui/main/` | Main screen & ViewModel |
| `app/src/main/assets/icons/` | App icon and built-in platform icon set |

## Related Projects

- **[EasyLauncher (Windows)](https://github.com/matteo0984/EasyLauncher)** — Open Source 100% Portable Retro Game &amp; Emulator Frontend for Windows.

## License

Released under the **[MIT License](LICENSE)**.
