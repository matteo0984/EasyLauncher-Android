<div align="center">
  <img src="app/src/main/assets/icons/app_icon.png" alt="EasyLauncher Android Logo" width="112" />
  <h1>EasyLauncher Android</h1>
  <p><strong>Frontend Open Source per Emulatori e Collezioni Retro su Android (Kotlin / Jetpack Compose)</strong></p>
  <p>
    <a href="https://github.com/matteo0984/EasyLauncher-Android/releases/latest">
      <img src="https://img.shields.io/badge/Download-v2.0%20APK-3ddc84?style=for-the-badge&logo=android" alt="Download v2.0 APK" />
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

**EasyLauncher Android** è il compagno mobile e handheld di **[EasyLauncher per Windows](https://github.com/matteo0984/EasyLauncher)**, sviluppato nativamente in **Kotlin** e **Jetpack Compose** (Material 3).  
La versione **Windows funge da hub principale**: configuri, scarichi i metadati e organizzi tutta la collezione una sola volta su PC, poi **esporti selettivamente** via ZIP solo le piattaforme o i singoli giochi che vuoi su Android — **senza dover riconfigurare o riscaricare i metadati dei singoli giochi su Android**.

<div align="center">
  <img src="docs/screenshots/android_platforms.png" alt="Vista Piattaforme" width="24%" />
  <img src="docs/screenshots/android_games.png" alt="Griglia Copertine Giochi" width="24%" />
  <img src="docs/screenshots/android_detail.png" alt="Dettagli Gioco" width="24%" />
  <img src="docs/screenshots/android_import.png" alt="Importazione da EasyLauncher Windows" width="24%" />
</div>

## Funzionalità Principali

- **Scambio Diretto Windows Hub → Android:** importa gli archivi ZIP esportati da EasyLauncher Windows. Le nuove piattaforme vengono salvate in `/EasyLauncherAndroid/<Piattaforma>/` nella memoria condivisa interna, mentre per le piattaforme già esistenti le ROM vengono integrate nella cartella già configurata senza doppioni — mantenendo copertine, loghi, screenshot, video, trame, preferiti e statistiche.
- **Griglia Dinamica (`L1 / R1`) e Controllo Pad:** ridimensiona la griglia al volo con `L1 / R1` o lo slider a step e naviga con controller, touch o tastiera.
- **Gestione Piattaforme e ROM:** scansione delle cartelle ROM tramite Storage Access Framework (SAF), icone console integrate e cartelle Preferiti.
- **Scraping Integrato e RetroAchievements:** scarica copertine, loghi, screenshot, video e metadati anche direttamente da Android, con traduzione delle trame e sincronizzazione trofei RetroAchievements.
- **Avvio Diretto Emulatori e 5 Lingue:** lancia le ROM negli emulatori Android configurati, con interfaccia in **English / Italiano / Français / Español / Deutsch**.

## Scarica l'App già Compilata (APK)

1. Vai alla pagina **[Releases](https://github.com/matteo0984/EasyLauncher-Android/releases)**.
2. Scarica **`EasyLauncher-release.apk`** sul tuo dispositivo Android.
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

> **Disclaimer:** tutti i titoli, le copertine e i loghi mostrati negli screenshot appartengono ai rispettivi proprietari e sono usati a solo scopo dimostrativo dell'interfaccia. Il repository non include ROM, BIOS né file di gioco protetti da copyright.
