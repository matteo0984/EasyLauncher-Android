package com.easylauncher.android.data

enum class PlatformSortMode {
    ALPHABETICAL,
    CUSTOM
}

enum class AppThemeMode {
    DARK,
    LIGHT
}

enum class ControllerButtonLayout {
    XBOX,
    PLAYSTATION,
    NONE
}

enum class GameStatus {
    NONE,
    TO_PLAY,
    IN_PROGRESS,
    COMPLETED
}

enum class VideoStorageMode {
    LINK,
    DOWNLOAD
}

data class ScrapeOptions(
    val downloadCovers: Boolean = true,
    val downloadLogo: Boolean = true,
    val downloadDescription: Boolean = true,
    val downloadGenre: Boolean = true,
    val downloadReleaseYear: Boolean = true,
    val downloadDeveloper: Boolean = true,
    val downloadPublisher: Boolean = true,
    val downloadPlayers: Boolean = true,
    val downloadRating: Boolean = true,
    val downloadScreenshots: Boolean = true,
    val maxScreenshots: Int = 1,
    val downloadVideoLink: Boolean = true,
    val downloadVideoFile: Boolean = false
)

enum class ControllerAction(val defaultKeyCode: Int) {
    CONFIRM(android.view.KeyEvent.KEYCODE_BUTTON_A),
    BACK(android.view.KeyEvent.KEYCODE_BUTTON_B),
    SEARCH_RANDOM(android.view.KeyEvent.KEYCODE_BUTTON_X),
    LIST_GRID(android.view.KeyEvent.KEYCODE_BUTTON_Y),
    FILTERS(android.view.KeyEvent.KEYCODE_BUTTON_SELECT),
    SETTINGS(android.view.KeyEvent.KEYCODE_BUTTON_START),
    ZOOM_MORE_COLS(android.view.KeyEvent.KEYCODE_BUTTON_L1),
    ZOOM_FEWER_COLS(android.view.KeyEvent.KEYCODE_BUTTON_R1)
}

data class ControllerSettings(
    val layout: ControllerButtonLayout = ControllerButtonLayout.XBOX,
    val swapAB: Boolean = false,
    val keyBindings: Map<String, Int> = emptyMap()
) {
    fun keyCodeFor(action: ControllerAction): Int = keyBindings[action.name] ?: action.defaultKeyCode

    fun badgeFor(action: ControllerAction): String = keyLabel(keyCodeFor(action))

    fun keyLabel(keyCode: Int): String = when (keyCode) {
        android.view.KeyEvent.KEYCODE_BUTTON_A -> when {
            layout == ControllerButtonLayout.PLAYSTATION -> "✕"
            swapAB -> "B"
            else -> "A"
        }
        android.view.KeyEvent.KEYCODE_BUTTON_B -> when {
            layout == ControllerButtonLayout.PLAYSTATION -> "○"
            swapAB -> "A"
            else -> "B"
        }
        android.view.KeyEvent.KEYCODE_BUTTON_X -> if (layout == ControllerButtonLayout.PLAYSTATION) "□" else "X"
        android.view.KeyEvent.KEYCODE_BUTTON_Y -> if (layout == ControllerButtonLayout.PLAYSTATION) "△" else "Y"
        android.view.KeyEvent.KEYCODE_BUTTON_L1 -> "L1"
        android.view.KeyEvent.KEYCODE_BUTTON_R1 -> "R1"
        android.view.KeyEvent.KEYCODE_BUTTON_L2 -> "L2"
        android.view.KeyEvent.KEYCODE_BUTTON_R2 -> "R2"
        android.view.KeyEvent.KEYCODE_BUTTON_THUMBL -> "L3"
        android.view.KeyEvent.KEYCODE_BUTTON_THUMBR -> "R3"
        android.view.KeyEvent.KEYCODE_BUTTON_SELECT -> when (layout) {
            ControllerButtonLayout.PLAYSTATION -> "PS_TOUCH"
            ControllerButtonLayout.XBOX -> "XBOX_VIEW"
            else -> "SEL"
        }
        android.view.KeyEvent.KEYCODE_BUTTON_START,
        android.view.KeyEvent.KEYCODE_MENU -> if (layout == ControllerButtonLayout.PLAYSTATION) "PS_OPT" else "≡"
        else -> android.view.KeyEvent.keyCodeToString(keyCode)
            .removePrefix("KEYCODE_BUTTON_")
            .removePrefix("KEYCODE_")
            .take(5)
    }
}

