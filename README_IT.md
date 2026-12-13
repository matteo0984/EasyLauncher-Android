<div align="center">
  <img src="app/src/main/assets/icons/app_icon.png" alt="EasyLauncher Android Logo" width="112" />
  <h1>EasyLauncher Android</h1>
  <p><strong>Frontend Open Source per Emulatori e Collezioni Retro su Android (Kotlin / Jetpack Compose)</strong></p>
  <p>
    <a href="https://github.com/matteo0984/EasyLauncher-Android/releases/latest">
      <img src="https://img.shields.io/badge/Download-v1.0%20APK-3ddc84?style=for-the-badge&logo=android" alt="Download v1.0 APK" />
    </a>
    <img src="https://img.shields.io/badge/Licenza-MIT%20Open%20Source-3fb950?style=for-the-badge" alt="MIT License" />
    <img src="https://img.shields.io/badge/Piattaforma-Android%208.0%2B%20(API%2026%2B)-3ddc84?style=for-the-badge&logo=android" alt="Android" />
    <a href="https://github.com/matteo0984/EasyLauncher">
      <img src="https://img.shields.io/badge/Desktop-EasyLauncher%20per%20Windows-f58a1f?style=for-the-badge&logo=windows" alt="EasyLauncher Windows" />
    </a>
  </p>
  <p><a href="README.md">🇬🇧 English</a> · <strong>🇮🇹 Italiano</strong></p>
</div>

---

> 💻 **Cerchi la versione per PC?** Scopri **[EasyLauncher per Windows](https://github.com/matteo0984/EasyLauncher)** (frontend desktop 100% portatile in Python / PySide6).

---

## Cos'è EasyLauncher Android?

**EasyLauncher Android** è la versione Android di **[EasyLauncher](https://github.com/matteo0984/EasyLauncher)**, sviluppata nativamente in **Kotlin** e **Jetpack Compose** (Material 3).  
Ti permette di organizzare la tua libreria di ROM per piattaforma, scaricare copertine e metadati, gestire i preferiti e avviare i giochi direttamente negli emulatori Android installati.

<div align="center">
  <img src="docs/screenshots/android_platforms.png" alt="Vista Piattaforme" width="31%" />
  <img src="docs/screenshots/android_games.png" alt="Griglia Copertine Giochi" width="31%" />
  <img src="docs/screenshots/android_detail.png" alt="Dettagli Gioco" width="31%" />
</div>

## Funzionalità Principali

- **Interfaccia Nativa Jetpack Compose:** Design moderno Material 3 adatto a smartphone, tablet e console portatili Android.
- **Gestione Piattaforme e ROM:** Scansione delle cartelle ROM tramite Storage Access Framework (SAF), icone console integrate e cartelle Preferiti.
- **Scraping Metadati e Copertine:** Scarica titoli, copertine, descrizioni, generi, anno di uscita, sviluppatore ed editore con traduzione integrata delle trame.
- **Avvio Diretto Emulatori:** Lancia le ROM direttamente negli emulatori Android configurati.
- **Supporto Multilingua:** Localizzazione integrata tramite `AppStrings.kt`.

## Scarica l'App già Compilata (APK)

1. Vai alla pagina **[Releases](https://github.com/matteo0984/EasyLauncher-Android/releases)**.
2. Scarica **`EasyLauncher.apk`** sul tuo dispositivo Android.
3. Apri il file APK per installarlo (se richiesto, consenti l'installazione da origini sconosciute).

## Compilazione da Sorgente

### Requisiti
- **Android Studio** (oppure JDK 17 + Android SDK 36)

### Compilare l'APK
```bash
git clone https://github.com/matteo0984/EasyLauncher-Android.git
cd EasyLauncher-Android
./gradlew assembleDebug
```
Su Windows PowerShell:
```powershell
.\gradlew.bat assembleDebug
```
L'APK compilato viene salvato in `app/build/outputs/apk/debug/EasyLauncher.apk`.

## Progetti Correlati

- **[EasyLauncher (Windows)](https://github.com/matteo0984/EasyLauncher)** — Frontend Open Source 100% Portatile per Windows.

## Licenza

Rilasciato sotto licenza **[MIT License](LICENSE)**.
