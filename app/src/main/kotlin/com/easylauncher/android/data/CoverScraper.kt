package com.easylauncher.android.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.easylauncher.android.BuildConfig
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.text.Normalizer
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.zip.ZipInputStream
import kotlin.math.max

data class MissingMetadataItem(
    val platform: String,
    val title: String,
    val romFile: String,
    val missingFields: List<String>
)

data class CoverScrapeSummary(
    val downloaded: Int,
    val alreadyPresent: Int,
    val notFound: Int,
    val byPlatform: Map<String, Int>,
    val missingCounts: Map<String, Int> = emptyMap(),
    val missingItems: List<MissingMetadataItem> = emptyList()
)

data class ScrapedMetadata(
    val description: String = "",
    val releaseYear: String = "",
    val genre: String = "",
    val developer: String = "",
    val publisher: String = "",
    val players: String = "",
    val rating: Double = 0.0,
    val title: String = ""
) {
    fun isEmpty(): Boolean =
        title.isBlank() && description.isBlank() && releaseYear.isBlank() && genre.isBlank() && developer.isBlank() &&
            publisher.isBlank() && players.isBlank() && rating <= 0.0

    fun isIncomplete(): Boolean =
        description.isBlank() || releaseYear.isBlank() || genre.isBlank() || developer.isBlank() ||
            publisher.isBlank() || players.isBlank() || rating <= 0.0

    fun mergeMissing(other: ScrapedMetadata): ScrapedMetadata = ScrapedMetadata(
        description = description.ifBlank { other.description },
        releaseYear = releaseYear.ifBlank { other.releaseYear },
        genre = genre.ifBlank { other.genre },
        developer = developer.ifBlank { other.developer },
        publisher = publisher.ifBlank { other.publisher },
        players = players.ifBlank { other.players },
        rating = if (rating > 0.0) rating else other.rating,
        title = title.ifBlank { other.title }
    )
}

/**
 * Profilo standard di scraping copertine per Android, allineato all'ordine globale di Beacon:
 * 1. Libretro Thumbnails (sempre attivo, nessuna chiave richiesta)
 * 2. TheGamesDB (se presente API key)
 * 3. ScreenScraper (se presenti username e password)
 * 4. IGDB (se presenti Client ID e Client Secret)
 * 5. SteamGridDB (se presente API key)
 *
 * Le fonti prive di credenziali vengono saltate automaticamente.
 */
object CoverScraper {

    private const val LIBRETRO_BASE = "https://thumbnails.libretro.com"
    private const val GITHUB_THUMB_ORG = "https://raw.githubusercontent.com/libretro-thumbnails"
    private const val GITHUB_API_ORG = "https://api.github.com/repos/libretro-thumbnails"
    private const val LIBRETRO_DB_METADAT = "https://raw.githubusercontent.com/libretro/libretro-database/master/metadat"

    private val platformRepoMap = mapOf(
        "nes" to "Nintendo - Nintendo Entertainment System",
        "nintendo entertainment system" to "Nintendo - Nintendo Entertainment System",
        "nintendo entertainment system (nes)" to "Nintendo - Nintendo Entertainment System",
        "snes" to "Nintendo - Super Nintendo Entertainment System",
        "super nintendo" to "Nintendo - Super Nintendo Entertainment System",
        "super nintendo (snes)" to "Nintendo - Super Nintendo Entertainment System",
        "super nintendo entertainment system" to "Nintendo - Super Nintendo Entertainment System",
        "n64" to "Nintendo - Nintendo 64",
        "nintendo 64" to "Nintendo - Nintendo 64",
        "ngc" to "Nintendo - GameCube",
        "gamecube" to "Nintendo - GameCube",
        "nintendo gamecube" to "Nintendo - GameCube",
        "wii" to "Nintendo - Wii",
        "nintendo wii" to "Nintendo - Wii",
        "wiiu" to "Nintendo - Wii U",
        "nintendo wii u" to "Nintendo - Wii U",
        "nsw" to "Nintendo - Nintendo Switch",
        "nintendo switch" to "Nintendo - Nintendo Switch",
        "gb" to "Nintendo - Game Boy",
        "game boy" to "Nintendo - Game Boy",
        "gbc" to "Nintendo - Game Boy Color",
        "game boy color" to "Nintendo - Game Boy Color",
        "gba" to "Nintendo - Game Boy Advance",
        "game boy advance" to "Nintendo - Game Boy Advance",
        "nds" to "Nintendo - Nintendo DS",
        "nintendo ds" to "Nintendo - Nintendo DS",
        "3ds" to "Nintendo - Nintendo 3DS",
        "nintendo 3ds" to "Nintendo - Nintendo 3DS",
        "ps1" to "Sony - PlayStation",
        "psx" to "Sony - PlayStation",
        "sony playstation" to "Sony - PlayStation",
        "ps2" to "Sony - PlayStation 2",
        "sony playstation 2" to "Sony - PlayStation 2",
        "ps3" to "Sony - PlayStation 3",
        "sony playstation 3" to "Sony - PlayStation 3",
        "psp" to "Sony - PlayStation Portable",
        "sony psp" to "Sony - PlayStation Portable",
        "vita" to "Sony - PlayStation Vita",
        "sony ps vita" to "Sony - PlayStation Vita",
        "sms" to "Sega - Master System - Mark III",
        "sega master system" to "Sega - Master System - Mark III",
        "md" to "Sega - Mega Drive - Genesis",
        "sega mega drive" to "Sega - Mega Drive - Genesis",
        "scd" to "Sega - Mega-CD - Sega CD",
        "sega cd" to "Sega - Mega-CD - Sega CD",
        "32x" to "Sega - 32X",
        "sega 32x" to "Sega - 32X",
        "sat" to "Sega - Saturn",
        "sega saturn" to "Sega - Saturn",
        "dc" to "Sega - Dreamcast",
        "sega dreamcast" to "Sega - Dreamcast",
        "gg" to "Sega - Game Gear",
        "sega game gear" to "Sega - Game Gear",
        "xbox" to "Microsoft - Xbox",
        "microsoft xbox" to "Microsoft - Xbox",
        "x360" to "Microsoft - Xbox 360",
        "microsoft xbox 360" to "Microsoft - Xbox 360",
        "dos" to "DOS",
        "scumm" to "ScummVM",
        "scummvm" to "ScummVM",
        "arc" to "MAME",
        "arcade (mame)" to "MAME",
        "mame" to "MAME",
        "neo" to "SNK - Neo Geo",
        "snk neo geo" to "SNK - Neo Geo",
        "pce" to "NEC - PC Engine - TurboGrafx 16",
        "nec pc engine" to "NEC - PC Engine - TurboGrafx 16",
        "2600" to "Atari - 2600",
        "atari 2600" to "Atari - 2600",
        "lynx" to "Atari - Lynx",
        "atari lynx" to "Atari - Lynx",
        "amiga" to "Commodore - Amiga",
        "commodore amiga" to "Commodore - Amiga",
        "c64" to "Commodore - 64",
        "commodore 64" to "Commodore - 64"
    )

    fun resolveRepo(platform: PlatformItem): String {
        val byName = platformRepoMap[platform.name.trim().lowercase()]
        if (byName != null) return byName
        val byCode = platformRepoMap[platform.shortCode.trim().lowercase()]
        if (byCode != null) return byCode
        return platform.name.trim()
    }

    private val RX_BRACKETS = Regex("\\([^)]*\\)|\\[[^\\]]*\\]|\\{[^}]*\\}")
    private val RX_SCENE_TAGS = Regex("\\b(Decrypted|Encrypted|Trimmed)\\b", RegexOption.IGNORE_CASE)
    private val RX_VERSION = Regex("\\bv\\d+(?:\\.\\d+)*\\b", RegexOption.IGNORE_CASE)
    private val RX_COMMA_END = Regex("^(.*?),\\s*(the|a|an)$", RegexOption.IGNORE_CASE)
    private val RX_COMMA_MID = Regex("^(.+?),\\s*(the|a|an)(\\s+-\\s+.*)$", RegexOption.IGNORE_CASE)
    private val RX_SPACES = Regex("\\s+")
    private val RX_DIACRITICS = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val RX_APOS_S = Regex("['’]s\\b", RegexOption.IGNORE_CASE)
    private val RX_WO = Regex("\\bwo\\b")
    private val RX_GAMEBOY = Regex("\\bgameboy\\b")
    private val RX_KURABU = Regex("\\bkurabu\\b")
    private val RX_ARIIMAA = Regex("\\bariimaa\\b")
    private val RX_KUREYON = Regex("\\bkureyon\\b")
    private val RX_SHINCHAN = Regex("\\bshinchan\\b")
    private val RX_DOOMTROOPERS = Regex("\\bdoomtroopers\\b")
    private val RX_YOKHO = Regex("\\byokho\\b")
    private val RX_NIBUN = Regex("\\bnibun\\s+no\\s+ichi\\b")
    private val RX_XIN1 = Regex("\\b(\\d+)\\s*in\\s*(\\d+)\\b")
    private val RX_VOL = Regex("\\bvol\\.?\\s*(\\d+)\\b")
    private val RX_DOT_JOIN = Regex("([a-z])\\.([a-z])")
    private val RX_DASH_NUM = Regex("([a-z])-(\\d)")
    private val RX_ALPHA_NUM = Regex("([a-z]{3,})(\\d+)")
    private val RX_NON_ALNUM = Regex("[^a-z0-9]+")
    private val RX_YEAR = Regex("(19\\d{2}|20\\d{2})")
    private val ROMAN_MAP = mapOf(
        "ii" to "2", "iii" to "3", "iv" to "4", "v" to "5",
        "vi" to "6", "vii" to "7", "viii" to "8", "ix" to "9", "x" to "10",
        "three" to "3"
    )

    fun cleanTitle(raw: String): String {
        var t = raw
            .replace(RX_BRACKETS, " ")
            .replace('_', ' ')
            .replace(RX_SCENE_TAGS, " ")
            .replace(RX_VERSION, " ")
            .replace(RX_SPACES, " ")
            .trim(' ', '-')
        val commaArticle = RX_COMMA_END.find(t)
        if (commaArticle != null) {
            t = "${commaArticle.groupValues[2]} ${commaArticle.groupValues[1]}"
        } else {
            t = t.replace(RX_COMMA_MID) { m ->
                "${m.groupValues[2]} ${m.groupValues[1]}${m.groupValues[3]}"
            }
        }
        return t
            .replace(" : ", ": ")
            .replace(RX_SPACES, " ")
            .trim()
    }

    private fun stripAccents(raw: String): String {
        val decomposed = Normalizer.normalize(raw, Normalizer.Form.NFD)
        return decomposed.replace(RX_DIACRITICS, "")
    }

    private fun normalizeRomanTokens(s: String): String {
        return s.split(" ").joinToString(" ") { tok -> ROMAN_MAP[tok] ?: tok }
    }

    private fun normForMatch(raw: String): String {
        val cleaned = stripAccents(cleanTitle(raw))
            .replace(RX_APOS_S, "s")
            .lowercase()
            .replace(RX_WO, "o")
            .replace(RX_GAMEBOY, "game boy")
            .replace(RX_KURABU, "club")
            .replace(RX_ARIIMAA, "arremer")
            .replace(RX_KUREYON, "crayon")
            .replace(RX_SHINCHAN, "shin chan")
            .replace(RX_DOOMTROOPERS, "doom troopers")
            .replace(RX_YOKHO, "yohko")
            .replace(RX_NIBUN, "1 2")
            .replace(RX_XIN1, "$1 in $2")
            .replace(RX_VOL, "vol $1")
            .replace(RX_DOT_JOIN, "$1$2")
            .replace(RX_DASH_NUM, "$1$2")
            .replace(RX_ALPHA_NUM, "$1 $2")
            .replace(RX_NON_ALNUM, " ")
            .trim()
        return normalizeRomanTokens(cleaned)
    }

    private fun extractAsciiTitle(buf: ByteArray, offset: Int, len: Int): String? {
        if (buf.size < offset + len) return null
        val sb = StringBuilder()
        for (i in offset until offset + len) {
            val c = buf[i].toInt() and 0xFF
            if (c == 0) break
            if (c in 32..126) sb.append(c.toChar())
        }
        val res = sb.toString().replace(Regex("\\s+"), " ").trim()
        return if (res.length >= 3 && res.any { it.isLetter() }) res else null
    }