enum class BackgroundMode {
    DEFAULT,
    CUSTOM,
    DYNAMIC
}

enum class AppLanguage(val code: String, val nativeName: String) {
    EN("en", "English"),
    IT("it", "Italiano"),
    FR("fr", "Français"),
    ES("es", "Español"),
    DE("de", "Deutsch")
}

data class PlatformItem(
    val id: Long,
    val name: String,
    val parentId: Long? = null,
    val badgeColorHex: Long = 0xFF3A455E,
    val shortCode: String = "",
    val iconAsset: String = "",
    val romExtensions: List<String> = emptyList(),
    val romTreeUri: String = "",
    val romFolderLabel: String = "",
    val emulatorPackage: String = "com.retroarch.aarch64",
    val emulatorCustomPath: String = "",
    val scanSubfolders: Boolean = true,
    val keepFolderStructure: Boolean = false,
    val sortOrder: Int = 0,
    val videoStorageMode: VideoStorageMode = VideoStorageMode.LINK
) {
    fun isAndroidAppsPlatform(): Boolean = emulatorPackage == "android.app"
}

data class PlatformPreset(
    val name: String,
    val iconAsset: String,
    val romExtensions: List<String>,
    val shortCode: String,
    val emulatorPackage: String = "com.retroarch.aarch64",
    val badgeColorHex: Long = 0xFF3A455E
)

