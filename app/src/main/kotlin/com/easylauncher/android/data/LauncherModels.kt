package com.easylauncher.android.data

enum class PlatformSortMode {
    ALPHABETICAL,
    CUSTOM
}

enum class AppThemeMode {
    DARK,
    LIGHT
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
    val sortOrder: Int = 0
)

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
        PlatformPreset("Commodore 64", "Commodore 64.png", listOf("d64", "t64", "prg", "crt", "zip"), "C64", "com.retroarch.aarch64", 0xFF5A527A)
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
    val extraDiscs: List<DiscEntry> = emptyList()
) {
    val isFavorite: Boolean get() = favoriteFolderIds.isNotEmpty()
}

data class ScrapingApiKeys(
    val theGamesDbKey: String = "",
    val screenScraperUser: String = "",
    val screenScraperPassword: String = "",
    val igdbClientId: String = "",
    val igdbClientSecret: String = "",
    val steamGridKey: String = ""
) {
    fun configuredExtraCount(): Int {
        var count = 0
        if (theGamesDbKey.isNotBlank()) count++
        if (screenScraperUser.isNotBlank() && screenScraperPassword.isNotBlank()) count++
        if (igdbClientId.isNotBlank() && igdbClientSecret.isNotBlank()) count++
        if (steamGridKey.isNotBlank()) count++
        return count
    }
}

data class EmulatorPreset(
    val name: String,
    val packageName: String,
    val note: String
)

object KnownEmulators {
    val presets = listOf(
        EmulatorPreset("RetroArch (64-bit)", "com.retroarch.aarch64", "Multi-sistema (GB, GBC, GBA, SNES, Arcade, ecc.)"),
        EmulatorPreset("RetroArch", "com.retroarch", "Multi-sistema standard"),
        EmulatorPreset("Lemuroid", "com.swordfish.lemuroid", "All-in-one facile per Android"),
        EmulatorPreset("DuckStation", "com.github.stenzek.duckstation", "PlayStation (PS1)"),
        EmulatorPreset("PPSSPP", "org.ppsspp.ppsspp", "PlayStation Portable (PSP)"),
        EmulatorPreset("Dolphin", "org.dolphinemu.dolphinemu", "GameCube / Wii"),
        EmulatorPreset("NetherSX2 / AetherSX2", "xyz.aethersx2.android", "PlayStation 2"),
        EmulatorPreset("M64Plus FZ", "org.mupen64plusae.v3.fzurita", "Nintendo 64"),
        EmulatorPreset("melonDS", "me.magnum.melonds", "Nintendo DS"),
        EmulatorPreset("DraStic", "com.dsemu.drastic", "Nintendo DS"),
        EmulatorPreset("Citra / Lime3DS", "org.citra.citra_emu", "Nintendo 3DS"),
        EmulatorPreset("Eden / Yuzu", "dev.eden.eden_emulator", "Nintendo Switch"),
        EmulatorPreset("Redream", "io.recompiled.redream", "Sega Dreamcast")
    )
}
