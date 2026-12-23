<div align="center">
  <img src="app/src/main/assets/icons/app_icon.png" alt="EasyLauncher Android Logo" width="112" />
  <h1>EasyLauncher Android</h1>
  <p><strong>Open Source Retro Game &amp; Emulator Frontend for Android (Kotlin / Jetpack Compose)</strong></p>
  <p>
    <a href="https://github.com/matteo0984/EasyLauncher-Android/releases/latest">
      <img src="https://img.shields.io/badge/Download-v2.0%20APK-3ddc84?style=for-the-badge&logo=android" alt="Download v2.0 APK" />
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

**EasyLauncher Android** is the mobile &amp; handheld companion to **[EasyLauncher for Windows](https://github.com/matteo0984/EasyLauncher)**, built natively in **Kotlin** and **Jetpack Compose** (Material 3).  
Think of **EasyLauncher Windows as your central hub**: you organize, scrape, translate, and customize your entire ROM library once on PC, then **selectively export** only the platforms or individual games you want into a ZIP and import them here — **with zero need to re-configure or re-scrape individual games on Android**.

<div align="center">
  <img src="docs/screenshots/android_platforms.png" alt="Platforms View" width="24%" />
  <img src="docs/screenshots/android_games.png" alt="Game Covers Grid" width="24%" />
  <img src="docs/screenshots/android_detail.png" alt="Game Details" width="24%" />
  <img src="docs/screenshots/android_import.png" alt="Import from EasyLauncher Windows" width="24%" />
</div>

## Key Features

- **Seamless Windows Hub → Android Import:** Import selective ZIP backups exported from EasyLauncher Windows. New platforms are placed cleanly in `/EasyLauncherAndroid/<Platform>/` in shared internal storage, while existing platforms automatically integrate new ROMs into their configured folder without duplicates — keeping all covers, logos, screenshots, videos, descriptions, favorites, and stats intact.
- **Dynamic Grid (`L1 / R1`) &amp; Controller Navigation:** Resize the game grid on the fly with `L1 / R1` or the stepped slider and navigate smoothly with gamepad, touch, or keyboard.
- **Platform &amp; ROM Library Management:** Scan ROM folders via Android Storage Access Framework (SAF), organize platforms with built-in console icons, and manage favorite folders.
- **Built-in Scraping &amp; RetroAchievements:** Download covers, logos, screenshots, videos, and metadata directly on Android when needed, with description translation and RetroAchievements trophy sync.
- **Direct Emulator Launching &amp; 5 Languages:** Launch ROMs directly into external Android emulators with support for **English / Italiano / Français / Español / Deutsch**.

## Download Pre-Built App (APK)

1. Go to the **[Releases](https://github.com/matteo0984/EasyLauncher-Android/releases)** page.
2. Download **`EasyLauncher-release.apk`** on your Android device.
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

> **Disclaimer:** All game titles, box art, and logos shown in screenshots belong to their respective owners and are used solely to demonstrate the frontend UI. This repository does not include any ROMs, BIOS, or copyrighted game files.
