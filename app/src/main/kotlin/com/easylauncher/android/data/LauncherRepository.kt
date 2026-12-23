package com.easylauncher.android.data

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.concurrent.Executors

data class PlatformSyncResult(
    val platformId: Long,
    val platformName: String,
    val added: Int,
    val removed: Int
)

data class LauncherLibraryState(
    val platforms: List<PlatformItem> = emptyList(),
    val favoriteFolders: List<FavoriteFolderItem> = emptyList(),
    val games: List<GameItem> = emptyList(),
    val lastImportedFolder: String? = null,
    val apiKeys: ScrapingApiKeys = ScrapingApiKeys(),
    val platformSortMode: PlatformSortMode = PlatformSortMode.ALPHABETICAL,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val backgroundMode: BackgroundMode = BackgroundMode.DYNAMIC,
    val customBackgroundPath: String = "",
    val language: AppLanguage = AppLanguage.EN,
    val controllerSettings: ControllerSettings = ControllerSettings()
)

class LauncherRepository(private val context: Context? = null) {
    private val persistExecutor = Executors.newSingleThreadExecutor()
    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<LauncherLibraryState> = _state.asStateFlow()

    private fun storageFile(): File? = context?.filesDir?.let { File(it, "library.json") }

    private fun loadInitialState(): LauncherLibraryState {
        val file = storageFile()
        if (file != null && file.isFile) {
            runCatching {
                val root = JSONObject(file.readText())
                val platforms = mutableListOf<PlatformItem>()
                val pArr = root.optJSONArray("platforms") ?: JSONArray()
                for (i in 0 until pArr.length()) {
                    val o = pArr.getJSONObject(i)
                    val extsArr = o.optJSONArray("romExtensions") ?: JSONArray()
                    val exts = (0 until extsArr.length()).mapNotNull { extsArr.optString(it).takeIf { s -> s.isNotBlank() } }
                    platforms += PlatformItem(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        parentId = if (o.isNull("parentId")) null else o.getLong("parentId"),
                        badgeColorHex = o.optLong("badgeColorHex", 0xFF3A455E),
                        shortCode = o.optString("shortCode", ""),
                        iconAsset = o.optString("iconAsset", ""),
                        romExtensions = exts,
                        romTreeUri = o.optString("romTreeUri", ""),
                        romFolderLabel = o.optString("romFolderLabel", ""),
                        emulatorPackage = o.optString("emulatorPackage", "com.retroarch.aarch64"),
                        emulatorCustomPath = o.optString("emulatorCustomPath", ""),
                        scanSubfolders = o.optBoolean("scanSubfolders", true),
                        keepFolderStructure = o.optBoolean("keepFolderStructure", false),
                        sortOrder = o.optInt("sortOrder", i),
                        videoStorageMode = runCatching {
                            VideoStorageMode.valueOf(o.optString("videoStorageMode", VideoStorageMode.LINK.name))
                        }.getOrDefault(VideoStorageMode.LINK)
                    )
                }

                val favs = mutableListOf<FavoriteFolderItem>()
                val fArr = root.optJSONArray("favoriteFolders") ?: JSONArray()
                for (i in 0 until fArr.length()) {
                    val o = fArr.getJSONObject(i)
                    favs += FavoriteFolderItem(
                        id = o.getLong("id"),
                        name = o.getString("name"),
                        colorHex = o.optLong("colorHex", 0xFFF58A1F),
                        iconAsset = o.optString("iconAsset", "")
                    )
                }

                val games = mutableListOf<GameItem>()
                val gArr = root.optJSONArray("games") ?: JSONArray()
                for (i in 0 until gArr.length()) {
                    val o = gArr.getJSONObject(i)
                    val ffArr = o.optJSONArray("favoriteFolderIds") ?: JSONArray()
                    val ffSet = (0 until ffArr.length()).map { ffArr.getLong(it) }.toSet()
                    val edArr = o.optJSONArray("extraDiscs") ?: JSONArray()
                    val extraDiscs = (0 until edArr.length()).mapNotNull { idx ->
                        val dObj = edArr.optJSONObject(idx) ?: return@mapNotNull null
                        val lbl = dObj.optString("label", "")
                        val uri = dObj.optString("uri", "")
                        if (lbl.isNotBlank() && uri.isNotBlank()) DiscEntry(lbl, uri) else null
                    }
                    games += GameItem(
                        id = o.getLong("id"),
                        platformId = o.getLong("platformId"),
                        title = o.getString("title"),
                        releaseYear = o.optString("releaseYear", ""),
                        genre = o.optString("genre", ""),
                        developer = o.optString("developer", ""),
                        description = o.optString("description", ""),
                        romUri = o.optString("romUri", ""),
                        coverPath = o.optString("coverPath", ""),
                        coverColorHex = o.optLong("coverColorHex", 0xFF283248),
                        favoriteFolderIds = ffSet,
                        playCount = o.optInt("playCount", 0),
                        playTimeSeconds = o.optLong("playTimeSeconds", 0L),
                        extraDiscs = extraDiscs,
                        isHidden = o.optBoolean("isHidden", false),
                        raGameId = if (o.has("raGameId") && !o.isNull("raGameId")) o.optInt("raGameId") else null,
                        raAchievementsTotal = o.optInt("raAchievementsTotal", 0),
                        raAchievementsUnlocked = o.optInt("raAchievementsUnlocked", 0),
                        status = runCatching { GameStatus.valueOf(o.optString("status", GameStatus.NONE.name)) }
                            .getOrDefault(GameStatus.NONE),
                        lastPlayedAt = o.optLong("lastPlayedAt", 0L),
                        screenshotPaths = (0 until (o.optJSONArray("screenshotPaths")?.length() ?: 0))
                            .mapNotNull { idx -> o.optJSONArray("screenshotPaths")?.optString(idx)?.takeIf { it.isNotBlank() } },
                        videoUrl = o.optString("videoUrl", ""),
                        videoPath = o.optString("videoPath", ""),
                        publisher = o.optString("publisher", ""),
                        players = o.optString("players", ""),
                        rating = o.optDouble("rating", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                        logoPath = o.optString("logoPath", ""),
                        logoCrop = o.optBoolean("logoCrop", false),
                        customEmulatorPackage = o.optString("customEmulatorPackage", ""),
                        customEmulatorCore = o.optString("customEmulatorCore", "")
                    )
                }
                val akObj = root.optJSONObject("apiKeys")
                val apiKeys = if (akObj != null) {
                    ScrapingApiKeys(
                        theGamesDbKey = akObj.optString("theGamesDbKey", ""),
                        screenScraperUser = akObj.optString("screenScraperUser", ""),
                        screenScraperPassword = akObj.optString("screenScraperPassword", ""),
                        igdbClientId = akObj.optString("igdbClientId", ""),
                        igdbClientSecret = akObj.optString("igdbClientSecret", ""),
                        steamGridKey = akObj.optString("steamGridKey", ""),
                        raUsername = akObj.optString("raUsername", ""),
                        raApiKey = akObj.optString("raApiKey", "")
                    )
                } else ScrapingApiKeys()
                val sortModeStr = root.optString("platformSortMode", PlatformSortMode.ALPHABETICAL.name)
                val sortMode = runCatching { PlatformSortMode.valueOf(sortModeStr) }
                    .getOrDefault(PlatformSortMode.ALPHABETICAL)
                val themeStr = root.optString("themeMode", AppThemeMode.DARK.name)
                val themeMode = runCatching { AppThemeMode.valueOf(themeStr) }
                    .getOrDefault(AppThemeMode.DARK)
                val bgStr = root.optString("backgroundMode", BackgroundMode.DYNAMIC.name)
                val parsedBgMode = runCatching { BackgroundMode.valueOf(bgStr) }
                    .getOrDefault(BackgroundMode.DYNAMIC)
                val bgMode = if (parsedBgMode == BackgroundMode.DEFAULT) BackgroundMode.DYNAMIC else parsedBgMode
                val customBgPath = root.optString("customBackgroundPath", "")
                val langStr = root.optString("language", AppLanguage.EN.name)
                val language = runCatching { AppLanguage.valueOf(langStr) }
                    .getOrDefault(AppLanguage.EN)
                val csObj = root.optJSONObject("controllerSettings")
                val controllerSettings = if (csObj != null) {
                    val layStr = csObj.optString("layout", ControllerButtonLayout.XBOX.name)
                    val lay = runCatching { ControllerButtonLayout.valueOf(layStr) }
                        .getOrDefault(ControllerButtonLayout.XBOX)
                    val swap = csObj.optBoolean("swapAB", false)
                    val bindObj = csObj.optJSONObject("keyBindings")
                    val binds = mutableMapOf<String, Int>()
                    if (bindObj != null) {
                        val keys = bindObj.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            val v = bindObj.optInt(k, -1)
                            if (v > 0) binds[k] = v
                        }
                    }
                    ControllerSettings(layout = lay, swapAB = swap, keyBindings = binds)
                } else ControllerSettings()
                return LauncherLibraryState(
                    platforms = platforms,
                    favoriteFolders = favs,
                    games = games,
                    apiKeys = apiKeys,
                    platformSortMode = sortMode,
                    themeMode = themeMode,
                    backgroundMode = bgMode,
                    customBackgroundPath = customBgPath,
                    language = language,
                    controllerSettings = controllerSettings
                )
            }
        }
        return createInitialLibrary()
    }