object PlatformPresets {
    val all: List<PlatformPreset> = listOf(
        PlatformPreset("Nintendo Entertainment System (NES)", "Nintendo Entertainment System.png", listOf("nes", "fds", "zip", "7z"), "NES", "com.retroarch.aarch64", 0xFF8C3B3B),
        PlatformPreset("Super Nintendo (SNES)", "Super Nintendo Entertainment System.png", listOf("sfc", "smc", "zip", "7z"), "SNES", "com.retroarch.aarch64", 0xFF7B57A8),
        PlatformPreset("Nintendo 64", "Nintendo 64.png", listOf("z64", "n64", "v64", "zip", "7z"), "N64", "org.mupen64plusae.v3.fzurita", 0xFF3A6B5C),
        PlatformPreset("Nintendo GameCube", "Nintendo GameCube.png", listOf("iso", "gcm", "rvz", "gcz", "ciso"), "NGC", "org.dolphinemu.dolphinemu", 0xFF5D4B9E),
        PlatformPreset("Nintendo Wii", "Nintendo Wii.png", listOf("wbfs", "iso", "rvz", "wad"), "WII", "org.dolphinemu.dolphinemu", 0xFF4F7CA8),
        PlatformPreset("Nintendo Wii U", "Nintendo Wii U.png", listOf("wud", "wux", "rpx", "wua"), "WIIU", "info.cemu.cemu", 0xFF2B7AB8),
        PlatformPreset("Nintendo Switch", "Nintendo Switch.png", listOf("nsp", "xci", "nsz"), "NSW", "dev.eden.eden_emulator", 0xFFC43B3B),
        PlatformPreset("Game Boy", "Nintendo Game Boy.png", listOf("gb", "zip", "7z"), "GB", "com.retroarch.aarch64", 0xFF4A6B4E),
        PlatformPreset("Game Boy Color", "Nintendo Game Boy Color.png", listOf("gbc", "zip", "7z"), "GBC", "com.retroarch.aarch64", 0xFF7E4FA3),
        PlatformPreset("Game Boy Advance", "Nintendo Game Boy Advance.png", listOf("gba", "zip", "7z"), "GBA", "com.retroarch.aarch64", 0xFF5A4E9C),
        PlatformPreset("Nintendo DS", "Nintendo DS.png", listOf("nds", "dsi", "zip", "7z"), "NDS", "me.magnum.melonds", 0xFF4E6B8C),
        PlatformPreset("Nintendo 3DS", "Nintendo 3DS.png", listOf("3ds", "cia", "cxi"), "3DS", "org.citra.citra_emu", 0xFF8C4A5E),
        PlatformPreset("Sony PlayStation", "Sony Playstation.png", listOf("chd", "cue", "bin", "pbp", "iso"), "PS1", "com.github.stenzek.duckstation", 0xFF3E67A8),
        PlatformPreset("Sony PlayStation 2", "Sony Playstation 2.png", listOf("iso", "chd", "cso", "gz"), "PS2", "xyz.aethersx2.android", 0xFF2E4E8C),
        PlatformPreset("Sony PlayStation 3", "Sony Playstation 3.png", listOf("iso", "pkg", "bin"), "PS3", "net.rpcs3", 0xFF3A455E),
        PlatformPreset("Sony PSP", "Sony PSP.png", listOf("iso", "cso", "pbp", "chd"), "PSP", "org.ppsspp.ppsspp", 0xFF2D7D8C),
        PlatformPreset("Sony PS Vita", "Sony PS Vita.png", listOf("vpk", "zip"), "VITA", "org.vita3k.emulator", 0xFF2A5E9E),
        PlatformPreset("Sega Master System", "Sega Master System.png", listOf("sms", "zip", "7z"), "SMS", "com.retroarch.aarch64", 0xFF4B5E8C),
        PlatformPreset("Sega Mega Drive", "Sega Mega Drive.png", listOf("md", "gen", "bin", "zip", "7z"), "MD", "com.retroarch.aarch64", 0xFF3C4C6E),
        PlatformPreset("Sega CD", "Sega CD.png", listOf("chd", "cue", "iso"), "SCD", "com.retroarch.aarch64", 0xFF3C5E7A),
        PlatformPreset("Sega 32X", "Sega 32X.png", listOf("32x", "bin", "zip"), "32X", "com.retroarch.aarch64", 0xFF5E4B6E),
        PlatformPreset("Sega Saturn", "Sega Saturn.png", listOf("chd", "cue", "iso"), "SAT", "com.retroarch.aarch64", 0xFF45587A),
        PlatformPreset("Sega Dreamcast", "Sega Dreamcast.png", listOf("chd", "cdi", "gdi"), "DC", "io.recompiled.redream", 0xFFB86035),
        PlatformPreset("Sega Game Gear", "Sega Game Gear.png", listOf("gg", "zip", "7z"), "GG", "com.retroarch.aarch64", 0xFF3F5E78),
        PlatformPreset("Microsoft Xbox", "Microsoft Xbox.png", listOf("iso", "xiso"), "XBOX", "com.retroarch.aarch64", 0xFF357A3E),
        PlatformPreset("Microsoft Xbox 360", "Microsoft Xbox 360.png", listOf("iso", "xex", "god"), "X360", "com.retroarch.aarch64", 0xFF4A8C43),
        PlatformPreset("DOS", "DOS.png", listOf("exe", "bat", "com", "conf", "zip"), "DOS", "com.retroarch.aarch64", 0xFF7A6A4B),
        PlatformPreset("ScummVM", "ScummVM.png", listOf("scummvm", "zip"), "SCUMM", "org.scummvm.scummvm", 0xFF5E7A4B),
        PlatformPreset("Arcade (MAME)", "Arcade - MAME.png", listOf("zip", "7z", "chd"), "ARC", "com.retroarch.aarch64", 0xFFA86A2D),
        PlatformPreset("SNK Neo Geo", "SNK Neo Geo.png", listOf("zip", "7z"), "NEO", "com.retroarch.aarch64", 0xFF9E7B2E),
        PlatformPreset("NEC PC Engine", "NEC PC Engine.png", listOf("pce", "chd", "cue", "zip"), "PCE", "com.retroarch.aarch64", 0xFF8C4E3B),
        PlatformPreset("Atari 2600", "Atari 2600.png", listOf("a26", "bin", "zip"), "2600", "com.retroarch.aarch64", 0xFF7A4B35),
        PlatformPreset("Atari Lynx", "Atari Lynx.png", listOf("lnx", "zip"), "LYNX", "com.retroarch.aarch64", 0xFF6B5A45),
        PlatformPreset("Commodore Amiga", "Commodore Amiga.png", listOf("adf", "lha", "hdf", "ipf", "zip"), "AMIGA", "com.retroarch.aarch64", 0xFF4A5A8C),
        PlatformPreset("Commodore 64", "Commodore 64.png", listOf("d64", "t64", "prg", "crt", "zip"), "C64", "com.retroarch.aarch64", 0xFF5A527A),
        PlatformPreset("Android", "Android.png", emptyList(), "AND", "android.app", 0xFF3DDC84)
    )
}