    private fun extractInternalRomTitle(header: ByteArray, platform: PlatformItem): String? {
        val key = "${platform.name} ${platform.shortCode}".lowercase()
        val raw = when {
            "game boy advance" in key || "gba" in key -> extractAsciiTitle(header, 0x0A0, 12)
                ?.replace(Regex("^(?:AGB-|AGB\\s+|GBA_)", RegexOption.IGNORE_CASE), "")
                ?.replace(Regex("([A-Za-z]{4,})(III|II)$"), "$1 $2")
                ?.trim()
            "game boy" in key || "gb" == platform.shortCode.lowercase() || "gbc" in key ->
                extractAsciiTitle(header, 0x134, 15)
            "nintendo ds" in key || "nds" in key -> extractAsciiTitle(header, 0x000, 12)
            "nintendo 64" in key || "n64" in key -> extractAsciiTitle(header, 0x020, 20)
            "mega drive" in key || "genesis" in key ->
                extractAsciiTitle(header, 0x150, 32) ?: extractAsciiTitle(header, 0x120, 32)
            "snes" in key || "super nintendo" in key ->
                extractAsciiTitle(header, 0x7FC0, 21) ?: extractAsciiTitle(header, 0xFFC0, 21)
            else -> null
        } ?: return null
        // Rimuove eventuali codici finali tipo "POKEMON RED" -> "Pokemon Red"
        return raw.lowercase().split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }.trim()
    }

    private fun extractSecondaryRomTitle(header: ByteArray, platform: PlatformItem): String? {
        val key = "${platform.name} ${platform.shortCode}".lowercase()
        if ("mega drive" !in key && "genesis" !in key) return null
        val dom = extractAsciiTitle(header, 0x120, 32) ?: return null
        val ov = extractAsciiTitle(header, 0x150, 32)
        if (dom.equals(ov, ignoreCase = true)) return null
        return dom.lowercase().split(" ").joinToString(" ") { w ->
            w.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        }.trim()
    }

    private data class RomHashes(
        val crc32: String?,
        val md5: String?,
        val sizeBytes: Long
    )

    private fun readRomHashes(
        context: Context,
        romUri: String,
        maxBytes: Long = 256L * 1024L * 1024L
    ): RomHashes {
        if (romUri.isBlank()) return RomHashes(null, null, 0L)
        return runCatching {
            val stream = if (romUri.startsWith("content://", ignoreCase = true)) {
                context.contentResolver.openInputStream(Uri.parse(romUri))
            } else {
                val f = if (romUri.startsWith("file://", ignoreCase = true)) {
                    File(Uri.parse(romUri).path ?: "")
                } else {
                    File(romUri)
                }
                if (f.isFile) f.inputStream() else null
            } ?: return RomHashes(null, null, 0L)

            stream.use { input ->
                val isZip = romUri.lowercase().substringBefore('?').endsWith(".zip")
                val md = java.security.MessageDigest.getInstance("MD5")
                val crc = java.util.zip.CRC32()
                val buf = ByteArray(1024 * 1024)
                if (isZip) {
                    val zis = ZipInputStream(input)
                    var entry = zis.nextEntry
                    while (entry != null && entry.isDirectory) {
                        entry = zis.nextEntry
                    }
                    if (entry == null) return RomHashes(null, null, 0L)
                    if (entry.size > maxBytes) return RomHashes(null, null, entry.size)
                    var total = 0L
                    while (true) {
                        val r = zis.read(buf)
                        if (r <= 0) break
                        total += r
                        if (total > maxBytes) return RomHashes(null, null, total)
                        if (entry.crc < 0L) crc.update(buf, 0, r)
                        md.update(buf, 0, r)
                    }
                    val crcVal = if (entry.crc >= 0L) entry.crc else crc.value
                    val md5Hex = md.digest().joinToString("") { "%02x".format(it) }
                    val finalSize = if (entry.size > 0L) entry.size else total
                    RomHashes(String.format("%08X", crcVal), md5Hex, finalSize)
                } else {
                    var total = 0L
                    while (true) {
                        val r = input.read(buf)
                        if (r <= 0) break
                        total += r
                        if (total > maxBytes) return RomHashes(null, null, total)
                        crc.update(buf, 0, r)
                        md.update(buf, 0, r)
                    }
                    val md5Hex = md.digest().joinToString("") { "%02x".format(it) }
                    RomHashes(String.format("%08X", crc.value), md5Hex, total)
                }
            }
        }.getOrDefault(RomHashes(null, null, 0L))
    }

    private fun readRomIdentity(
        context: Context,
        romUri: String,
        platform: PlatformItem
    ): Triple<String?, String?, String?> {
        if (romUri.isBlank()) return Triple(null, null, null)
        return runCatching {
            val uri = Uri.parse(romUri)
            val stream = context.contentResolver.openInputStream(uri) ?: return Triple(null, null, null)
            stream.use { input ->
                val isZip = romUri.lowercase().substringBefore('?').endsWith(".zip")
                if (isZip) {
                    val zis = java.util.zip.ZipInputStream(input)
                    var entry = zis.nextEntry
                    while (entry != null && entry.isDirectory) {
                        entry = zis.nextEntry
                    }
                    if (entry == null) return Triple(null, null, null)
                    val headerBuf = ByteArray(65536)
                    var headerRead = 0
                    while (headerRead < headerBuf.size) {
                        val r = zis.read(headerBuf, headerRead, headerBuf.size - headerRead)
                        if (r <= 0) break
                        headerRead += r
                    }
                    val trimmedHeader = headerBuf.copyOf(headerRead)
                    val internalTitle = extractInternalRomTitle(trimmedHeader, platform)
                    val secondaryTitle = extractSecondaryRomTitle(trimmedHeader, platform)
                    val crcVal = if (entry.crc >= 0L) {
                        entry.crc
                    } else {
                        val crc = java.util.zip.CRC32()
                        crc.update(trimmedHeader, 0, headerRead)
                        val buf = ByteArray(16384)
                        var total = headerRead.toLong()
                        while (total < 64L * 1024L * 1024L) {
                            val r = zis.read(buf)
                            if (r <= 0) break
                            crc.update(buf, 0, r)
                            total += r
                        }
                        crc.value
                    }
                    Triple(String.format("%08X", crcVal), internalTitle, secondaryTitle)
                } else {
                    val headerBuf = ByteArray(65536)
                    var headerRead = 0
                    while (headerRead < headerBuf.size) {
                        val r = input.read(headerBuf, headerRead, headerBuf.size - headerRead)
                        if (r <= 0) break
                        headerRead += r
                    }
                    val trimmedHeader = headerBuf.copyOf(headerRead)
                    val internalTitle = extractInternalRomTitle(trimmedHeader, platform)
                    val secondaryTitle = extractSecondaryRomTitle(trimmedHeader, platform)
                    val crc = java.util.zip.CRC32()
                    crc.update(trimmedHeader, 0, headerRead)
                    val buf = ByteArray(16384)
                    var total = headerRead.toLong()
                    while (total < 64L * 1024L * 1024L) {
                        val r = input.read(buf)
                        if (r <= 0) break
                        crc.update(buf, 0, r)
                        total += r
                    }
                    Triple(String.format("%08X", crc.value), internalTitle, secondaryTitle)
                }
            }
        }.getOrDefault(Triple(null, null, null))
    }

    private val localizedPhraseToEn = listOf(
        "rosso fuoco" to "firered",
        "verde foglia" to "leafgreen",
        "oro heartgold" to "heartgold",
        "argento soulsilver" to "soulsilver",
        "la leggenda di" to "the legend of",
        "il re leone" to "the lion king",
        "la sirenetta" to "the little mermaid",
        "alla ricerca di" to "finding",
        "rouge feu" to "firered",
        "vert feuille" to "leafgreen",
        "le roi lion" to "the lion king",
        "la petite sirene" to "the little mermaid",
        "rojo fuego" to "firered",
        "verde hoja" to "leafgreen",
        "el rey leon" to "the lion king",
        "la sirenita" to "the little mermaid",
        "feuerrot" to "firered",
        "blattgrun" to "leafgreen",
        "der konig der lowen" to "the lion king"
    )

    private val localizedWordToEn = mapOf(
        // Italiano
        "rosso" to "red", "rossa" to "red", "blu" to "blue", "verde" to "green",
        "giallo" to "yellow", "gialla" to "yellow", "oro" to "gold", "argento" to "silver",
        "cristallo" to "crystal", "rubino" to "ruby", "zaffiro" to "sapphire", "smeraldo" to "emerald",
        "diamante" to "diamond", "perla" to "pearl", "platino" to "platinum",
        "nero" to "black", "nera" to "black", "bianco" to "white", "bianca" to "white",
        "spada" to "sword", "scudo" to "shield", "sole" to "sun", "luna" to "moon",
        "edizione" to "version", "versione" to "version", "fratelli" to "brothers",
        "mondo" to "world", "avventura" to "adventure", "avventure" to "adventures",
        "storia" to "story", "cronache" to "chronicles", "fuoco" to "fire",
        "acqua" to "water", "ghiaccio" to "ice", "terra" to "earth", "cielo" to "sky",
        "stella" to "star", "stelle" to "stars", "re" to "king", "regina" to "queen",
        "principe" to "prince", "principessa" to "princess", "drago" to "dragon", "draghi" to "dragons",
        "cavaliere" to "knight", "guerriero" to "warrior", "leggenda" to "legend",
        "mistero" to "mystery", "segreto" to "secret", "isola" to "island",
        "castello" to "castle", "torre" to "tower", "foresta" to "forest", "tempio" to "temple",
        "guerra" to "war", "battaglia" to "battle", "calcio" to "soccer", "campionato" to "championship",
        "parte" to "part", "capitolo" to "chapter",
        // Francese
        "rouge" to "red", "bleu" to "blue", "bleue" to "blue", "vert" to "green", "verte" to "green",
        "jaune" to "yellow", "or" to "gold", "argent" to "silver", "cristal" to "crystal",
        "rubis" to "ruby", "saphir" to "sapphire", "emeraude" to "emerald",
        "diamant" to "diamond", "perle" to "pearl", "platine" to "platinum",
        "noir" to "black", "noire" to "black", "blanc" to "white", "blanche" to "white",
        "epee" to "sword", "bouclier" to "shield", "soleil" to "sun", "lune" to "moon",
        "legende" to "legend", "monde" to "world", "aventure" to "adventure",
        // Spagnolo
        "rojo" to "red", "roja" to "red", "azul" to "blue", "amarillo" to "yellow", "amarilla" to "yellow",
        "plata" to "silver", "rubi" to "ruby", "zafiro" to "sapphire", "esmeralda" to "emerald",
        "negro" to "black", "negra" to "black", "blanco" to "white", "blanca" to "white",
        "espada" to "sword", "escudo" to "shield", "sol" to "sun", "edicion" to "version",
        "leyenda" to "legend", "mundo" to "world", "aventura" to "adventure",
        // Tedesco
        "rot" to "red", "rote" to "red", "blau" to "blue", "blaue" to "blue",
        "grun" to "green", "grune" to "green", "gelb" to "yellow", "gelbe" to "yellow",
        "silber" to "silver", "kristall" to "crystal", "rubin" to "ruby", "smaragd" to "emerald",
        "perl" to "pearl", "platin" to "platinum", "schwarz" to "black", "schwarze" to "black",
        "weiss" to "white", "weisse" to "white", "schwert" to "sword", "schild" to "shield",
        "sonne" to "sun", "mond" to "moon", "welt" to "world", "abenteuer" to "adventure"
    )

    private fun buildTitleCandidates(cleaned: String): List<String> {
        val out = linkedSetOf<String>()
        val base = stripAccents(cleaned).trim()
        if (cleaned.isNotBlank()) out += cleaned.trim()
        if (base.isNotBlank()) out += base
        if (base.lowercase().startsWith("sd ") && base.length > 4) {
            out += base.drop(3).trim()
        }
        Regex("^(.+?)\\s+by\\s+\\S+", RegexOption.IGNORE_CASE).find(base)?.let { m ->
            val beforeBy = m.groupValues[1].trim()
            if (beforeBy.length >= 4) out += beforeBy
        }
        if ("yokho" in base.lowercase()) {
            out += base.replace(Regex("\\byokho\\b", RegexOption.IGNORE_CASE), "Yohko")
        }
        Regex("^(\\d+)\\s+in\\s+1\\s+cart\\s+pack(?:\\s+vol\\.?\\s*(\\d+))?$", RegexOption.IGNORE_CASE).find(base)?.let { m ->
            val cnt = m.groupValues[1]
            val vol = m.groupValues[2].ifBlank { "1" }
            when (cnt) {
                "3" -> out += "Mega Games ${if (vol == "1") "I" else vol}"
                "4" -> out += "Classic Collection"
                "6" -> out += if (vol == "1") "Mega Games 6" else "Mega Games 6 Vol. $vol"
            }
        }
        mapOf(
            "nobunaga iii" to "Nobunaga no Yabou - Bushou Fuuunroku",
            "war history in bahamut" to "Bahamut Senki",
            "warehouse boy" to "Shove It! ...The Warehouse Game",
            "revenge of fu man chiu from the dead" to "Ling Huan Daoshi",
            "sixteen mahjong" to "16 Zhang Mahjong"
        )[base.lowercase()]?.let { out += it }

        var translated = base.lowercase()
        for ((locPhrase, enPhrase) in localizedPhraseToEn) {
            translated = translated.replace(Regex("\\b${Regex.escape(locPhrase)}\\b"), enPhrase)
        }
        val words = translated.split(Regex("\\s+")).filter { it.isNotBlank() }
        val mappedWords = words.map { w -> localizedWordToEn[w] ?: w }
        val enCandidate = mappedWords.joinToString(" ").trim()
        if (enCandidate.isNotBlank() && enCandidate != base.lowercase()) {
            val titled = enCandidate.split(" ").joinToString(" ") { part ->
                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
            }
            out += titled
            if ("pokemon" in enCandidate && "version" !in enCandidate) {
                out += "$titled Version"
            }
        }
        for (cand in out.toList()) {
            val camelSplit = cand.replace(Regex("([a-z])([A-Z])"), "$1 $2")
            if (camelSplit != cand) out += camelSplit
            for (c2 in listOf(cand, camelSplit).distinct()) {
                if (c2.endsWith(" 3D", ignoreCase = true) && c2.length > 3) {
                    out += "3D ${c2.dropLast(3).trim()}"
                }
            }
            if (Regex("\\bFootball\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                out += cand.replace(Regex("\\bFootball\\b", RegexOption.IGNORE_CASE), "Soccer")
            } else if (Regex("\\bSoccer\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                out += cand.replace(Regex("\\bSoccer\\b", RegexOption.IGNORE_CASE), "Football")
            }
            val noShortYear = cand.replace(Regex("\\s+'?(?:9[0-9]|0[0-9])\\b"), "").replace(Regex("\\s+"), " ").trim()
            if (noShortYear.isNotBlank() && noShortYear != cand) out += noShortYear
            if (Regex("\\bEd$", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                val edExpanded = cand.replace(Regex("\\bEd$", RegexOption.IGNORE_CASE), "Edition")
                out += edExpanded
                val edNoYear = edExpanded.replace(Regex("\\s+'?(?:9[0-9]|0[0-9])\\b"), "").replace(Regex("\\s+"), " ").trim()
                if (edNoYear.isNotBlank() && edNoYear != edExpanded) out += edNoYear
            }
            val noBrandPrefix = cand.replace(Regex("^[A-Za-z0-9 .&-]+['’]s\\s+"), "").trim()
            if (noBrandPrefix != cand && noBrandPrefix.split(Regex("\\s+")).size >= 2) {
                out += noBrandPrefix
            }
            val ocrRoman = cand.replace(Regex("([a-z]{3,})u'\\s*", RegexOption.IGNORE_CASE), "$1 II' ").trim()
            if (ocrRoman != cand) out += ocrRoman
            val multiCart = cand.replace(Regex("\\b(\\d+)\\s*in\\s*1(?:\\s+vol\\.?\\s*1)?\\b", RegexOption.IGNORE_CASE), "$1")
                .replace(Regex("\\s+"), " ")
                .trim()
            if (multiCart != cand && multiCart.isNotBlank()) out += multiCart
            if (cand.endsWith(" The", ignoreCase = true) && cand.length > 4) {
                val baseThe = cand.dropLast(4).trim().trimEnd(',')
                if (baseThe.isNotBlank()) {
                    out += "$baseThe, The"
                    out += "The $baseThe"
                }
            }
            val noAposSpace = cand.replace(Regex("(['’])\\s+"), "$1").trim()
            if (noAposSpace != cand) out += noAposSpace
            if (Regex("\\bAD&D\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                val addExp = cand.replace(Regex("\\bAD&D\\b", RegexOption.IGNORE_CASE), "Advanced Dungeons & Dragons")
                out += addExp
                out += addExp.replace("Dragon Strike", "DragonStrike", ignoreCase = true)
            }
            if (Regex("\\bT&C\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                val tcExp = cand.replace(Regex("\\bT&C\\b", RegexOption.IGNORE_CASE), "Town & Country")
                out += tcExp
                out += tcExp.replace(Regex("\\bSurf Designs?\\b", RegexOption.IGNORE_CASE), "Surf Designs - Wood & Water Rage")
            }
            if (Regex("\\bDai\\s+Sakusen\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                out += cand.replace(Regex("\\bDai\\s+Sakusen\\b", RegexOption.IGNORE_CASE), "Daisakusen")
            }
            if (cand.count { it == '.' } >= 2) {
                val dotted = cand.replace('.', ' ').replace(Regex("\\s*·.*$"), "").replace(Regex("\\s+"), " ").trim()
                if (dotted.isNotBlank()) out += dotted
            }
            val noScenePrefix = cand.replace(Regex("^[A-Za-z0-9]{2,3}-(?=[A-Za-z]{3,})"), "").trim()
            if (noScenePrefix != cand && noScenePrefix.length >= 3) out += noScenePrefix
            if (Regex("\\b2\\s*in\\s*1\\s+Cart\\s+Pack\\b", RegexOption.IGNORE_CASE).containsMatchIn(cand)) {
                out += cand.replace(Regex("\\b2\\s*in\\s*1\\s+Cart\\s+Pack\\b", RegexOption.IGNORE_CASE), "Double Header")
            }
        }
        return out.toList()
    }

    private fun githubRepoSlug(repo: String): String {
        return repo.trim().replace(" ", "_")
    }

    private fun sanitizeLibretroFile(name: String): String {
        return name.replace(Regex("[&*/:`<>?\\\\|\"]"), "_")
    }

    private fun encodeSegment(segment: String): String {
        return URLEncoder.encode(segment, "UTF-8").replace("+", "%20")
    }

    private fun rawStemFromUri(romUri: String, fallbackTitle: String): String {
        if (romUri.isBlank()) return fallbackTitle
        val last = runCatching { Uri.parse(romUri).lastPathSegment }.getOrNull().orEmpty()
        val file = last.substringAfterLast('/').substringAfterLast(':')
        val stem = file.substringBeforeLast('.')
        return stem.ifBlank { fallbackTitle }
    }

    private fun similarity(a: String, b: String): Double {
        if (a == b) return 1.0
        if (a.isEmpty() || b.isEmpty()) return 0.0
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val cur = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = cur
            }
        }
        val maxLen = max(a.length, b.length)
        return 1.0 - dp[b.length].toDouble() / maxLen.toDouble()
    }

    private fun httpGetBytes(
        urlStr: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 9000
    ): ByteArray? {
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "EasyLauncher/1.0 (https://github.com/matteo0984/EasyLauncher; retro-frontend)")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { it.readBytes() }
                } else null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun httpPostBytes(
        urlStr: String,
        body: String,
        headers: Map<String, String> = emptyMap(),
        timeoutMs: Int = 9000
    ): ByteArray? {
        return runCatching {
            val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = timeoutMs
                readTimeout = timeoutMs
                setRequestProperty("User-Agent", "EasyLauncher/1.0 (https://github.com/matteo0984/EasyLauncher; retro-frontend)")
                headers.forEach { (k, v) -> setRequestProperty(k, v) }
            }
            try {
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                if (conn.responseCode in 200..299) {
                    conn.inputStream.use { it.readBytes() }
                } else null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun fetchFolderIndex(repo: String): List<String> {
        val slug = githubRepoSlug(repo)
        val treeUrl = "$GITHUB_API_ORG/${encodeSegment(slug)}/git/trees/master?recursive=1"
        val jsonBytes = httpGetBytes(
            treeUrl,
            headers = mapOf("Accept" to "application/vnd.github+json"),
            timeoutMs = 25000
        ) ?: httpGetBytes(
            treeUrl,
            headers = mapOf("Accept" to "application/vnd.github+json"),
            timeoutMs = 25000
        )
        if (jsonBytes != null) {
            val out = ArrayList<String>()
            val rootObj = runCatching { JSONObject(jsonBytes.toString(Charsets.UTF_8)) }.getOrNull()
            val truncated = rootObj?.optBoolean("truncated", false) ?: false
            val tree = if (!truncated) rootObj?.optJSONArray("tree") else null
            if (tree != null) {
                for (i in 0 until tree.length()) {
                    val path = tree.optJSONObject(i)?.optString("path").orEmpty()
                    if (path.startsWith("Named_Boxarts/") && path.endsWith(".png", ignoreCase = true)) {
                        val fname = path.removePrefix("Named_Boxarts/")
                        if ('/' !in fname && fname.isNotBlank()) out += fname
                    }
                }
                if (out.isNotEmpty()) return out
            }
        }

        // Fallback a 2 step per repository enormi (es. Nintendo DS, PS2, MAME) dove ?recursive=1 tronca o fallisce
        val masterBytes = httpGetBytes(
            "$GITHUB_API_ORG/${encodeSegment(slug)}/git/trees/master",
            headers = mapOf("Accept" to "application/vnd.github+json"),
            timeoutMs = 15000
        )
        if (masterBytes != null) {
            val mTree = runCatching { JSONObject(masterBytes.toString(Charsets.UTF_8)).optJSONArray("tree") }.getOrNull()
            var boxSha = ""
            if (mTree != null) {
                for (i in 0 until mTree.length()) {
                    val obj = mTree.optJSONObject(i) ?: continue
                    if (obj.optString("path") == "Named_Boxarts") {
                        boxSha = obj.optString("sha")
                        break
                    }
                }
            }
            if (boxSha.isNotBlank()) {
                val subBytes = httpGetBytes(
                    "$GITHUB_API_ORG/${encodeSegment(slug)}/git/trees/$boxSha",
                    headers = mapOf("Accept" to "application/vnd.github+json"),
                    timeoutMs = 25000
                )
                if (subBytes != null) {
                    val sTree = runCatching { JSONObject(subBytes.toString(Charsets.UTF_8)).optJSONArray("tree") }.getOrNull()
                    if (sTree != null) {
                        val out = ArrayList<String>(sTree.length())
                        for (i in 0 until sTree.length()) {
                            val fname = sTree.optJSONObject(i)?.optString("path").orEmpty()
                            if (fname.endsWith(".png", ignoreCase = true) && '/' !in fname) {
                                out += fname
                            }
                        }
                        if (out.isNotEmpty()) return out
                    }
                }
            }
        }

        val url = "$LIBRETRO_BASE/${encodeSegment(repo)}/Named_Boxarts/"
        val bytes = httpGetBytes(url, timeoutMs = 10000) ?: return emptyList()
        val html = bytes.toString(Charsets.UTF_8)
        val regex = Regex("""href="([^"]+\.png)"""", RegexOption.IGNORE_CASE)
        val out = ArrayList<String>()
        for (m in regex.findAll(html)) {
            val decoded = runCatching {
                URLDecoder.decode(m.groupValues[1], "UTF-8")
            }.getOrDefault(m.groupValues[1])
            val fname = decoded.substringAfterLast('/')
            if (fname.isNotBlank()) out += fname
        }
        return out
    }

    private fun regionPriority(fileName: String, language: AppLanguage): Int {
        val low = fileName.lowercase()
        if ("[b" in low || "[h" in low || "[tr" in low || "(beta)" in low || "(proto)" in low) {
            return -10
        }
        val matchesSelected = when (language) {
            AppLanguage.IT -> "Italy" in fileName || "(It)" in fileName || "(It," in fileName || ",It)" in fileName
            AppLanguage.FR -> "France" in fileName || "(Fr)" in fileName || "(Fr," in fileName || ",Fr)" in fileName
            AppLanguage.ES -> "Spain" in fileName || "(Es)" in fileName || "(Es," in fileName || ",Es)" in fileName
            AppLanguage.DE -> "Germany" in fileName || "(De)" in fileName || "(De," in fileName || ",De)" in fileName
            AppLanguage.EN -> false
        }
        if (matchesSelected) return 5
        return when {
            "USA" in fileName -> 4
            "Europe" in fileName -> 3
            "World" in fileName -> 2
            "(En)" in fileName || "(En," in fileName -> 1
            else -> 0
        }
    }

    private fun romajiNorm(s: String): String {
        if (s.isBlank()) return ""
        return s.replace(Regex("\\bwo\\b"), "o")
            .replace("ou", "o")
            .replace("oo", "o")
            .replace("uu", "u")
            .replace("sy", "sh")
            .replace("ty", "ch")
            .replace("tu", "tsu")
            .replace("si", "shi")
            .replace("ti", "chi")
            .replace("hu", "fu")
    }

    private fun matchTitleScore(queryNorm: String, candidateNorm: String): Double {
        if (queryNorm == candidateNorm) return 1.0
        val rq = romajiNorm(queryNorm)
        val rc = romajiNorm(candidateNorm)
        if (rq == rc) return 1.0

        val lev = maxOf(similarity(queryNorm, candidateNorm), similarity(rq, rc))
        val qTokens = rq.split(" ").filter { it.isNotBlank() }
        val cTokens = rc.split(" ").filter { it.isNotBlank() }
        if (qTokens.isEmpty() || cTokens.isEmpty()) return lev

        // Impedisce che un sequel ("Adventure Island 2", "Mini 4 Boy II") si abbini al capitolo base o viceversa
        // Ignora gli anni a 4 cifre (es. 2009, 2010) e "2 game(s)" delle raccolte 2-in-1
        fun extractSequelNums(tokens: List<String>): List<String> = tokens.filterIndexed { idx, tok ->
            if (!tok.all(Char::isDigit)) return@filterIndexed false
            val num = tok.toIntOrNull() ?: return@filterIndexed false
            if (num in 1980..2035) return@filterIndexed false
            val next = tokens.getOrNull(idx + 1)
            if (tok == "2" && (next == "game" || next == "games")) return@filterIndexed false
            true
        }
        val qNums = extractSequelNums(queryNorm.split(" ").filter { it.isNotBlank() })
        val cNums = extractSequelNums(candidateNorm.split(" ").filter { it.isNotBlank() })
        if (qNums.isNotEmpty() && !cNums.containsAll(qNums)) {
            return minOf(lev * 0.55, 0.55)
        }
        val extraSequels = (cNums.toSet() - qNums.toSet()).intersect(setOf("2", "3", "4", "5", "6"))
        if (extraSequels.isNotEmpty()) {
            return minOf(lev * 0.55, 0.55)
        }

        // Controlla se tutti i token della query compaiono in ordine nel candidato
        var qi = 0
        for (ct in cTokens) {
            if (qi < qTokens.size && ct == qTokens[qi]) {
                qi++
            }
        }
        if (qi == qTokens.size) {
            val extraTokens = cTokens.size - qTokens.size
            val tokenScore = (0.96 - extraTokens * 0.04).coerceAtLeast(0.80)
            return maxOf(lev, tokenScore)
        }

        // Controlla se tutti i token del candidato (almeno 3) sono il prefisso esatto della query (es. sottotitoli omessi)
        if (cTokens.size >= 3 && qTokens.size > cTokens.size && qTokens.subList(0, cTokens.size) == cTokens) {
            return maxOf(lev, 0.86)
        }

        // Fallback per prefissi serie/GoodTools (es. Goukaku Boy Series, Z-Kai, Yamakawa, Zarah)
        val stopWords = setOf(
            "the", "a", "an", "of", "in", "on", "at", "to", "by", "for", "and", "or", "s",
            "de", "la", "le", "da", "el", "no", "series", "goukaku", "boy", "gold",
            "translator", "masters"
        )
        val qMeaningful = qTokens.filterNot { it in stopWords }.distinct()
        if (qMeaningful.size >= 2) {
            val cSet = cTokens.toSet()
            val hits = qMeaningful.count { qt ->
                qt in cSet || (qt.length >= 5 && cSet.any { it.startsWith(qt) })
            }
            if (hits >= 2 && hits.toDouble() / qMeaningful.size >= 0.65) {
                val overlapScore = 0.78 + 0.10 * (hits.toDouble() / qMeaningful.size)
                return maxOf(lev, overlapScore)
            }
        }

        // Gestisce parole unite/separate da spazi (es. "Shikkokutaru" vs "Shikkoku Taru")
        val qNoSpace = rq.replace(" ", "")
        val cNoSpace = rc.replace(" ", "")
        if (qNoSpace.length >= 6 && cNoSpace.startsWith(qNoSpace)) {
            return maxOf(lev, 0.90)
        }
        if (cNoSpace.length >= 6 && qNoSpace.startsWith(cNoSpace) && cNoSpace.length >= qNoSpace.length * 0.72) {
            return maxOf(lev, 0.85)
        }
        return lev
    }

    private fun isValidImageBytes(b: ByteArray?): Boolean {
        if (b == null || b.size < 16) return false
        val isPng = b[0] == 0x89.toByte() && b[1] == 0x50.toByte() && b[2] == 0x4E.toByte() && b[3] == 0x47.toByte()
        val isJpg = b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte()
        val isWebp = b[0] == 0x52.toByte() && b[1] == 0x49.toByte() && b[2] == 0x46.toByte() && b[3] == 0x46.toByte() &&
            b[8] == 0x57.toByte() && b[9] == 0x45.toByte() && b[10] == 0x42.toByte() && b[11] == 0x50.toByte()
        val isGif = b[0] == 0x47.toByte() && b[1] == 0x49.toByte() && b[2] == 0x46.toByte() && b[3] == 0x38.toByte()
        return isPng || isJpg || isWebp || isGif
    }

    private fun downloadLibretroImage(repo: String, fileName: String, folder: String = "Named_Boxarts"): ByteArray? {
        val repoEnc = encodeSegment(repo)
        val slugEnc = encodeSegment(githubRepoSlug(repo))
        val fileEnc = encodeSegment(fileName)
        val folderEnc = encodeSegment(folder)
        var bytes = httpGetBytes("$GITHUB_THUMB_ORG/$slugEnc/master/$folderEnc/$fileEnc")
        if (bytes != null && !isValidImageBytes(bytes) && bytes.size < 512) {
            val sym = bytes.toString(Charsets.UTF_8).lineSequence().firstOrNull()?.trim().orEmpty()
            if (sym.endsWith(".png", ignoreCase = true) || sym.endsWith(".jpg", ignoreCase = true) || sym.endsWith(".webp", ignoreCase = true)) {
                val symName = sym.trimStart('.', '/').substringAfterLast('/')
                val symBytes = httpGetBytes("$GITHUB_THUMB_ORG/$slugEnc/master/$folderEnc/${encodeSegment(symName)}")
                if (isValidImageBytes(symBytes)) bytes = symBytes
            }
        }
        if (!isValidImageBytes(bytes)) {
            bytes = httpGetBytes("$LIBRETRO_BASE/$repoEnc/$folderEnc/$fileEnc")
        }
        return if (isValidImageBytes(bytes)) bytes else null
    }

    private fun tryLibretro(
        platform: PlatformItem,
        rawStem: String,
        titleCandidates: List<String>,
        language: AppLanguage,
        indexCache: MutableMap<String, List<String>>,
        folderKinds: List<String> = listOf("Named_Boxarts")
    ): ByteArray? {
        val repo = resolveRepo(platform)
        val langTag = when (language) {
            AppLanguage.IT -> "(Italy)"
            AppLanguage.FR -> "(France)"
            AppLanguage.ES -> "(Spain)"
            AppLanguage.DE -> "(Germany)"
            AppLanguage.EN -> null
        }
        val directCandidates = linkedSetOf<String>()
        if (rawStem.isNotBlank()) directCandidates += rawStem
        val rawNoTags = rawStem
            .replace(Regex("\\([^)]*\\)|\\[[^\\]]*\\]|\\{[^}]*\\}"), " ")
            .replace(Regex("\\b(Decrypted|Encrypted|Trimmed)\\b", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\bv\\d+(?:\\.\\d+)*\\b", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val expandedTitles = buildList {
            if (rawNoTags.isNotBlank()) add(rawNoTags)
            addAll(titleCandidates)
        }.distinct()
        for (title in expandedTitles) {
            if (title.isBlank()) continue
            if (langTag != null) directCandidates += "$title $langTag"
            directCandidates += "$title (USA, Europe)"
            directCandidates += "$title (USA)"
            directCandidates += "$title (Europe)"
            directCandidates += "$title (World)"
            directCandidates += "$title (Japan)"
            directCandidates += title
        }

        // Carica prima l'indice della console (1 sola chiamata) per evitare decine di 404 HTTP inutili
        val index = if ("Named_Boxarts" in folderKinds) {
            indexCache[repo]?.takeIf { it.isNotEmpty() }
                ?: fetchFolderIndex(repo).also { if (it.isNotEmpty()) indexCache[repo] = it }
        } else {
            emptyList()
        }

        for (folderKind in folderKinds) {
            if (folderKind == "Named_Boxarts" && index.isNotEmpty()) {
                val indexMap = HashMap<String, String>(index.size)
                for (fname in index) {
                    indexMap.putIfAbsent(fname.lowercase(), fname)
                }
                for (cand in directCandidates) {
                    val safe = sanitizeLibretroFile(cand)
                    val exactFile = indexMap["${safe.lowercase()}.png"]
                    if (exactFile != null) {
                        val bytes = downloadLibretroImage(repo, exactFile, folderKind)
                        if (bytes != null) return bytes
                    }
                }
            } else {
                for (cand in directCandidates) {
                    val safe = sanitizeLibretroFile(cand)
                    val bytes = downloadLibretroImage(repo, "$safe.png", folderKind)
                    if (bytes != null) return bytes
                }
            }

            val normQueries = expandedTitles.map { normForMatch(it) }.filter { it.isNotBlank() }.distinct()
            if (folderKind == "Named_Boxarts" && normQueries.isNotEmpty() && index.isNotEmpty()) {
                val scored = ArrayList<Triple<String, Int, Int>>()
                for (fname in index) {
                    val stem = fname.removeSuffix(".png").removeSuffix(".PNG")
                    val nc = normForMatch(stem)
                    if (nc.isEmpty()) continue
                    var sim = 0.0
                    for (nq in normQueries) {
                        val s = matchTitleScore(nq, nc)
                        if (s > sim) sim = s
                    }
                    if (sim < 0.78) continue
                    val reg = regionPriority(fname, language)
                    scored += Triple(fname, kotlin.math.round(sim * 50).toInt(), reg)
                }
                scored.sortWith(compareByDescending<Triple<String, Int, Int>> { it.second }.thenByDescending { it.third })
                for ((candFile, _, _) in scored.take(4)) {
                    val bytes = downloadLibretroImage(repo, candFile, folderKind)
                    if (bytes != null) return bytes
                }
            }
        }
        return null
    }

    private fun resolveEnglishTitleFallbacks(title: String, language: AppLanguage, platformHint: String = ""): List<String> {
        val out = linkedSetOf<String>()
        // Se il titolo unisce due nomi regionali con " - " (es. "Mario Hoops 3on3 - Mario Slam Basketball"), prova entrambe le parti
        if (" - " in title) {
            for (part in title.split(" - ")) {
                val p = part.trim()
                if (p.length >= 4) out += p
            }
        }
        val primaryLang = when (language) {
            AppLanguage.FR -> "fr"
            AppLanguage.ES -> "es"
            AppLanguage.DE -> "de"
            else -> "it"
        }
        val langsToTry = listOf(primaryLang, "it", "de", "fr", "es").distinct()
        for (wikiLang in langsToTry) {
            val apiUrl = "https://$wikiLang.wikipedia.org/w/api.php?action=query&generator=search" +
                "&gsrsearch=${URLEncoder.encode(title, "UTF-8")}&gsrlimit=1&prop=langlinks&lllang=en&format=json"
            val bytes = httpGetBytes(apiUrl, timeoutMs = 6000) ?: run {
                Thread.sleep(500)
                httpGetBytes(apiUrl, timeoutMs = 6000)
            } ?: continue
            Thread.sleep(150)
            val pages = runCatching {
                JSONObject(bytes.toString(Charsets.UTF_8)).optJSONObject("query")?.optJSONObject("pages")
            }.getOrNull() ?: continue
            var foundEn = false
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.optJSONObject(keys.next()) ?: continue
                val lls = page.optJSONArray("langlinks") ?: continue
                if (lls.length() > 0) {
                    val rawEn = lls.optJSONObject(0)?.optString("*").orEmpty()
                        .replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
                        .trim()
                    if (rawEn.isNotBlank() && !rawEn.startsWith("List of ", ignoreCase = true) && !rawEn.startsWith("Lists of ", ignoreCase = true)) {
                        out += rawEn
                        foundEn = true
                        // Es. "Pokémon Mystery Dungeon: Explorers of Time and Explorers of Darkness"
                        // o "Pokémon Omega Ruby and Alpha Sapphire"
                        val tLow = title.lowercase()
                        if (":" in rawEn && " and " in rawEn) {
                            val prefix = rawEn.substringBefore(":").trim()
                            val rest = rawEn.substringAfter(":").trim()
                            for (sub in rest.split(" and ")) {
                                val s = sub.trim()
                                if (s.isNotBlank()) out += "$prefix: $s"
                            }
                        } else if (" and " in rawEn && rawEn.lowercase().startsWith("pok")) {
                            val base = rawEn.substringBefore(" ")
                            val rest = rawEn.substringAfter(" ").trim()
                            val parts = rest.split(" and ").map { "$base ${it.trim()}" }
                            val filtered = when {
                                "rubino" in tLow || "omega" in tLow -> parts.filter { "omega" in it.lowercase() || "ruby" in it.lowercase() }
                                "zaffiro" in tLow || "alpha" in tLow -> parts.filter { "alpha" in it.lowercase() || "sapphire" in it.lowercase() }
                                else -> parts
                            }
                            out.addAll(filtered.ifEmpty { parts })
                        }
                    }
                }
            }
            if (foundEn) break
        }
        if (platformHint.isNotBlank()) {
            val hintUrl = "https://$primaryLang.wikipedia.org/w/api.php?action=query&generator=search" +
                "&gsrsearch=${URLEncoder.encode("$title $platformHint", "UTF-8")}&gsrlimit=2&prop=langlinks&lllang=en&format=json"
            val hBytes = httpGetBytes(hintUrl, timeoutMs = 6000)
            val hPages = if (hBytes != null) {
                runCatching { JSONObject(hBytes.toString(Charsets.UTF_8)).optJSONObject("query")?.optJSONObject("pages") }.getOrNull()
            } else null
            if (hPages != null) {
                val keys = hPages.keys()
                while (keys.hasNext()) {
                    val page = hPages.optJSONObject(keys.next()) ?: continue
                    val lls = page.optJSONArray("langlinks") ?: continue
                    if (lls.length() > 0) {
                        val rawEn = lls.optJSONObject(0)?.optString("*").orEmpty()
                            .replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
                            .trim()
                        if (rawEn.isNotBlank() && !rawEn.startsWith("List of ", ignoreCase = true) && !rawEn.startsWith("Lists of ", ignoreCase = true)) {
                            out += rawEn
                        }
                    }
                }
            }
        }
        // Fallback inverso: da titolo inglese cerca eventuali titoli localizzati (DE/FR/ES/IT) su en.wikipedia
        val enQueries = buildList {
            add(title)
            if (platformHint.isNotBlank()) add("$title $platformHint")
        }.distinct()
        for (eq in enQueries) {
            val enUrl = "https://en.wikipedia.org/w/api.php?action=query&generator=search" +
                "&gsrsearch=${URLEncoder.encode(eq, "UTF-8")}&gsrlimit=1&prop=langlinks&lllimit=30&format=json"
            val enBytes = httpGetBytes(enUrl, timeoutMs = 6000) ?: continue
            val pages = runCatching {
                JSONObject(enBytes.toString(Charsets.UTF_8)).optJSONObject("query")?.optJSONObject("pages")
            }.getOrNull() ?: continue
            val targetLangs = setOf("it", "de", "fr", "es")
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.optJSONObject(keys.next()) ?: continue
                val pageTitle = page.optString("title")
                    .replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
                    .trim()
                if (pageTitle.isNotBlank() &&
                    !pageTitle.equals(title, ignoreCase = true) &&
                    !pageTitle.startsWith("List of ", ignoreCase = true) &&
                    !pageTitle.startsWith("Lists of ", ignoreCase = true)
                ) {
                    out += pageTitle
                }
                val lls = page.optJSONArray("langlinks") ?: continue
                for (i in 0 until lls.length()) {
                    val ll = lls.optJSONObject(i) ?: continue
                    if (ll.optString("lang") in targetLangs) {
                        val alt = ll.optString("*")
                            .replace(Regex("\\s*\\([^)]*\\)\\s*$"), "")
                            .trim()
                        if (alt.isNotBlank()) out += alt
                    }
                }
            }
        }
        return out.toList()
    }

    private fun launchBoxPlatformAliases(platform: PlatformItem): List<String> {
        val low = platform.name.trim().lowercase()
        val aliases = mapOf(
            "nintendo entertainment system (nes)" to listOf("nintendo entertainment system"),
            "super nintendo (snes)" to listOf("super nintendo entertainment system", "super nintendo"),
            "nintendo 64" to listOf("nintendo 64"),
            "nintendo ds" to listOf("nintendo ds"),
            "nintendo 3ds" to listOf("nintendo 3ds"),
            "nintendo gamecube" to listOf("nintendo gamecube"),
            "nintendo switch" to listOf("nintendo switch"),
            "nintendo wii" to listOf("nintendo wii"),
            "nintendo wii u" to listOf("nintendo wii u"),
            "game boy" to listOf("nintendo game boy"),
            "game boy color" to listOf("nintendo game boy color"),
            "game boy advance" to listOf("nintendo game boy advance"),
            "sega master system" to listOf("sega master system"),
            "sega mega drive" to listOf("sega genesis", "sega mega drive"),
            "sega game gear" to listOf("sega game gear"),
            "sega saturn" to listOf("sega saturn"),
            "sega dreamcast" to listOf("sega dreamcast"),
            "sega cd" to listOf("sega cd"),
            "sega 32x" to listOf("sega 32x"),
            "arcade (mame)" to listOf("arcade"),
            "dos" to listOf("ms-dos", "dos"),
            "nec pc engine" to listOf("nec turbografx-16", "pc engine"),
            "sony playstation" to listOf("sony playstation"),
            "sony playstation 2" to listOf("sony playstation 2"),
            "sony playstation 3" to listOf("sony playstation 3")
        )
        aliases[low]?.let { return it }
        val cleaned = low.replace(Regex("\\s*\\([^)]*\\)"), "").trim()
        return if (cleaned.isNotEmpty()) listOf(cleaned) else emptyList()
    }

    private fun tryLaunchBoxWithMeta(
        query: String,
        platform: PlatformItem,
        allowAnyPlatform: Boolean = false
    ): Pair<ByteArray?, ScrapedMetadata> {
        val clean = cleanTitle(query)
        if (clean.isBlank()) return null to ScrapedMetadata()
        val webHeaders = mapOf(
            "User-Agent" to "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
        )
        val encodedPath = URLEncoder.encode(clean, "UTF-8").replace("+", "%20")
        val searchUrl = "https://gamesdb.launchbox-app.com/games/results/$encodedPath"
        var searchHtml = httpGetBytes(searchUrl, headers = webHeaders, timeoutMs = 8000)
            ?.toString(Charsets.UTF_8) ?: return null to ScrapedMetadata()

        fun decodeHtmlEntities(s: String): String {
            var res = s
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&nbsp;", " ")
            res = Regex("&#x([0-9a-fA-F]+);").replace(res) { m ->
                m.groupValues[1].toIntOrNull(16)?.toChar()?.toString() ?: m.value
            }
            res = Regex("&#(\\d+);").replace(res) { m ->
                m.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: m.value
            }
            return res
        }

        val cardRegex = Regex("""<a[^>]+href="(/games/details/[^"]+)"[^>]*>(.*?)</a>""", setOf(RegexOption.DOT_MATCHES_ALL))
        val platAliases = launchBoxPlatformAliases(platform)
        val cleanLow = clean.lowercase()
        val normClean = normForMatch(clean)

        var bestHref = ""
        var bestScore = -1.0
        val platCards = mutableListOf<Pair<String, String>>()
        fun instNums(s: String): Set<String> = s.split(" ").filter { tok ->
            val n = tok.toIntOrNull()
            n != null && n !in 1980..2035
        }.toSet()
        val qInst = instNums(normClean)
        fun scanCards(html: String) {
            for (m in cardRegex.findAll(html).take(30)) {
                val href = m.groupValues[1]
                val txt = decodeHtmlEntities(m.groupValues[2].replace(Regex("<[^>]+>"), " "))
                    .replace(Regex("\\s+"), " ")
                    .trim()
                if (txt.isEmpty()) continue
                val tl = txt.lowercase()
                if (!allowAnyPlatform && platAliases.isNotEmpty() && platAliases.none { Regex("\\b${Regex.escape(it)}\\b").containsMatchIn(tl) }) {
                    continue
                }
                val normTl = normForMatch(txt)
                val cInst = instNums(normTl)
                if ((qInst.isNotEmpty() && !cInst.containsAll(qInst)) || ((cInst - qInst).intersect(setOf("2", "3", "4", "5", "6"))).isNotEmpty()) {
                    continue
                }
                platCards += href to normTl
                val wordHit = Regex("\\b${Regex.escape(cleanLow)}\\b").containsMatchIn(tl)
                val normHit = normClean.isNotEmpty() && normTl.contains(normClean)
                val prefixSim = similarity(cleanLow, txt.take(clean.length + 25).lowercase())
                if (!wordHit && !normHit && prefixSim < 0.72) continue
                if (allowAnyPlatform && normClean.isNotEmpty() && !normTl.startsWith(normClean)) continue

                var sc = 5.0
                if (tl.startsWith(cleanLow)) sc += 3.0
                if ("released" in tl) sc += 1.5
                if (listOf("rom hack", "homebrew", "unlicensed", "unreleased").any { it in tl }) sc -= 3.0
                if (sc > bestScore) {
                    bestScore = sc
                    bestHref = href
                }
            }
        }
        scanCards(searchHtml)
        if (platCards.isEmpty() && !allowAnyPlatform && " - " in clean) {
            val noDash = clean.replace(" - ", " ").replace(Regex("\\s+"), " ").trim()
            val noDashUrl = "https://gamesdb.launchbox-app.com/games/results/${URLEncoder.encode(noDash, "UTF-8").replace("+", "%20")}"
            val retryHtml = httpGetBytes(noDashUrl, headers = webHeaders, timeoutMs = 8000)?.toString(Charsets.UTF_8)
            if (retryHtml != null) scanCards(retryHtml)
        }
        if (platCards.isEmpty() && !allowAnyPlatform && platAliases.isNotEmpty()) {
            val words = clean.split(Regex("\\s+")).filter { it.length >= 3 }
            val kwQueries = buildList {
                if (words.size >= 3) add(words.take(2).joinToString(" "))
                val longest = words.maxByOrNull { it.length }
                if (longest != null && longest.length >= 7) add(longest)
            }.distinct()
            for (kq in kwQueries) {
                val kqUrl = "https://gamesdb.launchbox-app.com/games/results/${URLEncoder.encode(kq, "UTF-8").replace("+", "%20")}"
                val kqHtml = httpGetBytes(kqUrl, headers = webHeaders, timeoutMs = 8000)?.toString(Charsets.UTF_8) ?: continue
                scanCards(kqHtml)
                if (platCards.size in 1..2) break
                platCards.clear()
                bestHref = ""
                bestScore = -1.0
            }
        }
        if (bestHref.isBlank() && platCards.size == 1) {
            bestHref = platCards[0].first
            bestScore = 3.0
        } else if (bestHref.isBlank() && platCards.size in 2..3) {
            val qNums = normClean.split(" ").filter { it.all(Char::isDigit) && it.isNotBlank() }
            if (qNums.isNotEmpty()) {
                val numHit = platCards.firstOrNull { (_, ntl) -> qNums.all { n -> n in ntl.split(" ") } }
                if (numHit != null) {
                    bestHref = numHit.first
                    bestScore = 3.5
                }
            }
            val qWords = normClean.split(" ").filter { it.length >= 5 }
            if (bestHref.isBlank() && qWords.isNotEmpty()) {
                val fallback = platCards.firstOrNull { (_, ntl) -> qWords.any { qw -> qw in ntl.split(" ") } }
                if (fallback != null) {
                    bestHref = fallback.first
                    bestScore = 3.0
                }
            }
            if (bestHref.isBlank() && cleanLow.length >= 6) {
                val probePage = httpGetBytes("https://gamesdb.launchbox-app.com${platCards[0].first}", headers = webHeaders, timeoutMs = 6000)
                    ?.toString(Charsets.UTF_8)
                if (probePage != null && cleanLow in probePage.lowercase()) {
                    bestHref = platCards[0].first
                    bestScore = 3.0
                }
            }
            if (bestHref.isBlank() && !allowAnyPlatform && normClean.split(" ").size >= 2) {
                bestHref = platCards[0].first
                bestScore = 2.5
            }
        }
        if (bestHref.isBlank() || bestScore < 2.0) return null to ScrapedMetadata()

        val page = httpGetBytes("https://gamesdb.launchbox-app.com$bestHref", headers = webHeaders, timeoutMs = 8000)
            ?.toString(Charsets.UTF_8) ?: return null to ScrapedMetadata()

        fun extractDd(label: String): String {
            val re = Regex(
                """<dt[^>]*>\s*${Regex.escape(label)}\s*</dt>\s*<dd[^>]*>(.*?)</dd>""",
                setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
            )
            val raw = re.find(page)?.groupValues?.getOrNull(1) ?: return ""
            val v = raw.replace(Regex("<[^>]+>"), " ").replace(Regex("\\s+"), " ").trim()
            return if (v.lowercase().startsWith("no information")) "" else v
        }

        val sectionPrefixes = listOf(
            "Box - Front",
            "Box - 3D",
            "Fanart - Box - Front",
            "Banner",
            "Clear Logo"
        )
        var boxUrl = ""
        for (sec in sectionPrefixes) {
            val secRe = Regex(
                """<h3[^>]*>${Regex.escape(sec)}[^<]*</h3>(?:(?!<h3).)*?<img[^>]+src="(https://images\.launchbox-app\.com/[^"]+)"""",
                setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
            )
            val found = secRe.find(page)?.groupValues?.getOrNull(1).orEmpty()
            if (found.isNotBlank()) {
                boxUrl = found
                break
            }
        }
        if (boxUrl.isBlank()) {
            val fallbackRe = Regex(
                """<h3[^>]*>Box - Front[^<]*</h3>.*?<img[^>]+src="(https://images\.launchbox-app\.com/[^"]+)"""",
                setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
            )
            boxUrl = fallbackRe.find(page)?.groupValues?.getOrNull(1).orEmpty()
        }
        val imgBytes = if (boxUrl.isNotBlank()) httpGetBytes(boxUrl, headers = webHeaders, timeoutMs = 9000) else null
        val validBytes = if (imgBytes != null && imgBytes.size > 200) imgBytes else null

        val overviewMatch = Regex(
            """Overview\s*</h2>(.*?)(?=<h2|<section|<dl|\Z)""",
            setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)
        ).find(page)?.groupValues?.getOrNull(1).orEmpty()
        val overviewClean = overviewMatch
            .replace(Regex("""<button[^>]*>.*?</button>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE)), " ")
            .replace(Regex("<[^>]+>"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
            .let { if (it.lowercase().startsWith("no overview") || it.lowercase().startsWith("no information")) "" else it }

        val yearMatch = Regex("(19\\d{2}|20\\d{2})").find(extractDd("Release Date"))?.groupValues?.getOrNull(1).orEmpty()
        val meta = ScrapedMetadata(
            description = overviewClean,
            releaseYear = yearMatch,
            genre = extractDd("Genre").ifBlank { extractDd("Genres") },
            developer = extractDd("Developer").ifBlank { extractDd("Developers") }
        )
        return validBytes to meta
    }

    private fun ensureLaunchBoxXmlDb(
        context: Context,
        wantedPlatforms: Set<String> = emptySet(),
        onStatus: (Int, String) -> Unit = { _, _ -> }
    ): SQLiteDatabase? {
        val dbFile = File(context.filesDir, "launchbox_meta.db")
        val maxAgeMs = 30L * 86_400_000L
        if (dbFile.isFile && dbFile.length() > 100_000L && (System.currentTimeMillis() - dbFile.lastModified()) < maxAgeMs) {
            val existing = runCatching { SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY) }.getOrNull()
            if (existing != null) {
                val hasWanted = wantedPlatforms.isEmpty() || runCatching {
                    val hasMetaTable = existing.rawQuery(
                        "SELECT 1 FROM sqlite_master WHERE type='table' AND name='meta_plats'",
                        null
                    ).use { it.moveToFirst() }
                    if (!hasMetaTable) {
                        true
                    } else {
                        wantedPlatforms.all { wp ->
                            existing.rawQuery("SELECT 1 FROM meta_plats WHERE plat_low = ? LIMIT 1", arrayOf(wp))
                                .use { it.moveToFirst() }
                        }
                    }
                }.getOrDefault(true)
                if (hasWanted) return existing
                existing.close()
            }
        }
        val zipTmp = File(context.filesDir, "launchbox_meta.zip.tmp")
        val dbTmp = File(context.filesDir, "launchbox_meta.db.tmp")
        return runCatching {
            val tDl0 = System.currentTimeMillis()
            onStatus(1, "__FIRST_SCAN_DL__:")
            val conn = (URL("https://gamesdb.launchbox-app.com/Metadata.zip").openConnection() as HttpURLConnection).apply {
                connectTimeout = 20_000
                readTimeout = 60_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val totalLen = conn.contentLengthLong
                conn.inputStream.use { input ->
                    zipTmp.outputStream().buffered(65_536).use { out ->
                        val buf = ByteArray(65_536)
                        var copied = 0L
                        var lastReportedMb = -1L
                        while (true) {
                            val n = input.read(buf)
                            if (n < 0) break
                            out.write(buf, 0, n)
                            copied += n
                            val mb = copied / (1024L * 1024L)
                            if (mb != lastReportedMb && (mb % 2L == 0L || copied == totalLen)) {
                                lastReportedMb = mb
                                val totMb = if (totalLen > 0) " / ${totalLen / (1024L * 1024L)} MB" else ""
                                val dlPct = if (totalLen > 0) {
                                    ((copied * 65L) / totalLen).toInt().coerceIn(1, 65)
                                } else {
                                    (1 + (mb / 2L).toInt()).coerceIn(1, 60)
                                }
                                onStatus(dlPct, "__FIRST_SCAN_DL__:$mb MB$totMb")
                            }
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }

            onStatus(66, "__FIRST_SCAN_PREP__:0")
            val tDlMs = System.currentTimeMillis() - tDl0
            android.util.Log.i("ELTiming", "DOWNLOAD_MS=$tDlMs")
            val tIdx0 = System.currentTimeMillis()
            if (dbTmp.exists()) dbTmp.delete()
            val db = SQLiteDatabase.openOrCreateDatabase(dbTmp, null)
            runCatching {
                db.rawQuery("PRAGMA journal_mode=OFF", null).use { it.moveToFirst() }
                db.rawQuery("PRAGMA synchronous=OFF", null).use { it.moveToFirst() }
                db.rawQuery("PRAGMA temp_store=MEMORY", null).use { it.moveToFirst() }
            }
            db.execSQL(
                "CREATE TABLE games (id INTEGER PRIMARY KEY, plat_low TEXT, name TEXT, norm TEXT, " +
                    "overview TEXT, genres TEXT, release_year TEXT, developer TEXT)"
            )
            db.execSQL("CREATE TABLE alt_names (game_id INTEGER, norm TEXT)")
            db.execSQL("CREATE TABLE meta_plats (plat_low TEXT PRIMARY KEY)")

            val factory = XmlPullParserFactory.newInstance()
            val parser = factory.newPullParser()
            db.beginTransaction()
            try {
                for (wp in wantedPlatforms) {
                    db.execSQL("INSERT OR IGNORE INTO meta_plats VALUES (?)", arrayOf(wp))
                }
                val insGame = db.compileStatement("INSERT OR REPLACE INTO games VALUES (?,?,?,?,?,?,?,?)")
                val insAlt = db.compileStatement("INSERT INTO alt_names VALUES (?,?)")
                val insertedIds = HashSet<Long>(32_768)
                var indexedCount = 0
                var scannedCount = 0
                ZipInputStream(zipTmp.inputStream().buffered(65_536)).use { zis ->
                    var entry = zis.nextEntry
                    while (entry != null) {
                        if (entry.name.equals("Metadata.xml", ignoreCase = true)) {
                            parser.setInput(zis, "UTF-8")
                            var ev = parser.eventType
                            var inGame = false
                            var inAlt = false
                            var curTag = ""
                            val did = StringBuilder(16)
                            val plat = StringBuilder(48)
                            val name = StringBuilder(96)
                            val overview = StringBuilder(512)
                            val genres = StringBuilder(64)
                            val relYear = StringBuilder(8)
                            val relDate = StringBuilder(24)
                            val dev = StringBuilder(64)
                            val altName = StringBuilder(96)
                            while (ev != XmlPullParser.END_DOCUMENT) {
                                when (ev) {
                                    XmlPullParser.START_TAG -> {
                                        curTag = parser.name ?: ""
                                        if (curTag == "Game") {
                                            inGame = true
                                            did.setLength(0); plat.setLength(0); name.setLength(0); overview.setLength(0)
                                            genres.setLength(0); relYear.setLength(0); relDate.setLength(0); dev.setLength(0)
                                        } else if (curTag == "GameAlternateName") {
                                            inAlt = true
                                            did.setLength(0); altName.setLength(0)
                                        }
                                    }
                                    XmlPullParser.TEXT -> {
                                        val txt = parser.text ?: ""
                                        if (inGame) {
                                            when (curTag) {
                                                "DatabaseID" -> did.append(txt)
                                                "Platform" -> plat.append(txt)
                                                "Name" -> name.append(txt)
                                                "Overview" -> overview.append(txt)
                                                "Genres" -> genres.append(txt)
                                                "ReleaseYear" -> relYear.append(txt)
                                                "ReleaseDate" -> relDate.append(txt)
                                                "Developer" -> dev.append(txt)
                                            }
                                        } else if (inAlt) {
                                            when (curTag) {
                                                "DatabaseID" -> did.append(txt)
                                                "AlternateName" -> altName.append(txt)
                                            }
                                        }
                                    }
                                    XmlPullParser.END_TAG -> {
                                        val endTag = parser.name ?: ""
                                        if (endTag == "Game" && inGame) {
                                            inGame = false
                                            scannedCount++
                                            val platTrim = plat.toString().trim().lowercase()
                                            if (wantedPlatforms.isNotEmpty() && platTrim !in wantedPlatforms) {
                                                if (scannedCount % 25_000 == 0) {
                                                    val idxPct = (66 + (scannedCount / 8_000)).coerceIn(66, 95)
                                                    onStatus(idxPct, "__FIRST_SCAN_PREP__:$indexedCount")
                                                }
                                                curTag = ""
                                                ev = parser.next()
                                                continue
                                            }
                                            val idLong = did.toString().trim().toLongOrNull()
                                            val nameTrim = name.toString().trim()
                                            if (idLong != null && platTrim.isNotEmpty() && nameTrim.isNotEmpty()) {
                                                val yrSrc = relYear.toString().ifBlank { relDate.toString() }
                                                val yr = RX_YEAR.find(yrSrc)?.groupValues?.getOrNull(1).orEmpty()
                                                val genClean = genres.toString().split(";").map { it.trim() }.filter { it.isNotEmpty() }.joinToString(", ")
                                                insGame.clearBindings()
                                                insGame.bindLong(1, idLong)
                                                insGame.bindString(2, platTrim)
                                                insGame.bindString(3, nameTrim)
                                                insGame.bindString(4, normForMatch(nameTrim))
                                                insGame.bindString(5, overview.toString().trim())
                                                insGame.bindString(6, genClean)
                                                insGame.bindString(7, yr)
                                                insGame.bindString(8, dev.toString().trim())
                                                insGame.executeInsert()
                                                insertedIds.add(idLong)
                                                indexedCount++
                                                if (indexedCount % 5_000 == 0) {
                                                    val idxPct = (66 + (scannedCount / 8_000)).coerceIn(66, 95)
                                                    onStatus(idxPct, "__FIRST_SCAN_PREP__:$indexedCount")
                                                }
                                            }
                                        } else if (endTag == "GameAlternateName" && inAlt) {
                                            inAlt = false
                                            val idLong = did.toString().trim().toLongOrNull()
                                            if (idLong != null && (wantedPlatforms.isEmpty() || idLong in insertedIds)) {
                                                val altNorm = normForMatch(altName.toString().trim())
                                                if (altNorm.isNotEmpty()) {
                                                    insAlt.clearBindings()
                                                    insAlt.bindLong(1, idLong)
                                                    insAlt.bindString(2, altNorm)
                                                    insAlt.executeInsert()
                                                }
                                            }
                                        }
                                        curTag = ""
                                    }
                                }
                                ev = parser.next()
                            }
                            break
                        }
                        entry = zis.nextEntry
                    }
                }
                onStatus(97, "__FIRST_SCAN_OPT__")
                db.execSQL("CREATE INDEX idx_lb_plat_norm ON games(plat_low, norm)")
                db.execSQL("CREATE INDEX idx_lb_plat ON games(plat_low)")
                db.execSQL("CREATE INDEX idx_lb_alt_norm ON alt_names(norm)")
                db.setTransactionSuccessful()
            } finally {
                db.endTransaction()
                db.close()
            }
            onStatus(100, "__FIRST_SCAN_READY__")
            val tIdxMs = System.currentTimeMillis() - tIdx0
            android.util.Log.i("ELTiming", "INDEX_MS=$tIdxMs")
            if (dbFile.exists()) dbFile.delete()
            dbTmp.renameTo(dbFile)
            SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY)
        }.getOrNull().also {
            zipTmp.delete()
            if (dbTmp.exists()) dbTmp.delete()
        } ?: if (dbFile.isFile && dbFile.length() > 100_000L) {
            runCatching { SQLiteDatabase.openDatabase(dbFile.absolutePath, null, SQLiteDatabase.OPEN_READONLY) }.getOrNull()
        } else null
    }

    private fun lookupLaunchBoxXml(
        db: SQLiteDatabase,
        platform: PlatformItem,
        titleCandidates: List<String>,
        rawStem: String,
        platRowsCache: MutableMap<String, List<Pair<String, ScrapedMetadata>>>
    ): ScrapedMetadata {
        val aliases = launchBoxPlatformAliases(platform).map { it.lowercase() }.distinct()
        if (aliases.isEmpty()) return ScrapedMetadata()
        val ph = aliases.joinToString(",") { "?" }
        val normQueries = (listOf(rawStem) + titleCandidates)
            .map { normForMatch(it) }
            .filter { it.isNotBlank() }
            .distinct()
        if (normQueries.isEmpty()) return ScrapedMetadata()

        for (nq in normQueries) {
            val args = (aliases + nq).toTypedArray()
            synchronized(db) {
                db.rawQuery(
                    "SELECT name, overview, genres, release_year, developer FROM games WHERE plat_low IN ($ph) AND norm = ? LIMIT 1",
                    args
                ).use { c ->
                    if (c.moveToFirst()) {
                        return ScrapedMetadata(
                            title = (c.getString(0) ?: "").trim(),
                            description = c.getString(1) ?: "",
                            genre = c.getString(2) ?: "",
                            releaseYear = c.getString(3) ?: "",
                            developer = c.getString(4) ?: ""
                        )
                    }
                }
                db.rawQuery(
                    "SELECT g.name, g.overview, g.genres, g.release_year, g.developer FROM alt_names a " +
                        "JOIN games g ON g.id = a.game_id WHERE g.plat_low IN ($ph) AND a.norm = ? LIMIT 1",
                    args
                ).use { c ->
                    if (c.moveToFirst()) {
                        return ScrapedMetadata(
                            title = (c.getString(0) ?: "").trim(),
                            description = c.getString(1) ?: "",
                            genre = c.getString(2) ?: "",
                            releaseYear = c.getString(3) ?: "",
                            developer = c.getString(4) ?: ""
                        )
                    }
                }
            }
        }

        val cacheKey = aliases.joinToString("|")
        val platRows = synchronized(platRowsCache) {
            platRowsCache.getOrPut(cacheKey) {
                val list = ArrayList<Pair<String, ScrapedMetadata>>()
                synchronized(db) {
                    db.rawQuery(
                        "SELECT norm, name, overview, genres, release_year, developer FROM games WHERE plat_low IN ($ph)",
                        aliases.toTypedArray()
                    ).use { c ->
                        while (c.moveToNext()) {
                            val n = c.getString(0) ?: continue
                            list.add(
                                n to ScrapedMetadata(
                                    title = (c.getString(1) ?: "").trim(),
                                    description = c.getString(2) ?: "",
                                    genre = c.getString(3) ?: "",
                                    releaseYear = c.getString(4) ?: "",
                                    developer = c.getString(5) ?: ""
                                )
                            )
                        }
                    }
                }
                list
            }
        }
        var bestMeta: ScrapedMetadata? = null
        var bestScore = 0.0
        for ((candNorm, meta) in platRows) {
            for (nq in normQueries) {
                val s = matchTitleScore(nq, candNorm)
                if (s >= 0.84 && s > bestScore) {
                    bestScore = s
                    bestMeta = meta
                }
            }
        }
        return bestMeta ?: ScrapedMetadata()
    }

    private fun tryTheGamesDbWithMeta(
        apiKey: String,
        cleaned: String,
        platform: PlatformItem,
        tgdbPlatformsCache: MutableMap<String, Int?>
    ): Pair<ByteArray?, ScrapedMetadata> {
        if (apiKey.isBlank() || cleaned.isBlank()) return null to ScrapedMetadata()
        val platKey = normForMatch(platform.name)
        val platId = tgdbPlatformsCache.getOrPut(platKey) {
            val pBytes = httpGetBytes("https://api.thegamesdb.net/v1/Platforms?apikey=${URLEncoder.encode(apiKey, "UTF-8")}")
                ?: return@getOrPut null
            val root = runCatching { JSONObject(pBytes.toString(Charsets.UTF_8)) }.getOrNull() ?: return@getOrPut null
            val pObj = root.optJSONObject("data")?.optJSONObject("platforms") ?: return@getOrPut null
            var found: Int? = null
            val keys = pObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val item = pObj.optJSONObject(k) ?: continue
                val n = normForMatch(item.optString("name", ""))
                if (n == platKey || (platKey.isNotEmpty() && (n.contains(platKey) || platKey.contains(n)))) {
                    found = k.toIntOrNull()
                    if (n == platKey) break
                }
            }
            found
        }

        val url = buildString {
            append("https://api.thegamesdb.net/v1/Games/ByGameName?apikey=")
            append(URLEncoder.encode(apiKey, "UTF-8"))
            append("&name=")
            append(URLEncoder.encode(cleaned, "UTF-8"))
            append("&fields=overview,release_date&include=boxart")
            if (platId != null) append("&filter[platform]=$platId")
        }
        val bytes = httpGetBytes(url) ?: return null to ScrapedMetadata()
        val root = runCatching { JSONObject(bytes.toString(Charsets.UTF_8)) }.getOrNull() ?: return null to ScrapedMetadata()
        val games = root.optJSONObject("data")?.optJSONArray("games") ?: return null to ScrapedMetadata()
        if (games.length() == 0) return null to ScrapedMetadata()

        val nq = normForMatch(cleaned)
        var bestGame: JSONObject? = null
        var bestId: String? = null
        var bestSim = 0.0
        for (i in 0 until games.length()) {
            val g = games.optJSONObject(i) ?: continue
            val gTitle = g.optString("game_title", "")
            val sim = similarity(nq, normForMatch(gTitle))
            if (sim >= 0.72 && sim > bestSim) {
                bestSim = sim
                bestId = g.opt("id")?.toString()
                bestGame = g
            }
        }
        if (bestId == null || bestGame == null) return null to ScrapedMetadata()

        val tgdbTitle = bestGame.optString("game_title", "").trim()
        val overview = bestGame.optString("overview", "").trim()
        val relYear = Regex("\\b(19\\d{2}|20\\d{2})\\b")
            .find(bestGame.optString("release_date", ""))?.groupValues?.get(1).orEmpty()
        val meta = ScrapedMetadata(title = tgdbTitle, description = overview, releaseYear = relYear)

        val boxart = root.optJSONObject("include")?.optJSONObject("boxart") ?: return null to meta
        val baseUrlObj = boxart.optJSONObject("base_url")
        val baseImg = baseUrlObj?.optString("original").orEmpty()
            .ifBlank { baseUrlObj?.optString("large").orEmpty() }
            .ifBlank { baseUrlObj?.optString("medium").orEmpty() }
        if (baseImg.isBlank()) return null to meta

        val arr = boxart.optJSONObject("data")?.optJSONArray(bestId) ?: return null to meta
        for (i in 0 until arr.length()) {
            val img = arr.optJSONObject(i) ?: continue
            if (img.optString("type") == "boxart" && img.optString("side") == "front") {
                val fn = img.optString("filename")
                if (fn.isNotBlank()) {
                    val imgBytes = httpGetBytes(baseImg + fn)
                    if (imgBytes != null && imgBytes.size > 200) return imgBytes to meta
                }
            }
        }
        return null to meta
    }

    private val screenScraperSystemIds: Map<String, Int> = mapOf(
        "mega drive" to 1,
        "sega mega drive" to 1,
        "genesis" to 1,
        "sega genesis" to 1,
        "master system" to 2,
        "sega master system" to 2,
        "nintendo entertainment system" to 3,
        "nes" to 3,
        "famicom" to 3,
        "super nintendo" to 4,
        "super nintendo entertainment system" to 4,
        "snes" to 4,
        "super famicom" to 4,
        "game boy" to 9,
        "gb" to 9,
        "game boy color" to 10,
        "gbc" to 10,
        "game boy advance" to 12,
        "gba" to 12,
        "gamecube" to 13,
        "nintendo gamecube" to 13,
        "nintendo 64" to 14,
        "n64" to 14,
        "nintendo ds" to 15,
        "nds" to 15,
        "wii" to 16,
        "nintendo wii" to 16,
        "nintendo 3ds" to 17,
        "3ds" to 17,
        "sega 32x" to 19,
        "32x" to 19,
        "sega cd" to 20,
        "mega cd" to 20,
        "game gear" to 21,
        "sega game gear" to 21,
        "sega saturn" to 22,
        "saturn" to 22,
        "dreamcast" to 23,
        "sega dreamcast" to 23,
        "atari 2600" to 26,
        "atari lynx" to 28,
        "lynx" to 28,
        "pc engine" to 31,
        "turbografx" to 31,
        "playstation" to 57,
        "sony playstation" to 57,
        "ps1" to 57,
        "psx" to 57,
        "playstation 2" to 58,
        "sony playstation 2" to 58,
        "ps2" to 58,
        "psp" to 61,
        "playstation portable" to 61,
        "amiga" to 64,
        "commodore 64" to 66,
        "c64" to 66,
        "arcade" to 75,
        "mame" to 75,
        "fbneo" to 75,
        "msx" to 113,
        "dos" to 135,
        "neo geo" to 142,
        "neogeo" to 142,
        "nintendo switch" to 225,
        "switch" to 225
    )

    private val screenScraperIsoExts = setOf(".iso", ".cue", ".bin", ".chd", ".pbp", ".cso", ".rvz", ".wbfs", ".nsp", ".xci")

    private fun resolveScreenScraperSystemId(platform: PlatformItem?): Int? {
        if (platform == null) return null
        for (raw in listOf(platform.name, platform.shortCode)) {
            val low = normForMatch(raw)
            if (low.isBlank()) continue
            screenScraperSystemIds[low]?.let { return it }
            for ((k, sid) in screenScraperSystemIds.entries.sortedByDescending { it.key.length }) {
                if (Regex("""\b${Regex.escape(k)}\b""").containsMatchIn(low)) return sid
            }
        }
        return null
    }

    private fun parseScreenScraperJeu(
        j: JSONObject,
        language: AppLanguage,
        needCover: Boolean
    ): Pair<ByteArray?, ScrapedMetadata> {
        fun pickLangText(arr: JSONArray?): String {
            if (arr == null) return ""
            var enText = ""
            var anyText = ""
            for (idx in 0 until arr.length()) {
                val o = arr.optJSONObject(idx) ?: continue
                val lang = o.optString("langue", "").lowercase()
                val txt = o.optString("text", "").trim()
                if (txt.isBlank()) continue
                if (lang == language.code) return txt
                if (lang == "en" && enText.isBlank()) enText = txt
                if (anyText.isBlank()) anyText = txt
            }
            return enText.ifBlank { anyText }
        }

        fun pickRegionName(arr: JSONArray?): String {
            if (arr == null) return ""
            val pref = listOf("us", "wor", "eu", "ss", "uk", "en", language.code)
            for (reg in pref) {
                for (idx in 0 until arr.length()) {
                    val o = arr.optJSONObject(idx) ?: continue
                    if (o.optString("region", "").lowercase() == reg) {
                        val txt = o.optString("text", "").trim()
                        if (txt.isNotBlank()) return txt
                    }
                }
            }
            for (idx in 0 until arr.length()) {
                val txt = arr.optJSONObject(idx)?.optString("text", "").orEmpty().trim()
                if (txt.isNotBlank()) return txt
            }
            return ""
        }

        val ssTitle = pickRegionName(j.optJSONArray("noms"))
        val synopsis = pickLangText(j.optJSONArray("synopsis"))
        val dev = j.optJSONObject("developpeur")?.optString("text", "").orEmpty().trim()
        val pub = j.optJSONObject("editeur")?.optString("text", "").orEmpty().trim()
        val players = j.optJSONObject("joueurs")?.optString("text", "").orEmpty().trim()
        val ratingRaw = j.optJSONObject("note")?.optString("text", "").orEmpty().toDoubleOrNull()
        val rating = if (ratingRaw != null && ratingRaw > 0.0) ((ratingRaw / 4.0).coerceIn(0.0, 5.0)) else 0.0
        val datesArr = j.optJSONArray("dates")
        var year = ""
        if (datesArr != null) {
            for (dIdx in 0 until datesArr.length()) {
                val dTxt = datesArr.optJSONObject(dIdx)?.optString("text", "").orEmpty()
                val m = Regex("\\b(19\\d{2}|20\\d{2})\\b").find(dTxt)
                if (m != null) {
                    year = m.groupValues[1]
                    break
                }
            }
        }
        val genresArr = j.optJSONArray("genres")
        val genreNames = mutableListOf<String>()
        if (genresArr != null) {
            for (gIdx in 0 until genresArr.length()) {
                val gObj = genresArr.optJSONObject(gIdx) ?: continue
                val gName = pickLangText(gObj.optJSONArray("noms"))
                if (gName.isNotBlank()) genreNames += gName
            }
        }
        val meta = ScrapedMetadata(
            title = ssTitle,
            description = synopsis,
            releaseYear = year,
            genre = genreNames.distinct().take(2).joinToString(", "),
            developer = dev,
            publisher = pub,
            players = players,
            rating = rating
        )

        if (needCover) {
            val medias = j.optJSONArray("medias")
            if (medias != null) {
                val regOrder = buildList {
                    if (language.code in setOf("it", "fr", "es", "de")) add(language.code)
                    addAll(listOf("us", "eu", "wor", "uk", "en", "jp"))
                }
                val box2d = mutableListOf<JSONObject>()
                val box3d = mutableListOf<JSONObject>()
                for (m in 0 until medias.length()) {
                    val med = medias.optJSONObject(m) ?: continue
                    val u = med.optString("url")
                    if (u.isBlank()) continue
                    when (med.optString("type")) {
                        "box-2D" -> box2d += med
                        "box-3D" -> box3d += med
                    }
                }
                fun pickMediaUrl(list: List<JSONObject>): String {
                    for (reg in regOrder) {
                        list.firstOrNull { it.optString("region").equals(reg, ignoreCase = true) }?.let {
                            return it.optString("url")
                        }
                    }
                    return list.firstOrNull()?.optString("url").orEmpty()
                }
                val imgUrl = pickMediaUrl(box2d).ifBlank { pickMediaUrl(box3d) }
                if (imgUrl.isNotBlank()) {
                    val imgBytes = httpGetBytes(imgUrl)
                    if (imgBytes != null && imgBytes.size > 200) return imgBytes to meta
                }
            }
        }
        return null to meta
    }

    private fun fetchScreenScraperMediaUrls(
        user: String,
        password: String,
        titleCandidates: List<String>,
        language: AppLanguage,
        platform: PlatformItem?,
        maxScreenshots: Int,
        needVideo: Boolean,
        needLogo: Boolean = false
    ): Triple<List<String>, String, String> {
        val devId = BuildConfig.SS_DEV_ID
        val devPw = BuildConfig.SS_DEV_PASSWORD
        if (user.isBlank() || password.isBlank() || devId.isBlank() || devPw.isBlank()) return Triple(emptyList(), "", "")
        val sysId = resolveScreenScraperSystemId(platform)
        val baseAuth = "devid=${URLEncoder.encode(devId, "UTF-8")}" +
            "&devpassword=${URLEncoder.encode(devPw, "UTF-8")}" +
            "&softname=EasyLauncher&output=json" +
            "&ssid=${URLEncoder.encode(user, "UTF-8")}" +
            "&sspassword=${URLEncoder.encode(password, "UTF-8")}" +
            (sysId?.let { "&systemeid=$it" } ?: "")
        for (q in titleCandidates) {
            if (q.isBlank()) continue
            val searchUrl = "https://api.screenscraper.fr/api2/jeuRecherche.php?$baseAuth&recherche=${URLEncoder.encode(q, "UTF-8")}"
            val raw = httpGetBytes(searchUrl, timeoutMs = 10_000)?.toString(Charsets.UTF_8) ?: continue
            val root = runCatching { JSONObject(raw) }.getOrNull() ?: continue
            val jeux = root.optJSONObject("response")?.optJSONArray("jeux") ?: continue
            if (jeux.length() == 0) continue
            val j = jeux.optJSONObject(0) ?: continue
            val medias = j.optJSONArray("medias") ?: continue
            val ssList = mutableListOf<String>()
            var vid = ""
            var vidNorm = ""
            var wheelHd = ""
            var wheel = ""
            for (m in 0 until medias.length()) {
                val med = medias.optJSONObject(m) ?: continue
                val u = med.optString("url")
                if (u.isBlank()) continue
                when (med.optString("type")) {
                    "ss", "sstitle" -> if (ssList.size < maxScreenshots) ssList += u
                    "video-normalized" -> if (vidNorm.isBlank()) vidNorm = u
                    "video" -> if (vid.isBlank()) vid = u
                    "wheel-hd" -> if (wheelHd.isBlank()) wheelHd = u
                    "wheel", "logo" -> if (wheel.isBlank()) wheel = u
                }
            }
            val chosenVid = if (needVideo) vidNorm.ifBlank { vid } else ""
            val chosenLogo = if (needLogo) wheelHd.ifBlank { wheel } else ""
            if (ssList.isNotEmpty() || chosenVid.isNotBlank() || chosenLogo.isNotBlank()) {
                return Triple(ssList, chosenVid, chosenLogo)
            }
        }
        return Triple(emptyList(), "", "")
    }

    private fun tryScreenScraperWithMeta(
        user: String,
        password: String,
        cleaned: String,
        language: AppLanguage,
        platform: PlatformItem? = null,
        romFileName: String = "",
        romHashes: RomHashes? = null,
        needCover: Boolean = true
    ): Pair<ByteArray?, ScrapedMetadata> {
        if (user.isBlank() || password.isBlank()) return null to ScrapedMetadata()
        val devId = BuildConfig.SS_DEV_ID
        val devPw = BuildConfig.SS_DEV_PASSWORD
        if (devId.isBlank() || devPw.isBlank()) return null to ScrapedMetadata()
        val sysId = resolveScreenScraperSystemId(platform)
        val baseAuth = "devid=${URLEncoder.encode(devId, "UTF-8")}" +
            "&devpassword=${URLEncoder.encode(devPw, "UTF-8")}" +
            "&softname=EasyLauncher&output=json" +
            "&ssid=${URLEncoder.encode(user, "UTF-8")}" +
            "&sspassword=${URLEncoder.encode(password, "UTF-8")}" +
            (sysId?.let { "&systemeid=$it" } ?: "")

        // 1. Ricerca esatta tramite hash CRC32 + MD5 + dimensione file + romnom (jeuInfos.php)
        if (romHashes != null && (!romHashes.crc32.isNullOrBlank() || !romHashes.md5.isNullOrBlank())) {
            val ext = "." + romFileName.substringAfterLast('.', "").lowercase()
            val romType = if (ext in screenScraperIsoExts) "iso" else "rom"
            val effectiveNom = romFileName.ifBlank { "${cleaned.ifBlank { "rom" }}.zip" }
            val infoUrl = buildString {
                append("https://api.screenscraper.fr/api2/jeuInfos.php?")
                append(baseAuth)
                append("&romnom=").append(URLEncoder.encode(effectiveNom, "UTF-8"))
                append("&romtype=").append(romType)
                if (!romHashes.crc32.isNullOrBlank()) append("&crc=").append(romHashes.crc32)
                if (!romHashes.md5.isNullOrBlank()) append("&md5=").append(romHashes.md5)
                if (romHashes.sizeBytes > 0L) append("&romtaille=").append(romHashes.sizeBytes)
            }
            val infoBytes = httpGetBytes(infoUrl, timeoutMs = 10000)
            if (infoBytes != null) {
                val jeu = runCatching {
                    JSONObject(infoBytes.toString(Charsets.UTF_8))
                        .optJSONObject("response")
                        ?.optJSONObject("jeu")
                }.getOrNull()
                if (jeu != null) {
                    val parsed = parseScreenScraperJeu(jeu, language, needCover)
                    if (parsed.first != null || !parsed.second.isEmpty()) return parsed
                }
            }
        }

        // 2. Fallback per titolo (jeuRecherche.php)
        if (cleaned.isBlank()) return null to ScrapedMetadata()
        val url = "https://api.screenscraper.fr/api2/jeuRecherche.php?" +
            baseAuth +
            "&recherche=${URLEncoder.encode(cleaned, "UTF-8")}"
        val bytes = httpGetBytes(url, timeoutMs = 10000) ?: return null to ScrapedMetadata()
        val root = runCatching { JSONObject(bytes.toString(Charsets.UTF_8)) }.getOrNull() ?: return null to ScrapedMetadata()
        val jeux = root.optJSONObject("response")?.optJSONArray("jeux") ?: return null to ScrapedMetadata()
        val nq = normForMatch(cleaned)
        for (i in 0 until jeux.length()) {
            val j = jeux.optJSONObject(i) ?: continue
            val noms = j.optJSONArray("noms")
            var matched = noms == null
            if (noms != null) {
                for (k in 0 until noms.length()) {
                    val nom = noms.optJSONObject(k)?.optString("text").orEmpty()
                    if (similarity(nq, normForMatch(nom)) >= 0.72) {
                        matched = true
                        break
                    }
                }
            }
            if (!matched) continue
            val parsed = parseScreenScraperJeu(j, language, needCover)
            if (parsed.first != null || !parsed.second.isEmpty()) return parsed
        }
        return null to ScrapedMetadata()
    }

    private fun fetchIgdbToken(clientId: String, clientSecret: String): String? {
        if (clientId.isBlank() || clientSecret.isBlank()) return null
        val body = "client_id=${URLEncoder.encode(clientId, "UTF-8")}" +
            "&client_secret=${URLEncoder.encode(clientSecret, "UTF-8")}&grant_type=client_credentials"
        val bytes = httpPostBytes(
            "https://id.twitch.tv/oauth2/token",
            body,
            mapOf("Content-Type" to "application/x-www-form-urlencoded")
        ) ?: return null
        return runCatching { JSONObject(bytes.toString(Charsets.UTF_8)).optString("access_token") }
            .getOrNull()?.takeIf { it.isNotBlank() }
    }

    private fun tryIgdbWithMeta(
        clientId: String,
        token: String?,
        cleaned: String,
        platform: PlatformItem
    ): Pair<ByteArray?, ScrapedMetadata> {
        if (clientId.isBlank() || token.isNullOrBlank() || cleaned.isBlank()) return null to ScrapedMetadata()
        val safeQ = cleaned.replace("\"", "\\\"")
        val safePlat = platform.name.replace(Regex("\\([^)]*\\)"), " ").replace("\"", "").trim()
        val fields = "name,summary,first_release_date,genres.name,involved_companies.developer,involved_companies.company.name,cover.image_id"
        val query = if (safePlat.isNotBlank()) {
            """fields $fields,platforms.name; where name ~ *"$safeQ"* & platforms.name ~ *"$safePlat"*; limit 10;"""
        } else {
            """fields $fields; where name ~ *"$safeQ"*; limit 10;"""
        }
        val bytes = httpPostBytes(
            "https://api.igdb.com/v4/games",
            query,
            mapOf("Client-ID" to clientId, "Authorization" to "Bearer $token")
        ) ?: return null to ScrapedMetadata()
        val arr = runCatching { JSONArray(bytes.toString(Charsets.UTF_8)) }.getOrNull() ?: return null to ScrapedMetadata()
        val nq = normForMatch(cleaned)
        var bestObj: JSONObject? = null
        var bestSim = 0.0
        for (i in 0 until arr.length()) {
            val g = arr.optJSONObject(i) ?: continue
            val sim = similarity(nq, normForMatch(g.optString("name", "")))
            if (sim >= 0.75 && sim > bestSim) {
                bestSim = sim
                bestObj = g
            }
        }
        val best = bestObj ?: return null to ScrapedMetadata()

        val summary = best.optString("summary", "").trim()
        val ts = best.optLong("first_release_date", 0L)
        val year = if (ts > 0L) {
            val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
            cal.timeInMillis = ts * 1000L
            cal.get(java.util.Calendar.YEAR).toString()
        } else ""
        val genresArr = best.optJSONArray("genres")
        val genreList = mutableListOf<String>()
        if (genresArr != null) {
            for (gi in 0 until genresArr.length()) {
                val gn = genresArr.optJSONObject(gi)?.optString("name", "").orEmpty().trim()
                if (gn.isNotBlank()) genreList += gn
            }
        }
        val companiesArr = best.optJSONArray("involved_companies")
        val devList = mutableListOf<String>()
        if (companiesArr != null) {
            for (ci in 0 until companiesArr.length()) {
                val ic = companiesArr.optJSONObject(ci) ?: continue
                if (ic.optBoolean("developer", false)) {
                    val cname = ic.optJSONObject("company")?.optString("name", "").orEmpty().trim()
                    if (cname.isNotBlank()) devList += cname
                }
            }
        }
        val meta = ScrapedMetadata(
            description = summary,
            releaseYear = year,
            genre = genreList.distinct().take(2).joinToString(", "),
            developer = devList.distinct().joinToString(", ")
        )

        val imgId = best.optJSONObject("cover")?.optString("image_id").orEmpty()
        if (imgId.isBlank()) return null to meta
        val imgBytes = httpGetBytes("https://images.igdb.com/igdb/image/upload/t_cover_big/$imgId.jpg")
        return (if (imgBytes != null && imgBytes.size > 200) imgBytes else null) to meta
    }

    private fun fetchWikidataGameDetails(qId: String, language: AppLanguage): ScrapedMetadata {
        if (qId.isBlank()) return ScrapedMetadata()
        val url = "https://www.wikidata.org/w/api.php?action=wbgetentities&ids=${encodeSegment(qId)}&props=claims&format=json"
        val bytes = httpGetBytes(url, timeoutMs = 8000) ?: return ScrapedMetadata()
        val entity = runCatching {
            JSONObject(bytes.toString(Charsets.UTF_8))
                .optJSONObject("entities")
                ?.optJSONObject(qId)
        }.getOrNull() ?: return ScrapedMetadata()
        val claims = entity.optJSONObject("claims") ?: return ScrapedMetadata()

        var year = ""
        val p577 = claims.optJSONArray("P577")
        if (p577 != null) {
            for (i in 0 until p577.length()) {
                val timeStr = p577.optJSONObject(i)
                    ?.optJSONObject("mainsnak")
                    ?.optJSONObject("datavalue")
                    ?.optJSONObject("value")
                    ?.optString("time", "").orEmpty()
                val m = Regex("(19\\d{2}|20\\d{2})").find(timeStr)
                if (m != null) {
                    val y = m.groupValues[1]
                    if (year.isEmpty() || y < year) year = y
                }
            }
        }

        fun extractEntityIds(prop: String, limit: Int): List<String> {
            val arr = claims.optJSONArray(prop) ?: return emptyList()
            val ids = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val id = arr.optJSONObject(i)
                    ?.optJSONObject("mainsnak")
                    ?.optJSONObject("datavalue")
                    ?.optJSONObject("value")
                    ?.optString("id", "").orEmpty()
                if (id.isNotBlank() && id !in ids) {
                    ids += id
                    if (ids.size >= limit) break
                }
            }
            return ids
        }

        val devIds = extractEntityIds("P178", 2)
        val genreIds = extractEntityIds("P136", 2)
        val allIds = (devIds + genreIds).distinct()
        val labels = HashMap<String, String>()
        if (allIds.isNotEmpty()) {
            val labelUrl = "https://www.wikidata.org/w/api.php?action=wbgetentities" +
                "&ids=${encodeSegment(allIds.joinToString("|"))}&props=labels&languages=${language.code}|en&format=json"
            val lBytes = httpGetBytes(labelUrl, timeoutMs = 8000)
            val lEntities = lBytes?.let {
                runCatching { JSONObject(it.toString(Charsets.UTF_8)).optJSONObject("entities") }.getOrNull()
            }
            if (lEntities != null) {
                for (id in allIds) {
                    val lObj = lEntities.optJSONObject(id)?.optJSONObject("labels") ?: continue
                    val locLbl = lObj.optJSONObject(language.code)?.optString("value", "").orEmpty()
                    val enLbl = lObj.optJSONObject("en")?.optString("value", "").orEmpty()
                    val chosen = locLbl.ifBlank { enLbl }
                    if (chosen.isNotBlank()) labels[id] = chosen
                }
            }
        }

        return ScrapedMetadata(
            releaseYear = year,
            genre = genreIds.mapNotNull { labels[it] }.joinToString(", "),
            developer = devIds.mapNotNull { labels[it] }.joinToString(", ")
        )
    }

    private fun cleanDatValue(fieldKey: String, raw: String): String {
        var v = raw.trim()
        if (fieldKey == "developer") {
            v = v.replace(Regex("\\s*\\?+\\s*"), " ").trim()
            if (v.equals("unknown", ignoreCase = true) ||
                v.equals("n/a", ignoreCase = true) ||
                v.equals("none", ignoreCase = true)
            ) {
                return ""
            }
        }
        return v
    }

    private data class MameRomEntry(
        val fullName: String,
        val metadata: ScrapedMetadata = ScrapedMetadata()
    )

    private data class RepoDatIndex(
        val byTitle: Map<String, ScrapedMetadata> = emptyMap(),
        val byCrcName: Map<String, String> = emptyMap(),
        val byRomStem: Map<String, MameRomEntry> = emptyMap()
    )

    private class ArcadeDbState {
        var consecutiveFailures = 0
        var disabled = false
    }

    private fun isArcadePlatform(platform: PlatformItem): Boolean {
        return resolveRepo(platform) in setOf("MAME", "FBNeo - Arcade Games", "SNK - Neo Geo")
    }

    private fun parseMameDatEntries(
        byRomStem: MutableMap<String, MameRomEntry>,
        byTitle: MutableMap<String, ScrapedMetadata>
    ) {
        val bytes = httpGetBytes("$LIBRETRO_DB_METADAT/mame/MAME.dat", timeoutMs = 20000) ?: return
        val text = bytes.toString(Charsets.UTF_8)
        var inGame = false
        var curName = ""
        var curYear = ""
        var curDev = ""
        var curRom = ""
        for (rawLine in text.lineSequence()) {
            val line = rawLine.trim()
            if (line == "game (" || line == "game(") {
                inGame = true
                curName = ""
                curYear = ""
                curDev = ""
                curRom = ""
            } else if (inGame && line == ")") {
                if (curName.isNotBlank() && curRom.isNotBlank()) {
                    val year = cleanDatValue("releaseyear", curYear)
                    val dev = cleanDatValue("developer", curDev)
                    val meta = ScrapedMetadata(releaseYear = year, developer = dev)
                    byRomStem.putIfAbsent(curRom, MameRomEntry(fullName = curName, metadata = meta))
                    val normKey = normForMatch(curName)
                    if (normKey.isNotBlank() && !meta.isEmpty()) {
                        val prev = byTitle[normKey] ?: ScrapedMetadata()
                        byTitle[normKey] = prev.mergeMissing(meta)
                    }
                }
                inGame = false
            } else if (inGame) {
                when {
                    line.startsWith("name \"") && line.endsWith("\"") && line.length > 7 ->
                        curName = line.substring(6, line.length - 1).trim()
                    line.startsWith("year \"") && line.endsWith("\"") && line.length > 7 ->
                        curYear = line.substring(6, line.length - 1).trim()
                    line.startsWith("developer \"") && line.endsWith("\"") && line.length > 12 ->
                        curDev = line.substring(11, line.length - 1).trim()
                    line.startsWith("rom (") && curRom.isBlank() -> {
                        val idx = line.indexOf("name ")
                        if (idx >= 0) {
                            val rest = line.substring(idx + 5).trimStart()
                            val end = rest.indexOf(' ')
                            val rname = (if (end > 0) rest.substring(0, end) else rest).lowercase()
                            if (rname.endsWith(".zip")) {
                                curRom = rname.removeSuffix(".zip")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun tryArcadeDbWithMeta(
        rawStem: String,
        language: AppLanguage,
        state: ArcadeDbState
    ): Triple<ByteArray?, ScrapedMetadata, String?> {
        if (state.disabled || rawStem.isBlank()) return Triple(null, ScrapedMetadata(), null)
        val langCode = if (language == AppLanguage.IT) "it" else "en"
        val url = "https://adb.arcadeitalia.net/service_scraper.php?ajax=query_mame" +
            "&game_name=${URLEncoder.encode(rawStem, "UTF-8")}&lang=$langCode"
        val bytes = httpGetBytes(url, timeoutMs = 4500)
        if (bytes == null) {
            state.consecutiveFailures++
            if (state.consecutiveFailures >= 3) state.disabled = true
            return Triple(null, ScrapedMetadata(), null)
        }
        state.consecutiveFailures = 0
        val item = runCatching {
            val arr = JSONObject(bytes.toString(Charsets.UTF_8)).optJSONArray("result")
            if (arr != null && arr.length() > 0) arr.optJSONObject(0) else null
        }.getOrNull() ?: return Triple(null, ScrapedMetadata(), null)

        val title = item.optString("title").trim().takeIf { it.isNotBlank() }
        val meta = ScrapedMetadata(
            description = item.optString("history").trim(),
            releaseYear = item.optString("year").trim().take(4),
            genre = item.optString("genre").trim(),
            developer = item.optString("manufacturer").trim()
        )
        val imgUrls = listOf("url_image_flyer", "url_image_cabinet", "url_image_title", "url_image_ingame")
            .map { item.optString(it).trim() }
            .filter { it.startsWith("http", ignoreCase = true) }
            .map { if (it.startsWith("http://", ignoreCase = true)) "https://" + it.substring(7) else it }
        var imgBytes: ByteArray? = null
        for (imgUrl in imgUrls) {
            val b = httpGetBytes(imgUrl, timeoutMs = 6000)
            if (b != null && b.size > 200) {
                imgBytes = b
                break
            }
        }
        return Triple(imgBytes, meta, title)
    }

    private fun parseLibretroDatEntries(
        url: String,
        fieldKey: String,
        target: MutableMap<String, ScrapedMetadata>,
        crcToName: MutableMap<String, String>
    ) {
        val bytes = httpGetBytes(url, timeoutMs = 12000) ?: return
        val text = bytes.toString(Charsets.UTF_8)
        val blockRegex = Regex("""game\s*\((.*?)\r?\n\)""", RegexOption.DOT_MATCHES_ALL)
        val commentRegex = Regex("""(?:comment|name)\s+"([^"]+)"""")
        val valueRegex = Regex("""$fieldKey\s+"([^"]+)"""")
        val crcRegex = Regex("""\bcrc\s+([0-9a-fA-F]{8})\b""")
        for (m in blockRegex.findAll(text)) {
            val body = m.groupValues[1]
            val comment = commentRegex.find(body)?.groupValues?.get(1)?.trim().orEmpty()
            if (comment.isBlank()) continue
            val crcHex = crcRegex.find(body)?.groupValues?.get(1)?.uppercase()
            if (crcHex != null && crcHex !in crcToName) {
                crcToName[crcHex] = comment
            }
            val rawVal = valueRegex.find(body)?.groupValues?.get(1)?.trim().orEmpty()
            val value = cleanDatValue(fieldKey, rawVal)
            if (value.isBlank()) continue
            val normKey = normForMatch(comment)
            if (normKey.isBlank()) continue
            val prev = target[normKey] ?: ScrapedMetadata()
            val datTitle = cleanTitle(comment)
            val withTitle = if (prev.title.isBlank() && datTitle.isNotBlank()) prev.copy(title = datTitle) else prev
            target[normKey] = when (fieldKey) {
                "developer" -> if (withTitle.developer.isBlank()) withTitle.copy(developer = value) else withTitle
                "genre" -> if (withTitle.genre.isBlank()) withTitle.copy(genre = value) else withTitle
                "releaseyear" -> if (withTitle.releaseYear.isBlank()) withTitle.copy(releaseYear = value) else withTitle
                else -> withTitle
            }
        }
    }

    private fun getOrLoadDatIndex(
        platform: PlatformItem,
        datCache: MutableMap<String, RepoDatIndex>
    ): RepoDatIndex {
        val repo = resolveRepo(platform)
        return datCache.getOrPut(repo) {
            val byTitle = LinkedHashMap<String, ScrapedMetadata>()
            val byCrcName = LinkedHashMap<String, String>()
            val byRomStem = LinkedHashMap<String, MameRomEntry>()
            val repoEnc = encodeSegment(repo)
            if (repo in setOf("MAME", "FBNeo - Arcade Games", "SNK - Neo Geo")) {
                parseMameDatEntries(byRomStem, byTitle)
            }
            parseLibretroDatEntries("$LIBRETRO_DB_METADAT/no-intro/$repoEnc.dat", "no-intro", byTitle, byCrcName)
            parseLibretroDatEntries("$LIBRETRO_DB_METADAT/developer/$repoEnc.dat", "developer", byTitle, byCrcName)
            parseLibretroDatEntries("$LIBRETRO_DB_METADAT/genre/$repoEnc.dat", "genre", byTitle, byCrcName)
            parseLibretroDatEntries("$LIBRETRO_DB_METADAT/releaseyear/$repoEnc.dat", "releaseyear", byTitle, byCrcName)
            RepoDatIndex(byTitle = byTitle, byCrcName = byCrcName, byRomStem = byRomStem)
        }
    }

    private fun lookupLibretroDatMetadata(
        platform: PlatformItem,
        rawStem: String,
        titleCandidates: List<String>,
        datCache: MutableMap<String, RepoDatIndex>
    ): ScrapedMetadata {
        val map = getOrLoadDatIndex(platform, datCache).byTitle
        if (map.isEmpty()) return ScrapedMetadata()

        val normQueries = (listOf(rawStem) + titleCandidates)
            .map { normForMatch(it) }
            .filter { it.isNotBlank() }
            .distinct()

        for (nq in normQueries) {
            val exact = map[nq]
            if (exact != null) return exact
        }

        var bestMeta: ScrapedMetadata? = null
        var bestScore = 0.0
        for ((k, meta) in map) {
            for (nq in normQueries) {
                val s = matchTitleScore(nq, k)
                if (s >= 0.80 && s > bestScore) {
                    bestScore = s
                    bestMeta = meta
                }
            }
        }
        return bestMeta ?: ScrapedMetadata()
    }

    private fun fetchWikipediaMetadata(
        titleCandidates: List<String>,
        platform: PlatformItem,
        language: AppLanguage
    ): Pair<ScrapedMetadata, String> {
        val gameKeywords = listOf(
            "videogioco", "videogiochi", "video game", "jeu vidéo", "jeu video", "videojuego",
            "computerspiel", "videospiel", "game boy", "nintendo", "playstation",
            "sega", "xbox", "arcade", "console", "sviluppato", "developed", "published",
            "développé", "desarrollado", "entwickelt", "pokémon", "pokemon"
        )
        val excludedTitlePrefixes = listOf(
            "lista di ", "list of ", "liste des ", "lista de ", "liste der ",
            "personaggi di ", "characters of ", "elenco "
        )
        val excludedTitleSuffixes = listOf(
            "(serie di videogiochi)", "(video game series)", "(série de jeux vidéo)",
            "(serie de videojuegos)", "(computerspielreihe)", "(franchise)", "(disambigua)"
        )

        val shortPlat = platform.name
            .substringAfter(" - ", platform.name)
            .replace(Regex("\\([^)]*\\)|-"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

        var accumulated = ScrapedMetadata()
        var wikiImgUrl = ""
        val langs = if (language == AppLanguage.EN) listOf("en") else listOf(language.code, "en")

        for (lang in langs) {
            if (!accumulated.isIncomplete()) break
            val gameTerm = when (lang) {
                "it" -> "videogioco"
                "fr" -> "jeu vidéo"
                "es" -> "videojuego"
                "de" -> "Computerspiel"
                else -> "video game"
            }
            val queries = linkedSetOf<String>()
            for (t in titleCandidates) {
                if (t.isBlank()) continue
                queries += "$t $gameTerm"
                if (shortPlat.isNotBlank()) queries += "$t $shortPlat"
                queries += t
            }
            for (q in queries.take(2)) {
                val searchUrl = "https://$lang.wikipedia.org/w/api.php?action=query&list=search" +
                    "&srsearch=${encodeSegment(q)}&srlimit=8&format=json"
                val sBytes = httpGetBytes(searchUrl, timeoutMs = 8000) ?: continue
                val results = runCatching {
                    JSONObject(sBytes.toString(Charsets.UTF_8))
                        .optJSONObject("query")
                        ?.optJSONArray("search")
                }.getOrNull() ?: continue

                var bestPageTitle: String? = null
                var bestScore = 0.0
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val pTitle = item.optString("title", "")
                    val titleLow = pTitle.lowercase()
                    if (excludedTitlePrefixes.any { titleLow.startsWith(it) }) continue
                    if (excludedTitleSuffixes.any { titleLow.endsWith(it) }) continue

                    val snippet = item.optString("snippet", "").replace(Regex("<[^>]+>"), " ")
                    val snippetLow = snippet.lowercase()
                    val isGameSnippet = gameKeywords.any { it in snippetLow || it in titleLow }

                    val pNorm = normForMatch(pTitle.replace(Regex("\\([^)]*\\)"), " "))
                    val snipNorm = normForMatch(snippet)
                    var sim = 0.0
                    var titleOnlySim = 0.0
                    for (cand in titleCandidates) {
                        val cNorm = normForMatch(cand)
                        if (cNorm.isBlank()) continue
                        val titleSim = matchTitleScore(cNorm, pNorm)
                        if (titleSim > titleOnlySim) titleOnlySim = titleSim
                        if (titleSim > sim) sim = titleSim

                        // Supporta articoli multi-versione (es. "Pokemon Verde" -> "Pokémon Rosso e Blu")
                        val cTokens = cNorm.split(" ").filter { it.isNotBlank() }
                        if (cTokens.isNotEmpty()) {
                            val combinedNorm = "$pNorm $snipNorm"
                            val matchedTokens = cTokens.count { tok -> tok in combinedNorm }
                            if (cTokens[0] in pNorm && matchedTokens == cTokens.size) {
                                val multiVersionScore = if (i == 0) 0.84 else 0.78
                                if (multiVersionScore > sim) sim = multiVersionScore
                            }
                        }
                    }
                    // Se lo snippet è troncato (es. inizia con "Disambiguazione"), accetta comunque i match esatti di titolo
                    if (!isGameSnippet && titleOnlySim < 0.88) continue
                    if (sim >= 0.70 && sim > bestScore) {
                        bestScore = sim
                        bestPageTitle = pTitle
                    }
                }
                if (bestPageTitle == null) continue

                val detailUrl = "https://$lang.wikipedia.org/w/api.php?action=query" +
                    "&titles=${encodeSegment(bestPageTitle)}&prop=extracts|pageprops|pageimages" +
                    "&exintro=1&explaintext=1&exsentences=5&ppprop=wikibase_item&piprop=original|thumbnail&pithumbsize=600&format=json"
                val dBytes = httpGetBytes(detailUrl, timeoutMs = 8000) ?: continue
                val pages = runCatching {
                    JSONObject(dBytes.toString(Charsets.UTF_8))
                        .optJSONObject("query")
                        ?.optJSONObject("pages")
                }.getOrNull() ?: continue
                val firstKey = pages.keys().asSequence().firstOrNull() ?: continue
                val pageObj = pages.optJSONObject(firstKey) ?: continue
                val extract = pageObj.optString("extract", "").trim()
                val qId = pageObj.optJSONObject("pageprops")?.optString("wikibase_item", "").orEmpty()
                val wdMeta = if (qId.isNotBlank()) fetchWikidataGameDetails(qId, language) else ScrapedMetadata()
                val extractLow = extract.lowercase()
                val isConfirmedGame = bestScore >= 0.85 ||
                    gameKeywords.any { it in extractLow } ||
                    wdMeta.developer.isNotBlank() ||
                    "videogioco" in wdMeta.genre.lowercase() ||
                    "game" in wdMeta.genre.lowercase()
                if (!isConfirmedGame) continue
                if (wikiImgUrl.isBlank()) {
                    wikiImgUrl = pageObj.optJSONObject("original")?.optString("source", "").orEmpty()
                        .ifBlank { pageObj.optJSONObject("thumbnail")?.optString("source", "").orEmpty() }
                }
                val fallbackYear = if (wdMeta.releaseYear.isBlank()) {
                    Regex("\\b(19[7-9]\\d|20[0-2]\\d)\\b").find(extract)?.groupValues?.get(1).orEmpty()
                } else ""
                val found = ScrapedMetadata(
                    description = extract.take(700),
                    releaseYear = wdMeta.releaseYear.ifBlank { fallbackYear },
                    genre = wdMeta.genre,
                    developer = wdMeta.developer
                )
                if (!found.isEmpty()) {
                    accumulated = accumulated.mergeMissing(found)
                    break
                }
            }
        }
        return accumulated to wikiImgUrl
    }

    private fun trySteamGrid(
        apiKey: String,
        cleaned: String,
        endpointTemplate: String = "grids/game/%d?dimensions=600x900"
    ): ByteArray? {
        if (apiKey.isBlank() || cleaned.isBlank()) return null
        val headers = mapOf("Authorization" to "Bearer $apiKey")
        val bytes = httpGetBytes(
            "https://www.steamgriddb.com/api/v2/search/autocomplete/${encodeSegment(cleaned)}",
            headers
        ) ?: return null
        val data = runCatching { JSONObject(bytes.toString(Charsets.UTF_8)).optJSONArray("data") }.getOrNull() ?: return null
        val nq = normForMatch(cleaned)
        var bestId: Int? = null
        var bestSim = 0.0
        for (i in 0 until data.length()) {
            val item = data.optJSONObject(i) ?: continue
            val sim = similarity(nq, normForMatch(item.optString("name", "")))
            if (sim >= 0.72 && sim > bestSim) {
                bestSim = sim
                bestId = item.optInt("id")
            }
        }
        if (bestId == null || bestId <= 0) return null
        val endpoint = endpointTemplate.format(bestId)
        val gridsBytes = httpGetBytes(
            "https://www.steamgriddb.com/api/v2/$endpoint",
            headers
        ) ?: return null
        val grids = runCatching { JSONObject(gridsBytes.toString(Charsets.UTF_8)).optJSONArray("data") }.getOrNull() ?: return null
        val imgUrl = grids.optJSONObject(0)?.optString("url").orEmpty()
        if (imgUrl.isBlank()) return null
        val imgBytes = httpGetBytes(imgUrl)
        return if (imgBytes != null && imgBytes.size > 200) imgBytes else null
    }

    private val LANG_STOPWORDS = mapOf(
        "it" to setOf("il", "lo", "la", "le", "gli", "di", "del", "della", "delle", "degli", "che", "per", "con", "una", "uno", "un", "nel", "nella", "sul", "sulla", "sono", "più", "anche", "gioco", "giocatore", "livelli", "mondo", "può"),
        "en" to setOf("the", "and", "of", "to", "in", "is", "you", "that", "with", "for", "are", "this", "from", "your", "his", "her", "game", "player", "players", "world", "must", "can", "will"),
        "fr" to setOf("le", "la", "les", "de", "des", "du", "un", "une", "et", "est", "dans", "pour", "avec", "qui", "que", "sur", "vous", "jeu", "joueur", "monde", "sont", "plus"),
        "es" to setOf("el", "la", "los", "las", "de", "del", "un", "una", "y", "es", "en", "para", "con", "que", "por", "su", "juego", "jugador", "mundo", "como", "más"),
        "de" to setOf("der", "die", "das", "und", "in", "zu", "den", "von", "mit", "ist", "ein", "eine", "auf", "für", "des", "dem", "sich", "spiel", "spieler", "welt", "man")
    )
    private val RX_LANG_TOKEN = Regex("[a-zàáâäèéêëìíîïòóôöùúûüñß]+")

    fun isTextInLanguage(text: String, targetLangCode: String): Boolean {
        val tLang = targetLangCode.lowercase().substringBefore("-")
        if (tLang !in LANG_STOPWORDS) return false
        val tokens = RX_LANG_TOKEN.findAll(text.lowercase()).map { it.value }.toList()
        if (tokens.size < 3) return false
        val scores = LANG_STOPWORDS.mapValues { (_, words) -> tokens.count { it in words } }
        val bestEntry = scores.maxByOrNull { it.value } ?: return false
        val minHits = if (tokens.size < 8) 1 else 2
        if (bestEntry.key != tLang || bestEntry.value < minHits) return false
        val secondBest = scores.filterKeys { it != bestEntry.key }.values.maxOrNull() ?: 0
        return bestEntry.value > secondBest
    }

    fun translateWithGoogle(text: String, targetLangCode: String): Pair<String, String>? {
        val clean = text.trim()
        if (clean.isBlank()) return null
        val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto" +
            "&tl=${encodeSegment(targetLangCode)}&dt=t&q=${URLEncoder.encode(clean, "UTF-8")}"
        val bytes = httpGetBytes(url, timeoutMs = 10000) ?: return null
        return runCatching {
            val arr = JSONArray(bytes.toString(Charsets.UTF_8))
            val sentences = arr.optJSONArray(0) ?: return null
            val sb = StringBuilder()
            for (i in 0 until sentences.length()) {
                val seg = sentences.optJSONArray(i)?.optString(0).orEmpty()
                sb.append(seg)
            }
            val translated = sb.toString().trim()
            val detectedLang = arr.optString(2, "").lowercase()
            if (translated.isBlank()) null else (translated to detectedLang)
        }.getOrNull()
    }

    fun translateBatchWithGoogle(lines: List<String>, targetLangCode: String): List<String>? {
        if (lines.isEmpty()) return emptyList()
        val cleaned = lines.map { it.replace('\r', ' ').replace('\n', ' ').trim() }
        val batches = mutableListOf<List<Int>>()
        var curBatch = mutableListOf<Int>()
        var curLen = 0
        for (i in cleaned.indices) {
            val txt = cleaned[i]
            if (txt.isBlank()) continue
            if (curBatch.isNotEmpty() && (curBatch.size >= 18 || curLen + txt.length + 1 > 1200)) {
                batches += curBatch
                curBatch = mutableListOf()
                curLen = 0
            }
            curBatch += i
            curLen += txt.length + 1
        }
        if (curBatch.isNotEmpty()) batches += curBatch
        if (batches.isEmpty()) return cleaned

        val result = cleaned.toMutableList()
        var anyTranslated = false
        for (batchIndices in batches) {
            val batchTexts = batchIndices.map { cleaned[it] }
            val joinedQuery = batchTexts.joinToString("\n")
            val url = "https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto" +
                "&tl=${encodeSegment(targetLangCode)}&dt=t&q=${URLEncoder.encode(joinedQuery, "UTF-8")}"
            val bytes = httpGetBytes(url, timeoutMs = 12000)
            var parsedBatch: List<String>? = null
            if (bytes != null) {
                parsedBatch = runCatching {
                    val arr = JSONArray(bytes.toString(Charsets.UTF_8))
                    val sentences = arr.optJSONArray(0) ?: return@runCatching null
                    val sb = StringBuilder()
                    for (j in 0 until sentences.length()) {
                        sb.append(sentences.optJSONArray(j)?.optString(0).orEmpty())
                    }
                    val outLines = sb.toString().split('\n').map { it.trim() }
                    if (outLines.size == batchTexts.size && outLines.all { it.isNotBlank() }) outLines else null
                }.getOrNull()
            }
            if (parsedBatch != null) {
                for (k in batchIndices.indices) {
                    result[batchIndices[k]] = parsedBatch[k]
                    if (parsedBatch[k] != batchTexts[k]) anyTranslated = true
                }
            } else {
                for (idx in batchIndices) {
                    val single = translateWithGoogle(cleaned[idx], targetLangCode)?.first
                    if (!single.isNullOrBlank()) {
                        result[idx] = single
                        if (single != cleaned[idx]) anyTranslated = true
                    }
                }
            }
        }
        return if (anyTranslated) result else null
    }

    fun expandPlatformIds(platforms: List<PlatformItem>, selectedIds: Set<Long>): Set<Long> {
        val result = selectedIds.toMutableSet()
        var added = true
        while (added) {
            added = false
            for (p in platforms) {
                if (p.parentId != null && p.parentId in result && p.id !in result) {
                    result += p.id
                    added = true
                }
            }
        }
        return result
    }

    private fun rootPlatformFor(platformMap: Map<Long, PlatformItem>, plat: PlatformItem): PlatformItem {
        var cur = plat
        val visited = HashSet<Long>()
        while (cur.parentId != null && visited.add(cur.id)) {
            cur = platformMap[cur.parentId] ?: break
        }
        return cur
    }

    fun scrapeMissingCovers(
        context: Context,
        platforms: List<PlatformItem>,
        games: List<GameItem>,
        apiKeys: ScrapingApiKeys = ScrapingApiKeys(),
        targetPlatformIds: Set<Long>? = null,
        overwriteExisting: Boolean = false,
        language: AppLanguage = AppLanguage.EN,
        scrapeOptions: ScrapeOptions = ScrapeOptions(),
        isCancelled: () -> Boolean = { false },
        onProgress: (current: Int, total: Int, gameTitle: String, downloadedSoFar: Int) -> Unit = { _, _, _, _ -> },
        onCoverSaved: (gameId: Long, coverPath: String) -> Unit = { _, _ -> },
        onMetadataSaved: (gameId: Long, metadata: ScrapedMetadata) -> Unit = { _, _ -> },
        onMediaSaved: (gameId: Long, screenshotPaths: List<String>, videoUrl: String, videoPath: String, logoPath: String) -> Unit = { _, _, _, _, _ -> }
    ): Pair<CoverScrapeSummary, Map<Long, String>> {
        val legacyCoversDir = File(context.filesDir, "covers")
        val platformMap = platforms.associateBy { it.id }
        val indexCache = ConcurrentHashMap<String, List<String>>()
        val datMetaCache = ConcurrentHashMap<String, RepoDatIndex>()
        val lbPlatRowsCache = ConcurrentHashMap<String, List<Pair<String, ScrapedMetadata>>>()
        val tgdbPlatformsCache = ConcurrentHashMap<String, Int?>()
        val arcadeDbState = ArcadeDbState()
        val igdbToken: String? by lazy {
            fetchIgdbToken(apiKeys.igdbClientId, apiKeys.igdbClientSecret)
        }
        val updatedPaths = HashMap<Long, String>()
        val byPlatform = LinkedHashMap<String, Int>()
        val missingCounts = linkedMapOf<String, Int>().apply {
            if (scrapeOptions.downloadCovers) put("cover", 0)
            if (scrapeOptions.downloadLogo) put("logo", 0)
            if (scrapeOptions.downloadDescription) put("description", 0)
            if (scrapeOptions.downloadGenre) put("genre", 0)
            if (scrapeOptions.downloadReleaseYear) put("releaseYear", 0)
            if (scrapeOptions.downloadDeveloper) put("developer", 0)
            if (scrapeOptions.downloadPublisher) put("publisher", 0)
            if (scrapeOptions.downloadPlayers) put("players", 0)
            if (scrapeOptions.downloadRating) put("rating", 0)
            if (scrapeOptions.downloadScreenshots) put("screenshots", 0)
            if (scrapeOptions.downloadVideoLink) put("videoLink", 0)
            if (scrapeOptions.downloadVideoFile) put("videoFile", 0)
        }
        val missingItems = ArrayList<MissingMetadataItem>()
        val statsLock = Any()

        var downloaded = 0
        var alreadyPresent = 0
        var notFound = 0
        val completedCount = AtomicInteger(0)

        val expandedIds = targetPlatformIds?.let { expandPlatformIds(platforms, it) }
        val rawTargetGames = if (expandedIds == null) {
            games
        } else {
            games.filter { it.platformId in expandedIds }
        }
        // Elabora prima i giochi SENZA copertina (cosi' Wikipedia/GitHub non vanno in rate-limit sui 1000+ controlli metadati)
        val targetGames = if (overwriteExisting) {
            rawTargetGames
        } else {
            rawTargetGames.sortedBy { if (it.coverPath.isNotBlank() && File(it.coverPath).exists()) 1 else 0 }
        }

        val wantedLbPlats = platforms
            .flatMap { launchBoxPlatformAliases(rootPlatformFor(platformMap, it)) }
            .map { it.lowercase() }
            .toSet()
        val lbXmlDb = ensureLaunchBoxXmlDb(context, wantedLbPlats) { pct, msg ->
            onProgress(pct, 100, msg, 0)
        }

        val total = targetGames.size
        val tScrape0 = System.currentTimeMillis()
        // Pre-riscalda gli indici DAT per evitare download duplicati tra i worker paralleli
        targetGames.mapNotNull { platformMap[it.platformId]?.let { rp -> rootPlatformFor(platformMap, rp) } }
            .distinctBy { it.id }
            .forEach { platWarm ->
                if (!isCancelled()) {
                    getOrLoadDatIndex(platWarm, datMetaCache)
                }
            }

        val pool = Executors.newFixedThreadPool(6)
        try {
            val futures = targetGames.map { game ->
                pool.submit {
                    if (isCancelled()) return@submit
                    val hasCover = !scrapeOptions.downloadCovers || (!overwriteExisting && game.coverPath.isNotBlank() && File(game.coverPath).exists())
                    val needDesc = scrapeOptions.downloadDescription && (overwriteExisting || game.description.isBlank() || game.description.startsWith("File ROM rilevato", ignoreCase = true))
                    val needYear = scrapeOptions.downloadReleaseYear && (overwriteExisting || game.releaseYear.isBlank())
                    val needGenre = scrapeOptions.downloadGenre && (overwriteExisting || game.genre.isBlank() || game.genre.startsWith("ROM", ignoreCase = true))
                    val needDev = scrapeOptions.downloadDeveloper && (overwriteExisting || game.developer.isBlank() || "?" in game.developer)
                    val needPub = scrapeOptions.downloadPublisher && (overwriteExisting || game.publisher.isBlank())
                    val needPlayers = scrapeOptions.downloadPlayers && (overwriteExisting || game.players.isBlank())
                    val needRating = scrapeOptions.downloadRating && (overwriteExisting || game.rating <= 0.0)
                    val needsMeta = needDesc || needYear || needGenre || needDev || needPub || needPlayers || needRating
                    val needsLogo = scrapeOptions.downloadLogo && (overwriteExisting || game.logoPath.isBlank() || !File(game.logoPath).exists())
                    val existingSs = game.screenshotPaths.filter { File(it).exists() }
                    val needsScreenshots = scrapeOptions.downloadScreenshots && (overwriteExisting || existingSs.size < scrapeOptions.maxScreenshots)
                    val needsVideoLink = scrapeOptions.downloadVideoLink && (overwriteExisting || game.videoUrl.isBlank())
                    val needsVideoFile = scrapeOptions.downloadVideoFile && (overwriteExisting || game.videoPath.isBlank() || !File(game.videoPath).exists())
                    val needsVideo = needsVideoLink || needsVideoFile
                    if (hasCover && !needsMeta && !needsLogo && !needsScreenshots && !needsVideo) {
                        val done = completedCount.incrementAndGet()
                        synchronized(statsLock) {
                            alreadyPresent++
                            onProgress(done, total, game.title, downloaded)
                        }
                        return@submit
                    }
                    val rawPlat = platformMap[game.platformId]
                    if (rawPlat == null) {
                        val done = completedCount.incrementAndGet()
                        synchronized(statsLock) {
                            notFound++
                            onProgress(done, total, game.title, downloaded)
                        }
                        return@submit
                    }
            val plat = rootPlatformFor(platformMap, rawPlat)
            val rawStem = rawStemFromUri(game.romUri, game.title)
            // Se la copertina c'è già, evita di decomprimere decine di GB di .zip solo per il CRC32
            val (romCrc, internalTitle, secondaryTitle) = if (hasCover) Triple(null, null, null) else readRomIdentity(context, game.romUri, plat)
            val datIndex = getOrLoadDatIndex(plat, datMetaCache)
            val crcNoIntroName = romCrc?.let { datIndex.byCrcName[it] }
            val mameEntry = if (isArcadePlatform(plat)) datIndex.byRomStem[rawStem.lowercase()] else null
            val cleaned = cleanTitle(mameEntry?.fullName ?: rawStem).ifBlank { cleanTitle(game.title) }.ifBlank { game.title }
            val titleCandidates = buildList {
                if (!crcNoIntroName.isNullOrBlank()) {
                    add(cleanTitle(crcNoIntroName))
                }
                if (mameEntry != null) {
                    addAll(buildTitleCandidates(cleanTitle(mameEntry.fullName)))
                }
                addAll(buildTitleCandidates(cleaned))
                if (!internalTitle.isNullOrBlank()) {
                    addAll(buildTitleCandidates(internalTitle))
                }
                if (!secondaryTitle.isNullOrBlank()) {
                    addAll(buildTitleCandidates(secondaryTitle))
                }
            }.distinct()
            val effectiveRawStem = crcNoIntroName ?: mameEntry?.fullName ?: rawStem

            var imgBytes: ByteArray? = null
            var collectedMeta = mameEntry?.metadata ?: ScrapedMetadata()
            var hasSsMeta = false

            if (needsMeta && collectedMeta.isIncomplete() && lbXmlDb != null) {
                val lbMeta = lookupLaunchBoxXml(lbXmlDb, plat, titleCandidates, effectiveRawStem, lbPlatRowsCache)
                collectedMeta = collectedMeta.mergeMissing(lbMeta)
            }
            if (needsMeta && collectedMeta.isIncomplete()) {
                val datMeta = lookupLibretroDatMetadata(plat, effectiveRawStem, titleCandidates, datMetaCache)
                collectedMeta = collectedMeta.mergeMissing(datMeta)
            }

            // Ordine allineato ai profili di default EasyLauncher Desktop:
            // - Retro / DS / Wii / Generico: Libretro -> ScreenScraper -> IGDB -> LaunchBox -> TheGamesDB -> SteamGridDB -> Wikipedia
            // - Arcade: Libretro -> ArcadeDB -> ScreenScraper -> IGDB -> LaunchBox -> TheGamesDB -> SteamGridDB
            // - Console/Nintendo moderne (Switch/Wii U/3DS/PS3/Vita/Xbox): LaunchBox -> ScreenScraper -> IGDB -> TheGamesDB -> Libretro -> SteamGridDB
            val platKeyLower = plat.name.lowercase()
            val isModernConsole = listOf("switch", "wii u", "wiiu", "3ds", "ps3", "playstation 3", "vita", "xbox")
                .any { it in platKeyLower }
            if (!hasCover && !isModernConsole) {
                imgBytes = tryLibretro(plat, effectiveRawStem, titleCandidates, language, indexCache)
                if (imgBytes == null && isArcadePlatform(plat)) {
                    for (altPlatName in listOf("SNK - Neo Geo", "FBNeo - Arcade Games")) {
                        if (resolveRepo(plat) == altPlatName) continue
                        val altPlat = plat.copy(name = altPlatName, shortCode = altPlatName)
                        imgBytes = tryLibretro(altPlat, effectiveRawStem, titleCandidates, language, indexCache)
                        if (imgBytes != null) break
                    }
                }
            }
            var arcadeTitleCandidates = titleCandidates
            if (isArcadePlatform(plat) && ((!hasCover && imgBytes == null) || (needsMeta && collectedMeta.isIncomplete()))) {
                val (adbBytes, adbMeta, adbTitle) = tryArcadeDbWithMeta(rawStem, language, arcadeDbState)
                if (!hasCover && imgBytes == null && adbBytes != null) imgBytes = adbBytes
                collectedMeta = collectedMeta.mergeMissing(adbMeta)
                if (!adbTitle.isNullOrBlank()) {
                    val adbClean = cleanTitle(adbTitle)
                    if (adbClean.isNotBlank()) {
                        arcadeTitleCandidates = (listOf(adbClean) + buildTitleCandidates(adbClean) + titleCandidates).distinct()
                        if (!hasCover && imgBytes == null) {
                            imgBytes = tryLibretro(plat, adbTitle, arcadeTitleCandidates, language, indexCache)
                        }
                    }
                }
            }
            if (isModernConsole && ((!hasCover && imgBytes == null) || (needsMeta && collectedMeta.isIncomplete()))) {
                for (q in arcadeTitleCandidates) {
                    val (b, m) = tryLaunchBoxWithMeta(q, plat)
                    if (!hasCover && imgBytes == null && b != null) imgBytes = b
                    collectedMeta = collectedMeta.mergeMissing(m)
                    if ((hasCover || imgBytes != null) && !collectedMeta.isIncomplete()) break
                }
            }
            val hasSsCreds = apiKeys.screenScraperUser.isNotBlank() && apiKeys.screenScraperPassword.isNotBlank()
            if (((imgBytes == null && !hasCover) || needsMeta) && hasSsCreds) {
                val romFileName = game.romUri.substringBefore('?').substringAfterLast('/')
                val romHashes = readRomHashes(context, game.romUri)
                val needSsCover = !hasCover && imgBytes == null
                val (bHash, mHash) = tryScreenScraperWithMeta(
                    user = apiKeys.screenScraperUser,
                    password = apiKeys.screenScraperPassword,
                    cleaned = "",
                    language = language,
                    platform = plat,
                    romFileName = romFileName,
                    romHashes = romHashes,
                    needCover = needSsCover
                )
                if (imgBytes == null && bHash != null) imgBytes = bHash
                if (!mHash.isEmpty()) {
                    hasSsMeta = true
                    // Priorita' Desktop: ScreenScraper vince su LaunchBox/Libretro per titolo, descrizione, giocatori
                    collectedMeta = mHash.mergeMissing(collectedMeta)
                }
                if ((needSsCover && imgBytes == null) || (needsMeta && !hasSsMeta)) {
                    for (q in titleCandidates) {
                        val (b, m) = tryScreenScraperWithMeta(
                            user = apiKeys.screenScraperUser,
                            password = apiKeys.screenScraperPassword,
                            cleaned = q,
                            language = language,
                            platform = plat,
                            romFileName = romFileName,
                            romHashes = null,
                            needCover = needSsCover
                        )
                        if (imgBytes == null && b != null) imgBytes = b
                        if (!m.isEmpty()) {
                            hasSsMeta = true
                            collectedMeta = m.mergeMissing(collectedMeta)
                        }
                        if ((!needSsCover || imgBytes != null) && (!needsMeta || (hasSsMeta && !collectedMeta.isIncomplete()))) break
                    }
                }
            }
            if ((imgBytes == null && !hasCover || (needsMeta && collectedMeta.isIncomplete())) && apiKeys.igdbClientId.isNotBlank() && apiKeys.igdbClientSecret.isNotBlank()) {
                for (q in titleCandidates) {
                    val (b, m) = tryIgdbWithMeta(apiKeys.igdbClientId, igdbToken, q, plat)
                    if (imgBytes == null && b != null) imgBytes = b
                    if (!m.isEmpty()) {
                        // Priorita' Desktop: IGDB vince su LaunchBox per tutti i campi, mentre ScreenScraper mantiene priorita' su titolo/descrizione/giocatori
                        collectedMeta = if (hasSsMeta) {
                            ScrapedMetadata(
                                description = collectedMeta.description.ifBlank { m.description },
                                releaseYear = m.releaseYear.ifBlank { collectedMeta.releaseYear },
                                genre = m.genre.ifBlank { collectedMeta.genre },
                                developer = m.developer.ifBlank { collectedMeta.developer },
                                publisher = m.publisher.ifBlank { collectedMeta.publisher },
                                players = collectedMeta.players.ifBlank { m.players },
                                rating = if (m.rating > 0.0) m.rating else collectedMeta.rating,
                                title = collectedMeta.title.ifBlank { m.title }
                            )
                        } else {
                            m.mergeMissing(collectedMeta)
                        }
                    }
                    if ((hasCover || imgBytes != null) && !collectedMeta.isIncomplete()) break
                }
            }
            if (!isModernConsole && ((!hasCover && imgBytes == null) || (needsMeta && collectedMeta.isIncomplete()))) {
                for (q in arcadeTitleCandidates) {
                    val (b, m) = tryLaunchBoxWithMeta(q, plat)
                    if (!hasCover && imgBytes == null && b != null) imgBytes = b
                    collectedMeta = collectedMeta.mergeMissing(m)
                    if ((hasCover || imgBytes != null) && !collectedMeta.isIncomplete()) break
                }
            }
            if ((imgBytes == null && !hasCover || (needsMeta && collectedMeta.isIncomplete())) && apiKeys.theGamesDbKey.isNotBlank()) {
                for (q in titleCandidates) {
                    val (b, m) = tryTheGamesDbWithMeta(apiKeys.theGamesDbKey, q, plat, tgdbPlatformsCache)
                    if (imgBytes == null && b != null) imgBytes = b
                    collectedMeta = collectedMeta.mergeMissing(m)
                    if ((hasCover || imgBytes != null) && !collectedMeta.isIncomplete()) break
                }
            }
            if (!hasCover && imgBytes == null && isModernConsole) {
                imgBytes = tryLibretro(plat, effectiveRawStem, titleCandidates, language, indexCache)
            }
            if (!hasCover && imgBytes == null && apiKeys.steamGridKey.isNotBlank()) {
                for (q in titleCandidates) {
                    imgBytes = trySteamGrid(apiKeys.steamGridKey, q)
                    if (imgBytes != null) break
                }
            }
            if (!hasCover && imgBytes == null && !isArcadePlatform(plat)) {
                val (b, m) = tryLaunchBoxWithMeta(cleaned, plat, allowAnyPlatform = true)
                if (b != null) imgBytes = b
                collectedMeta = collectedMeta.mergeMissing(m)
            }
            if (!hasCover && imgBytes == null) {
                val extraQueries = buildList {
                    val wikiPlatHint = if (plat.shortCode.length >= 3) plat.shortCode else plat.name
                    addAll(resolveEnglishTitleFallbacks(cleaned, language, wikiPlatHint))
                    // Es. "Olli Olli" -> "OlliOlli"
                    if (" " in cleaned && cleaned.count { it == ' ' } == 1) {
                        add(cleaned.replace(" ", ""))
                    }
                }.distinct()
                if (extraQueries.isNotEmpty()) {
                    imgBytes = tryLibretro(plat, "", extraQueries, language, indexCache)
                    if (imgBytes == null) {
                        for (q in extraQueries) {
                            val (b, m) = tryLaunchBoxWithMeta(q, plat)
                            if (b != null) imgBytes = b
                            collectedMeta = collectedMeta.mergeMissing(m)
                            if (imgBytes != null) break
                        }
                    }
                }
            }
            // Fallback NES Conversion su GBC/GBA (es. "NES Conversion - Hogan's Alley")
            if (!hasCover && imgBytes == null && cleaned.startsWith("NES Conversion - ", ignoreCase = true)) {
                val nesTitle = cleaned.substringAfter(" - ").trim()
                if (nesTitle.isNotBlank()) {
                    val nesPlat = plat.copy(name = "Nintendo Entertainment System (NES)", shortCode = "NES")
                    val nesCands = buildTitleCandidates(nesTitle)
                    imgBytes = tryLibretro(nesPlat, "", nesCands, language, indexCache)
                    if (imgBytes == null) {
                        for (q in nesCands) {
                            val (b, m) = tryLaunchBoxWithMeta(q, nesPlat)
                            if (b != null) imgBytes = b
                            collectedMeta = collectedMeta.mergeMissing(m)
                            if (imgBytes != null) break
                        }
                    }
                }
            }
            // Fallback Sega 32X su Mega Drive / Genesis (es. "Knuckles Chaotix 32x")
            if (!hasCover && imgBytes == null &&
                (plat.name.contains("Mega Drive", ignoreCase = true) || plat.name.contains("Genesis", ignoreCase = true)) &&
                Regex("\\b32x\\b", RegexOption.IGNORE_CASE).containsMatchIn("$cleaned $rawStem")
            ) {
                val base32x = cleaned.replace(Regex("\\b32x\\b", RegexOption.IGNORE_CASE), "").replace(Regex("\\s+"), " ").trim()
                if (base32x.isNotBlank()) {
                    val s32xPlat = plat.copy(name = "Sega 32X", shortCode = "32X")
                    val cands32x = buildTitleCandidates(base32x)
                    imgBytes = tryLibretro(s32xPlat, "", cands32x, language, indexCache)
                    if (imgBytes == null) {
                        for (q in cands32x) {
                            val (b, m) = tryLaunchBoxWithMeta(q, s32xPlat)
                            if (b != null) imgBytes = b
                            collectedMeta = collectedMeta.mergeMissing(m)
                            if (imgBytes != null) break
                        }
                    }
                }
            }
            // Fallback Virtual Console su 3DS (es. GBC/GBA Virtual Console injects)
            if (!hasCover && imgBytes == null && plat.name.contains("3DS", ignoreCase = true)) {
                val vcPlatName = when {
                    "(GBC)" in rawStem -> "Game Boy Color"
                    "(GBA)" in rawStem || "(Virtual Console)" in rawStem ||
                        cleaned.contains("Wario Land 4", ignoreCase = true) ||
                        cleaned.contains("WarioWare, Inc.", ignoreCase = true) -> "Game Boy Advance"
                    else -> null
                }
                if (vcPlatName != null) {
                    val vcPlat = plat.copy(name = vcPlatName, shortCode = if (vcPlatName == "Game Boy Color") "GBC" else "GBA")
                    imgBytes = tryLibretro(vcPlat, rawStem, titleCandidates, language, indexCache)
                    if (imgBytes == null) {
                        for (q in titleCandidates) {
                            val (b, m) = tryLaunchBoxWithMeta(q, vcPlat)
                            if (b != null) imgBytes = b
                            collectedMeta = collectedMeta.mergeMissing(m)
                            if (imgBytes != null) break
                        }
                    }
                }
            }

            // Fallback Arcade: se nessun flyer/boxart esiste, usa Named_Titles o Named_Snaps da Libretro
            if (!hasCover && imgBytes == null && isArcadePlatform(plat)) {
                imgBytes = tryLibretro(
                    plat,
                    effectiveRawStem,
                    arcadeTitleCandidates,
                    language,
                    indexCache,
                    folderKinds = listOf("Named_Titles", "Named_Snaps")
                )
            }

            if (needsMeta && collectedMeta.isIncomplete()) {
                val datMeta = lookupLibretroDatMetadata(plat, effectiveRawStem, arcadeTitleCandidates, datMetaCache)
                collectedMeta = collectedMeta.mergeMissing(datMeta)
            }
            if ((needsMeta && collectedMeta.isIncomplete()) || (!hasCover && imgBytes == null)) {
                val (wikiMeta, wikiImgUrl) = fetchWikipediaMetadata(arcadeTitleCandidates, plat, language)
                if (needsMeta) {
                    collectedMeta = collectedMeta.mergeMissing(wikiMeta)
                }
                if (!hasCover && imgBytes == null && wikiImgUrl.isNotBlank()) {
                    val wb = httpGetBytes(wikiImgUrl, timeoutMs = 8000)
                    if (wb != null && wb.size > 200) imgBytes = wb
                }
            }

            synchronized(statsLock) {
                if (collectedMeta.title.isBlank() && !crcNoIntroName.isNullOrBlank()) {
                    collectedMeta = collectedMeta.copy(title = cleanTitle(crcNoIntroName))
                }
                val filteredMeta = ScrapedMetadata(
                    description = if (scrapeOptions.downloadDescription) collectedMeta.description else "",
                    releaseYear = if (scrapeOptions.downloadReleaseYear) collectedMeta.releaseYear else "",
                    genre = if (scrapeOptions.downloadGenre) collectedMeta.genre else "",
                    developer = if (scrapeOptions.downloadDeveloper) collectedMeta.developer else "",
                    publisher = if (scrapeOptions.downloadPublisher) collectedMeta.publisher else "",
                    players = if (scrapeOptions.downloadPlayers) collectedMeta.players else "",
                    rating = if (scrapeOptions.downloadRating) collectedMeta.rating else 0.0,
                    title = collectedMeta.title.trim()
                )
                if (!filteredMeta.isEmpty()) {
                    onMetadataSaved(game.id, filteredMeta)
                }

                val gameCoversDir = AndroidImportHelper.platformMediaDir(context, plat.name, "covers")
                val gameScreenshotsDir = AndroidImportHelper.platformMediaDir(context, plat.name, "screenshots")
                val gameVideosDir = AndroidImportHelper.platformMediaDir(context, plat.name, "videos")
                val gameLogosDir = AndroidImportHelper.platformMediaDir(context, plat.name, "logos")
                val savedSs = if (needsScreenshots) existingSs.toMutableList() else mutableListOf()
                var savedVideoUrl = game.videoUrl
                var savedVideoPath = game.videoPath
                var savedLogoPath = game.logoPath
                if (needsLogo) {
                    val lbLogoBytes = tryLibretro(plat, effectiveRawStem, arcadeTitleCandidates, language, indexCache, folderKinds = listOf("Named_Logos"))
                    if (lbLogoBytes != null && lbLogoBytes.size > 200) {
                        val lf = File(gameLogosDir, "logo_${game.id}.png")
                        runCatching {
                            lf.writeBytes(lbLogoBytes)
                            savedLogoPath = lf.absolutePath
                        }
                    }
                }
                if (needsScreenshots && savedSs.size < scrapeOptions.maxScreenshots) {
                    for (kind in listOf("Named_Snaps", "Named_Titles")) {
                        if (savedSs.size >= scrapeOptions.maxScreenshots) break
                        val ssBytes = tryLibretro(plat, effectiveRawStem, arcadeTitleCandidates, language, indexCache, folderKinds = listOf(kind))
                        if (ssBytes != null && ssBytes.size > 200) {
                            val ssFile = File(gameScreenshotsDir, "ss_${game.id}_${savedSs.size}.png")
                            runCatching {
                                ssFile.writeBytes(ssBytes)
                                savedSs += ssFile.absolutePath
                            }
                        }
                    }
                }
                if ((needsScreenshots && savedSs.size < scrapeOptions.maxScreenshots) || needsVideo || (needsLogo && savedLogoPath.isBlank())) {
                    if (apiKeys.screenScraperUser.isNotBlank() && apiKeys.screenScraperPassword.isNotBlank()) {
                        val (ssUrls, vidUrl, logoUrl) = fetchScreenScraperMediaUrls(
                            user = apiKeys.screenScraperUser,
                            password = apiKeys.screenScraperPassword,
                            titleCandidates = arcadeTitleCandidates,
                            language = language,
                            platform = plat,
                            maxScreenshots = (scrapeOptions.maxScreenshots - savedSs.size).coerceAtLeast(0),
                            needVideo = needsVideo,
                            needLogo = needsLogo && savedLogoPath.isBlank()
                        )
                        if (needsLogo && savedLogoPath.isBlank() && logoUrl.isNotBlank()) {
                            val lBytes = httpGetBytes(logoUrl, timeoutMs = 10_000)
                            if (lBytes != null && lBytes.size > 200) {
                                val lf = File(gameLogosDir, "logo_${game.id}.png")
                                runCatching {
                                    lf.writeBytes(lBytes)
                                    savedLogoPath = lf.absolutePath
                                }
                            }
                        }
                        for (u in ssUrls) {
                            if (savedSs.size >= scrapeOptions.maxScreenshots) break
                            val bytes = httpGetBytes(u, timeoutMs = 10_000)
                            if (bytes != null && bytes.size > 200) {
                                val ssFile = File(gameScreenshotsDir, "ss_${game.id}_${savedSs.size}.jpg")
                                runCatching {
                                    ssFile.writeBytes(bytes)
                                    savedSs += ssFile.absolutePath
                                }
                            }
                        }
                        if (needsVideo && vidUrl.isNotBlank()) {
                            if (needsVideoLink) {
                                savedVideoUrl = vidUrl
                            }
                            if (needsVideoFile) {
                                val vidBytes = httpGetBytes(vidUrl, timeoutMs = 30_000)
                                if (vidBytes != null && vidBytes.size in 1024..(50 * 1024 * 1024)) {
                                    val vf = File(gameVideosDir, "vid_${game.id}.mp4")
                                    runCatching {
                                        vf.writeBytes(vidBytes)
                                        savedVideoPath = vf.absolutePath
                                    }
                                }
                            }
                        }
                    }
                }
                if (needsLogo && savedLogoPath.isBlank() && apiKeys.steamGridKey.isNotBlank()) {
                    for (q in arcadeTitleCandidates) {
                        val sgLogoBytes = trySteamGrid(apiKeys.steamGridKey, q, "logos/game/%d")
                        if (sgLogoBytes != null) {
                            val lf = File(gameLogosDir, "logo_${game.id}.png")
                            runCatching {
                                lf.writeBytes(sgLogoBytes)
                                savedLogoPath = lf.absolutePath
                            }
                            break
                        }
                    }
                }
                if (savedSs.isNotEmpty() || savedVideoUrl != game.videoUrl || savedVideoPath != game.videoPath || savedLogoPath != game.logoPath) {
                    onMediaSaved(game.id, savedSs, savedVideoUrl, savedVideoPath, savedLogoPath)
                }

                val finalHasCover = hasCover || (imgBytes != null && imgBytes.size > 200)
                val finalLogoOk = savedLogoPath.isNotBlank() && File(savedLogoPath).exists()
                val finalDesc = if (game.description.isNotBlank() && !game.description.startsWith("File ROM rilevato", ignoreCase = true)) {
                    game.description
                } else {
                    collectedMeta.description
                }
                val finalYear = game.releaseYear.ifBlank { collectedMeta.releaseYear }
                val finalGenre = if (game.genre.isNotBlank() && !game.genre.startsWith("ROM", ignoreCase = true)) {
                    game.genre
                } else {
                    collectedMeta.genre
                }
                val finalDev = if (game.developer.isNotBlank() && "?" !in game.developer) {
                    game.developer
                } else {
                    collectedMeta.developer
                }
                val finalPub = game.publisher.ifBlank { collectedMeta.publisher }
                val finalPlayers = game.players.ifBlank { collectedMeta.players }
                val finalRating = if (game.rating > 0.0) game.rating else collectedMeta.rating
                val finalHasScreenshots = savedSs.any { File(it).exists() }
                val finalHasVideoLink = savedVideoUrl.isNotBlank()
                val finalHasVideoFile = savedVideoPath.isNotBlank() && File(savedVideoPath).exists()

                val missFields = buildList {
                    if (scrapeOptions.downloadCovers && !finalHasCover) {
                        missingCounts["cover"] = (missingCounts["cover"] ?: 0) + 1
                        add("cover")
                    }
                    if (scrapeOptions.downloadLogo && !finalLogoOk) {
                        missingCounts["logo"] = (missingCounts["logo"] ?: 0) + 1
                        add("logo")
                    }
                    if (scrapeOptions.downloadDescription && finalDesc.isBlank()) {
                        missingCounts["description"] = (missingCounts["description"] ?: 0) + 1
                        add("description")
                    }
                    if (scrapeOptions.downloadGenre && finalGenre.isBlank()) {
                        missingCounts["genre"] = (missingCounts["genre"] ?: 0) + 1
                        add("genre")
                    }
                    if (scrapeOptions.downloadReleaseYear && finalYear.isBlank()) {
                        missingCounts["releaseYear"] = (missingCounts["releaseYear"] ?: 0) + 1
                        add("releaseYear")
                    }
                    if (scrapeOptions.downloadDeveloper && finalDev.isBlank()) {
                        missingCounts["developer"] = (missingCounts["developer"] ?: 0) + 1
                        add("developer")
                    }
                    if (scrapeOptions.downloadPublisher && finalPub.isBlank()) {
                        missingCounts["publisher"] = (missingCounts["publisher"] ?: 0) + 1
                        add("publisher")
                    }
                    if (scrapeOptions.downloadPlayers && finalPlayers.isBlank()) {
                        missingCounts["players"] = (missingCounts["players"] ?: 0) + 1
                        add("players")
                    }
                    if (scrapeOptions.downloadRating && finalRating <= 0.0) {
                        missingCounts["rating"] = (missingCounts["rating"] ?: 0) + 1
                        add("rating")
                    }
                    if (scrapeOptions.downloadScreenshots && !finalHasScreenshots) {
                        missingCounts["screenshots"] = (missingCounts["screenshots"] ?: 0) + 1
                        add("screenshots")
                    }
                    if (scrapeOptions.downloadVideoLink && !finalHasVideoLink) {
                        missingCounts["videoLink"] = (missingCounts["videoLink"] ?: 0) + 1
                        add("videoLink")
                    }
                    if (scrapeOptions.downloadVideoFile && !finalHasVideoFile) {
                        missingCounts["videoFile"] = (missingCounts["videoFile"] ?: 0) + 1
                        add("videoFile")
                    }
                }
                if (missFields.isNotEmpty()) {
                    missingItems += MissingMetadataItem(
                        platform = rawPlat.name,
                        title = game.title,
                        romFile = rawStem,
                        missingFields = missFields
                    )
                }

                val hadDesc = game.description.isNotBlank() && !game.description.startsWith("File ROM rilevato", ignoreCase = true)
                val hadYear = game.releaseYear.isNotBlank()
                val hadGenre = game.genre.isNotBlank() && !game.genre.startsWith("ROM", ignoreCase = true)
                val hadDev = game.developer.isNotBlank() && "?" !in game.developer
                val addedNewMeta = (!hadDesc && collectedMeta.description.isNotBlank()) ||
                    (!hadYear && collectedMeta.releaseYear.isNotBlank()) ||
                    (!hadGenre && collectedMeta.genre.isNotBlank()) ||
                    (!hadDev && collectedMeta.developer.isNotBlank()) ||
                    (game.publisher.isBlank() && collectedMeta.publisher.isNotBlank()) ||
                    (game.players.isBlank() && collectedMeta.players.isNotBlank()) ||
                    (game.rating <= 0.0 && collectedMeta.rating > 0.0) ||
                    (savedLogoPath != game.logoPath && savedLogoPath.isNotBlank()) ||
                    (savedSs.size > existingSs.size) ||
                    (savedVideoUrl != game.videoUrl && savedVideoUrl.isNotBlank()) ||
                    (savedVideoPath != game.videoPath && savedVideoPath.isNotBlank())

                if (hasCover) {
                    if (needsMeta && !addedNewMeta) {
                        notFound++
                    } else {
                        alreadyPresent++
                    }
                } else if (imgBytes != null && imgBytes.size > 200) {
                    for (dir in listOf(gameCoversDir, legacyCoversDir)) {
                        dir.listFiles()?.forEach { old ->
                            if (old.name == "${game.id}.png" || old.name.startsWith("${game.id}_")) {
                                old.delete()
                            }
                        }
                    }
                    val outFile = File(gameCoversDir, "${game.id}_${System.currentTimeMillis()}.png")
                    outFile.writeBytes(imgBytes)
                    updatedPaths[game.id] = outFile.absolutePath
                    onCoverSaved(game.id, outFile.absolutePath)
                    downloaded++
                    byPlatform[plat.name] = (byPlatform[plat.name] ?: 0) + 1
                } else {
                    notFound++
                }
                val done = completedCount.incrementAndGet()
                onProgress(done, total, game.title, downloaded)
            }
                }
            }
            for (f in futures) {
                if (isCancelled()) {
                    f.cancel(true)
                    pool.shutdownNow()
                    break
                }
                while (!f.isDone) {
                    if (isCancelled()) {
                        f.cancel(true)
                        pool.shutdownNow()
                        break
                    }
                    runCatching { f.get(250, TimeUnit.MILLISECONDS) }
                }
                if (isCancelled()) break
            }
        } finally {
            pool.shutdownNow()
            runCatching { lbXmlDb?.close() }
            android.util.Log.i("ELTiming", "SCRAPE_MS=${System.currentTimeMillis() - tScrape0} total=$total")
        }

        return CoverScrapeSummary(
            downloaded = downloaded,
            alreadyPresent = alreadyPresent,
            notFound = notFound,
            byPlatform = byPlatform,
            missingCounts = missingCounts,
            missingItems = missingItems
        ) to updatedPaths
    }
}