    private fun persistState(st: LauncherLibraryState) {
        val file = storageFile() ?: return
        runCatching {
            val root = JSONObject()
            val pArr = JSONArray()
            for (p in st.platforms) {
                pArr.put(
                    JSONObject().apply {
                        put("id", p.id)
                        put("name", p.name)
                        put("parentId", p.parentId ?: JSONObject.NULL)
                        put("badgeColorHex", p.badgeColorHex)
                        put("shortCode", p.shortCode)
                        put("iconAsset", p.iconAsset)
                        put("romExtensions", JSONArray(p.romExtensions))
                        put("romTreeUri", p.romTreeUri)
                        put("romFolderLabel", p.romFolderLabel)
                        put("emulatorPackage", p.emulatorPackage)
                        put("emulatorCustomPath", p.emulatorCustomPath)
                        put("scanSubfolders", p.scanSubfolders)
                        put("keepFolderStructure", p.keepFolderStructure)
                        put("sortOrder", p.sortOrder)
                        if (p.videoStorageMode != VideoStorageMode.LINK) put("videoStorageMode", p.videoStorageMode.name)
                    }
                )
            }
            val fArr = JSONArray()
            for (f in st.favoriteFolders) {
                fArr.put(
                    JSONObject().apply {
                        put("id", f.id)
                        put("name", f.name)
                        put("colorHex", f.colorHex)
                        put("iconAsset", f.iconAsset)
                    }
                )
            }
            val gArr = JSONArray()
            for (g in st.games) {
                gArr.put(
                    JSONObject().apply {
                        put("id", g.id)
                        put("platformId", g.platformId)
                        put("title", g.title)
                        put("releaseYear", g.releaseYear)
                        put("genre", g.genre)
                        put("developer", g.developer)
                        put("description", g.description)
                        put("romUri", g.romUri)
                        put("coverPath", g.coverPath)
                        put("coverColorHex", g.coverColorHex)
                        put("favoriteFolderIds", JSONArray(g.favoriteFolderIds.toList()))
                        put("playCount", g.playCount)
                        put("playTimeSeconds", g.playTimeSeconds)
                        if (g.isHidden) put("isHidden", true)
                        if (g.raGameId != null) put("raGameId", g.raGameId)
                        if (g.raAchievementsTotal > 0) put("raAchievementsTotal", g.raAchievementsTotal)
                        if (g.raAchievementsUnlocked > 0) put("raAchievementsUnlocked", g.raAchievementsUnlocked)
                        if (g.status != GameStatus.NONE) put("status", g.status.name)
                        if (g.lastPlayedAt > 0L) put("lastPlayedAt", g.lastPlayedAt)
                        if (g.screenshotPaths.isNotEmpty()) put("screenshotPaths", JSONArray(g.screenshotPaths))
                        if (g.videoUrl.isNotBlank()) put("videoUrl", g.videoUrl)
                        if (g.videoPath.isNotBlank()) put("videoPath", g.videoPath)
                        if (g.publisher.isNotBlank()) put("publisher", g.publisher)
                        if (g.players.isNotBlank()) put("players", g.players)
                        if (g.rating > 0.0) put("rating", g.rating)
                        if (g.logoPath.isNotBlank()) put("logoPath", g.logoPath)
                        if (g.logoCrop) put("logoCrop", true)
                        if (g.customEmulatorPackage.isNotBlank()) put("customEmulatorPackage", g.customEmulatorPackage)
                        if (g.customEmulatorCore.isNotBlank()) put("customEmulatorCore", g.customEmulatorCore)
                        if (g.extraDiscs.isNotEmpty()) {
                            put("extraDiscs", JSONArray().apply {
                                g.extraDiscs.forEach { d ->
                                    put(JSONObject().apply {
                                        put("label", d.label)
                                        put("uri", d.uri)
                                    })
                                }
                            })
                        }
                    }
                )
            }
            root.put("platforms", pArr)
            root.put("favoriteFolders", fArr)
            root.put("games", gArr)
            root.put("platformSortMode", st.platformSortMode.name)
            root.put("themeMode", st.themeMode.name)
            root.put("backgroundMode", st.backgroundMode.name)
            root.put("customBackgroundPath", st.customBackgroundPath)
            root.put("language", st.language.name)
            root.put("controllerSettings", JSONObject().apply {
                put("layout", st.controllerSettings.layout.name)
                put("swapAB", st.controllerSettings.swapAB)
                put("keyBindings", JSONObject().apply {
                    st.controllerSettings.keyBindings.forEach { (k, v) -> put(k, v) }
                })
            })
            root.put(
                "apiKeys",
                JSONObject().apply {
                    put("theGamesDbKey", st.apiKeys.theGamesDbKey)
                    put("screenScraperUser", st.apiKeys.screenScraperUser)
                    put("screenScraperPassword", st.apiKeys.screenScraperPassword)
                    put("igdbClientId", st.apiKeys.igdbClientId)
                    put("igdbClientSecret", st.apiKeys.igdbClientSecret)
                    put("steamGridKey", st.apiKeys.steamGridKey)
                    put("raUsername", st.apiKeys.raUsername)
                    put("raApiKey", st.apiKeys.raApiKey)
                }
            )
            file.writeText(root.toString())
        }
    }

    private fun updateAndPersist(transform: (LauncherLibraryState) -> LauncherLibraryState) {
        var snapshot: LauncherLibraryState? = null
        _state.update { cur ->
            val next = transform(cur)
            snapshot = next
            next
        }
        snapshot?.let { snap ->
            persistExecutor.execute { persistState(snap) }
        }
    }