data class FavoriteFolderItem(
    val id: Long,
    val name: String,
    val colorHex: Long = 0xFFF58A1F,
    val iconAsset: String = ""
)

data class DiscEntry(
    val label: String,
    val uri: String
)

data class GameItem(
    val id: Long,
    val platformId: Long,
    val title: String,
    val releaseYear: String = "",
    val genre: String = "",
    val developer: String = "",
    val description: String = "",
    val romUri: String = "",
    val coverPath: String = "",
    val coverColorHex: Long = 0xFF283248,
    val favoriteFolderIds: Set<Long> = emptySet(),
    val playCount: Int = 0,
    val playTimeSeconds: Long = 0L,
    val extraDiscs: List<DiscEntry> = emptyList(),
    val isHidden: Boolean = false,
    val raGameId: Int? = null,
    val raAchievementsTotal: Int = 0,
    val raAchievementsUnlocked: Int = 0,
    val status: GameStatus = GameStatus.NONE,
    val lastPlayedAt: Long = 0L,
    val screenshotPaths: List<String> = emptyList(),
    val videoUrl: String = "",
    val videoPath: String = "",
    val publisher: String = "",
    val players: String = "",
    val rating: Double = 0.0,
    val logoPath: String = "",
    val logoCrop: Boolean = false,
    val customEmulatorPackage: String = "",
    val customEmulatorCore: String = ""
) {
    val isFavorite: Boolean get() = favoriteFolderIds.isNotEmpty()
}

data class RaAchievementItem(
    val id: Int,
    val title: String,
    val description: String,
    val points: Int,
    val unlocked: Boolean,
    val dateEarned: String = "",
    val order: Int = 0
)

data class RaGameProgress(
    val raGameId: Int,
    val title: String,
    val total: Int,
    val unlocked: Int,
    val achievements: List<RaAchievementItem>
)

data class ScrapingApiKeys(
    val theGamesDbKey: String = "",
    val screenScraperUser: String = "",
    val screenScraperPassword: String = "",
    val igdbClientId: String = "",
    val igdbClientSecret: String = "",
    val steamGridKey: String = "",
    val raUsername: String = "",
    val raApiKey: String = ""
) {
    fun configuredExtraCount(): Int {
        var count = 0
        if (theGamesDbKey.isNotBlank()) count++
        if (screenScraperUser.isNotBlank() && screenScraperPassword.isNotBlank()) count++
        if (igdbClientId.isNotBlank() && igdbClientSecret.isNotBlank()) count++
        if (steamGridKey.isNotBlank()) count++
        return count
    }

    fun hasRetroAchievements(): Boolean = raUsername.isNotBlank() && raApiKey.isNotBlank()
}

data class RetroArchCorePreset(
    val label: String,
    val coreFile: String,
    val systems: String,
    val shortCodes: Set<String> = emptySet()
)

data class EmulatorPreset(
    val name: String,
    val packageName: String,
    val note: String,
    val activityClass: String = "",
    val action: String = "android.intent.action.VIEW",
    val romExtraKey: String = "",
    val needsFilePath: Boolean = false
)

object KnownEmulators {
    val presets = listOf(
        EmulatorPreset(
            name = "RetroArch (64-bit)",
            packageName = "com.retroarch.aarch64",
            note = "Multi-sistema (GB, GBC, GBA, SNES, Arcade, ecc.)",
            activityClass = "com.retroarch.browser.retroactivity.RetroActivityFuture",
            action = "android.intent.action.MAIN",
            romExtraKey = "ROM",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "RetroArch (32-bit)",
            packageName = "com.retroarch.ra32",
            note = "Multi-sistema 32-bit",
            activityClass = "com.retroarch.browser.retroactivity.RetroActivityFuture",
            action = "android.intent.action.MAIN",
            romExtraKey = "ROM",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "RetroArch",
            packageName = "com.retroarch",
            note = "Multi-sistema standard",
            activityClass = "com.retroarch.browser.retroactivity.RetroActivityFuture",
            action = "android.intent.action.MAIN",
            romExtraKey = "ROM",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "Lemuroid",
            packageName = "com.swordfish.lemuroid",
            note = "All-in-one facile per Android"
        ),
        EmulatorPreset(
            name = "DuckStation",
            packageName = "com.github.stenzek.duckstation",
            note = "PlayStation (PS1)",
            activityClass = "com.github.stenzek.duckstation.EmulationActivity",
            action = "android.intent.action.VIEW",
            romExtraKey = "bootPath"
        ),
        EmulatorPreset(
            name = "PPSSPP",
            packageName = "org.ppsspp.ppsspp",
            note = "PlayStation Portable (PSP)",
            activityClass = "org.ppsspp.ppsspp.PpssppActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "PPSSPP Gold",
            packageName = "org.ppsspp.ppssppgold",
            note = "PlayStation Portable (PSP)",
            activityClass = "org.ppsspp.ppssppgold.PpssppActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Dolphin",
            packageName = "org.dolphinemu.dolphinemu",
            note = "GameCube / Wii",
            activityClass = "org.dolphinemu.dolphinemu.ui.main.MainActivity",
            action = "android.intent.action.MAIN",
            romExtraKey = "AutoStartFile",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "NetherSX2 / AetherSX2",
            packageName = "xyz.aethersx2.android",
            note = "PlayStation 2",
            activityClass = "xyz.aethersx2.android.EmulationActivity",
            action = "android.intent.action.MAIN",
            romExtraKey = "bootPath"
        ),
        EmulatorPreset(
            name = "M64Plus FZ",
            packageName = "org.mupen64plusae.v3.fzurita",
            note = "Nintendo 64",
            activityClass = "paulscode.android.mupen64plusae.SplashActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "M64Plus FZ Pro",
            packageName = "org.mupen64plusae.v3.fzurita.pro",
            note = "Nintendo 64",
            activityClass = "paulscode.android.mupen64plusae.SplashActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "melonDS",
            packageName = "me.magnum.melonds",
            note = "Nintendo DS",
            activityClass = "me.magnum.melonds.ui.emulator.EmulatorActivity",
            action = "android.intent.action.VIEW",
            romExtraKey = "PATH"
        ),
        EmulatorPreset(
            name = "DraStic",
            packageName = "com.dsemu.drastic",
            note = "Nintendo DS",
            activityClass = "com.dsemu.drastic.DraSticActivity",
            action = "android.intent.action.VIEW",
            romExtraKey = "GAMEPATH",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "Azahar",
            packageName = "org.azahar_emu.azahar",
            note = "Nintendo 3DS",
            activityClass = "org.azahar_emu.azahar.features.emulation.ui.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Lime3DS",
            packageName = "io.github.lime3ds.android",
            note = "Nintendo 3DS",
            activityClass = "io.github.lime3ds.android.features.emulation.ui.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Citra",
            packageName = "org.citra.citra_emu",
            note = "Nintendo 3DS",
            activityClass = "org.citra.citra_emu.features.emulation.ui.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Citra MMJ",
            packageName = "org.citra.emu",
            note = "Nintendo 3DS",
            activityClass = "org.citra.emu.ui.EmulationActivity",
            action = "android.intent.action.VIEW",
            romExtraKey = "GamePath",
            needsFilePath = true
        ),
        EmulatorPreset(
            name = "Eden",
            packageName = "dev.eden.eden_emulator",
            note = "Nintendo Switch",
            activityClass = "org.yuzu.yuzu_emu.activities.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Sudachi",
            packageName = "dev.sudachi.sudachi",
            note = "Nintendo Switch",
            activityClass = "org.yuzu.yuzu_emu.activities.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Yuzu",
            packageName = "org.yuzu.yuzu_emu",
            note = "Nintendo Switch",
            activityClass = "org.yuzu.yuzu_emu.activities.EmulationActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Cemu",
            packageName = "info.cemu.cemu",
            note = "Nintendo Wii U"
        ),
        EmulatorPreset(
            name = "Vita3K",
            packageName = "org.vita3k.emulator",
            note = "Sony PS Vita"
        ),
        EmulatorPreset(
            name = "Redream",
            packageName = "io.recompiled.redream",
            note = "Sega Dreamcast",
            activityClass = "io.recompiled.redream.MainActivity",
            action = "android.intent.action.VIEW"
        ),
        EmulatorPreset(
            name = "Flycast",
            packageName = "com.flycast.emulator",
            note = "Sega Dreamcast / Naomi"
        ),
        EmulatorPreset(
            name = "Yaba Sanshiro 2",
            packageName = "org.devmiyax.yabasanshioro2",
            note = "Sega Saturn"
        ),
        EmulatorPreset(
            name = "ScummVM",
            packageName = "org.scummvm.scummvm",
            note = "Avventure grafiche"
        )
    )