    fun savePlatform(
        editingId: Long?,
        name: String,
        shortCode: String,
        iconAsset: String,
        badgeColorHex: Long,
        romExtensions: List<String>,
        romTreeUri: String,
        romFolderLabel: String,
        emulatorPackage: String,
        emulatorCustomPath: String,
        scanSubfolders: Boolean = true,
        keepFolderStructure: Boolean = false,
        videoStorageMode: VideoStorageMode = VideoStorageMode.LINK
    ): Pair<Long, Int> {
        val cleanName = name.trim().ifEmpty { "Piattaforma" }
        val cleanExts = romExtensions.map { it.trim().trimStart('.').lowercase() }.filter { it.isNotEmpty() }.distinct()
        val cleanCode = shortCode.trim().ifEmpty {
            cleanName.take(4).uppercase()
        }
        val cleanKeep = scanSubfolders && keepFolderStructure
        var targetId = editingId ?: 0L
        updateAndPersist { cur ->
            if (editingId != null && cur.platforms.any { it.id == editingId }) {
                cur.copy(
                    platforms = cur.platforms.map { p ->
                        if (p.id != editingId) p
                        else p.copy(
                            name = cleanName,
                            shortCode = cleanCode,
                            iconAsset = iconAsset,
                            badgeColorHex = badgeColorHex,
                            romExtensions = cleanExts,
                            romTreeUri = romTreeUri,
                            romFolderLabel = romFolderLabel,
                            emulatorPackage = emulatorPackage.trim(),
                            emulatorCustomPath = emulatorCustomPath.trim(),
                            scanSubfolders = scanSubfolders,
                            keepFolderStructure = cleanKeep,
                            videoStorageMode = videoStorageMode
                        )
                    }
                )
            } else {
                val nextId = (cur.platforms.maxOfOrNull { it.id } ?: 0L) + 1L
                val nextOrder = (cur.platforms.filter { it.parentId == null }.maxOfOrNull { it.sortOrder } ?: -1) + 1
                targetId = nextId
                val item = PlatformItem(
                    id = nextId,
                    name = cleanName,
                    parentId = null,
                    badgeColorHex = badgeColorHex,
                    shortCode = cleanCode,
                    iconAsset = iconAsset,
                    romExtensions = cleanExts,
                    romTreeUri = romTreeUri,
                    romFolderLabel = romFolderLabel,
                    emulatorPackage = emulatorPackage.trim().ifEmpty { "com.retroarch.aarch64" },
                    emulatorCustomPath = emulatorCustomPath.trim(),
                    scanSubfolders = scanSubfolders,
                    keepFolderStructure = cleanKeep,
                    sortOrder = nextOrder,
                    videoStorageMode = videoStorageMode
                )
                cur.copy(platforms = cur.platforms + item)
            }
        }
        val added = if (context != null && romTreeUri.isNotBlank()) {
            scanPlatformRoms(context, targetId)
        } else 0
        return targetId to added
    }

    fun setPlatformSortMode(mode: PlatformSortMode) {
        updateAndPersist { cur ->
            val normalizedPlatforms = if (mode == PlatformSortMode.CUSTOM) {
                val roots = cur.platforms
                    .filter { it.parentId == null }
                    .sortedWith(compareBy<PlatformItem> { it.sortOrder }.thenBy { it.id })
                val orderMap = roots.mapIndexed { idx, p -> p.id to idx }.toMap()
                cur.platforms.map { p ->
                    val o = orderMap[p.id]
                    if (o != null) p.copy(sortOrder = o) else p
                }
            } else cur.platforms
            cur.copy(platforms = normalizedPlatforms, platformSortMode = mode)
        }
    }

    fun movePlatformTo(platformId: Long, targetIndex: Int) {
        updateAndPersist { cur ->
            val roots = cur.platforms
                .filter { it.parentId == null }
                .sortedWith(compareBy<PlatformItem> { it.sortOrder }.thenBy { it.id })
                .toMutableList()
            val fromIdx = roots.indexOfFirst { it.id == platformId }
            if (fromIdx < 0 || roots.isEmpty()) return@updateAndPersist cur
            val toIdx = targetIndex.coerceIn(0, roots.lastIndex)
            if (fromIdx == toIdx) return@updateAndPersist cur
            val item = roots.removeAt(fromIdx)
            roots.add(toIdx, item)
            val orderMap = roots.mapIndexed { i, p -> p.id to i }.toMap()
            cur.copy(
                platforms = cur.platforms.map { p ->
                    val o = orderMap[p.id]
                    if (o != null) p.copy(sortOrder = o) else p
                }
            )
        }
    }

    fun movePlatform(platformId: Long, delta: Int) {
        if (delta == 0) return
        updateAndPersist { cur ->
            val roots = cur.platforms
                .filter { it.parentId == null }
                .sortedWith(compareBy<PlatformItem> { it.sortOrder }.thenBy { it.id })
                .toMutableList()
            val idx = roots.indexOfFirst { it.id == platformId }
            if (idx < 0) return@updateAndPersist cur
            val targetIdx = (idx + delta).coerceIn(0, roots.lastIndex)
            if (targetIdx == idx) return@updateAndPersist cur
            val item = roots.removeAt(idx)
            roots.add(targetIdx, item)
            val orderMap = roots.mapIndexed { i, p -> p.id to i }.toMap()
            cur.copy(
                platforms = cur.platforms.map { p ->
                    val o = orderMap[p.id]
                    if (o != null) p.copy(sortOrder = o) else p
                }
            )
        }
    }

    fun saveAppearance(
        themeMode: AppThemeMode,
        backgroundMode: BackgroundMode,
        customBackgroundPath: String
    ) {
        updateAndPersist { cur ->
            cur.copy(
                themeMode = themeMode,
                backgroundMode = backgroundMode,
                customBackgroundPath = customBackgroundPath
            )
        }
    }

    fun saveLanguage(language: AppLanguage) {
        updateAndPersist { cur ->
            cur.copy(language = language)
        }
    }

    fun saveControllerSettings(settings: ControllerSettings) {
        updateAndPersist { cur ->
            cur.copy(controllerSettings = settings)
        }
    }

    fun saveApiKeys(keys: ScrapingApiKeys) {
        updateAndPersist { cur ->
            cur.copy(
                apiKeys = keys.copy(
                    theGamesDbKey = keys.theGamesDbKey.trim(),
                    screenScraperUser = keys.screenScraperUser.trim(),
                    screenScraperPassword = keys.screenScraperPassword.trim(),
                    igdbClientId = keys.igdbClientId.trim(),
                    igdbClientSecret = keys.igdbClientSecret.trim(),
                    steamGridKey = keys.steamGridKey.trim()
                )
            )
        }
    }

    fun updateGameCoverPath(gameId: Long, coverPath: String) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(coverPath = coverPath) else g
                }
            )
        }
    }

    fun updateGameDescription(gameId: Long, description: String) {
        val clean = description.trim()
        if (clean.isBlank()) return
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(description = clean) else g
                }
            )
        }
    }

    fun updateGameMetadata(
        gameId: Long,
        title: String,
        releaseYear: String,
        genre: String,
        developer: String,
        publisher: String,
        players: String,
        rating: Double,
        description: String,
        coverPath: String,
        logoPath: String,
        logoCrop: Boolean,
        screenshotPaths: List<String>,
        videoUrl: String,
        videoPath: String,
        customEmulatorPackage: String = "",
        customEmulatorCore: String = ""
    ) {
        val cleanTitle = title.trim()
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) {
                        g.copy(
                            title = cleanTitle.ifBlank { g.title },
                            releaseYear = releaseYear.trim(),
                            genre = genre.trim(),
                            developer = developer.trim(),
                            publisher = publisher.trim(),
                            players = players.trim(),
                            rating = rating.coerceIn(0.0, 5.0),
                            description = description.trim(),
                            coverPath = coverPath.trim(),
                            logoPath = logoPath.trim(),
                            logoCrop = logoCrop && logoPath.isNotBlank(),
                            screenshotPaths = screenshotPaths.filter { it.isNotBlank() },
                            videoUrl = videoUrl.trim(),
                            videoPath = videoPath.trim(),
                            customEmulatorPackage = customEmulatorPackage.trim(),
                            customEmulatorCore = customEmulatorCore.trim()
                        )
                    } else g
                }
            )
        }
    }

    fun clearMetadataForPlatforms(platformIds: Set<Long>?) {
        val curState = _state.value
        val expandedIds = platformIds?.let { CoverScraper.expandPlatformIds(curState.platforms, it) }
        curState.games.forEach { g ->
            if (expandedIds == null || g.platformId in expOrAll(expandedIds)) {
                if (g.coverPath.isNotBlank()) {
                    runCatching { File(g.coverPath).takeIf { it.exists() }?.delete() }
                }
                g.screenshotPaths.forEach { sp ->
                    runCatching { File(sp).takeIf { it.exists() }?.delete() }
                }
                if (g.videoPath.isNotBlank()) {
                    runCatching { File(g.videoPath).takeIf { it.exists() }?.delete() }
                }
                if (g.logoPath.isNotBlank()) {
                    runCatching { File(g.logoPath).takeIf { it.exists() }?.delete() }
                }
            }
        }
        updateAndPersist { cur ->
            val exp = platformIds?.let { CoverScraper.expandPlatformIds(cur.platforms, it) }
            cur.copy(
                games = cur.games.map { g ->
                    if (exp == null || g.platformId in exp) {
                        g.copy(
                            coverPath = "",
                            description = "",
                            releaseYear = "",
                            genre = "",
                            developer = "",
                            screenshotPaths = emptyList(),
                            videoUrl = "",
                            videoPath = "",
                            publisher = "",
                            players = "",
                            rating = 0.0,
                            logoPath = "",
                        logoCrop = false
                        )
                    } else g
                }
            )
        }
    }

    private fun expOrAll(ids: Set<Long>): Set<Long> = ids

    fun updateGameMedia(
        gameId: Long,
        screenshotPaths: List<String>? = null,
        videoUrl: String? = null,
        videoPath: String? = null,
        logoPath: String? = null
    ) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) {
                        g.copy(
                            screenshotPaths = screenshotPaths ?: g.screenshotPaths,
                            videoUrl = videoUrl ?: g.videoUrl,
                            videoPath = videoPath ?: g.videoPath,
                            logoPath = logoPath ?: g.logoPath
                        )
                    } else g
                }
            )
        }
    }

    fun updateGameScrapedMetadata(gameId: Long, meta: ScrapedMetadata) {
        if (meta.isEmpty()) return
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) {
                        val hasPlaceholderDesc = g.description.isBlank() ||
                            g.description.startsWith("File ROM rilevato", ignoreCase = true)
                        val hasPlaceholderGenre = g.genre.isBlank() ||
                            g.genre.startsWith("ROM", ignoreCase = true)
                        val hasBadDev = g.developer.isBlank() || "?" in g.developer
                        val decodedLast = runCatching { android.net.Uri.parse(g.romUri).lastPathSegment }
                            .getOrNull()
                            .orEmpty()
                            .ifBlank { g.romUri }
                        val rawStem = decodedLast
                            .substringAfterLast('/')
                            .substringAfterLast(':')
                            .substringBeforeLast('.')
                        val autoTitle = CoverScraper.cleanTitle(rawStem)
                        val legacyAutoTitle = rawStem.replace(Regex("\\([^)]*\\)|\\[[^\\]]*\\]"), "").trim()
                        val isAutoTitle = g.title.isBlank() ||
                            g.title.equals(autoTitle, ignoreCase = true) ||
                            g.title.equals(legacyAutoTitle, ignoreCase = true)
                        g.copy(
                            title = if (meta.title.isNotBlank() && isAutoTitle) meta.title else g.title,
                            description = if (hasPlaceholderDesc && meta.description.isNotBlank()) meta.description else g.description,
                            releaseYear = if (g.releaseYear.isBlank() && meta.releaseYear.isNotBlank()) meta.releaseYear else g.releaseYear,
                            genre = if (hasPlaceholderGenre && meta.genre.isNotBlank()) meta.genre else g.genre,
                            developer = if (hasBadDev && meta.developer.isNotBlank()) meta.developer else g.developer,
                            publisher = if (g.publisher.isBlank() && meta.publisher.isNotBlank()) meta.publisher else g.publisher,
                            players = if (g.players.isBlank() && meta.players.isNotBlank()) meta.players else g.players,
                            rating = if (g.rating <= 0.0 && meta.rating > 0.0) meta.rating else g.rating
                        )
                    } else g
                }
            )
        }
    }

    fun scrapeMissingCovers(
        ctx: Context,
        platformIds: Set<Long>? = null,
        overwriteExisting: Boolean = false
    ): CoverScrapeSummary {
        val snapshot = _state.value
        val (summary, updatedPaths) = CoverScraper.scrapeMissingCovers(
            ctx,
            snapshot.platforms,
            snapshot.games,
            snapshot.apiKeys,
            targetPlatformIds = platformIds,
            overwriteExisting = overwriteExisting,
            language = snapshot.language,
            onMetadataSaved = { gameId, meta ->
                updateGameScrapedMetadata(gameId, meta)
            }
        )
        if (updatedPaths.isNotEmpty()) {
            updateAndPersist { cur ->
                cur.copy(
                    games = cur.games.map { g ->
                        val path = updatedPaths[g.id]
                        if (path != null) g.copy(coverPath = path) else g
                    }
                )
            }
        }
        return summary
    }

    fun deletePlatform(platformId: Long) {
        updateAndPersist { cur ->
            val removeIds = cur.platforms
                .filter { it.id == platformId || it.parentId == platformId }
                .map { it.id }
                .toSet() + platformId
            cur.copy(
                platforms = cur.platforms.filterNot { it.id in removeIds },
                games = cur.games.filterNot { it.platformId in removeIds }
            )
        }
    }

    private data class DiscoveredRom(
        val fileName: String,
        val uri: Uri,
        val relativeFolderPath: String
    )

    private fun collectDescendantIds(platforms: List<PlatformItem>, rootId: Long): Set<Long> {
        val result = mutableSetOf(rootId)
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

    private fun syncSinglePlatformState(
        cur: LauncherLibraryState,
        plat: PlatformItem,
        discovered: List<DiscoveredRom>,
        removeMissing: Boolean
    ): Triple<LauncherLibraryState, Int, Int> {
        val allowedExts = plat.romExtensions.map { it.lowercase() }.toSet()
        val arcadeKw = listOf("arcade", "mame", "fbneo", "fba", "capcom", "konami", "namco", "taito", "neo geo", "neogeo", "classici")
        fun isArcadeFamily(p: PlatformItem): Boolean {
            var curP: PlatformItem? = p
            while (curP != null) {
                val low = "${curP.name} ${curP.shortCode}".lowercase()
                if (arcadeKw.any { it in low }) return true
                val pid = curP.parentId ?: break
                curP = cur.platforms.firstOrNull { it.id == pid }
            }
            return false
        }
        val isArcadePlat = isArcadeFamily(plat)
        val mameBiosStems = setOf(
            "aleck64", "alg_bios", "aristmk5", "aristmk6", "atomiswave", "awbios",
            "bubsys", "cchip", "chihiro", "cpzn1", "cpzn2", "cvs",
            "deco_mlc", "decocass", "f355bios", "hikaru", "hng64", "isgsm",
            "kaneko16", "konamigv", "konamigx", "lindbergh", "macsbios", "maxaflex",
            "megaplay", "megatech", "namco50", "namco51", "namco52", "namco53",
            "namco54", "namcoc67", "namcoc68", "namcoc69", "namcoc70", "namcoc74",
            "namcoc75", "namcoc76", "naomi", "naomi2", "naomigd", "neogeo", "nss",
            "pgm", "playch10", "qsound", "skns", "stvbios", "sys246", "sys256",
            "sys573", "taitofx1", "taitogn", "tps", "triforce", "v4bios", "ym2608"
        )
        val validDiscovered = discovered.filter { d ->
            val ext = d.fileName.substringAfterLast('.', "").lowercase()
            val stem = d.fileName.substringBeforeLast('.').lowercase()
            (allowedExts.isEmpty() || ext in allowedExts) && !(isArcadePlat && stem in mameBiosStems)
        }
        val validUriSet = validDiscovered.map { it.uri.toString() }.toSet()

        val newPlatforms = cur.platforms.toMutableList()
        val newGames = cur.games.toMutableList()
        var nextPlatformId = (newPlatforms.maxOfOrNull { it.id } ?: 0L) + 1L
        var nextGameId = (newGames.maxOfOrNull { it.id } ?: 0L) + 1L

        val familyIds = collectDescendantIds(newPlatforms, plat.id)

        var removedCount = 0
        if (removeMissing || isArcadePlat) {
            val iterator = newGames.listIterator()
            while (iterator.hasNext()) {
                val g = iterator.next()
                val gStem = g.romUri.substringAfterLast('/').substringBeforeLast('.').lowercase()
                val isBios = isArcadePlat && g.platformId in familyIds && (gStem in mameBiosStems || g.title.lowercase() in mameBiosStems)
                if (isBios || (removeMissing && g.platformId in familyIds && g.romUri.isNotBlank() && g.romUri !in validUriSet)) {
                    iterator.remove()
                    removedCount++
                }
            }
        }

        fun ensureChildPlatform(parentId: Long, folderName: String): Long {
            val existing = newPlatforms.firstOrNull {
                it.parentId == parentId && it.name.equals(folderName, ignoreCase = true)
            }
            if (existing != null) return existing.id
            val child = PlatformItem(
                id = nextPlatformId++,
                name = folderName,
                parentId = parentId,
                badgeColorHex = plat.badgeColorHex,
                shortCode = plat.shortCode,
                iconAsset = plat.iconAsset,
                romExtensions = plat.romExtensions,
                romTreeUri = "",
                romFolderLabel = folderName,
                emulatorPackage = plat.emulatorPackage,
                emulatorCustomPath = plat.emulatorCustomPath,
                scanSubfolders = plat.scanSubfolders,
                keepFolderStructure = plat.keepFolderStructure
            )
            newPlatforms += child
            return child.id
        }

        fun targetPlatformFor(relFolder: String): Long {
            if (!plat.scanSubfolders || !plat.keepFolderStructure || relFolder.isBlank()) {
                return plat.id
            }
            var currentId = plat.id
            for (seg in relFolder.split('/').filter { it.isNotBlank() }) {
                currentId = ensureChildPlatform(currentId, seg)
            }
            return currentId
        }

        var addedCount = 0
        for (d in validDiscovered) {
            val uriStr = d.uri.toString()
            val targetId = targetPlatformFor(d.relativeFolderPath)
            val existingIdx = newGames.indexOfFirst {
                it.platformId in familyIds && (it.romUri == uriStr || it.extraDiscs.any { disc -> disc.uri == uriStr })
            }
            if (existingIdx >= 0) {
                if (newGames[existingIdx].platformId != targetId) {
                    newGames[existingIdx] = newGames[existingIdx].copy(platformId = targetId)
                }
                continue
            }
            val ext = d.fileName.substringAfterLast('.', "").lowercase()
            val cleanTitle = CoverScraper.cleanTitle(d.fileName.substringBeforeLast('.'))
                .ifEmpty { d.fileName }
            newGames += GameItem(
                id = nextGameId++,
                platformId = targetId,
                title = cleanTitle,
                genre = "",
                description = "",
                romUri = uriStr,
                coverColorHex = plat.badgeColorHex
            )
            addedCount++
        }

        // Rimuove eventuali sottocartelle rimaste vuote (o se keepFolderStructure è disattivato)
        var pruned = true
        while (pruned) {
            pruned = false
            val itP = newPlatforms.listIterator()
            while (itP.hasNext()) {
                val p = itP.next()
                if (p.id != plat.id && p.id in familyIds) {
                    val hasGames = newGames.any { it.platformId == p.id }
                    val hasChildren = newPlatforms.any { it.parentId == p.id }
                    if (!hasGames && !hasChildren) {
                        itP.remove()
                        pruned = true
                    }
                }
            }
        }

        val groupedGames = groupMultiDiscInFamily(newGames, familyIds)
        return Triple(cur.copy(platforms = newPlatforms, games = groupedGames), addedCount, removedCount)
    }

    private fun groupMultiDiscInFamily(games: List<GameItem>, familyIds: Set<Long>): List<GameItem> {
        val discRegex = Regex(
            """\s*[\(\[]?\s*(?:disc|disk|cd|side)\s*([0-9]+|[a-z])\s*[\)\]]?""",
            RegexOption.IGNORE_CASE
        )
        data class DiscCandidate(val sortKey: String, val label: String, val game: GameItem)
        val groups = linkedMapOf<Pair<String, String>, MutableList<DiscCandidate>>()
        for (g in games) {
            if (g.platformId !in familyIds || g.romUri.isBlank()) continue
            val decoded = runCatching { Uri.decode(g.romUri) }.getOrDefault(g.romUri)
            val fileName = decoded.substringBefore('?').substringAfterLast('/')
            val parent = decoded.substringBeforeLast('/', "")
            val stem = fileName.substringBeforeLast('.')
            val m = discRegex.find(stem) ?: continue
            val tag = m.groupValues[1].trim().uppercase()
            val baseStem = discRegex.replace(stem, "").trim(' ', '-', '_')
            if (baseStem.isBlank()) continue
            val sortKey = if (tag.all { it.isDigit() }) "0_${tag.padStart(4, '0')}" else "1_$tag"
            groups.getOrPut(parent.lowercase() to baseStem.lowercase()) { mutableListOf() }
                .add(DiscCandidate(sortKey, "Disc $tag", g))
        }
        if (groups.values.none { it.size >= 2 }) return games

        val primaryDiscs = mutableMapOf<Long, List<DiscEntry>>()
        val toRemoveIds = mutableSetOf<Long>()
        for (items in groups.values) {
            if (items.size < 2) continue
            items.sortBy { it.sortKey }
            val primary = items.first().game
            primaryDiscs[primary.id] = items.map { DiscEntry(it.label, it.game.romUri) }
            items.drop(1).forEach { toRemoveIds += it.game.id }
        }
        if (toRemoveIds.isEmpty()) return games

        return games.mapNotNull { g ->
            when {
                g.id in toRemoveIds -> null
                g.id in primaryDiscs -> g.copy(extraDiscs = primaryDiscs.getValue(g.id))
                else -> g
            }
        }
    }

    fun syncAllPlatformRoms(ctx: Context, platformIds: Set<Long>? = null): List<PlatformSyncResult> {
        val platformsWithFolders = _state.value.platforms.filter {
            it.parentId == null && it.romTreeUri.isNotBlank() && (platformIds == null || it.id in platformIds)
        }
        if (platformsWithFolders.isEmpty()) return emptyList()

        val discoveredByPlatform = mutableMapOf<Long, List<DiscoveredRom>>()
        for (plat in platformsWithFolders) {
            val treeUri = Uri.parse(plat.romTreeUri)
            discoveredByPlatform[plat.id] = collectFilesFromTree(ctx, treeUri, recursive = plat.scanSubfolders)
        }

        val results = mutableListOf<PlatformSyncResult>()
        updateAndPersist { cur ->
            var state = cur
            for (plat in platformsWithFolders) {
                val latestPlat = state.platforms.firstOrNull { it.id == plat.id } ?: continue
                val discovered = discoveredByPlatform[plat.id] ?: emptyList()
                val (nextState, added, removed) = syncSinglePlatformState(state, latestPlat, discovered, removeMissing = true)
                state = nextState
                results += PlatformSyncResult(
                    platformId = plat.id,
                    platformName = plat.name,
                    added = added,
                    removed = removed
                )
            }
            state
        }
        return results
    }

    fun scanPlatformRoms(ctx: Context, platformId: Long): Int {
        val plat = _state.value.platforms.firstOrNull { it.id == platformId } ?: return 0
        if (plat.isAndroidAppsPlatform() || plat.romTreeUri.isBlank()) return 0
        val treeUri = Uri.parse(plat.romTreeUri)
        val discovered = collectFilesFromTree(ctx, treeUri, recursive = plat.scanSubfolders)
        if (discovered.isEmpty()) return 0

        var addedCount = 0
        updateAndPersist { cur ->
            val latestPlat = cur.platforms.firstOrNull { it.id == platformId } ?: return@updateAndPersist cur
            val (nextState, added, _) = syncSinglePlatformState(cur, latestPlat, discovered, removeMissing = false)
            addedCount = added
            nextState.copy(lastImportedFolder = plat.romFolderLabel.ifEmpty { treeUri.lastPathSegment })
        }
        return addedCount
    }

    private fun collectFilesFromTree(ctx: Context, treeUri: Uri, recursive: Boolean = true): List<DiscoveredRom> {
        if (treeUri.scheme == "file" && !treeUri.path.isNullOrBlank()) {
            val rootDir = File(treeUri.path!!)
            if (!rootDir.isDirectory) return emptyList()
            val discovered = mutableListOf<DiscoveredRom>()
            val queue = ArrayDeque<Pair<File, String>>()
            queue.add(rootDir to "")
            while (queue.isNotEmpty()) {
                val (dir, relPath) = queue.removeFirst()
                dir.listFiles()?.forEach { child ->
                    if (child.isDirectory) {
                        if (recursive) {
                            val nextRel = if (relPath.isEmpty()) child.name else "$relPath/${child.name}"
                            queue.add(child to nextRel)
                        }
                    } else if (child.isFile) {
                        discovered += DiscoveredRom(child.name, Uri.fromFile(child), relPath)
                    }
                }
            }
            return discovered
        }
        val rootDocId = DocumentsContract.getTreeDocumentId(treeUri)
        val queue = ArrayDeque<Pair<String, String>>()
        queue.add(rootDocId to "")
        val discovered = mutableListOf<DiscoveredRom>()
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        while (queue.isNotEmpty()) {
            val (docId, relPath) = queue.removeFirst()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, docId)
            runCatching {
                ctx.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeIdx = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    while (cursor.moveToNext()) {
                        val cId = cursor.getString(idIdx) ?: continue
                        val name = cursor.getString(nameIdx) ?: continue
                        val mime = cursor.getString(mimeIdx) ?: ""
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            if (recursive) {
                                val nextRel = if (relPath.isEmpty()) name else "$relPath/$name"
                                queue.add(cId to nextRel)
                            }
                        } else {
                            val fileUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, cId)
                            discovered += DiscoveredRom(name, fileUri, relPath)
                        }
                    }
                }
            }
        }
        return discovered
    }

    fun toggleGameFavoriteFolder(gameId: Long, folderId: Long) {
        updateAndPersist { cur ->
            val updated = cur.games.map { g ->
                if (g.id != gameId) g
                else {
                    val nextSet = if (folderId in g.favoriteFolderIds) {
                        g.favoriteFolderIds - folderId
                    } else {
                        g.favoriteFolderIds + folderId
                    }
                    g.copy(favoriteFolderIds = nextSet)
                }
            }
            cur.copy(games = updated)
        }
    }

    fun createFavoriteFolder(name: String): Long? {
        val clean = name.trim()
        if (clean.isEmpty()) return null
        var createdId: Long? = null
        updateAndPersist { cur ->
            val existing = cur.favoriteFolders.firstOrNull { it.name.equals(clean, ignoreCase = true) }
            if (existing != null) {
                createdId = existing.id
                cur
            } else {
                val nextId = (cur.favoriteFolders.maxOfOrNull { it.id } ?: 0L) + 1L
                createdId = nextId
                cur.copy(favoriteFolders = cur.favoriteFolders + FavoriteFolderItem(nextId, clean))
            }
        }
        return createdId
    }

    fun renameFavoriteFolder(folderId: Long, newName: String): Boolean {
        val clean = newName.trim()
        if (clean.isEmpty()) return false
        updateAndPersist { cur ->
            cur.copy(
                favoriteFolders = cur.favoriteFolders.map { f ->
                    if (f.id == folderId) f.copy(name = clean) else f
                }
            )
        }
        return true
    }

    fun updateFavoriteFolderIcon(folderId: Long, iconAsset: String) {
        updateAndPersist { cur ->
            cur.copy(
                favoriteFolders = cur.favoriteFolders.map { f ->
                    if (f.id == folderId) f.copy(iconAsset = iconAsset) else f
                }
            )
        }
    }

    fun deleteFavoriteFolder(folderId: Long) {
        updateAndPersist { cur ->
            cur.copy(
                favoriteFolders = cur.favoriteFolders.filterNot { it.id == folderId },
                games = cur.games.map { g ->
                    if (folderId in g.favoriteFolderIds) {
                        g.copy(favoriteFolderIds = g.favoriteFolderIds - folderId)
                    } else g
                }
            )
        }
    }

    fun recordGameLaunched(gameId: Long) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(playCount = g.playCount + 1, lastPlayedAt = System.currentTimeMillis()) else g
                }
            )
        }
    }

    fun recordGamePlayTime(gameId: Long, deltaSeconds: Long) {
        if (deltaSeconds <= 0L) return
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(playTimeSeconds = g.playTimeSeconds + deltaSeconds) else g
                }
            )
        }
    }

    fun resetGamePlayStats(gameId: Long) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(playCount = 0, playTimeSeconds = 0L) else g
                }
            )
        }
    }

    fun setGameHidden(gameId: Long, hidden: Boolean) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(isHidden = hidden) else g
                }
            )
        }
    }

    fun setGameStatus(gameId: Long, status: GameStatus) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) g.copy(status = status) else g
                }
            )
        }
    }

    fun updateGameRetroAchievements(gameId: Long, raGameId: Int, total: Int, unlocked: Int) {
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    if (g.id == gameId) {
                        val reachedAll = total > 0 && unlocked >= total &&
                            (g.raAchievementsUnlocked < total || g.raAchievementsTotal == 0)
                        g.copy(
                            raGameId = raGameId,
                            raAchievementsTotal = total,
                            raAchievementsUnlocked = unlocked,
                            status = if (reachedAll) GameStatus.COMPLETED else g.status
                        )
                    } else g
                }
            )
        }
    }

    fun updateGamesRetroAchievementsBatch(updates: Map<Long, Triple<Int, Int, Int>>) {
        if (updates.isEmpty()) return
        updateAndPersist { cur ->
            cur.copy(
                games = cur.games.map { g ->
                    val upd = updates[g.id]
                    if (upd != null) {
                        val total = upd.second
                        val unlocked = upd.third
                        val reachedAll = total > 0 && unlocked >= total &&
                            (g.raAchievementsUnlocked < total || g.raAchievementsTotal == 0)
                        g.copy(
                            raGameId = upd.first,
                            raAchievementsTotal = total,
                            raAchievementsUnlocked = unlocked,
                            status = if (reachedAll) GameStatus.COMPLETED else g.status
                        )
                    } else g
                }
            )
        }
    }

    fun importDesktopExport(
        easyRoot: File,
        metadataByPlatDir: Map<String, String>,
        overwrite: Boolean,
        romUrisByPlatRel: Map<Pair<String, String>, String> = emptyMap(),
        defaultRomDirByPlatRel: Map<String, File> = emptyMap()
    ): Triple<Int, Int, Int> {
        var platsAdded = 0
        var gamesAdded = 0
        var gamesUpdated = 0

        updateAndPersist { cur ->
            val platforms = cur.platforms.toMutableList()
            val games = cur.games.toMutableList()
            val favFolders = cur.favoriteFolders.toMutableList()
            var nextPlatId = (platforms.maxOfOrNull { it.id } ?: 0L) + 1L
            var nextGameId = (games.maxOfOrNull { it.id } ?: 0L) + 1L
            var nextFavId = (favFolders.maxOfOrNull { it.id } ?: 0L) + 1L

            fun ensureFavFolder(name: String, colorHexStr: String): Long {
                val existing = favFolders.firstOrNull { it.name.equals(name, ignoreCase = true) }
                if (existing != null) return existing.id
                val parsedColor = runCatching {
                    android.graphics.Color.parseColor(colorHexStr).toLong() and 0xFFFFFFFFL
                }.getOrDefault(0xFFF58A1FL)
                val nf = FavoriteFolderItem(id = nextFavId++, name = name, colorHex = parsedColor)
                favFolders += nf
                return nf.id
            }

            for ((platDirRel, rawJson) in metadataByPlatDir) {
                val rootObj = runCatching { org.json.JSONObject(rawJson) }.getOrNull() ?: continue
                val platObj = rootObj.optJSONObject("platform")
                val platName = platObj?.optString("name", "")?.takeIf { it.isNotBlank() } ?: platDirRel
                val platDir = File(easyRoot, platDirRel)

                val preset = PlatformPresets.all.firstOrNull {
                    it.name.equals(platName, ignoreCase = true) ||
                        platName.contains(it.name, ignoreCase = true) ||
                        it.name.contains(platName, ignoreCase = true)
                }
                var rootPlat = platforms.firstOrNull {
                    it.parentId == null && (
                        it.name.equals(platName, ignoreCase = true) ||
                            (preset != null && it.shortCode.equals(preset.shortCode, ignoreCase = true))
                        )
                }
                if (rootPlat == null) {
                    val defaultRomDir = defaultRomDirByPlatRel[platDirRel] ?: File(platDir, "roms")
                    rootPlat = PlatformItem(
                        id = nextPlatId++,
                        name = platName,
                        parentId = null,
                        badgeColorHex = preset?.badgeColorHex ?: 0xFF3A455E,
                        shortCode = preset?.shortCode ?: platName.take(3).uppercase(),
                        iconAsset = preset?.iconAsset ?: "",
                        romExtensions = preset?.romExtensions ?: emptyList(),
                        romTreeUri = Uri.fromFile(defaultRomDir).toString(),
                        romFolderLabel = "EasyLauncherAndroid/$platName",
                        emulatorPackage = "",
                        sortOrder = platObj?.optInt("sort_order", platforms.size) ?: platforms.size
                    )
                    platforms += rootPlat
                    platsAdded += 1
                } else if (rootPlat.romTreeUri.isBlank() && defaultRomDirByPlatRel.containsKey(platDirRel)) {
                    val defaultRomDir = defaultRomDirByPlatRel.getValue(platDirRel)
                    val idx = platforms.indexOfFirst { it.id == rootPlat.id }
                    if (idx >= 0) {
                        rootPlat = rootPlat.copy(
                            romTreeUri = Uri.fromFile(defaultRomDir).toString(),
                            romFolderLabel = "EasyLauncherAndroid/$platName"
                        )
                        platforms[idx] = rootPlat
                    }
                }

                fun ensureSubfolder(subRel: String): Long {
                    if (subRel.isBlank()) return rootPlat.id
                    var parentId = rootPlat.id
                    for (part in subRel.split('/').filter { it.isNotBlank() }) {
                        val existing = platforms.firstOrNull {
                            it.parentId == parentId && it.name.equals(part, ignoreCase = true)
                        }
                        if (existing != null) {
                            parentId = existing.id
                        } else {
                            val sub = PlatformItem(
                                id = nextPlatId++,
                                name = part,
                                parentId = parentId,
                                badgeColorHex = rootPlat.badgeColorHex,
                                shortCode = rootPlat.shortCode,
                                iconAsset = rootPlat.iconAsset,
                                romExtensions = rootPlat.romExtensions,
                                emulatorPackage = rootPlat.emulatorPackage
                            )
                            platforms += sub
                            parentId = sub.id
                        }
                    }
                    return parentId
                }

                val gamesArr = rootObj.optJSONArray("games") ?: continue
                for (i in 0 until gamesArr.length()) {
                    val gObj = gamesArr.optJSONObject(i) ?: continue
                    val romRel = gObj.optString("rom_rel", "").trim()
                    if (romRel.isEmpty()) continue
                    val mappedUri = romUrisByPlatRel[platDirRel to romRel]
                    val fallbackRomDir = defaultRomDirByPlatRel[platDirRel] ?: File(platDir, "roms")
                    val fallbackRomFile = File(fallbackRomDir, romRel.removePrefix("roms/"))
                    val romUriStr = mappedUri ?: if (fallbackRomFile.exists()) Uri.fromFile(fallbackRomFile).toString() else continue
                    val importFileName = romRel.substringAfterLast('/')

                    val subRel = gObj.optString("subfolder", "")
                    val targetPlatId = ensureSubfolder(subRel)

                    fun mediaAbs(relKey: String): String {
                        val mr = gObj.optString(relKey, "").trim()
                        if (mr.isEmpty()) return ""
                        val mf = File(platDir, mr)
                        return if (mf.isFile) mf.absolutePath else ""
                    }

                    val coverPath = mediaAbs("cover_rel")
                    val logoPath = mediaAbs("logo_rel")
                    val shotMain = mediaAbs("screenshot_rel")
                    val extraShots = mutableListOf<String>()
                    if (shotMain.isNotEmpty()) extraShots += shotMain
                    val esArr = gObj.optJSONArray("extra_screenshots_rel")
                    if (esArr != null) {
                        for (j in 0 until esArr.length()) {
                            val ep = esArr.optString(j, "").trim()
                            if (ep.isNotEmpty()) {
                                val ef = File(platDir, ep)
                                if (ef.isFile && ef.absolutePath !in extraShots) extraShots += ef.absolutePath
                            }
                        }
                    }
                    val videoPath = mediaAbs("video_rel")

                    val discsOut = mutableListOf<DiscEntry>()
                    val dArr = gObj.optJSONArray("extra_discs")
                    if (dArr != null) {
                        for (j in 0 until dArr.length()) {
                            val dObj = dArr.optJSONObject(j) ?: continue
                            val dRel = dObj.optString("rom_rel", "").trim()
                            if (dRel.isNotEmpty()) {
                                val dMapped = romUrisByPlatRel[platDirRel to dRel]
                                val df = File(fallbackRomDir, dRel.removePrefix("roms/"))
                                val dUriStr = dMapped ?: if (df.isFile) Uri.fromFile(df).toString() else null
                                if (dUriStr != null) {
                                    discsOut += DiscEntry(
                                        label = dObj.optString("label", "Disc ${j + 1}"),
                                        uri = dUriStr
                                    )
                                }
                            }
                        }
                    }

                    val favIds = mutableSetOf<Long>()
                    val fArr = gObj.optJSONArray("favorite_folders")
                    if (fArr != null) {
                        for (j in 0 until fArr.length()) {
                            val fObj = fArr.optJSONObject(j) ?: continue
                            val fn = fObj.optString("name", "").trim()
                            if (fn.isNotEmpty()) {
                                favIds += ensureFavFolder(fn, fObj.optString("color", "#f58a1f"))
                            }
                        }
                    }

                    val newItem = GameItem(
                        id = nextGameId,
                        platformId = targetPlatId,
                        title = gObj.optString("title", importFileName.substringBeforeLast('.')),
                        releaseYear = gObj.optInt("release_year", 0).let { if (it > 0) it.toString() else "" },
                        genre = gObj.optString("genre", ""),
                        developer = gObj.optString("developer", ""),
                        description = gObj.optString("description", ""),
                        romUri = romUriStr,
                        coverPath = coverPath,
                        favoriteFolderIds = favIds,
                        playCount = 0,
                        playTimeSeconds = 0L,
                        extraDiscs = discsOut,
                        isHidden = gObj.optBoolean("hidden", false),
                        raGameId = if (gObj.has("ra_game_id") && !gObj.isNull("ra_game_id")) gObj.optInt("ra_game_id") else null,
                        raAchievementsTotal = gObj.optInt("ra_achievements_total", 0),
                        raAchievementsUnlocked = gObj.optInt("ra_achievements_unlocked", 0),
                        status = GameStatus.NONE,
                        screenshotPaths = extraShots,
                        videoUrl = gObj.optString("video_url", ""),
                        videoPath = videoPath,
                        publisher = gObj.optString("publisher", ""),
                        players = gObj.optString("players", ""),
                        rating = gObj.optDouble("rating", 0.0),
                        logoPath = logoPath,
                        logoCrop = gObj.optBoolean("logo_crop", false)
                    )

                    val existingIdx = games.indexOfFirst { existing ->
                        if (existing.platformId != targetPlatId) return@indexOfFirst false
                        if (existing.romUri == romUriStr) return@indexOfFirst true
                        val existingFileName = runCatching {
                            Uri.parse(existing.romUri).lastPathSegment?.substringAfterLast('/') ?: ""
                        }.getOrDefault("")
                        (existingFileName.isNotEmpty() && existingFileName.equals(importFileName, ignoreCase = true)) ||
                            existing.title.trim().equals(newItem.title.trim(), ignoreCase = true)
                    }
                    if (existingIdx >= 0) {
                        if (overwrite) {
                            val prev = games[existingIdx]
                            games[existingIdx] = newItem.copy(
                                id = prev.id,
                                status = prev.status,
                                playCount = prev.playCount,
                                playTimeSeconds = prev.playTimeSeconds
                            )
                            gamesUpdated += 1
                        }
                    } else {
                        games += newItem
                        nextGameId += 1L
                        gamesAdded += 1
                    }
                }
            }

            cur.copy(
                platforms = platforms,
                games = games,
                favoriteFolders = favFolders
            )
        }

        return Triple(platsAdded, gamesAdded, gamesUpdated)
    }

    fun removeAndroidAppLink(gameId: Long) {
        updateAndPersist { cur ->
            cur.copy(games = cur.games.filterNot { it.id == gameId })
        }
    }

    fun syncAndroidAppsForPlatform(
        ctx: Context,
        platformId: Long,
        selectedPackages: Set<String>
    ): Int {
        val pm = ctx.packageManager
        val platName = _state.value.platforms.firstOrNull { it.id == platformId }?.name ?: "Android"
        val coversDir = AndroidImportHelper.platformMediaDir(ctx, platName, "covers")
        val resolved = linkedMapOf<String, Pair<String, String>>()

        for (pkg in selectedPackages) {
            val appInfo = runCatching { pm.getApplicationInfo(pkg, 0) }.getOrNull() ?: continue
            val label = runCatching { pm.getApplicationLabel(appInfo).toString().trim() }
                .getOrNull()?.ifBlank { pkg } ?: pkg
            val safeName = pkg.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val iconFile = File(coversDir, "android_${safeName}.png")
            if (!iconFile.exists() || iconFile.length() == 0L) {
                runCatching {
                    val drawable = pm.getApplicationIcon(appInfo)
                    val w = drawable.intrinsicWidth.coerceAtLeast(1).coerceAtMost(256)
                    val h = drawable.intrinsicHeight.coerceAtLeast(1).coerceAtMost(256)
                    val size = maxOf(w, h, 128)
                    val bmp = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(bmp)
                    drawable.setBounds(0, 0, size, size)
                    drawable.draw(canvas)
                    iconFile.outputStream().use { out ->
                        bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out)
                    }
                    bmp.recycle()
                }
            }
            val coverPath = if (iconFile.exists() && iconFile.length() > 0L) iconFile.absolutePath else ""
            resolved[pkg] = label to coverPath
        }

        updateAndPersist { cur ->
            val existingForPlat = cur.games.filter { it.platformId == platformId }
            val existingByPkg = existingForPlat.associateBy {
                it.romUri.removePrefix("androidapp://").trim()
            }
            val keptOther = cur.games.filter { it.platformId != platformId }
            var nextId = (cur.games.maxOfOrNull { it.id } ?: 0L) + 1L
            val updatedPlatGames = resolved.entries
                .sortedBy { it.value.first.lowercase() }
                .map { (pkg, pair) ->
                    val (label, iconPath) = pair
                    val prev = existingByPkg[pkg]
                    if (prev != null) {
                        prev.copy(
                            title = prev.title.ifBlank { label },
                            coverPath = prev.coverPath.ifBlank { iconPath }
                        )
                    } else {
                        GameItem(
                            id = nextId++,
                            platformId = platformId,
                            title = label,
                            genre = "Android",
                            romUri = "androidapp://$pkg",
                            coverPath = iconPath
                        )
                    }
                }
            cur.copy(games = keptOther + updatedPlatGames)
        }
        return resolved.size
    }

    fun importRomsFromTreeUri(ctx: Context, treeUri: Uri): Int {
        val discovered = collectFilesFromTree(ctx, treeUri)
        if (discovered.isEmpty()) return 0

        var addedCount = 0
        updateAndPersist { cur ->
            var nextGameId = (cur.games.maxOfOrNull { it.id } ?: 0L) + 1L
            val newGames = cur.games.toMutableList()
            val extToPlatform = cur.platforms
                .filter { it.parentId == null }
                .flatMap { p -> p.romExtensions.map { ext -> ext.lowercase() to p.id } }
                .toMap()

            for ((fileName, uri) in discovered) {
                val ext = fileName.substringAfterLast('.', "").lowercase()
                val platId = extToPlatform[ext] ?: continue
                val cleanTitle = CoverScraper.cleanTitle(fileName.substringBeforeLast('.'))
                    .ifEmpty { fileName }
                if (newGames.none { it.romUri == uri.toString() }) {
                    newGames += GameItem(
                        id = nextGameId++,
                        platformId = platId,
                        title = cleanTitle,
                        genre = "",
                        description = "",
                        romUri = uri.toString(),
                        coverColorHex = 0xFF2B374F
                    )
                    addedCount++
                }
            }
            cur.copy(games = newGames, lastImportedFolder = treeUri.lastPathSegment)
        }
        return addedCount
    }

    companion object {
        @Volatile
        private var instance: LauncherRepository? = null

        fun getInstance(context: Context): LauncherRepository {
            return instance ?: synchronized(this) {
                instance ?: LauncherRepository(context.applicationContext).also { instance = it }
            }
        }

        private fun createInitialLibrary(): LauncherLibraryState {
            return LauncherLibraryState(
                platforms = emptyList(),
                favoriteFolders = emptyList(),
                games = emptyList()
            )
        }
    }
}