    fun findPreset(packageName: String): EmulatorPreset? =
        presets.firstOrNull { it.packageName == packageName }

    val retroArchCores = listOf(
        RetroArchCorePreset("FCEUmm (NES)", "fceumm_libretro_android.so", "NES / FDS", setOf("NES")),
        RetroArchCorePreset("Nestopia UE (NES)", "nestopia_libretro_android.so", "NES / FDS", setOf("NES")),
        RetroArchCorePreset("Snes9x (SNES)", "snes9x_libretro_android.so", "Super Nintendo", setOf("SNES")),
        RetroArchCorePreset("bsnes (SNES)", "bsnes_libretro_android.so", "Super Nintendo", setOf("SNES")),
        RetroArchCorePreset("Gambatte (GB / GBC)", "gambatte_libretro_android.so", "Game Boy / Color", setOf("GB", "GBC")),
        RetroArchCorePreset("SameBoy (GB / GBC)", "sameboy_libretro_android.so", "Game Boy / Color", setOf("GB", "GBC")),
        RetroArchCorePreset("mGBA (GBA / GB / GBC)", "mgba_libretro_android.so", "Game Boy Advance / GB / GBC", setOf("GBA", "GB", "GBC")),
        RetroArchCorePreset("Mupen64Plus-Next GLES3 (N64)", "mupen64plus_next_gles3_libretro_android.so", "Nintendo 64", setOf("N64")),
        RetroArchCorePreset("ParaLLEl N64 (N64)", "parallel_n64_libretro_android.so", "Nintendo 64", setOf("N64")),
        RetroArchCorePreset("melonDS (NDS)", "melonds_libretro_android.so", "Nintendo DS", setOf("NDS")),
        RetroArchCorePreset("DeSmuME (NDS)", "desmume_libretro_android.so", "Nintendo DS", setOf("NDS")),
        RetroArchCorePreset("Citra (3DS)", "citra_libretro_android.so", "Nintendo 3DS", setOf("3DS")),
        RetroArchCorePreset("PCSX ReARMed (PS1)", "pcsx_rearmed_libretro_android.so", "PlayStation", setOf("PS1")),
        RetroArchCorePreset("SwanStation (PS1)", "swanstation_libretro_android.so", "PlayStation", setOf("PS1")),
        RetroArchCorePreset("Beetle PSX HW (PS1)", "mednafen_psx_hw_libretro_android.so", "PlayStation", setOf("PS1")),
        RetroArchCorePreset("PPSSPP (PSP)", "ppsspp_libretro_android.so", "PlayStation Portable", setOf("PSP")),
        RetroArchCorePreset("Genesis Plus GX (SMS / MD / GG / SCD)", "genesis_plus_gx_libretro_android.so", "Sega 8/16-bit & CD", setOf("SMS", "MD", "SCD", "GG")),
        RetroArchCorePreset("PicoDrive (32X / MD / SMS)", "picodrive_libretro_android.so", "Sega 32X / Mega Drive", setOf("32X", "MD", "SMS", "SCD")),
        RetroArchCorePreset("Yabause (Saturn)", "yabause_libretro_android.so", "Sega Saturn", setOf("SAT")),
        RetroArchCorePreset("Flycast (Dreamcast / Naomi)", "flycast_libretro_android.so", "Dreamcast", setOf("DC", "ARC")),
        RetroArchCorePreset("FinalBurn Neo (Arcade / Neo Geo)", "fbneo_libretro_android.so", "Arcade / Neo Geo", setOf("ARC", "NEO")),
        RetroArchCorePreset("MAME Current (Arcade)", "mame_libretro_android.so", "Arcade MAME", setOf("ARC", "NEO")),
        RetroArchCorePreset("Beetle PCE (PC Engine)", "mednafen_pce_libretro_android.so", "PC Engine / TurboGrafx", setOf("PCE")),
        RetroArchCorePreset("Stella (Atari 2600)", "stella_libretro_android.so", "Atari 2600", setOf("2600")),
        RetroArchCorePreset("Handy (Atari Lynx)", "handy_libretro_android.so", "Atari Lynx", setOf("LYNX")),
        RetroArchCorePreset("PUAE (Commodore Amiga)", "puae_libretro_android.so", "Commodore Amiga", setOf("AMIGA")),
        RetroArchCorePreset("VICE x64 (Commodore 64)", "vice_x64_libretro_android.so", "Commodore 64", setOf("C64")),
        RetroArchCorePreset("DOSBox Pure (DOS)", "dosbox_pure_libretro_android.so", "DOS", setOf("DOS"))
    )

    fun coresForPlatform(shortCode: String, isCustom: Boolean): List<RetroArchCorePreset> {
        if (isCustom || shortCode.isBlank()) return retroArchCores
        val code = shortCode.trim().uppercase()
        val filtered = retroArchCores.filter { code in it.shortCodes }
        return filtered.ifEmpty { retroArchCores }
    }

    fun recommendedRetroArchCore(platform: PlatformItem?): String {
        val code = platform?.shortCode?.uppercase().orEmpty()
        val pname = platform?.name?.lowercase().orEmpty()
        return when {
            code == "NES" || pname.contains("nes") && !pname.contains("snes") && !pname.contains("super") && !pname.contains("genesis") -> "fceumm_libretro_android.so"
            code == "SNES" || pname.contains("super nintendo") || pname.contains("snes") -> "snes9x_libretro_android.so"
            code == "N64" || pname.contains("nintendo 64") -> "mupen64plus_next_gles3_libretro_android.so"
            code == "GB" || code == "GBC" || pname.contains("game boy") && !pname.contains("advance") -> "gambatte_libretro_android.so"
            code == "GBA" || pname.contains("game boy advance") -> "mgba_libretro_android.so"
            code == "NDS" || pname.contains("nintendo ds") -> "melonds_libretro_android.so"
            code == "3DS" || pname.contains("3ds") -> "citra_libretro_android.so"
            code == "PS1" || pname.contains("playstation") && !pname.contains("2") && !pname.contains("3") && !pname.contains("psp") && !pname.contains("vita") -> "pcsx_rearmed_libretro_android.so"
            code == "PSP" || pname.contains("psp") -> "ppsspp_libretro_android.so"
            code in setOf("SMS", "MD", "SCD", "GG") || pname.contains("master system") || pname.contains("mega drive") || pname.contains("genesis") || pname.contains("sega cd") || pname.contains("game gear") -> "genesis_plus_gx_libretro_android.so"
            code == "32X" || pname.contains("32x") -> "picodrive_libretro_android.so"
            code == "SAT" || pname.contains("saturn") -> "yabause_libretro_android.so"
            code == "DC" || pname.contains("dreamcast") -> "flycast_libretro_android.so"
            code == "ARC" || code == "NEO" || pname.contains("arcade") || pname.contains("mame") || pname.contains("neo geo") -> "fbneo_libretro_android.so"
            code == "PCE" || pname.contains("pc engine") -> "mednafen_pce_libretro_android.so"
            code == "2600" || pname.contains("2600") -> "stella_libretro_android.so"
            code == "LYNX" || pname.contains("lynx") -> "handy_libretro_android.so"
            code == "AMIGA" || pname.contains("amiga") -> "puae_libretro_android.so"
            code == "C64" || pname.contains("64") && pname.contains("commodore") -> "vice_x64_libretro_android.so"
            code == "DOS" || pname == "dos" -> "dosbox_pure_libretro_android.so"
            else -> ""
        }
    }
}
