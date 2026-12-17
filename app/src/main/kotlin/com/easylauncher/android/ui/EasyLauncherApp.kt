package com.easylauncher.android.ui

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.SystemClock
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.draganddrop.toAndroidDragEvent
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import com.easylauncher.android.data.AppLanguage
import androidx.compose.ui.zIndex
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.easylauncher.android.data.AppThemeMode
import com.easylauncher.android.data.BackgroundMode
import com.easylauncher.android.data.ControllerAction
import com.easylauncher.android.data.ControllerButtonLayout
import com.easylauncher.android.data.ControllerSettings
import com.easylauncher.android.data.CoverScrapeService
import com.easylauncher.android.data.CoverScrapeSummary
import com.easylauncher.android.data.CoverScraper
import com.easylauncher.android.data.EmulatorLauncher
import com.easylauncher.android.data.HomeLauncherHelper
import com.easylauncher.android.data.FavoriteFolderItem
import com.easylauncher.android.data.GameItem
import com.easylauncher.android.data.KnownEmulators
import com.easylauncher.android.data.LaunchResult
import com.easylauncher.android.data.LauncherLibraryState
import com.easylauncher.android.data.LauncherRepository
import com.easylauncher.android.data.PlatformItem
import com.easylauncher.android.data.PlatformPreset
import com.easylauncher.android.data.PlatformPresets
import com.easylauncher.android.data.PlatformSortMode
import com.easylauncher.android.data.PlatformSyncResult
import com.easylauncher.android.data.ScrapingApiKeys
import com.easylauncher.android.ui.theme.EasyAccent
import com.easylauncher.android.ui.theme.EasyBg
import com.easylauncher.android.ui.theme.EasyHeaderBg
import com.easylauncher.android.ui.theme.EasySurface
import com.easylauncher.android.ui.theme.EasySurfaceVariant
import com.easylauncher.android.ui.theme.EasyTextPrimary
import com.easylauncher.android.ui.theme.EasyTextSecondary
import com.easylauncher.android.ui.theme.easyDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface LauncherScreen {
    data object Platforms : LauncherScreen
    data class Section(
        val platformId: Long?,
        val title: String,
        val isFavorites: Boolean = false,
        val favFolderId: Long? = null
    ) : LauncherScreen
    data class GameDetail(
        val gameId: Long,
        val previous: LauncherScreen.Section
    ) : LauncherScreen
}

@Composable
fun EasyLauncherApp(repository: LauncherRepository? = null) {
    val context = LocalContext.current
    val repo = repository ?: remember(context) { LauncherRepository.getInstance(context.applicationContext) }
    val lib by repo.state.collectAsState()
    val scrapeStatus by CoverScrapeService.status.collectAsState()
    easyDarkTheme = lib.themeMode == AppThemeMode.DARK
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var screen by remember { mutableStateOf<LauncherScreen>(LauncherScreen.Platforms) }
    var sectionHistory by remember { mutableStateOf<List<LauncherScreen.Section>>(emptyList()) }
    var lastPlatformFocusKey by remember { mutableStateOf<String?>(null) }
    val sectionScrollCache = remember { androidx.compose.runtime.mutableStateMapOf<String, Pair<Int, Int>>() }
    var lastOpenedGameId by remember { mutableStateOf<Long?>(null) }
    var lastSectionFocusKey by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var searchIncludeSubfolders by remember { mutableStateOf(false) }

    var showSearchDialog by remember { mutableStateOf(false) }
    var favPickerGameId by remember { mutableStateOf<Long?>(null) }
    var gameMenuTarget by remember { mutableStateOf<GameItem?>(null) }
    var editMetadataTarget by remember { mutableStateOf<GameItem?>(null) }
    var showCreateFavFolderDialog by remember { mutableStateOf(false) }
    var favFolderMenuTarget by remember { mutableStateOf<FavoriteFolderItem?>(null) }
    var renameFavFolderTarget by remember { mutableStateOf<FavoriteFolderItem?>(null) }
    var iconPickerFavFolderTarget by remember { mutableStateOf<FavoriteFolderItem?>(null) }
    var confirmDeleteFavFolder by remember { mutableStateOf<FavoriteFolderItem?>(null) }
    var missingEmulatorInfo by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showPlatformEditor by remember { mutableStateOf(false) }
    var homeLauncherEnabled by remember { mutableStateOf(HomeLauncherHelper.isHomeEnabled(context)) }
    var activePlaySession by remember { mutableStateOf<Pair<Long, Long>?>(null) }
    var resumeFocusTick by remember { mutableStateOf(0) }
    val hostView = androidx.compose.ui.platform.LocalView.current
    val isWindowFocused = androidx.compose.ui.platform.LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(Unit) {
        delay(100)
        hostView.requestFocus()
        resumeFocusTick++
    }
    LaunchedEffect(isWindowFocused) {
        if (isWindowFocused) {
            hostView.requestFocus()
            resumeFocusTick++
        }
    }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hostView.requestFocus()
                resumeFocusTick++
                val session = activePlaySession
                if (session != null) {
                    val elapsedSec = (SystemClock.elapsedRealtime() - session.second) / 1000L
                    if (elapsedSec >= 2L) {
                        repo.recordGamePlayTime(session.first, elapsedSec)
                    }
                    activePlaySession = null
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showControllerSettingsDialog by remember { mutableStateOf(false) }
    var showHiddenGamesDialog by remember { mutableStateOf(false) }
    var showRandomGameDialog by remember { mutableStateOf(false) }
    var gameSortMode by remember { mutableStateOf("title") }
    var filterGenres by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showFiltersDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var isSyncingPlatforms by remember { mutableStateOf(false) }
    var syncResultsDialog by remember { mutableStateOf<List<PlatformSyncResult>?>(null) }
    var showScrapeCoversDialog by remember { mutableStateOf(false) }
    var showScrapeProgressDialog by remember { mutableStateOf(false) }
    var coverSummaryDialog by remember { mutableStateOf<CoverScrapeSummary?>(null) }

    LaunchedEffect(scrapeStatus.summary, scrapeStatus.wasCancelled) {
        val summary = scrapeStatus.summary
        if (summary != null) {
            showScrapeProgressDialog = false
            coverSummaryDialog = summary
            CoverScrapeService.clearSummary()
        }
    }
    var showApiKeysDialog by remember { mutableStateOf(false) }
    var showPlatformSortDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var isReorderingPlatforms by remember { mutableStateOf(false) }
    var portraitColumns by remember { mutableStateOf(2) }
    var landscapeColumns by remember { mutableStateOf(4) }
    val viewPrefs = remember(context) { context.getSharedPreferences("easylauncher_ui_prefs", android.content.Context.MODE_PRIVATE) }
    var isListView by remember { mutableStateOf(viewPrefs.getBoolean("section_list_view", false)) }
    var editingPlatform by remember { mutableStateOf<PlatformItem?>(null) }
    var androidAppsPickerPlatformId by remember { mutableStateOf<Long?>(null) }
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val currentColumns = if (isLandscape) landscapeColumns.coerceIn(4, 8) else portraitColumns.coerceIn(2, 4)
    val minCols = if (isLandscape) 4 else 2
    val maxCols = if (isLandscape) 8 else 4
    var platformMenuTarget by remember { mutableStateOf<PlatformItem?>(null) }
    var confirmDeletePlatform by remember { mutableStateOf<PlatformItem?>(null) }

    fun launchGameDirectly(game: GameItem, plat: PlatformItem?, discUri: String? = null) {
        when (val res = EmulatorLauncher.launchGame(context, game, plat, discUri)) {
            is LaunchResult.Launched -> {
                repo.recordGameLaunched(game.id)
                activePlaySession = game.id to SystemClock.elapsedRealtime()
                scope.launch {
                    snackbarHostState.showSnackbar("Avvio ${game.title}...")
                }
            }
            is LaunchResult.EmulatorNotInstalled -> {
                missingEmulatorInfo = res.gameTitle to res.packageName
            }
            is LaunchResult.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar(res.message)
                }
            }
        }
    }

    fun navigateBack() {
        when (val cur = screen) {
            is LauncherScreen.GameDetail -> screen = cur.previous
            is LauncherScreen.Section -> {
                if (sectionHistory.isNotEmpty()) {
                    screen = sectionHistory.last()
                    sectionHistory = sectionHistory.dropLast(1)
                } else {
                    searchQuery = ""
                    screen = LauncherScreen.Platforms
                }
            }
            LauncherScreen.Platforms -> Unit
        }
    }

    BackHandler(enabled = screen !is LauncherScreen.Platforms || HomeLauncherHelper.isDefaultHome(context)) {
        navigateBack()
    }

    val dynamicFilePath = remember(screen, lib.games, lib.backgroundMode) {
        if (lib.backgroundMode != BackgroundMode.DYNAMIC) ""
        else when (val cur = screen) {
            is LauncherScreen.GameDetail ->
                lib.games.firstOrNull { it.id == cur.gameId }?.coverPath.orEmpty()
            is LauncherScreen.Section -> {
                val subset = when {
                    cur.isFavorites && cur.favFolderId != null ->
                        lib.games.filter { cur.favFolderId in it.favoriteFolderIds }
                    cur.isFavorites -> lib.games.filter { it.isFavorite }
                    cur.platformId == null -> lib.games
                    else -> lib.games.filter { it.platformId == cur.platformId }
                }
                subset.firstOrNull { it.coverPath.isNotBlank() }?.coverPath.orEmpty()
            }
            LauncherScreen.Platforms ->
                lib.games.firstOrNull { it.coverPath.isNotBlank() }?.coverPath.orEmpty()
        }
    }
    val dynamicAssetName = remember(screen, lib.platforms, lib.backgroundMode) {
        if (lib.backgroundMode != BackgroundMode.DYNAMIC) ""
        else when (val cur = screen) {
            is LauncherScreen.Section ->
                lib.platforms.firstOrNull { it.id == cur.platformId }?.iconAsset ?: "all_platforms.png"
            is LauncherScreen.GameDetail -> {
                val g = lib.games.firstOrNull { it.id == cur.gameId }
                lib.platforms.firstOrNull { it.id == g?.platformId }?.iconAsset ?: "all_platforms.png"
            }
            LauncherScreen.Platforms -> "all_platforms.png"
        }
    }
    val customBgBmp = rememberFileBitmap(if (lib.backgroundMode == BackgroundMode.CUSTOM) lib.customBackgroundPath else "")
    val dynamicFileBmp = rememberFileBitmap(dynamicFilePath)
    val dynamicAssetBmp = rememberAssetBitmap(if (dynamicFilePath.isBlank()) dynamicAssetName else "")
    val activeBgBmp = when (lib.backgroundMode) {
        BackgroundMode.CUSTOM -> customBgBmp
        BackgroundMode.DYNAMIC -> dynamicFileBmp ?: dynamicAssetBmp
        BackgroundMode.DEFAULT -> null
    }

    val s = stringsFor(lib.language)
    androidx.compose.runtime.CompositionLocalProvider(LocalAppStrings provides s) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EasyBg)
    ) {
        if (activeBgBmp != null) {
            Image(
                bitmap = activeBgBmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.Medium,
                modifier = Modifier
                    .fillMaxSize()
                    .then(if (lib.backgroundMode == BackgroundMode.DYNAMIC) Modifier.blur(26.dp) else Modifier)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        EasyBg.copy(
                            alpha = if (lib.backgroundMode == BackgroundMode.DYNAMIC) 0.72f else 0.62f
                        )
                    )
            )
        }

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = Modifier.onPreviewKeyEvent { ev ->
            if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
            val ctrl = lib.controllerSettings
            val code = ev.nativeKeyEvent.keyCode
            val effectiveBack = if (ctrl.swapAB && ControllerAction.BACK.name !in ctrl.keyBindings) {
                android.view.KeyEvent.KEYCODE_BUTTON_A
            } else {
                ctrl.keyCodeFor(ControllerAction.BACK)
            }
            when {
                code == ctrl.keyCodeFor(ControllerAction.ZOOM_MORE_COLS) -> {
                    if (screen !is LauncherScreen.GameDetail && !(screen is LauncherScreen.Section && isListView)) {
                        if (isLandscape) landscapeColumns = (landscapeColumns + 1).coerceIn(4, 8)
                        else portraitColumns = (portraitColumns + 1).coerceIn(2, 4)
                        true
                    } else false
                }
                code == ctrl.keyCodeFor(ControllerAction.ZOOM_FEWER_COLS) -> {
                    if (screen !is LauncherScreen.GameDetail && !(screen is LauncherScreen.Section && isListView)) {
                        if (isLandscape) landscapeColumns = (landscapeColumns - 1).coerceIn(4, 8)
                        else portraitColumns = (portraitColumns - 1).coerceIn(2, 4)
                        true
                    } else false
                }
                code == ctrl.keyCodeFor(ControllerAction.LIST_GRID) -> {
                    if (screen is LauncherScreen.Section) {
                        val next = !isListView
                        isListView = next
                        viewPrefs.edit().putBoolean("section_list_view", next).apply()
                    }
                    true
                }
                code == ctrl.keyCodeFor(ControllerAction.FILTERS) -> {
                    if (screen is LauncherScreen.Section) {
                        showFiltersDialog = true
                        true
                    } else false
                }
                code == ctrl.keyCodeFor(ControllerAction.SETTINGS) || code == android.view.KeyEvent.KEYCODE_MENU -> {
                    showSettingsDialog = true
                    true
                }
                code == ctrl.keyCodeFor(ControllerAction.SEARCH_RANDOM) || code == android.view.KeyEvent.KEYCODE_SEARCH -> {
                    when (val cur = screen) {
                        LauncherScreen.Platforms -> {
                            showRandomGameDialog = true
                            true
                        }
                        is LauncherScreen.Section -> {
                            showSearchDialog = true
                            true
                        }
                        is LauncherScreen.GameDetail -> {
                            favPickerGameId = cur.gameId
                            true
                        }
                    }
                }
                code == effectiveBack -> {
                    if (screen !is LauncherScreen.Platforms) {
                        navigateBack()
                        true
                    } else false
                }
                else -> false
            }
        },
        bottomBar = {},
        topBar = {
            EasyTopBar(
                screen = screen,
                lib = lib,
                searchQuery = searchQuery,
                onBack = if (screen !is LauncherScreen.Platforms) ::navigateBack else null,
                showSearch = screen is LauncherScreen.Section,
                showFilters = screen is LauncherScreen.Section,
                activeFiltersCount = (if (gameSortMode != "title") 1 else 0) + filterGenres.size,
                onFiltersClick = { showFiltersDialog = true },
                showRandom = screen is LauncherScreen.Platforms,
                onRandomClick = { showRandomGameDialog = true },
                showNewFavFolder = (screen as? LauncherScreen.Section)?.let { it.isFavorites && it.favFolderId == null } == true,
                showViewToggle = screen is LauncherScreen.Section,
                isListView = isListView,
                onToggleListView = { next ->
                    isListView = next
                    viewPrefs.edit().putBoolean("section_list_view", next).apply()
                },
                showZoom = screen !is LauncherScreen.GameDetail,
                zoomEnabled = !(screen is LauncherScreen.Section && isListView),
                ctrl = lib.controllerSettings,
                currentColumns = currentColumns,
                minCols = minCols,
                maxCols = maxCols,
                onSetColumns = { newCols ->
                    if (isLandscape) landscapeColumns = newCols.coerceIn(4, 8)
                    else portraitColumns = newCols.coerceIn(2, 4)
                },
                onSearchClick = { showSearchDialog = true },
                onNewFavFolderClick = { showCreateFavFolderDialog = true },
                onSettingsClick = { showSettingsDialog = true }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val cur = screen) {
                LauncherScreen.Platforms -> {
                    PlatformsGridScreen(
                        lib = lib,
                        columns = currentColumns,
                        isReordering = isReorderingPlatforms,
                        restoreFocusKey = lastPlatformFocusKey,
                        resumeFocusTick = resumeFocusTick,
                        onFocusedKeyChanged = { lastPlatformFocusKey = it },
                        onFocusRestored = { },
                        onMovePlatformTo = { pid, targetIdx -> repo.movePlatformTo(pid, targetIdx) },
                        onStopReordering = { isReorderingPlatforms = false },
                        onOpenAllPlatforms = {
                            isReorderingPlatforms = false
                            searchQuery = ""
                            filterGenres = emptySet()
                            sectionHistory = emptyList()
                            lastPlatformFocusKey = "all"
                            lastSectionFocusKey = null
                            sectionScrollCache.clear()
                            screen = LauncherScreen.Section(null, s.allPlatforms)
                        },
                        onOpenFavorites = {
                            isReorderingPlatforms = false
                            searchQuery = ""
                            filterGenres = emptySet()
                            sectionHistory = emptyList()
                            lastPlatformFocusKey = "fav"
                            lastSectionFocusKey = null
                            sectionScrollCache.clear()
                            screen = LauncherScreen.Section(null, s.favorites, isFavorites = true)
                        },
                        onOpenPlatform = { plat ->
                            if (!isReorderingPlatforms) {
                                searchQuery = ""
                                filterGenres = emptySet()
                                sectionHistory = emptyList()
                                lastPlatformFocusKey = "p_${plat.id}"
                                lastSectionFocusKey = null
                                sectionScrollCache.clear()
                                screen = LauncherScreen.Section(plat.id, plat.name)
                            }
                        },
                        onLongClickPlatform = { plat ->
                            if (!isReorderingPlatforms) {
                                platformMenuTarget = plat
                            }
                        }
                    )
                }

                is LauncherScreen.Section -> {
                    val sectionKey = "${cur.platformId}_${cur.isFavorites}_${cur.favFolderId}"
                    SectionGridScreen(
                        section = cur,
                        lib = lib,
                        columns = currentColumns,
                        isListView = isListView,
                        gameSortMode = gameSortMode,
                        filterGenres = filterGenres,
                        searchQuery = searchQuery,
                        includeSubfolders = searchIncludeSubfolders,
                        initialScroll = sectionScrollCache[sectionKey] ?: (0 to 0),
                        onSaveScroll = { idx, off -> sectionScrollCache[sectionKey] = idx to off },
                        restoreGameId = lastOpenedGameId,
                        restoreFocusItemKey = lastSectionFocusKey,
                        resumeFocusTick = resumeFocusTick,
                        onFocusedGameChanged = { lastOpenedGameId = it },
                        onFocusedItemKeyChanged = { lastSectionFocusKey = it },
                        onGameFocusRestored = { lastOpenedGameId = null },
                        onOpenSubplatform = { sub ->
                            lastSectionFocusKey = "sp_${sub.id}"
                            sectionHistory = sectionHistory + cur
                            screen = LauncherScreen.Section(sub.id, sub.name)
                        },
                        onOpenFavFolder = { folder ->
                            lastSectionFocusKey = "ff_${folder.id}"
                            sectionHistory = sectionHistory + cur
                            screen = LauncherScreen.Section(
                                platformId = null,
                                title = folder.name,
                                isFavorites = true,
                                favFolderId = folder.id
                            )
                        },
                        onOpenGame = { game ->
                            lastOpenedGameId = game.id
                            lastSectionFocusKey = "g_${game.id}"
                            val plat = lib.platforms.firstOrNull { it.id == game.platformId }
                            if (plat?.isAndroidAppsPlatform() == true || game.romUri.startsWith("androidapp://")) {
                                launchGameDirectly(game, plat)
                            } else {
                                screen = LauncherScreen.GameDetail(game.id, cur)
                            }
                        },
                        onLongClickGame = { game ->
                            gameMenuTarget = game
                        },
                        onCreateFavFolder = {
                            showCreateFavFolderDialog = true
                        },
                        onLongClickFavFolder = { folder ->
                            favFolderMenuTarget = folder
                        },
                        onSelectAndroidApps = {
                            cur.platformId?.let { androidAppsPickerPlatformId = it }
                        },
                        onClearSearch = { searchQuery = "" }
                    )
                }

                is LauncherScreen.GameDetail -> {
                    val game = lib.games.firstOrNull { it.id == cur.gameId }
                    if (game != null) {
                        val plat = lib.platforms.firstOrNull { it.id == game.platformId }
                        GameDetailScreen(
                            game = game,
                            platform = plat,
                            language = lib.language,
                            resumeFocusTick = resumeFocusTick,
                            onToggleFavorite = { favPickerGameId = game.id },
                            onUpdateDescription = { newDesc -> repo.updateGameDescription(game.id, newDesc) },
                            onResetStats = { repo.resetGamePlayStats(game.id) },
                            onLaunch = { discUri ->
                                when (val res = EmulatorLauncher.launchGame(context, game, plat, discUri)) {
                                    is LaunchResult.Launched -> {
                                        repo.recordGameLaunched(game.id)
                                        activePlaySession = game.id to SystemClock.elapsedRealtime()
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Avvio con ${res.emulatorName}...")
                                        }
                                    }
                                    is LaunchResult.EmulatorNotInstalled -> {
                                        missingEmulatorInfo = res.gameTitle to res.packageName
                                    }
                                    is LaunchResult.Error -> {
                                        scope.launch {
                                            snackbarHostState.showSnackbar(res.message)
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
            }
            if (lib.controllerSettings.layout != ControllerButtonLayout.NONE && !(screen is LauncherScreen.GameDetail && isLandscape)) {
                Surface(
                    color = EasyHeaderBg.copy(alpha = 0.50f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = formatLegendText(
                            raw = when (screen) {
                                is LauncherScreen.GameDetail -> s.legendDetail
                                LauncherScreen.Platforms -> s.legendHome
                                is LauncherScreen.Section -> s.legendMain
                            },
                            ctrl = lib.controllerSettings
                        ),
                        color = EasyTextPrimary.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
            if (scrapeStatus.isRunning && !showScrapeProgressDialog) {
                Surface(
                    color = EasySurface,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.5.dp, EasyAccent),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .clickable { showScrapeProgressDialog = true }
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Download copertine: ${scrapeStatus.percent}% (${scrapeStatus.current}/${scrapeStatus.total})",
                                color = EasyTextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Apri",
                                color = EasyAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        LinearProgressIndicator(
                            progress = { scrapeStatus.percent / 100f },
                            color = EasyAccent,
                            trackColor = EasySurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }
        }
    }
    }

    if (showSearchDialog) {
        val cur = screen
        val hasSubfolders = when (cur) {
            is LauncherScreen.Section -> {
                !cur.isFavorites && cur.platformId != null &&
                    lib.platforms.any { it.parentId == cur.platformId }
            }
            else -> false
        }
        SearchGamesDialog(
            initialQuery = searchQuery,
            includeSubfolders = searchIncludeSubfolders,
            hasSubfolders = hasSubfolders,
            onDismiss = {
                showSearchDialog = false
                resumeFocusTick++
            },
            onConfirm = { q, incSub ->
                searchQuery = q
                if (hasSubfolders) searchIncludeSubfolders = incSub
                showSearchDialog = false
                if (screen is LauncherScreen.Platforms && q.isNotBlank()) {
                    sectionHistory = emptyList()
                    screen = LauncherScreen.Section(null, "Tutte le Piattaforme")
                } else {
                    resumeFocusTick++
                }
            }
        )
    }

    favPickerGameId?.let { gid ->
        val game = lib.games.firstOrNull { it.id == gid }
        if (game != null) {
            FavoriteFolderPickerDialog(
                game = game,
                folders = lib.favoriteFolders,
                onToggleFolder = { fid -> repo.toggleGameFavoriteFolder(gid, fid) },
                onCreateFolder = { name ->
                    val fid = repo.createFavoriteFolder(name)
                    if (fid != null) repo.toggleGameFavoriteFolder(gid, fid)
                },
                onDismiss = { favPickerGameId = null }
            )
        }
    }

    gameMenuTarget?.let { game ->
        val gamePlatform = lib.platforms.firstOrNull { it.id == game.platformId }
        val isAndroidApp = gamePlatform?.isAndroidAppsPlatform() == true || game.romUri.startsWith("androidapp://")
        GameActionMenuDialog(
            game = game,
            isAndroidApp = isAndroidApp,
            onDismiss = { gameMenuTarget = null },
            onLaunch = {
                gameMenuTarget = null
                when (val res = EmulatorLauncher.launchGame(context, game, gamePlatform)) {
                    is LaunchResult.Launched -> {
                        repo.recordGameLaunched(game.id)
                        activePlaySession = game.id to SystemClock.elapsedRealtime()
                        scope.launch {
                            snackbarHostState.showSnackbar("Avvio con ${res.emulatorName}...")
                        }
                    }
                    is LaunchResult.EmulatorNotInstalled -> {
                        missingEmulatorInfo = res.gameTitle to res.packageName
                    }
                    is LaunchResult.Error -> {
                        scope.launch {
                            snackbarHostState.showSnackbar(res.message)
                        }
                    }
                }
            },
            onManageFavorites = {
                gameMenuTarget = null
                favPickerGameId = game.id
            },
            onEditMetadata = {
                gameMenuTarget = null
                editMetadataTarget = game
            },
            onHideOrRemove = {
                gameMenuTarget = null
                if (isAndroidApp) {
                    repo.removeAndroidAppLink(game.id)
                    scope.launch {
                        snackbarHostState.showSnackbar("Collegamento \"${game.title}\" rimosso")
                    }
                } else {
                    repo.setGameHidden(game.id, true)
                    scope.launch {
                        snackbarHostState.showSnackbar(s.gameHiddenToast(game.title))
                    }
                }
            }
        )
    }

    editMetadataTarget?.let { game ->
        val platName = lib.platforms.firstOrNull { it.id == game.platformId }?.name.orEmpty()
        EditGameMetadataDialog(
            game = game,
            platformName = platName,
            onDismiss = { editMetadataTarget = null },
            onSave = { title, year, genre, dev, desc, coverPath ->
                repo.updateGameMetadata(
                    gameId = game.id,
                    title = title,
                    releaseYear = year,
                    genre = genre,
                    developer = dev,
                    description = desc,
                    coverPath = coverPath
                )
                editMetadataTarget = null
                scope.launch {
                    snackbarHostState.showSnackbar("Metadati aggiornati")
                }
            }
        )
    }

    if (showCreateFavFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateFavFolderDialog = false },
            containerColor = EasySurface,
            title = { Text(s.newFavFolder, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text(s.folderNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val createdId = repo.createFavoriteFolder(folderName)
                        showCreateFavFolderDialog = false
                        if (createdId != null) {
                            scope.launch {
                                snackbarHostState.showSnackbar("Cartella \"${folderName.trim()}\" creata")
                            }
                        }
                    },
                    enabled = folderName.isNotBlank()
                ) {
                    Text(s.create)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateFavFolderDialog = false }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    favFolderMenuTarget?.let { folder ->
        FavoriteFolderActionMenuDialog(
            folder = folder,
            onDismiss = { favFolderMenuTarget = null },
            onRename = {
                favFolderMenuTarget = null
                renameFavFolderTarget = folder
            },
            onChangeIcon = {
                favFolderMenuTarget = null
                iconPickerFavFolderTarget = folder
            },
            onDelete = {
                favFolderMenuTarget = null
                confirmDeleteFavFolder = folder
            }
        )
    }

    iconPickerFavFolderTarget?.let { folder ->
        FavoriteFolderIconPickerDialog(
            folder = folder,
            onSelectIcon = { chosenAsset ->
                repo.updateFavoriteFolderIcon(folder.id, chosenAsset)
                iconPickerFavFolderTarget = null
                scope.launch {
                    snackbarHostState.showSnackbar("Icona cartella aggiornata")
                }
            },
            onDismiss = { iconPickerFavFolderTarget = null }
        )
    }

    renameFavFolderTarget?.let { folder ->
        var newName by remember(folder.id) { mutableStateOf(folder.name) }
        AlertDialog(
            onDismissRequest = { renameFavFolderTarget = null },
            containerColor = EasySurface,
            title = { Text(s.renameFavFolder, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(s.folderNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (repo.renameFavoriteFolder(folder.id, newName)) {
                            val clean = newName.trim()
                            renameFavFolderTarget = null
                            scope.launch {
                                snackbarHostState.showSnackbar("Cartella rinominata in \"$clean\"")
                            }
                        }
                    },
                    enabled = newName.isNotBlank()
                ) {
                    Text(s.save)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameFavFolderTarget = null }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    confirmDeleteFavFolder?.let { folder ->
        AlertDialog(
            onDismissRequest = { confirmDeleteFavFolder = null },
            containerColor = EasySurface,
            title = { Text(s.confirmDeleteFolderTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    s.confirmDeleteFolderMsg(folder.name),
                    color = EasyTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        repo.deleteFavoriteFolder(folder.id)
                        confirmDeleteFavFolder = null
                        scope.launch {
                            snackbarHostState.showSnackbar("Cartella \"${folder.name}\" eliminata")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93B3B))
                ) {
                    Text(s.delete, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteFavFolder = null }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    missingEmulatorInfo?.let { (gameTitle, pkg) ->
        AlertDialog(
            onDismissRequest = { missingEmulatorInfo = null },
            containerColor = EasySurface,
            title = { Text("Emulatore non installato", color = EasyTextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Per avviare \"$gameTitle\" serve un emulatore compatibile su questo dispositivo Android (pacchetto cercato: $pkg).",
                        color = EasyTextSecondary
                    )
                    Text("Emulatori supportati:", fontWeight = FontWeight.Bold, color = EasyTextPrimary)
                    KnownEmulators.presets.take(4).forEach {
                        Text("• ${it.name} — ${it.note}", color = EasyTextSecondary, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { missingEmulatorInfo = null }) {
                    Text("OK")
                }
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            sortMode = lib.platformSortMode,
            homeLauncherEnabled = homeLauncherEnabled,
            hiddenGamesCount = lib.games.count { it.isHidden },
            onDismiss = { showSettingsDialog = false },
            onNewPlatform = {
                editingPlatform = null
                showPlatformEditor = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onRefreshPlatformFolders = {
                isSyncingPlatforms = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                    val results = withContext(Dispatchers.IO) {
                        repo.syncAllPlatformRoms(context)
                    }
                    isSyncingPlatforms = false
                    syncResultsDialog = results
                }
            },
            onOpenScrapeCovers = {
                showScrapeCoversDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onOpenPlatformSort = {
                showPlatformSortDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onOpenAppearance = {
                showAppearanceDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onOpenLanguage = {
                showLanguageDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onToggleHomeLauncher = {
                val next = !homeLauncherEnabled
                HomeLauncherHelper.setHomeEnabled(context, next)
                homeLauncherEnabled = next
                if (next) {
                    HomeLauncherHelper.openHomeSettings(context)
                }
            },
            onOpenAndroidSettings = {
                showSettingsDialog = false
                HomeLauncherHelper.openAndroidSettings(context)
            },
            onOpenHiddenGames = {
                showHiddenGamesDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onOpenControllerSettings = {
                showControllerSettingsDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            }
        )
    }

    if (showControllerSettingsDialog) {
        ControllerSettingsDialog(
            initial = lib.controllerSettings,
            onDismiss = { showControllerSettingsDialog = false },
            onSave = { updated ->
                repo.saveControllerSettings(updated)
            }
        )
    }

    if (showHiddenGamesDialog) {
        HiddenGamesDialog(
            hiddenGames = lib.games.filter { it.isHidden }.sortedBy { it.title.lowercase() },
            platforms = lib.platforms,
            onDismiss = { showHiddenGamesDialog = false },
            onRestore = { gid -> repo.setGameHidden(gid, false) },
            onRestoreAll = {
                lib.games.filter { it.isHidden }.forEach { g -> repo.setGameHidden(g.id, false) }
            }
        )
    }

    if (showRandomGameDialog) {
        RandomGameDialog(
            platforms = lib.platforms,
            games = lib.games.filter { !it.isHidden },
            onDismiss = {
                showRandomGameDialog = false
                resumeFocusTick++
            },
            onPicked = { chosen ->
                showRandomGameDialog = false
                val plat = lib.platforms.firstOrNull { it.id == chosen.platformId }
                val returnSection = LauncherScreen.Section(plat?.id, plat?.name ?: s.allPlatforms)
                lastOpenedGameId = chosen.id
                screen = LauncherScreen.GameDetail(chosen.id, returnSection)
            }
        )
    }

    if (showFiltersDialog) {
        val curSection = screen as? LauncherScreen.Section
        val sectionGames = remember(curSection, lib.games, lib.platforms) {
            val nonHidden = lib.games.filter { !it.isHidden }
            when {
                curSection == null -> nonHidden
                curSection.isFavorites && curSection.favFolderId != null ->
                    nonHidden.filter { curSection.favFolderId in it.favoriteFolderIds }
                curSection.isFavorites ->
                    nonHidden.filter { it.isFavorite }
                curSection.platformId == null -> nonHidden
                else -> {
                    val children = lib.platforms.filter { it.parentId == curSection.platformId }.map { it.id }.toSet()
                    val allowed = children + curSection.platformId
                    nonHidden.filter { it.platformId in allowed }
                }
            }
        }
        SectionFiltersDialog(
            games = sectionGames,
            initialSortMode = gameSortMode,
            initialGenres = filterGenres,
            onDismiss = {
                showFiltersDialog = false
                resumeFocusTick++
            },
            onApply = { newSort, newGenres ->
                gameSortMode = newSort
                filterGenres = newGenres
                showFiltersDialog = false
                resumeFocusTick++
            }
        )
    }

    if (showLanguageDialog) {
        LanguageDialog(
            currentLanguage = lib.language,
            onSelect = { lang ->
                repo.saveLanguage(lang)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showAppearanceDialog) {
        AppearanceDialog(
            currentTheme = lib.themeMode,
            currentBgMode = lib.backgroundMode,
            currentBgPath = lib.customBackgroundPath,
            onSave = { theme, bgMode, bgPath ->
                repo.saveAppearance(theme, bgMode, bgPath)
                showAppearanceDialog = false
            },
            onDismiss = { showAppearanceDialog = false }
        )
    }

    if (showPlatformSortDialog) {
        PlatformSortDialog(
            currentMode = lib.platformSortMode,
            onSelect = { mode ->
                repo.setPlatformSortMode(mode)
                if (mode != PlatformSortMode.CUSTOM) isReorderingPlatforms = false
                showPlatformSortDialog = false
                scope.launch {
                    val label = if (mode == PlatformSortMode.CUSTOM) "personalizzato" else "alfabetico"
                    snackbarHostState.showSnackbar("Ordinamento piattaforme: $label")
                }
            },
            onDismiss = { showPlatformSortDialog = false }
        )
    }

    if (showScrapeCoversDialog) {
        ScrapeCoversDialog(
            platforms = lib.platforms,
            games = lib.games,
            extraApiCount = lib.apiKeys.configuredExtraCount(),
            onDismiss = { showScrapeCoversDialog = false },
            onOpenApiKeys = {
                showApiKeysDialog = true
                scope.launch {
                    delay(90)
                    showScrapeCoversDialog = false
                }
            },
            onStartScrape = { selectedPlatformIds, overwrite, clearBefore ->
                showScrapeProgressDialog = true
                CoverScrapeService.start(context, selectedPlatformIds, overwrite, clearBefore)
                scope.launch {
                    delay(90)
                    showScrapeCoversDialog = false
                }
            }
        )
    }

    if (showApiKeysDialog) {
        ApiKeysDialog(
            initial = lib.apiKeys,
            onDismiss = { showApiKeysDialog = false },
            onSave = { keys ->
                repo.saveApiKeys(keys)
                showApiKeysDialog = false
                scope.launch {
                    snackbarHostState.showSnackbar("Chiavi API salvate")
                }
            }
        )
    }

    if (showScrapeProgressDialog && scrapeStatus.isRunning) {
        AlertDialog(
            onDismissRequest = { /* Usa il pulsante Continua in background */ },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            ),
            containerColor = EasySurface,
            title = {
                Text(
                    s.downloadingCoversPct(scrapeStatus.percent),
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinearProgressIndicator(
                        progress = { scrapeStatus.percent / 100f },
                        color = EasyAccent,
                        trackColor = EasySurfaceVariant,
                        gapSize = 0.dp,
                        drawStopIndicator = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = s.downloadProgressStats(scrapeStatus.current, scrapeStatus.total, scrapeStatus.downloaded),
                        color = EasyTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (scrapeStatus.etaText.isNotBlank()) {
                        Text(
                            text = s.etaRemainingLabel(scrapeStatus.etaText),
                            color = EasyAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    if (scrapeStatus.currentTitle.isNotBlank()) {
                        val isFirstScanMsg = scrapeStatus.currentTitle.startsWith("__FIRST_SCAN_")
                        val displayStatus = when {
                            scrapeStatus.currentTitle.startsWith("__FIRST_SCAN_DL__:") ->
                                s.firstScanDownloading(scrapeStatus.currentTitle.removePrefix("__FIRST_SCAN_DL__:"))
                            scrapeStatus.currentTitle.startsWith("__FIRST_SCAN_PREP__:") ->
                                s.firstScanPreparingDb(scrapeStatus.currentTitle.removePrefix("__FIRST_SCAN_PREP__:").toIntOrNull() ?: 0)
                            scrapeStatus.currentTitle == "__FIRST_SCAN_OPT__" ->
                                s.firstScanOptimizing
                            scrapeStatus.currentTitle == "__FIRST_SCAN_READY__" ->
                                s.firstScanReady
                            else -> scrapeStatus.currentTitle
                        }
                        Text(
                            text = displayStatus,
                            color = EasyTextSecondary,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isFirstScanMsg) {
                            Text(
                                text = s.firstScanPackageNote,
                                color = EasyTextSecondary.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { showScrapeProgressDialog = false }
                ) {
                    Text(s.continueInBackground, color = EasyTextPrimary)
                }
            },
            dismissButton = {
                Button(
                    onClick = {
                        CoverScrapeService.cancel(context)
                        showScrapeProgressDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93B3B))
                ) {
                    Text(s.stop, color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    coverSummaryDialog?.let { summary ->
        val fieldLabels = mapOf(
            "cover" to "Cover",
            "description" to "Descrizione",
            "developer" to "Sviluppatore",
            "releaseYear" to "Anno",
            "genre" to "Genere"
        )
        AlertDialog(
            onDismissRequest = { coverSummaryDialog = null },
            containerColor = EasySurface,
            title = { Text(s.downloadComplete, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "${s.summaryDownloaded(summary.downloaded)}\n${s.summaryAlreadyPresent(summary.alreadyPresent)}\n${s.summaryNotFound(summary.notFound)}",
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    summary.byPlatform.forEach { (platName, count) ->
                        Text(
                            "• $platName: +$count ${if (count == 1) "copertina" else "copertine"}",
                            color = EasyTextSecondary,
                            fontSize = 14.sp
                        )
                    }
                    if (summary.missingCounts.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            s.missingSummaryHeader,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        listOf("cover", "description", "developer", "releaseYear", "genre").forEach { key ->
                            val cnt = summary.missingCounts[key] ?: 0
                            Text(
                                "• ${fieldLabels[key] ?: key}: $cnt",
                                color = EasyTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            },
            dismissButton = if (summary.missingItems.isNotEmpty()) {
                {
                    OutlinedButton(
                        onClick = {
                            val ts = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.US)
                                .format(java.util.Date())
                            val fileName = "missing_metadata_report_$ts.txt"
                            val reportText = buildString {
                                appendLine("Riepilogo dati non trovati:")
                                listOf("cover", "description", "developer", "releaseYear", "genre").forEach { k ->
                                    appendLine("- ${fieldLabels[k] ?: k}: ${summary.missingCounts[k] ?: 0}")
                                }
                                appendLine()
                                appendLine("Dettaglio giochi (${summary.missingItems.size}):")
                                summary.missingItems.forEach { item ->
                                    val miss = item.missingFields.joinToString(", ") { fieldLabels[it] ?: it }
                                    appendLine("[${item.platform}] ${item.title} (${item.romFile}) -> $miss")
                                    appendLine()
                                }
                            }
                            val saved = runCatching {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    val values = ContentValues().apply {
                                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                                        put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                                    }
                                    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                                        ?: error("MediaStore insert failed")
                                    context.contentResolver.openOutputStream(uri)?.use { out ->
                                        out.write(reportText.toByteArray(Charsets.UTF_8))
                                    } ?: error("OutputStream null")
                                } else {
                                    @Suppress("DEPRECATION")
                                    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                                    dir.mkdirs()
                                    java.io.File(dir, fileName).writeText(reportText, Charsets.UTF_8)
                                }
                                true
                            }.getOrElse { false }
                            Toast.makeText(
                                context,
                                if (saved) s.reportSavedToast(fileName) else s.reportSaveErrorToast,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    ) {
                        Text(s.saveReportToDownloads, color = EasyAccent)
                    }
                }
            } else null,
            confirmButton = {
                Button(onClick = { coverSummaryDialog = null }) {
                    Text("OK")
                }
            }
        )
    }

    if (isSyncingPlatforms) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = EasySurface,
            title = { Text("Aggiornamento in corso…", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = EasyAccent, modifier = Modifier.size(28.dp))
                    Text("Controllo delle cartelle ROM delle piattaforme…", color = EasyTextSecondary)
                }
            },
            confirmButton = {}
        )
    }

    syncResultsDialog?.let { results ->
        val totalAdded = results.sumOf { it.added }
        val totalRemoved = results.sumOf { it.removed }
        val changed = results.filter { it.added > 0 || it.removed > 0 }
        AlertDialog(
            onDismissRequest = { syncResultsDialog = null },
            containerColor = EasySurface,
            title = { Text("Aggiornamento completato", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (results.isEmpty()) {
                        Text(
                            "Nessuna piattaforma ha una cartella ROM configurata.",
                            color = EasyTextSecondary
                        )
                    } else {
                        Text(
                            "Totale ROM aggiunte: $totalAdded\nTotale ROM tolte: $totalRemoved",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (changed.isEmpty()) {
                            Text(
                                "Nessuna modifica rilevata nelle ${results.size} piattaforme controllate.",
                                color = EasyTextSecondary
                            )
                        } else {
                            changed.forEach { res ->
                                val parts = buildList {
                                    if (res.added > 0) add("+${res.added} ${if (res.added == 1) "aggiunta" else "aggiunte"}")
                                    if (res.removed > 0) add("-${res.removed} ${if (res.removed == 1) "tolta" else "tolte"}")
                                }
                                Text(
                                    "• ${res.platformName}: ${parts.joinToString(", ")}",
                                    color = EasyTextSecondary,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { syncResultsDialog = null }) {
                    Text("OK")
                }
            }
        )
    }

    if (showPlatformEditor) {
        PlatformEditorDialog(
            initial = editingPlatform,
            onDismiss = {
                showPlatformEditor = false
                editingPlatform = null
            },
            onSave = { name, shortCode, iconAsset, badgeColorHex, exts, romUri, romLabel, emuPkg, emuCustom, scanSub, keepStruct ->
                val wasEdit = editingPlatform != null
                val (savedId, added) = repo.savePlatform(
                    editingId = editingPlatform?.id,
                    name = name,
                    shortCode = shortCode,
                    iconAsset = iconAsset,
                    badgeColorHex = badgeColorHex,
                    romExtensions = exts,
                    romTreeUri = romUri,
                    romFolderLabel = romLabel,
                    emulatorPackage = emuPkg,
                    emulatorCustomPath = emuCustom,
                    scanSubfolders = scanSub,
                    keepFolderStructure = keepStruct
                )
                showPlatformEditor = false
                editingPlatform = null
                if (emuPkg == "android.app") {
                    androidAppsPickerPlatformId = savedId
                } else {
                    scope.launch {
                        val msg = buildString {
                            append(if (wasEdit) "Piattaforma \"$name\" aggiornata" else "Piattaforma \"$name\" creata")
                            if (added > 0) append(" (+$added ROM)")
                        }
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            }
        )
    }

    platformMenuTarget?.let { plat ->
        PlatformActionMenuDialog(
            platform = plat,
            canMove = lib.platformSortMode == PlatformSortMode.CUSTOM && plat.parentId == null,
            onDismiss = { platformMenuTarget = null },
            onEdit = {
                platformMenuTarget = null
                editingPlatform = plat
                showPlatformEditor = true
            },
            onMove = {
                platformMenuTarget = null
                isReorderingPlatforms = true
            },
            onScan = {
                platformMenuTarget = null
                if (plat.isAndroidAppsPlatform()) {
                    androidAppsPickerPlatformId = plat.id
                } else {
                    val added = repo.scanPlatformRoms(context, plat.id)
                    scope.launch {
                        val msg = if (plat.romTreeUri.isBlank()) "Nessuna cartella ROM configurata per ${plat.name}"
                        else if (added > 0) "Scansione ${plat.name}: +$added ROM aggiunte"
                        else "Scansione ${plat.name}: nessuna nuova ROM"
                        snackbarHostState.showSnackbar(msg)
                    }
                }
            },
            onDelete = {
                platformMenuTarget = null
                confirmDeletePlatform = plat
            }
        )
    }

    confirmDeletePlatform?.let { plat ->
        AlertDialog(
            onDismissRequest = { confirmDeletePlatform = null },
            containerColor = EasySurface,
            title = { Text("Elimina piattaforma", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Eliminare \"${plat.name}\" e tutti i suoi giochi dalla libreria?\n(I file ROM originali sul dispositivo non verranno toccati)",
                    color = EasyTextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        repo.deletePlatform(plat.id)
                        confirmDeletePlatform = null
                        scope.launch {
                            snackbarHostState.showSnackbar("Piattaforma \"${plat.name}\" eliminata")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93B3B))
                ) {
                    Text("Elimina", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeletePlatform = null }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    androidAppsPickerPlatformId?.let { targetPlatId ->
        val initialPackages = remember(targetPlatId, lib.games) {
            lib.games
                .filter { it.platformId == targetPlatId }
                .map { it.romUri.removePrefix("androidapp://").trim() }
                .filter { it.isNotBlank() }
                .toSet()
        }
        AndroidAppDrawerPickerDialog(
            initialSelectedPackages = initialPackages,
            onDismiss = { androidAppsPickerPlatformId = null },
            onConfirm = { selectedPkgs ->
                androidAppsPickerPlatformId = null
                scope.launch {
                    val count = withContext(Dispatchers.IO) {
                        repo.syncAndroidAppsForPlatform(context, targetPlatId, selectedPkgs)
                    }
                    snackbarHostState.showSnackbar("App Android salvate: $count")
                }
            }
        )
    }
    }
}

@Composable
private fun rememberClockAndBattery(): Pair<String, Int> {
    val context = LocalContext.current
    var clock by remember {
        mutableStateOf(
            java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                .format(java.util.Date())
        )
    }
    var batteryPct by remember {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
        mutableStateOf(pct.coerceIn(0, 100))
    }
    LaunchedEffect(Unit) {
        val fmt = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        while (true) {
            clock = fmt.format(java.util.Date())
            val pct = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY) ?: -1
            if (pct in 0..100) batteryPct = pct
            delay(15_000L)
        }
    }
    return clock to batteryPct
}

@Composable
private fun KeySymbolGlyph(
    label: String,
    color: Color = EasyAccent,
    glyphSize: androidx.compose.ui.unit.Dp = 10.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    when (label) {
        "PS_TOUCH" -> {
            Canvas(modifier = Modifier.size(width = glyphSize * 1.4f, height = glyphSize)) {
                val stroke = 1.4.dp.toPx()
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.06f, h * 0.10f),
                    size = androidx.compose.ui.geometry.Size(w * 0.88f, h * 0.80f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
                val corner = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.20f, h * 0.26f)
                    lineTo(w * 0.48f, h * 0.26f)
                    lineTo(w * 0.20f, h * 0.62f)
                    close()
                }
                drawPath(path = corner, color = color)
            }
        }
        "PS_OPT" -> {
            Canvas(modifier = Modifier.size(width = glyphSize * 0.9f, height = glyphSize * 1.25f)) {
                val stroke = 1.3.dp.toPx()
                val lineStroke = 1.15.dp.toPx()
                val w = size.width
                val h = size.height
                val pillW = w * 0.78f
                drawRoundRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.11f, h * 0.06f),
                    size = androidx.compose.ui.geometry.Size(pillW, h * 0.88f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(pillW * 0.5f, pillW * 0.5f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
                listOf(0.35f, 0.50f, 0.65f).forEach { yFrac ->
                    drawLine(
                        color = color,
                        start = androidx.compose.ui.geometry.Offset(w * 0.28f, h * yFrac),
                        end = androidx.compose.ui.geometry.Offset(w * 0.72f, h * yFrac),
                        strokeWidth = lineStroke,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
        }
        "✕", "○", "□", "△" -> {
            Canvas(modifier = Modifier.size(glyphSize)) {
                val stroke = 1.6.dp.toPx()
                val w = size.width
                val h = size.height
                when (label) {
                    "✕" -> {
                        drawLine(
                            color = color,
                            start = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.14f),
                            end = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.86f),
                            strokeWidth = stroke,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                        drawLine(
                            color = color,
                            start = androidx.compose.ui.geometry.Offset(w * 0.86f, h * 0.14f),
                            end = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.86f),
                            strokeWidth = stroke,
                            cap = androidx.compose.ui.graphics.StrokeCap.Round
                        )
                    }
                    "○" -> {
                        drawCircle(
                            color = color,
                            radius = minOf(w, h) * 0.36f,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                        )
                    }
                    "□" -> {
                        drawRect(
                            color = color,
                            topLeft = androidx.compose.ui.geometry.Offset(w * 0.14f, h * 0.14f),
                            size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.72f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = stroke,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    }
                    "△" -> {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(w * 0.50f, h * 0.14f)
                            lineTo(w * 0.86f, h * 0.86f)
                            lineTo(w * 0.14f, h * 0.86f)
                            close()
                        }
                        drawPath(
                            path = path,
                            color = color,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = stroke,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    }
                }
            }
        }
        else -> {
            Text(
                text = label,
                color = color,
                fontSize = fontSize,
                lineHeight = lineHeight,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun EasyTopBar(
    screen: LauncherScreen,
    lib: LauncherLibraryState,
    searchQuery: String,
    onBack: (() -> Unit)?,
    showSearch: Boolean,
    showFilters: Boolean = false,
    activeFiltersCount: Int = 0,
    onFiltersClick: () -> Unit = {},
    showRandom: Boolean = false,
    onRandomClick: () -> Unit = {},
    showNewFavFolder: Boolean,
    showViewToggle: Boolean,
    isListView: Boolean,
    onToggleListView: (Boolean) -> Unit,
    showZoom: Boolean,
    zoomEnabled: Boolean = true,
    ctrl: ControllerSettings = ControllerSettings(),
    currentColumns: Int,
    minCols: Int,
    maxCols: Int,
    onSetColumns: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onNewFavFolderClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val s = LocalAppStrings.current
    val title = when (screen) {
        LauncherScreen.Platforms -> "EASY LAUNCHER"
        is LauncherScreen.Section -> when {
            screen.isFavorites && screen.favFolderId == null -> s.favorites.uppercase()
            screen.platformId == null && !screen.isFavorites -> s.allPlatforms.uppercase()
            else -> screen.title.uppercase()
        }
        is LauncherScreen.GameDetail -> {
            lib.games.firstOrNull { it.id == screen.gameId }?.title?.uppercase() ?: s.details.uppercase()
        }
    }
    val sectionRomCount = remember(screen, lib.platforms, lib.games) {
        if (screen is LauncherScreen.Section) {
            when {
                screen.favFolderId != null -> lib.games.count { !it.isHidden && screen.favFolderId in it.favoriteFolderIds }
                screen.isFavorites -> lib.games.count { !it.isHidden && it.isFavorite }
                screen.platformId == null -> lib.games.count { !it.isHidden }
                else -> lib.games.count { !it.isHidden && it.platformId == screen.platformId }
            }
        } else null
    }
    val appIcon = rememberAssetBitmap("app_icon.png")
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val (clockText, batteryPct) = rememberClockAndBattery()

    @Composable
    fun keyHintBadge(label: String) {
        if (ctrl.layout == ControllerButtonLayout.NONE) return
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(Color(0xFF0B101B))
                .border(1.dp, Color(0xFF475569), RoundedCornerShape(5.dp))
                .padding(horizontal = 4.dp, vertical = 1.5.dp),
            contentAlignment = Alignment.Center
        ) {
            KeySymbolGlyph(
                label = label,
                color = EasyAccent,
                glyphSize = 10.dp,
                fontSize = 10.sp,
                lineHeight = 11.sp
            )
        }
    }

    val viewModeToggle: @Composable () -> Unit = {
        if (showViewToggle) {
            Row(
                modifier = Modifier
                    .height(28.dp)
                    .background(Color(0xFF1A2232).copy(alpha = 0.92f), CircleShape)
                    .border(1.dp, Color(0xFF334155), CircleShape)
                    .padding(start = 5.dp, end = 3.dp, top = 2.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                keyHintBadge(ctrl.badgeFor(ControllerAction.LIST_GRID))
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(if (isListView) EasyAccent else Color.Transparent)
                        .clickable { if (!isListView) onToggleListView(true) }
                        .padding(horizontal = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = s.listModeLabel,
                        tint = if (isListView) Color(0xFF0A0D14) else EasyTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .clip(CircleShape)
                        .background(if (!isListView) EasyAccent else Color.Transparent)
                        .clickable { if (isListView) onToggleListView(false) }
                        .padding(horizontal = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.GridView,
                        contentDescription = s.gridModeLabel,
                        tint = if (!isListView) Color(0xFF0A0D14) else EasyTextSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }

    val filtersChip: @Composable () -> Unit = {
        if (showFilters) {
            val hasActive = activeFiltersCount > 0
            Row(
                modifier = Modifier
                    .height(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (hasActive) Color(0xFFEF4444).copy(alpha = 0.22f)
                        else Color(0xFF1A2232).copy(alpha = 0.92f)
                    )
                    .border(
                        1.dp,
                        if (hasActive) Color(0xFFEF4444) else Color(0xFF334155),
                        RoundedCornerShape(8.dp)
                    )
                    .clickable(onClick = onFiltersClick)
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                keyHintBadge(ctrl.badgeFor(ControllerAction.FILTERS))
                Text(
                    text = if (hasActive) "${s.filtersBtn} ($activeFiltersCount)" else s.filtersBtn,
                    color = if (hasActive) Color(0xFFFF8A8A) else EasyTextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }

    val zoomControls: @Composable () -> Unit = {
        if (showZoom) {
            val range = (maxCols - minCols).coerceAtLeast(1)
            val fraction = ((maxCols - currentColumns).toFloat() / range.toFloat()).coerceIn(0f, 1f)
            val trackWidth = if (isLandscape) 108.dp else 86.dp
            val thumbSize = 22.dp
            val maxThumbOffset = trackWidth - thumbSize

            Row(
                modifier = Modifier
                    .height(28.dp)
                    .background(
                        if (zoomEnabled) Color(0xFF1A2232).copy(alpha = 0.92f) else Color(0xFF0E131D).copy(alpha = 0.85f),
                        CircleShape
                    )
                    .border(1.dp, if (zoomEnabled) Color(0xFF334155) else Color(0xFF1E293B), CircleShape)
                    .padding(horizontal = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (ctrl.layout != ControllerButtonLayout.NONE) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = zoomEnabled) {
                                val next = (currentColumns + 1).coerceIn(minCols, maxCols)
                                if (next != currentColumns) onSetColumns(next)
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ctrl.badgeFor(ControllerAction.ZOOM_MORE_COLS),
                            color = when {
                                !zoomEnabled -> EasyTextSecondary.copy(alpha = 0.28f)
                                currentColumns < maxCols -> EasyAccent
                                else -> EasyTextSecondary.copy(alpha = 0.5f)
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(trackWidth)
                        .height(22.dp)
                        .pointerInput(zoomEnabled, minCols, maxCols, currentColumns) {
                            if (!zoomEnabled) return@pointerInput
                            fun updateFromX(xPx: Float) {
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val frac = (xPx / w).coerceIn(0f, 1f)
                                val target = (maxCols - kotlin.math.round(frac * range).toInt()).coerceIn(minCols, maxCols)
                                if (target != currentColumns) onSetColumns(target)
                            }
                            detectTapGestures { offset ->
                                updateFromX(offset.x)
                            }
                        }
                        .pointerInput(zoomEnabled, minCols, maxCols) {
                            if (!zoomEnabled) return@pointerInput
                            fun updateFromX(xPx: Float) {
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val frac = (xPx / w).coerceIn(0f, 1f)
                                val target = (maxCols - kotlin.math.round(frac * range).toInt()).coerceIn(minCols, maxCols)
                                onSetColumns(target)
                            }
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                updateFromX(change.position.x)
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (zoomEnabled) Color(0xFF334155) else Color(0xFF1E293B))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.08f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (zoomEnabled) EasyAccent.copy(alpha = 0.75f) else Color(0xFF334155))
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = maxThumbOffset * fraction)
                            .size(thumbSize)
                            .clip(CircleShape)
                            .background(if (zoomEnabled) EasyAccent else Color(0xFF334155))
                            .border(1.dp, if (zoomEnabled) Color(0xFFFFD8A8) else Color(0xFF475569), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$currentColumns",
                            color = if (zoomEnabled) Color(0xFF0A0D14) else Color(0xFF94A3B8).copy(alpha = 0.55f),
                            fontSize = 10.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            style = androidx.compose.ui.text.TextStyle(
                                platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false),
                                lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                                    alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                                    trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
                                )
                            )
                        )
                    }
                }

                if (ctrl.layout != ControllerButtonLayout.NONE) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable(enabled = zoomEnabled) {
                                val next = (currentColumns - 1).coerceIn(minCols, maxCols)
                                if (next != currentColumns) onSetColumns(next)
                            }
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ctrl.badgeFor(ControllerAction.ZOOM_FEWER_COLS),
                            color = when {
                                !zoomEnabled -> EasyTextSecondary.copy(alpha = 0.28f)
                                currentColumns > minCols -> EasyAccent
                                else -> EasyTextSecondary.copy(alpha = 0.5f)
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }

    val batteryBadge: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                Icons.Default.BatteryStd,
                contentDescription = "Batteria",
                tint = if (batteryPct <= 15) Color(0xFFFF6B6B) else EasyAccent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "$batteryPct%",
                color = EasyTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    val logoAndTitle: @Composable (Modifier) -> Unit = { colMod ->
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Indietro", tint = EasyTextPrimary)
            }
        } else if (appIcon != null) {
            Image(
                bitmap = appIcon,
                contentDescription = "Easy Launcher",
                filterQuality = FilterQuality.High,
                modifier = Modifier
                    .padding(start = 4.dp, end = 10.dp)
                    .size(30.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Icon(
                Icons.Default.SportsEsports,
                contentDescription = null,
                tint = EasyAccent,
                modifier = Modifier.padding(horizontal = 8.dp).size(26.dp)
            )
        }
        Column(modifier = colMod) {
            Text(
                text = title,
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (sectionRomCount != null) {
                val subTxt = if (searchQuery.isNotBlank()) {
                    "${s.gamesCount(sectionRomCount)} • Filtro: \"$searchQuery\""
                } else {
                    s.gamesCount(sectionRomCount)
                }
                Text(
                    text = subTxt,
                    color = if (searchQuery.isNotBlank()) EasyAccent else EasyTextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    Surface(color = EasyHeaderBg, tonalElevation = 4.dp) {
        if (isLandscape) {
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.material3.LocalMinimumInteractiveComponentSize provides androidx.compose.ui.unit.Dp.Unspecified
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 10.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logoAndTitle(Modifier.weight(1f))
                    if (screen is LauncherScreen.GameDetail) {
                        Text(
                            text = formatLegendText(s.legendDetail, ctrl),
                            color = EasyTextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                    if (showNewFavFolder && isLandscape) {
                        IconButton(onClick = onNewFavFolderClick, modifier = Modifier.size(32.dp)) {
                            Icon(
                                Icons.Default.CreateNewFolder,
                                contentDescription = "Nuova cartella preferiti",
                                tint = EasyAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                    viewModeToggle()
                    zoomControls()
                    filtersChip()
                    if (showRandom) {
                        Row(
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1A2232).copy(alpha = 0.92f))
                                .border(1.dp, EasyAccent.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onRandomClick)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            keyHintBadge(ctrl.badgeFor(ControllerAction.SEARCH_RANDOM))
                            Text("🎲", fontSize = 12.sp, softWrap = false)
                            Text(
                                text = s.randomGameBtn,
                                color = EasyTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (showSearch) {
                        Row(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onSearchClick)
                                .padding(horizontal = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            keyHintBadge(ctrl.badgeFor(ControllerAction.SEARCH_RANDOM))
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Cerca",
                                tint = EasyTextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .height(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSettingsClick)
                            .padding(horizontal = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        keyHintBadge(ctrl.badgeFor(ControllerAction.SETTINGS))
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Impostazioni",
                            tint = EasyAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = clockText,
                        color = EasyTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    batteryBadge()
                }
            }
        } else {
            val view = androidx.compose.ui.platform.LocalView.current
            val density = androidx.compose.ui.platform.LocalDensity.current
            val screenWidthPx = with(density) { LocalConfiguration.current.screenWidthDp.dp.toPx() }
            val hasTopRightCutout = remember(view, screenWidthPx) {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val cutout = view.rootWindowInsets?.displayCutout
                    cutout?.boundingRects?.any { rect ->
                        rect.top <= 120 && rect.right > (screenWidthPx * 0.62f)
                    } == true
                } else {
                    false
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    .then(
                        if (hasTopRightCutout) {
                            Modifier.windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
                        } else {
                            Modifier
                        }
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = clockText,
                        color = EasyTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    batteryBadge()
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = if (showZoom || showViewToggle) 4.dp else 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    logoAndTitle(Modifier.weight(1f))
                    if (showRandom) {
                        Row(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1A2232).copy(alpha = 0.92f))
                                .border(1.dp, EasyAccent.copy(alpha = 0.65f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onRandomClick)
                                .padding(horizontal = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            keyHintBadge(ctrl.badgeFor(ControllerAction.SEARCH_RANDOM))
                            Text("🎲", fontSize = 12.sp, softWrap = false)
                            Text(
                                text = s.randomGameBtn,
                                color = EasyTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    if (showSearch) {
                        Row(
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onSearchClick)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            keyHintBadge(ctrl.badgeFor(ControllerAction.SEARCH_RANDOM))
                            Icon(
                                Icons.Default.Search,
                                contentDescription = "Cerca",
                                tint = EasyTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSettingsClick)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        keyHintBadge(ctrl.badgeFor(ControllerAction.SETTINGS))
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Impostazioni",
                            tint = EasyAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                if (showZoom || showViewToggle || showFilters) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        viewModeToggle()
                        zoomControls()
                        filtersChip()
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    sortMode: PlatformSortMode,
    homeLauncherEnabled: Boolean,
    hiddenGamesCount: Int = 0,
    onDismiss: () -> Unit,
    onNewPlatform: () -> Unit,
    onRefreshPlatformFolders: () -> Unit,
    onOpenScrapeCovers: () -> Unit,
    onOpenPlatformSort: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenLanguage: () -> Unit,
    onToggleHomeLauncher: () -> Unit,
    onOpenAndroidSettings: () -> Unit,
    onOpenHiddenGames: () -> Unit = {},
    onOpenControllerSettings: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    @Composable
    fun settingsOptionCard(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        title: String,
        subtitle: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
        val isFocused by interactionSource.collectIsFocusedAsState()
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(EasySurfaceVariant)
                .then(
                    if (isFocused) Modifier.border(2.dp, EasyAccent, RoundedCornerShape(12.dp))
                    else Modifier
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
                .padding(if (isLandscape) 10.dp else 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = EasyAccent)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (isLandscape) 14.sp else 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    subtitle,
                    color = EasyTextSecondary,
                    fontSize = 11.sp,
                    maxLines = if (isLandscape) 1 else 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    if (isLandscape) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = EasySurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 700.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = EasyAccent)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            s.settings,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onDismiss) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsOptionCard(
                            icon = Icons.Default.CreateNewFolder,
                            title = s.newPlatformTitle,
                            subtitle = s.newPlatformSub,
                            onClick = onNewPlatform,
                            modifier = Modifier.weight(1f)
                        )
                        settingsOptionCard(
                            icon = Icons.Default.Refresh,
                            title = s.refreshFoldersTitle,
                            subtitle = s.refreshFoldersSub,
                            onClick = onRefreshPlatformFolders,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsOptionCard(
                            icon = Icons.Default.Image,
                            title = s.downloadCoversTitle,
                            subtitle = s.downloadCoversSub,
                            onClick = onOpenScrapeCovers,
                            modifier = Modifier.weight(1f)
                        )
                        settingsOptionCard(
                            icon = Icons.Default.SwapVert,
                            title = s.platformSortTitle,
                            subtitle = if (sortMode == PlatformSortMode.CUSTOM) s.sortCurrentCustom else s.sortCurrentAlpha,
                            onClick = onOpenPlatformSort,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsOptionCard(
                            icon = Icons.Default.Palette,
                            title = s.appearanceTitle,
                            subtitle = s.appearanceSub,
                            onClick = onOpenAppearance,
                            modifier = Modifier.weight(1f)
                        )
                        settingsOptionCard(
                            icon = Icons.Default.Language,
                            title = s.languageTitle,
                            subtitle = s.languageSub,
                            onClick = onOpenLanguage,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsOptionCard(
                            icon = Icons.Default.Home,
                            title = s.homeLauncherTitle,
                            subtitle = if (homeLauncherEnabled) s.homeLauncherEnabledSub else s.homeLauncherDisabledSub,
                            onClick = onToggleHomeLauncher,
                            modifier = Modifier.weight(1f)
                        )
                        settingsOptionCard(
                            icon = Icons.Default.Settings,
                            title = s.androidSettingsTitle,
                            subtitle = s.androidSettingsSub,
                            onClick = onOpenAndroidSettings,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        settingsOptionCard(
                            icon = Icons.Default.SportsEsports,
                            title = s.controllerSettingsTitle,
                            subtitle = s.controllerSettingsSub,
                            onClick = onOpenControllerSettings,
                            modifier = Modifier.weight(1f)
                        )
                        settingsOptionCard(
                            icon = Icons.Default.Refresh,
                            title = s.hiddenGamesTitle(hiddenGamesCount),
                            subtitle = if (hiddenGamesCount > 0) s.hiddenGamesSub else s.hiddenGamesEmpty,
                            onClick = onOpenHiddenGames,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = EasySurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null, tint = EasyAccent)
                    Text(s.settings, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    settingsOptionCard(
                        icon = Icons.Default.CreateNewFolder,
                        title = s.newPlatformTitle,
                        subtitle = s.newPlatformSub,
                        onClick = onNewPlatform,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Refresh,
                        title = s.refreshFoldersTitle,
                        subtitle = s.refreshFoldersSub,
                        onClick = onRefreshPlatformFolders,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Image,
                        title = s.downloadCoversTitle,
                        subtitle = s.downloadCoversSub,
                        onClick = onOpenScrapeCovers,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.SwapVert,
                        title = s.platformSortTitle,
                        subtitle = if (sortMode == PlatformSortMode.CUSTOM) s.sortCurrentCustom else s.sortCurrentAlpha,
                        onClick = onOpenPlatformSort,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Palette,
                        title = s.appearanceTitle,
                        subtitle = s.appearanceSub,
                        onClick = onOpenAppearance,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Language,
                        title = s.languageTitle,
                        subtitle = s.languageSub,
                        onClick = onOpenLanguage,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Home,
                        title = s.homeLauncherTitle,
                        subtitle = if (homeLauncherEnabled) s.homeLauncherEnabledSub else s.homeLauncherDisabledSub,
                        onClick = onToggleHomeLauncher,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Settings,
                        title = s.androidSettingsTitle,
                        subtitle = s.androidSettingsSub,
                        onClick = onOpenAndroidSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.SportsEsports,
                        title = s.controllerSettingsTitle,
                        subtitle = s.controllerSettingsSub,
                        onClick = onOpenControllerSettings,
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.Refresh,
                        title = s.hiddenGamesTitle(hiddenGamesCount),
                        subtitle = if (hiddenGamesCount > 0) s.hiddenGamesSub else s.hiddenGamesEmpty,
                        onClick = onOpenHiddenGames,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = onDismiss) {
                    Text(s.close, color = EasyTextSecondary)
                }
            }
        )
    }
}

private fun formatLegendText(raw: String, ctrl: ControllerSettings): String {
    fun legendBadge(action: ControllerAction): String = when (val b = ctrl.badgeFor(action)) {
        "PS_TOUCH" -> "Touchpad"
        "PS_OPT" -> "Options"
        else -> b
    }
    val confirm = legendBadge(ControllerAction.CONFIRM)
    val back = legendBadge(ControllerAction.BACK)
    val search = legendBadge(ControllerAction.SEARCH_RANDOM)
    val listGrid = legendBadge(ControllerAction.LIST_GRID)
    val filters = legendBadge(ControllerAction.FILTERS)
    val settings = legendBadge(ControllerAction.SETTINGS)
    val zMore = legendBadge(ControllerAction.ZOOM_MORE_COLS)
    val zFewer = legendBadge(ControllerAction.ZOOM_FEWER_COLS)
    return raw
        .replace("A:", "$confirm:")
        .replace("B:", "$back:")
        .replace("X:", "$search:")
        .replace("Y:", "$listGrid:")
        .replace("Select:", "$filters:")
        .replace("≡:", "$settings:")
        .replace("L1/R1:", "$zMore/$zFewer:")
}

@Composable
private fun ControllerSettingsDialog(
    initial: ControllerSettings,
    onDismiss: () -> Unit,
    onSave: (ControllerSettings) -> Unit
) {
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    var current by remember(initial) { mutableStateOf(initial) }
    var listeningAction by remember { mutableStateOf<ControllerAction?>(null) }

    fun actionLabel(action: ControllerAction): String = when (action) {
        ControllerAction.CONFIRM -> s.ctrlActionConfirm
        ControllerAction.BACK -> s.ctrlActionBack
        ControllerAction.SEARCH_RANDOM -> s.ctrlActionSearchRandom
        ControllerAction.LIST_GRID -> s.ctrlActionListGrid
        ControllerAction.FILTERS -> s.ctrlActionFilters
        ControllerAction.SETTINGS -> s.ctrlActionSettings
        ControllerAction.ZOOM_MORE_COLS -> s.ctrlActionZoomMore
        ControllerAction.ZOOM_FEWER_COLS -> s.ctrlActionZoomFewer
    }

    val directionalCodes = remember {
        setOf(
            android.view.KeyEvent.KEYCODE_DPAD_UP,
            android.view.KeyEvent.KEYCODE_DPAD_DOWN,
            android.view.KeyEvent.KEYCODE_DPAD_LEFT,
            android.view.KeyEvent.KEYCODE_DPAD_RIGHT,
            android.view.KeyEvent.KEYCODE_DPAD_CENTER
        )
    }

    Dialog(
        onDismissRequest = {
            if (listeningAction != null) listeningAction = null else onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EasySurface,
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.92f else 0.95f)
                .widthIn(max = 720.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.90f).dp)
                .onPreviewKeyEvent { ev ->
                    val target = listeningAction
                    if (target != null) {
                        if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent true
                        val code = ev.nativeKeyEvent.keyCode
                        if (code == android.view.KeyEvent.KEYCODE_BACK || code == android.view.KeyEvent.KEYCODE_ESCAPE) {
                            listeningAction = null
                            return@onPreviewKeyEvent true
                        }
                        if (code in directionalCodes) {
                            return@onPreviewKeyEvent true
                        }
                        val nextMap = current.keyBindings.toMutableMap()
                        nextMap[target.name] = code
                        val updated = current.copy(keyBindings = nextMap)
                        current = updated
                        onSave(updated)
                        listeningAction = null
                        return@onPreviewKeyEvent true
                    }
                    if (ev.type == KeyEventType.KeyDown && ev.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_B) {
                        onDismiss()
                        return@onPreviewKeyEvent true
                    }
                    false
                }
        ) {
            Column(
                modifier = Modifier.padding(if (isLandscape) 14.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.SportsEsports, contentDescription = null, tint = EasyAccent)
                    Text(
                        s.controllerSettingsTitle,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(s.controllerLayoutTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EasyBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        val updated = current.copy(layout = ControllerButtonLayout.XBOX)
                                        current = updated
                                        onSave(updated)
                                    }
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.RadioButton(
                                    selected = current.layout == ControllerButtonLayout.XBOX,
                                    onClick = {
                                        val updated = current.copy(layout = ControllerButtonLayout.XBOX)
                                        current = updated
                                        onSave(updated)
                                    },
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Xbox (A B X Y)",
                                    color = EasyTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (current.layout == ControllerButtonLayout.XBOX) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .alpha(if (current.layout == ControllerButtonLayout.XBOX) 1f else 0.45f)
                                    .clickable(enabled = current.layout == ControllerButtonLayout.XBOX) {
                                        val updated = current.copy(swapAB = !current.swapAB)
                                        current = updated
                                        onSave(updated)
                                    }
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = current.swapAB,
                                    enabled = current.layout == ControllerButtonLayout.XBOX,
                                    onCheckedChange = { chk ->
                                        val updated = current.copy(swapAB = chk)
                                        current = updated
                                        onSave(updated)
                                    },
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(s.controllerSwapAB, color = EasyTextPrimary, fontSize = 12.sp)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val updated = current.copy(layout = ControllerButtonLayout.PLAYSTATION)
                                    current = updated
                                    onSave(updated)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = current.layout == ControllerButtonLayout.PLAYSTATION,
                                onClick = {
                                    val updated = current.copy(layout = ControllerButtonLayout.PLAYSTATION)
                                    current = updated
                                    onSave(updated)
                                },
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "PlayStation (",
                                    color = EasyTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (current.layout == ControllerButtonLayout.PLAYSTATION) FontWeight.Bold else FontWeight.Normal
                                )
                                KeySymbolGlyph(label = "✕", color = EasyTextPrimary, glyphSize = 10.dp)
                                KeySymbolGlyph(label = "○", color = EasyTextPrimary, glyphSize = 10.dp)
                                KeySymbolGlyph(label = "□", color = EasyTextPrimary, glyphSize = 10.dp)
                                KeySymbolGlyph(label = "△", color = EasyTextPrimary, glyphSize = 10.dp)
                                Text(
                                    text = ")",
                                    color = EasyTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (current.layout == ControllerButtonLayout.PLAYSTATION) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    val updated = current.copy(layout = ControllerButtonLayout.NONE)
                                    current = updated
                                    onSave(updated)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = current.layout == ControllerButtonLayout.NONE,
                                onClick = {
                                    val updated = current.copy(layout = ControllerButtonLayout.NONE)
                                    current = updated
                                    onSave(updated)
                                },
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = s.controllerLayoutNone,
                                color = EasyTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (current.layout == ControllerButtonLayout.NONE) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                Text(s.controllerMappingTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = EasyBg.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = if (isLandscape) 150.dp else 210.dp),
                        contentPadding = PaddingValues(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(ControllerAction.entries.toList(), key = { it.name }) { action ->
                            val isListening = listeningAction == action
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isListening) EasyAccent.copy(alpha = 0.22f) else EasySurfaceVariant.copy(alpha = 0.7f))
                                    .then(
                                        if (isListening) Modifier.border(1.5.dp, EasyAccent, RoundedCornerShape(8.dp))
                                        else Modifier
                                    )
                                    .clickable {
                                        listeningAction = if (isListening) null else action
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isListening) s.controllerPressPrompt else actionLabel(action),
                                    color = if (isListening) EasyAccent else EasyTextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isListening) FontWeight.Bold else FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF0B101B))
                                        .border(1.dp, EasyAccent.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    KeySymbolGlyph(
                                        label = current.badgeFor(action),
                                        color = EasyAccent,
                                        glyphSize = 11.dp,
                                        fontSize = 11.5.sp,
                                        lineHeight = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = {
                            listeningAction = null
                            val reset = ControllerSettings(layout = current.layout, swapAB = false, keyBindings = emptyMap())
                            current = reset
                            onSave(reset)
                        }
                    ) {
                        Text(s.controllerResetDefaults, color = EasyTextSecondary, fontSize = 12.5.sp)
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = Color(0xFF0A0D14))
                    ) {
                        Text(s.close, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageDialog(
    currentLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    @Composable
    fun languageRow(lang: AppLanguage, modifier: Modifier = Modifier) {
        val selected = lang == currentLanguage
        Row(
            modifier = modifier
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) EasyAccent.copy(alpha = 0.18f) else EasySurfaceVariant)
                .border(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) EasyAccent else EasyTextSecondary.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable { onSelect(lang) }
                .padding(horizontal = 14.dp, vertical = if (isLandscape) 9.dp else 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                lang.nativeName,
                color = EasyTextPrimary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 15.sp
            )
            if (selected) {
                Text("✓", color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscape),
        modifier = if (isLandscape) Modifier.fillMaxWidth(0.86f).widthIn(max = 560.dp) else Modifier,
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Language, contentDescription = null, tint = EasyAccent)
                Text(s.chooseLanguageTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isLandscape) {
                    AppLanguage.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            languageRow(pair[0], Modifier.weight(1f))
                            if (pair.size > 1) {
                                languageRow(pair[1], Modifier.weight(1f))
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    AppLanguage.entries.forEach { lang ->
                        languageRow(lang, Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun AppearanceDialog(
    currentTheme: AppThemeMode,
    currentBgMode: BackgroundMode,
    currentBgPath: String,
    onSave: (AppThemeMode, BackgroundMode, String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var themeMode by remember { mutableStateOf(currentTheme) }
    var bgMode by remember { mutableStateOf(currentBgMode) }
    var bgPath by remember { mutableStateOf(currentBgPath) }
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val bgPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val dir = java.io.File(context.filesDir, "backgrounds").apply { mkdirs() }
                val outFile = java.io.File(dir, "custom_bg_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (outFile.exists() && outFile.length() > 0) {
                    bgPath = outFile.absolutePath
                    bgMode = BackgroundMode.CUSTOM
                }
            }
        }
    }

    @Composable
    fun optionPill(title: String, subtitle: String, selected: Boolean, onClick: () -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(if (selected) EasyAccent.copy(alpha = 0.22f) else EasySurfaceVariant)
                .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) EasyAccent else Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onClick)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(subtitle, color = EasyTextSecondary, fontSize = 11.sp)
            }
        }
    }

    val themeSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Tema", color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            optionPill(
                title = "Tema scuro",
                subtitle = "Sfondo scuro ottimizzato per schermi OLED/gamepad",
                selected = themeMode == AppThemeMode.DARK,
                onClick = { themeMode = AppThemeMode.DARK }
            )
            optionPill(
                title = "Tema chiaro",
                subtitle = "Interfaccia luminosa ad alto contrasto",
                selected = themeMode == AppThemeMode.LIGHT,
                onClick = { themeMode = AppThemeMode.LIGHT }
            )
        }
    }

    val bgSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sfondo", color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            optionPill(
                title = "Predefinito",
                subtitle = "Colore solido del tema scelto",
                selected = bgMode == BackgroundMode.DEFAULT,
                onClick = { bgMode = BackgroundMode.DEFAULT }
            )
            optionPill(
                title = "Dinamico (come desktop)",
                subtitle = "Sfondo sfocato basato su copertina / piattaforma",
                selected = bgMode == BackgroundMode.DYNAMIC,
                onClick = { bgMode = BackgroundMode.DYNAMIC }
            )
            optionPill(
                title = "Immagine a scelta",
                subtitle = if (bgPath.isNotBlank()) "Immagine personalizzata impostata" else "Tocca sotto per scegliere un'immagine",
                selected = bgMode == BackgroundMode.CUSTOM,
                onClick = {
                    if (bgPath.isBlank()) bgPicker.launch(arrayOf("image/*"))
                    else bgMode = BackgroundMode.CUSTOM
                }
            )
            OutlinedButton(
                onClick = { bgPicker.launch(arrayOf("image/*")) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Scegli immagine sfondo…", color = EasyTextPrimary, fontSize = 13.sp)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscape),
        modifier = if (isLandscape) Modifier.fillMaxWidth(0.92f).widthIn(max = 700.dp) else Modifier,
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Palette, contentDescription = null, tint = EasyAccent)
                Text(s.appearanceTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) { themeSection() }
                    Column(modifier = Modifier.weight(1f)) { bgSection() }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    themeSection()
                    bgSection()
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(themeMode, bgMode, bgPath) }) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun PlatformSortDialog(
    currentMode: PlatformSortMode,
    onSelect: (PlatformSortMode) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.SwapVert, contentDescription = null, tint = EasyAccent)
                Text(s.sortTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val options = listOf(
                    Triple(
                        PlatformSortMode.ALPHABETICAL,
                        s.sortAlpha,
                        s.sortAlphaDesc
                    ),
                    Triple(
                        PlatformSortMode.CUSTOM,
                        s.sortCustom,
                        s.sortCustomDesc
                    )
                )
                options.forEach { (mode, title, desc) ->
                    val selected = currentMode == mode
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) EasyAccent.copy(alpha = 0.22f) else EasySurfaceVariant)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) EasyAccent else Color.White.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelect(mode) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(desc, color = EasyTextSecondary, fontSize = 12.sp)
                    }
                }
            }
        }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Chiudi", color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun ScrapeCoversDialog(
    platforms: List<PlatformItem>,
    games: List<GameItem>,
    extraApiCount: Int,
    onDismiss: () -> Unit,
    onOpenApiKeys: () -> Unit,
    onStartScrape: (Set<Long>, Boolean, Boolean) -> Unit
) {
    val rootPlatforms = remember(platforms) { platforms.filter { it.parentId == null && !it.isAndroidAppsPlatform() } }
    val allIds = remember(rootPlatforms) { rootPlatforms.map { it.id }.toSet() }
    var selectedPlatformIds by remember(allIds) { mutableStateOf(allIds) }
    var onlyMissing by remember { mutableStateOf(true) }
    var clearBeforeScan by remember { mutableStateOf(false) }
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    fun familyGamesFor(pid: Long?): List<GameItem> {
        if (pid == null) return games
        val fam = CoverScraper.expandPlatformIds(platforms, setOf(pid))
        return games.filter { it.platformId in fam }
    }

    fun missingCountFor(pid: Long?): Int {
        return familyGamesFor(pid).count { it.coverPath.isBlank() || !java.io.File(it.coverPath).exists() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscape),
        modifier = if (isLandscape) Modifier.fillMaxWidth(0.92f).widthIn(max = 680.dp) else Modifier,
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent)
                Text(s.downloadCoversTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            val apiKeysBtn: @Composable () -> Unit = {
                OutlinedButton(
                    onClick = onOpenApiKeys,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.Key, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "${s.apiKeysButton} ($extraApiCount)",
                        color = EasyTextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            val selectionHeader: @Composable () -> Unit = {
                Text(
                    "${s.selectPlatformsToScrape} (${selectedPlatformIds.size}/${rootPlatforms.size})",
                    color = EasyTextSecondary,
                    fontSize = 12.sp
                )
            }

            val overwriteRow: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !clearBeforeScan) { onlyMissing = !onlyMissing }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = onlyMissing && !clearBeforeScan,
                            enabled = !clearBeforeScan,
                            onCheckedChange = { onlyMissing = it }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                s.onlyMissingMetadata,
                                color = if (!clearBeforeScan) EasyTextPrimary else EasyTextSecondary,
                                fontSize = 13.sp
                            )
                            Text(
                                s.onlyMissingMetadataNote,
                                color = EasyTextSecondary,
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val next = !clearBeforeScan
                                clearBeforeScan = next
                                if (next) onlyMissing = false
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = clearBeforeScan,
                            onCheckedChange = { next ->
                                clearBeforeScan = next
                                if (next) onlyMissing = false
                            }
                        )
                        Text(
                            s.clearMetadataBeforeScan,
                            color = EasyTextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            val platformList: @Composable () -> Unit = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isLandscape) 205.dp else 260.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item {
                        val allSelected = selectedPlatformIds.size == rootPlatforms.size && rootPlatforms.isNotEmpty()
                        val missingAll = missingCountFor(null)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (allSelected) EasyAccent.copy(alpha = 0.22f) else EasySurfaceVariant)
                                .clickable {
                                    selectedPlatformIds = if (allSelected) emptySet() else allIds
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Checkbox(
                                checked = allSelected,
                                onCheckedChange = { checked ->
                                    selectedPlatformIds = if (checked) allIds else emptySet()
                                }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Tutte le piattaforme",
                                    color = EasyTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    "${games.size} giochi • $missingAll senza copertina",
                                    color = EasyTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    items(rootPlatforms, key = { it.id }) { plat ->
                        val isSelected = plat.id in selectedPlatformIds
                        val total = familyGamesFor(plat.id).size
                        val missing = missingCountFor(plat.id)
                        val iconBmp = rememberAssetBitmap(plat.iconAsset)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) EasyAccent.copy(alpha = 0.22f) else EasySurfaceVariant)
                                .clickable {
                                    selectedPlatformIds = if (isSelected) {
                                        selectedPlatformIds - plat.id
                                    } else {
                                        selectedPlatformIds + plat.id
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { checked ->
                                    selectedPlatformIds = if (checked) {
                                        selectedPlatformIds + plat.id
                                    } else {
                                        selectedPlatformIds - plat.id
                                    }
                                }
                            )
                            if (iconBmp != null) {
                                Image(
                                    bitmap = iconBmp,
                                    contentDescription = plat.name,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else {
                                Text(
                                    plat.shortCode.ifEmpty { plat.name.take(3).uppercase() },
                                    color = EasyAccent,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    plat.name,
                                    color = EasyTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "$total giochi • $missing senza copertina",
                                    color = EasyTextSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(0.9f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        apiKeysBtn()
                        selectionHeader()
                        overwriteRow()
                    }
                    Column(modifier = Modifier.weight(1.1f)) {
                        platformList()
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    apiKeysBtn()
                    selectionHeader()
                    platformList()
                    overwriteRow()
                }
            }
        },
        confirmButton = {
            var showClearConfirm by remember { mutableStateOf(false) }
            if (showClearConfirm) {
                AlertDialog(
                    onDismissRequest = { showClearConfirm = false },
                    containerColor = EasySurface,
                    title = { Text(s.clearMetaConfirmTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
                    text = { Text(s.clearMetaConfirmMsg(selectedPlatformIds.size), color = EasyTextSecondary, fontSize = 14.sp) },
                    confirmButton = {
                        Button(
                            onClick = {
                                showClearConfirm = false
                                onStartScrape(selectedPlatformIds, true, true)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
                        ) {
                            Text(s.startDownload, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearConfirm = false }) {
                            Text(s.cancel, color = EasyTextSecondary)
                        }
                    }
                )
            }
            Button(
                onClick = {
                    if (clearBeforeScan) {
                        showClearConfirm = true
                    } else {
                        onStartScrape(selectedPlatformIds, !onlyMissing, false)
                    }
                },
                enabled = games.isNotEmpty() && selectedPlatformIds.isNotEmpty()
            ) {
                Text(s.startDownload)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun ApiKeysDialog(
    initial: ScrapingApiKeys,
    onDismiss: () -> Unit,
    onSave: (ScrapingApiKeys) -> Unit
) {
    var theGamesDbKey by remember { mutableStateOf(initial.theGamesDbKey) }
    var ssUser by remember { mutableStateOf(initial.screenScraperUser) }
    var ssPass by remember { mutableStateOf(initial.screenScraperPassword) }
    var igdbId by remember { mutableStateOf(initial.igdbClientId) }
    var igdbSecret by remember { mutableStateOf(initial.igdbClientSecret) }
    var steamGridKey by remember { mutableStateOf(initial.steamGridKey) }
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val context = LocalContext.current

    fun openUrl(url: String) {
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(url)))
        }
    }

    @Composable
    fun sourceLink(label: String, url: String) {
        Text(
            text = label,
            color = EasyAccent,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .clickable { openUrl(url) }
                .padding(bottom = 2.dp)
        )
    }

    val leftFields: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sourceLink("Iscriviti / API Key su thegamesdb.net →", "https://thegamesdb.net/")
            OutlinedTextField(
                value = theGamesDbKey,
                onValueChange = { theGamesDbKey = it },
                label = { Text("2. TheGamesDB API Key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sourceLink("Iscriviti su screenscraper.fr →", "https://www.screenscraper.fr/")
            Text(
                text = "Con account gratuito abilita il riconoscimento esatto tramite CRC32 + MD5 + dimensione file (con fallback per titolo).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = ssUser,
                onValueChange = { ssUser = it },
                label = { Text("3. ScreenScraper Username") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ssPass,
                onValueChange = { ssPass = it },
                label = { Text("3. ScreenScraper Password") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val rightFields: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sourceLink("Crea app IGDB su dev.twitch.tv →", "https://dev.twitch.tv/console/apps")
            OutlinedTextField(
                value = igdbId,
                onValueChange = { igdbId = it },
                label = { Text("4. IGDB Client ID") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = igdbSecret,
                onValueChange = { igdbSecret = it },
                label = { Text("4. IGDB Client Secret") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            sourceLink("Ottieni API Key su steamgriddb.com →", "https://www.steamgriddb.com/profile/preferences/api")
            OutlinedTextField(
                value = steamGridKey,
                onValueChange = { steamGridKey = it },
                label = { Text("5. SteamGridDB API Key") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = !isLandscape),
        modifier = if (isLandscape) Modifier.fillMaxWidth(0.92f).widthIn(max = 700.dp) else Modifier,
        containerColor = EasySurface,
        title = { Text("Chiavi API Scraping", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Le chiavi API sono opzionali e servono per scaricare le copertine dai database esterni quando Libretro non trova un gioco. Le fonti senza chiavi vengono saltate automaticamente nell'ordine di Beacon (1. Libretro → 2. TheGamesDB → 3. ScreenScraper → 4. IGDB → 5. SteamGridDB).",
                    color = EasyTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            leftFields()
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            rightFields()
                        }
                    }
                } else {
                    leftFields()
                    rightFields()
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        ScrapingApiKeys(
                            theGamesDbKey = theGamesDbKey,
                            screenScraperUser = ssUser,
                            screenScraperPassword = ssPass,
                            igdbClientId = igdbId,
                            igdbClientSecret = igdbSecret,
                            steamGridKey = steamGridKey
                        )
                    )
                }
            ) {
                Text("Salva")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla", color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun PlatformsGridScreen(
    lib: LauncherLibraryState,
    columns: Int,
    isReordering: Boolean,
    restoreFocusKey: String? = null,
    resumeFocusTick: Int = 0,
    onFocusedKeyChanged: (String) -> Unit = {},
    onFocusRestored: () -> Unit = {},
    onMovePlatformTo: (Long, Int) -> Unit,
    onStopReordering: () -> Unit,
    onOpenAllPlatforms: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenPlatform: (PlatformItem) -> Unit,
    onLongClickPlatform: (PlatformItem) -> Unit
) {
    val rootPlatforms = remember(lib.platforms, lib.platformSortMode) {
        val roots = lib.platforms.filter { it.parentId == null }
        when (lib.platformSortMode) {
            PlatformSortMode.ALPHABETICAL -> roots.sortedBy { it.name.lowercase() }
            PlatformSortMode.CUSTOM -> roots.sortedWith(compareBy<PlatformItem> { it.sortOrder }.thenBy { it.id })
        }
    }

    fun countGamesForPlatform(pid: Long): Int {
        val childIds = lib.platforms.filter { it.parentId == pid }.map { it.id }.toSet()
        val allIds = childIds + pid
        return lib.games.count { !it.isHidden && it.platformId in allIds }
    }

    val s = LocalAppStrings.current
    val gridState = rememberLazyGridState()
    val restoreRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var draggedId by remember { mutableStateOf<Long?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }

    LaunchedEffect(Unit) {
        val targetKey = restoreFocusKey
        if (targetKey != null) {
            val idx = when (targetKey) {
                "all" -> 0
                "fav" -> 1
                else -> {
                    val pid = targetKey.removePrefix("p_").toLongOrNull()
                    val pIdx = rootPlatforms.indexOfFirst { it.id == pid }
                    if (pIdx >= 0) 2 + pIdx else -1
                }
            }
            if (idx >= 0) {
                gridState.scrollToItem(idx)
                delay(40)
                runCatching { restoreRequester.requestFocus() }
            }
            onFocusRestored()
        } else {
            delay(160)
            runCatching { restoreRequester.requestFocus() }
            delay(300)
            runCatching { restoreRequester.requestFocus() }
        }
    }

    LaunchedEffect(resumeFocusTick) {
        if (resumeFocusTick > 0) {
            delay(90)
            runCatching { restoreRequester.requestFocus() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (isReordering) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EasyAccent.copy(alpha = 0.18f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = s.reorderHint,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Button(
                    onClick = {
                        draggedId = null
                        dragOffset = Offset.Zero
                        onStopReordering()
                    },
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Text(s.done, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 36.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(key = "fixed_all") {
                SectionTileCard(
                    title = s.allPlatforms,
                    subtitle = s.gamesCount(lib.games.count { !it.isHidden }),
                    badgeText = "ALL",
                    badgeColor = Color(0xFF3E67A8),
                    iconAsset = "all_platforms.png",
                    isStar = false,
                    focusRequester = if (restoreFocusKey == "all" || restoreFocusKey == null) restoreRequester else null,
                    onFocused = { onFocusedKeyChanged("all") },
                    onClick = onOpenAllPlatforms
                )
            }
            item(key = "fixed_fav") {
                val favCount = lib.games.count { !it.isHidden && it.isFavorite }
                SectionTileCard(
                    title = s.favorites,
                    subtitle = s.foldersAndGamesCount(lib.favoriteFolders.size, favCount),
                    badgeText = "★",
                    badgeColor = EasyAccent,
                    iconAsset = "",
                    isStar = true,
                    focusRequester = if (restoreFocusKey == "fav") restoreRequester else null,
                    onFocused = { onFocusedKeyChanged("fav") },
                    onClick = onOpenFavorites
                )
            }
            items(rootPlatforms, key = { it.id }) { plat ->
                val isDragged = draggedId == plat.id
                val dragMod = if (isReordering) {
                    Modifier
                        .zIndex(if (isDragged) 2f else 0f)
                        .graphicsLayer {
                            if (isDragged) {
                                translationX = dragOffset.x
                                translationY = dragOffset.y
                                scaleX = 1.04f
                                scaleY = 1.04f
                            }
                        }
                        .pointerInput(plat.id, isReordering) {
                            detectDragGestures(
                                onDragStart = {
                                    draggedId = plat.id
                                    dragOffset = Offset.Zero
                                },
                                onDragEnd = {
                                    draggedId = null
                                    dragOffset = Offset.Zero
                                },
                                onDragCancel = {
                                    draggedId = null
                                    dragOffset = Offset.Zero
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragOffset += dragAmount
                                    val visible = gridState.layoutInfo.visibleItemsInfo
                                    val curInfo = visible.firstOrNull { it.key == plat.id } ?: return@detectDragGestures
                                    val centerX = curInfo.offset.x + curInfo.size.width / 2f + dragOffset.x
                                    val centerY = curInfo.offset.y + curInfo.size.height / 2f + dragOffset.y
                                    val targetInfo = visible.firstOrNull { item ->
                                        item.key is Long &&
                                            item.key != plat.id &&
                                            centerX >= item.offset.x &&
                                            centerX <= item.offset.x + item.size.width &&
                                            centerY >= item.offset.y &&
                                            centerY <= item.offset.y + item.size.height
                                    }
                                    if (targetInfo != null) {
                                        val targetGridIdx = targetInfo.index - 2
                                        if (targetGridIdx >= 0) {
                                            dragOffset = Offset(
                                                dragOffset.x + (curInfo.offset.x - targetInfo.offset.x),
                                                dragOffset.y + (curInfo.offset.y - targetInfo.offset.y)
                                            )
                                            onMovePlatformTo(plat.id, targetGridIdx)
                                        }
                                    }
                                }
                            )
                        }
                } else Modifier

                Box(modifier = dragMod) {
                    SectionTileCard(
                        title = plat.name,
                        subtitle = s.gamesCount(countGamesForPlatform(plat.id)),
                        badgeText = plat.shortCode.ifEmpty { plat.name.take(3).uppercase() },
                        badgeColor = Color(plat.badgeColorHex),
                        iconAsset = plat.iconAsset,
                        isStar = false,
                        highlightBorder = isReordering,
                        focusRequester = if (restoreFocusKey == "p_${plat.id}") restoreRequester else null,
                        onFocused = { onFocusedKeyChanged("p_${plat.id}") },
                        onClick = { onOpenPlatform(plat) },
                        onLongClick = { onLongClickPlatform(plat) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SectionTileCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    iconAsset: String,
    isStar: Boolean,
    highlightBorder: Boolean = false,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val iconBitmap = rememberAssetBitmap(iconAsset)
    val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (focusRequester != null) {
                    Modifier.focusRequester(focusRequester)
                } else Modifier
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) EasySurfaceVariant else EasySurface
        ),
        border = if (isFocused || highlightBorder) {
            BorderStroke(2.5.dp, EasyAccent)
        } else {
            BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (iconBitmap != null) Color.Transparent else badgeColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isStar -> Icon(Icons.Default.Star, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(34.dp))
                    iconBitmap != null -> Image(
                        bitmap = iconBitmap,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.size(60.dp)
                    )
                    else -> Text(
                        text = badgeText,
                        color = badgeColor,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = EasyTextSecondary,
                fontSize = 12.sp,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionGridScreen(
    section: LauncherScreen.Section,
    lib: LauncherLibraryState,
    columns: Int,
    isListView: Boolean = false,
    gameSortMode: String = "title",
    filterGenres: Set<String> = emptySet(),
    searchQuery: String,
    includeSubfolders: Boolean,
    initialScroll: Pair<Int, Int> = 0 to 0,
    onSaveScroll: (Int, Int) -> Unit = { _, _ -> },
    restoreGameId: Long? = null,
    restoreFocusItemKey: String? = null,
    resumeFocusTick: Int = 0,
    onFocusedGameChanged: (Long) -> Unit = {},
    onFocusedItemKeyChanged: (String) -> Unit = {},
    onGameFocusRestored: () -> Unit = {},
    onOpenSubplatform: (PlatformItem) -> Unit,
    onOpenFavFolder: (FavoriteFolderItem) -> Unit,
    onOpenGame: (GameItem) -> Unit,
    onLongClickGame: (GameItem) -> Unit,
    onCreateFavFolder: () -> Unit,
    onLongClickFavFolder: (FavoriteFolderItem) -> Unit,
    onSelectAndroidApps: () -> Unit = {},
    onClearSearch: () -> Unit
) {
    val q = searchQuery.trim()
    val showFavFolders = section.isFavorites && section.favFolderId == null && q.isEmpty()
    val currentSectionPlatform = remember(section.platformId, lib.platforms) {
        section.platformId?.let { pid -> lib.platforms.firstOrNull { it.id == pid } }
    }
    val isAndroidAppsSection = currentSectionPlatform?.isAndroidAppsPlatform() == true && q.isEmpty()
    val subPlatforms = remember(section, lib.platforms, q) {
        if (!section.isFavorites && section.platformId != null && q.isEmpty()) {
            lib.platforms.filter { it.parentId == section.platformId }
        } else emptyList()
    }
    val games = remember(section, lib, q, includeSubfolders, gameSortMode, filterGenres) {
        val base = when {
            section.isFavorites && section.favFolderId != null -> {
                lib.games.filter { !it.isHidden && section.favFolderId in it.favoriteFolderIds }
            }
            section.isFavorites -> {
                if (q.isEmpty() && lib.favoriteFolders.isNotEmpty()) emptyList()
                else lib.games.filter { !it.isHidden && it.isFavorite }
            }
            section.platformId == null -> lib.games.filter { !it.isHidden }
            else -> {
                val allowedIds = if (q.isNotEmpty() && includeSubfolders) {
                    val children = lib.platforms.filter { it.parentId == section.platformId }.map { it.id }.toSet()
                    children + section.platformId
                } else {
                    setOf(section.platformId)
                }
                lib.games.filter { !it.isHidden && it.platformId in allowedIds }
            }
        }
        val searchFiltered = if (q.isEmpty()) base else base.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.genre.contains(q, ignoreCase = true) ||
                it.developer.contains(q, ignoreCase = true)
        }
        val genreFiltered = if (filterGenres.isEmpty()) searchFiltered else searchFiltered.filter { g ->
            val gameGenres = g.genre.split(',', ';', '/').map { it.trim() }.filter { it.isNotEmpty() }
            gameGenres.any { gg -> filterGenres.any { sel -> gg.equals(sel, ignoreCase = true) } }
        }
        when (gameSortMode) {
            "year" -> genreFiltered.sortedWith(
                compareByDescending<GameItem> { it.releaseYear.trim().toIntOrNull() ?: 0 }
                    .thenBy { it.title.lowercase() }
            )
            "developer" -> genreFiltered.sortedWith(
                compareBy<GameItem> { it.developer.ifBlank { "zzz" }.lowercase() }
                    .thenBy { it.title.lowercase() }
            )
            "played" -> genreFiltered.sortedWith(
                compareByDescending<GameItem> { it.playTimeSeconds }
                    .thenByDescending { it.playCount }
                    .thenBy { it.title.lowercase() }
            )
            "added" -> genreFiltered.sortedByDescending { it.id }
            else -> genreFiltered.sortedBy { it.title.lowercase() }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (q.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(EasySurfaceVariant)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Risultati per \"$q\" (${games.size})", color = EasyTextPrimary, fontSize = 13.sp)
                TextButton(onClick = onClearSearch) {
                    Text("Azzera filtro", color = EasyAccent)
                }
            }
        }

        val s = LocalAppStrings.current
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        if (isAndroidAppsSection) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onSelectAndroidApps,
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.Menu, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Seleziona app Android", color = EasyTextPrimary, fontSize = 13.sp)
                }
            }
        }
        if (showFavFolders && !isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onCreateFavFolder,
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f))
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Nuova cartella preferiti", color = EasyTextPrimary, fontSize = 13.sp)
                }
            }
        }

        if (showFavFolders && lib.favoriteFolders.isEmpty() && games.isEmpty()) {
            EmptyStateBox(s.noFavoritesYet)
            return
        }
        if (!showFavFolders && subPlatforms.isEmpty() && games.isEmpty()) {
            EmptyStateBox(s.noGamesFound)
            return
        }

        val gridState = remember(section.platformId, section.isFavorites, section.favFolderId) {
            androidx.compose.foundation.lazy.grid.LazyGridState(
                firstVisibleItemIndex = initialScroll.first,
                firstVisibleItemScrollOffset = initialScroll.second
            )
        }
        val listState = remember(section.platformId, section.isFavorites, section.favFolderId) {
            androidx.compose.foundation.lazy.grid.LazyGridState(
                firstVisibleItemIndex = initialScroll.first,
                firstVisibleItemScrollOffset = initialScroll.second
            )
        }
        val restoreGameRequester = remember { androidx.compose.ui.focus.FocusRequester() }
        val defaultSectionFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
        var prevIsListView by remember(section.platformId, section.isFavorites, section.favFolderId) { mutableStateOf(isListView) }

        val firstItemKey = remember(showFavFolders, lib.favoriteFolders, subPlatforms, games) {
            when {
                showFavFolders && lib.favoriteFolders.isNotEmpty() -> "ff_${lib.favoriteFolders.first().id}"
                subPlatforms.isNotEmpty() -> "sp_${subPlatforms.first().id}"
                games.isNotEmpty() -> "g_${games.first().id}"
                else -> null
            }
        }
        fun itemFocusReq(itemKey: String): androidx.compose.ui.focus.FocusRequester? = when {
            restoreFocusItemKey == itemKey -> restoreGameRequester
            restoreFocusItemKey == null && itemKey == firstItemKey -> defaultSectionFocusRequester
            else -> null
        }

        LaunchedEffect(Unit) {
            val targetId = restoreGameId
            if (targetId != null) {
                val gIdx = games.indexOfFirst { it.id == targetId }
                if (gIdx >= 0) {
                    val prefixCount = (if (showFavFolders) lib.favoriteFolders.size else 0) + subPlatforms.size
                    val targetIdx = prefixCount + gIdx
                    if (isListView) {
                        val isVisible = listState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
                        if (!isVisible) listState.scrollToItem(targetIdx)
                    } else {
                        val isVisible = gridState.layoutInfo.visibleItemsInfo.any { it.index == targetIdx }
                        if (!isVisible) gridState.scrollToItem(targetIdx)
                    }
                    delay(40)
                    runCatching { restoreGameRequester.requestFocus() }
                }
            } else if (restoreFocusItemKey != null) {
                delay(80)
                runCatching { restoreGameRequester.requestFocus() }
            } else {
                delay(120)
                runCatching { defaultSectionFocusRequester.requestFocus() }
            }
        }

        LaunchedEffect(resumeFocusTick) {
            if (resumeFocusTick > 0) {
                delay(90)
                val target = if (restoreFocusItemKey != null || restoreGameId != null) restoreGameRequester else defaultSectionFocusRequester
                runCatching { target.requestFocus() }
            }
        }

        LaunchedEffect(isListView) {
            if (prevIsListView != isListView) {
                if (isListView) {
                    val idx = gridState.firstVisibleItemIndex.coerceAtLeast(0)
                    listState.scrollToItem(idx)
                    onSaveScroll(idx, 0)
                } else {
                    val idx = listState.firstVisibleItemIndex.coerceAtLeast(0)
                    gridState.scrollToItem(idx)
                    onSaveScroll(idx, 0)
                }
                prevIsListView = isListView
            }
        }

        LaunchedEffect(isListView, gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset, listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
            if (isListView) {
                onSaveScroll(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
            } else {
                onSaveScroll(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset)
            }
        }

        val galleryScope = rememberCoroutineScope()
        val showScrollTop by remember(isListView, gridState, listState) {
            androidx.compose.runtime.derivedStateOf {
                if (isListView) {
                    listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 200
                } else {
                    gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 200
                }
            }
        }

        Box(modifier = Modifier.fillMaxSize()) {
            if (isListView) {
                LazyVerticalGrid(
                    state = listState,
                    columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 8.dp, bottom = 48.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (showFavFolders) {
                        items(lib.favoriteFolders, key = { "ff_l_${it.id}" }) { folder ->
                            val cnt = lib.games.count { folder.id in it.favoriteFolderIds }
                            FolderListRow(
                                name = folder.name,
                                count = cnt,
                                accent = Color(folder.colorHex),
                                iconAsset = folder.iconAsset,
                                focusRequester = itemFocusReq("ff_${folder.id}"),
                                onFocused = { onFocusedItemKeyChanged("ff_${folder.id}") },
                                onClick = { onOpenFavFolder(folder) },
                                onLongClick = { onLongClickFavFolder(folder) }
                            )
                        }
                    }
                    items(subPlatforms, key = { "sp_l_${it.id}" }) { sp ->
                        val cnt = remember(lib.platforms, lib.games, sp.id) {
                            val ids = mutableSetOf(sp.id)
                            var added = true
                            while (added) {
                                added = false
                                for (p in lib.platforms) {
                                    if (p.parentId != null && p.parentId in ids && p.id !in ids) {
                                        ids += p.id
                                        added = true
                                    }
                                }
                            }
                            lib.games.count { it.platformId in ids }
                        }
                        SectionListRow(
                            title = sp.name,
                            subtitle = s.gamesCount(cnt),
                            badgeText = sp.shortCode.ifEmpty { sp.name.take(3).uppercase() },
                            badgeColor = Color(sp.badgeColorHex),
                            iconAsset = sp.iconAsset,
                            focusRequester = itemFocusReq("sp_${sp.id}"),
                            onFocused = { onFocusedItemKeyChanged("sp_${sp.id}") },
                            onClick = { onOpenSubplatform(sp) }
                        )
                    }
                    items(games, key = { "g_l_${it.id}" }) { game ->
                        val directPlat = lib.platforms.firstOrNull { it.id == game.platformId }
                        val platName = directPlat?.shortCode ?: ""
                        GameListRow(
                            game = game,
                            platBadge = platName,
                            focusRequester = itemFocusReq("g_${game.id}"),
                            onFocused = {
                                onFocusedGameChanged(game.id)
                                onFocusedItemKeyChanged("g_${game.id}")
                            },
                            onClick = { onOpenGame(game) },
                            onLongClick = { onLongClickGame(game) }
                        )
                    }
                }
            } else {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 12.dp, bottom = 36.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
            if (showFavFolders) {
                items(lib.favoriteFolders, key = { "ff_${it.id}" }) { folder ->
                    val cnt = lib.games.count { folder.id in it.favoriteFolderIds }
                    FolderTileCard(
                        name = folder.name,
                        count = cnt,
                        accent = Color(folder.colorHex),
                        iconAsset = folder.iconAsset,
                        focusRequester = itemFocusReq("ff_${folder.id}"),
                        onFocused = { onFocusedItemKeyChanged("ff_${folder.id}") },
                        onClick = { onOpenFavFolder(folder) },
                        onLongClick = { onLongClickFavFolder(folder) }
                    )
                }
            }
            items(subPlatforms, key = { "sp_${it.id}" }) { sp ->
                val cnt = remember(lib.platforms, lib.games, sp.id) {
                    val ids = mutableSetOf(sp.id)
                    var added = true
                    while (added) {
                        added = false
                        for (p in lib.platforms) {
                            if (p.parentId != null && p.parentId in ids && p.id !in ids) {
                                ids += p.id
                                added = true
                            }
                        }
                    }
                    lib.games.count { it.platformId in ids }
                }
                SectionTileCard(
                    title = sp.name,
                    subtitle = LocalAppStrings.current.gamesCount(cnt),
                    badgeText = sp.shortCode.ifEmpty { sp.name.take(3).uppercase() },
                    badgeColor = Color(sp.badgeColorHex),
                    iconAsset = sp.iconAsset,
                    isStar = false,
                    focusRequester = itemFocusReq("sp_${sp.id}"),
                    onFocused = { onFocusedItemKeyChanged("sp_${sp.id}") },
                    onClick = { onOpenSubplatform(sp) }
                )
            }
            items(games, key = { "g_${it.id}" }) { game ->
                val directPlat = lib.platforms.firstOrNull { it.id == game.platformId }
                val rootPlat = resolveRootPlatform(lib.platforms, game.platformId)
                val platName = directPlat?.shortCode ?: ""
                GameCoverCard(
                    game = game,
                    platBadge = platName,
                    coverAspectRatio = platformCoverAspectRatio(rootPlat ?: directPlat),
                    focusRequester = itemFocusReq("g_${game.id}"),
                    onFocused = {
                        onFocusedGameChanged(game.id)
                        onFocusedItemKeyChanged("g_${game.id}")
                    },
                    onClick = { onOpenGame(game) },
                    onLongClick = { onLongClickGame(game) }
                )
            }
        }
            }
            val layoutInfo = if (isListView) listState.layoutInfo else gridState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val visibleCount = layoutInfo.visibleItemsInfo.size
            if (totalItems > visibleCount && visibleCount > 0) {
                val maxFirst = (totalItems - visibleCount).coerceAtLeast(1)
                val scrollFraction = (gridState.firstVisibleItemIndex.toFloat() / maxFirst.toFloat()).coerceIn(0f, 1f)
                val thumbFraction = (visibleCount.toFloat() / totalItems.toFloat()).coerceIn(0.06f, 0.40f)
                BoxWithConstraints(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(end = 2.dp, top = 10.dp, bottom = 10.dp)
                        .width(4.dp)
                ) {
                    val thumbHeight = maxHeight * thumbFraction
                    val topOffset = (maxHeight - thumbHeight) * scrollFraction
                    Box(
                        modifier = Modifier
                            .offset(y = topOffset)
                            .width(4.dp)
                            .height(thumbHeight)
                            .clip(RoundedCornerShape(2.dp))
                            .background(EasyAccent.copy(alpha = if (gridState.isScrollInProgress) 0.92f else 0.55f))
                    )
                }
            }
            if (showScrollTop) {
                Surface(
                    onClick = {
                        galleryScope.launch {
                            if (isListView) listState.animateScrollToItem(0)
                            else gridState.animateScrollToItem(0)
                        }
                    },
                    shape = CircleShape,
                    color = EasySurface.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 56.dp)
                        .size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(
                            Icons.Default.KeyboardArrowUp,
                            contentDescription = "Torna su",
                            tint = EasyAccent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FolderTileCard(
    name: String,
    count: Int,
    accent: Color,
    iconAsset: String = "",
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val customBitmap = rememberAssetBitmap(iconAsset)
    val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) EasySurfaceVariant else EasySurface
        ),
        border = if (isFocused) {
            BorderStroke(2.5.dp, EasyAccent)
        } else {
            BorderStroke(1.dp, accent.copy(alpha = 0.45f))
        }
    ) {
        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompact = maxWidth < 110.dp
            val pad = if (isCompact) 6.dp else 10.dp
            val iconSize = if (isCompact) (maxWidth * 0.40f).coerceIn(26.dp, 42.dp) else 52.dp
            val titleFontSize = if (isCompact) 11.sp else 14.sp
            val titleLineHeight = if (isCompact) 13.sp else 17.sp
            val countFontSize = if (isCompact) 10.sp else 12.sp
            val gapAfterIcon = if (isCompact) 4.dp else 10.dp
            val minTileHeight = maxWidth * (if (isLandscape) 0.95f else 1.18f)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minTileHeight)
                    .padding(horizontal = pad, vertical = pad),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (customBitmap != null) {
                    Image(
                        bitmap = customBitmap,
                        contentDescription = name,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier
                            .size(iconSize)
                            .clip(RoundedCornerShape(if (isCompact) 8.dp else 10.dp))
                    )
                } else {
                    Icon(
                        Icons.Default.Folder,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(iconSize)
                    )
                }
                Spacer(Modifier.height(gapAfterIcon))
                Text(
                    text = name,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleFontSize,
                    lineHeight = titleLineHeight,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(if (isCompact) 2.dp else 4.dp))
                Text(
                    s.gamesCount(count),
                    color = EasyTextSecondary,
                    fontSize = countFontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FolderListRow(
    name: String,
    count: Int,
    accent: Color,
    iconAsset: String = "",
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null
) {
    val customBitmap = rememberAssetBitmap(iconAsset)
    val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (isFocused) EasySurfaceVariant else EasySurface),
        border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) EasyAccent else accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (customBitmap != null) {
                Image(
                    bitmap = customBitmap,
                    contentDescription = name,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp))
                )
            } else {
                Icon(Icons.Default.Folder, contentDescription = null, tint = accent, modifier = Modifier.size(36.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = s.gamesCount(count),
                    color = EasyTextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SectionListRow(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    iconAsset: String,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit
) {
    val iconBitmap = rememberAssetBitmap(iconAsset)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (isFocused) EasySurfaceVariant else EasySurface),
        border = BorderStroke(if (isFocused) 2.dp else 1.dp, if (isFocused) EasyAccent else Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (iconBitmap != null) Color.Transparent else badgeColor.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                if (iconBitmap != null) {
                    Image(
                        bitmap = iconBitmap,
                        contentDescription = title,
                        contentScale = ContentScale.Fit,
                        filterQuality = FilterQuality.High,
                        modifier = Modifier.size(34.dp)
                    )
                } else {
                    Text(badgeText, color = badgeColor, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    color = EasyTextSecondary,
                    fontSize = 11.5.sp,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun GameListRow(
    game: GameItem,
    platBadge: String,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val coverBitmap = rememberFileBitmap(game.coverPath)
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    val metaLine = remember(platBadge, game.genre, game.releaseYear) {
        listOf(platBadge, game.genre, game.releaseYear)
            .filter { it.isNotBlank() }
            .joinToString(" • ")
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = if (isFocused) EasySurfaceVariant else EasySurface),
        border = BorderStroke(
            width = if (isFocused) 2.dp else 1.dp,
            color = if (isFocused) EasyAccent else Color.White.copy(alpha = 0.08f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(48.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF0E1420)),
                contentAlignment = Alignment.Center
            ) {
                if (coverBitmap != null) {
                    Image(
                        bitmap = coverBitmap,
                        contentDescription = game.title,
                        contentScale = ContentScale.Crop,
                        filterQuality = FilterQuality.Medium,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = platBadge.ifBlank { "ROM" },
                        color = EasyAccent.copy(alpha = 0.75f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = game.title,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (metaLine.isNotBlank()) {
                    Text(
                        text = metaLine,
                        color = EasyTextSecondary,
                        fontSize = 11.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (game.playTimeSeconds > 0L) {
                Text(
                    text = formatPlayTime(game.playTimeSeconds),
                    color = EasyTextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }
            if (game.isFavorite) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = EasyAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private val bitmapMemCache = android.util.LruCache<String, ImageBitmap>(180)
@Volatile
private var cachedInstalledApps: List<InstalledAppInfo>? = null

@Composable
private fun rememberFileBitmap(path: String): ImageBitmap? {
    val cacheKey = if (path.isBlank()) "" else "file:$path"
    return produceState<ImageBitmap?>(
        initialValue = if (cacheKey.isEmpty()) null else bitmapMemCache.get(cacheKey),
        key1 = cacheKey
    ) {
        if (cacheKey.isEmpty()) {
            value = null
            return@produceState
        }
        bitmapMemCache.get(cacheKey)?.let {
            value = it
            return@produceState
        }
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                val file = java.io.File(path)
                if (file.exists()) BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap() else null
            }.getOrNull()
        }
        if (decoded != null) bitmapMemCache.put(cacheKey, decoded)
        value = decoded
    }.value
}

private fun resolveRootPlatform(platforms: List<PlatformItem>, platformId: Long): PlatformItem? {
    var current = platforms.firstOrNull { it.id == platformId } ?: return null
    val visited = mutableSetOf(current.id)
    while (current.parentId != null) {
        val parent = platforms.firstOrNull { it.id == current.parentId } ?: break
        if (!visited.add(parent.id)) break
        current = parent
    }
    return current
}

private fun platformCoverAspectRatio(platform: PlatformItem?): Float {
    if (platform == null) return 0.85f
    val key = "${platform.name} ${platform.shortCode}".lowercase()
    val code = platform.shortCode.lowercase()
    return when {
        // Boxart quadrati 1:1 (come Beacon AspectRatio.One)
        platform.isAndroidAppsPlatform() ||
        "game boy" in key || code == "gb" ||
            "gbc" in key || "gba" in key ||
            "ps1" in key || "psx" in key || "playstation 1" in key ||
            "dreamcast" in key || "saturn" in key || "sega cd" in key ||
            "pc engine" in key || "turbografx" in key || "neo geo" in key -> 1.0f
        // Boxart orizzontali (SNES / N64)
        "snes" in key || "super nintendo" in key || "super famicom" in key ||
            "n64" in key || "nintendo 64" in key -> 1.36f
        // Boxart verticali stretti UMD (PSP)
        "psp" in key -> 0.62f
        // Boxart DVD / verticali standard
        "nes" in key || "famicom" in key ||
            "gamecube" in key || code == "gc" ||
            "wii" in key || "switch" in key ||
            "ps2" in key || "ps3" in key || "vita" in key ||
            "master system" in key || "mega drive" in key || "genesis" in key ||
            "32x" in key || "game gear" in key ||
            "xbox" in key -> 0.72f
        // DS / 3DS / default
        else -> 0.88f
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GameCoverCard(
    game: GameItem,
    platBadge: String,
    coverAspectRatio: Float = 0.85f,
    focusRequester: androidx.compose.ui.focus.FocusRequester? = null,
    onFocused: () -> Unit = {},
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val coverBitmap = rememberFileBitmap(game.coverPath)
    val s = LocalAppStrings.current
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    LaunchedEffect(isFocused) {
        if (isFocused) onFocused()
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
                onLongClick = onLongClick
            )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(coverAspectRatio),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isFocused) EasySurfaceVariant else EasySurface
            ),
            border = if (isFocused) {
                BorderStroke(2.5.dp, EasyAccent)
            } else {
                BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (coverBitmap == null) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(game.coverColorHex), Color(0xFF141822))
                                )
                            )
                        } else {
                            Modifier.background(Color.Transparent)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (coverBitmap != null) {
                    val imgRatio = coverBitmap.width.toFloat() / coverBitmap.height.toFloat().coerceAtLeast(1f)
                    val ratioDiff = kotlin.math.abs(imgRatio - coverAspectRatio)
                    if (ratioDiff <= 0.05f) {
                        Image(
                            bitmap = coverBitmap,
                            contentDescription = game.title,
                            contentScale = ContentScale.Crop,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Image(
                            bitmap = coverBitmap,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            filterQuality = FilterQuality.Low,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                                .blur(20.dp)
                                .alpha(0.65f)
                        )
                        Image(
                            bitmap = coverBitmap,
                            contentDescription = game.title,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                } else {
                    Text(
                        text = game.title,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 8.dp)
                    )
                }
                if (game.isFavorite) {
                    Icon(
                        Icons.Default.Star,
                        contentDescription = s.favorite,
                        tint = EasyAccent,
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(18.dp)
                    )
                }
            }
        }
        Text(
            text = game.title,
            color = EasyTextPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
        )
    }
}

private fun formatPlayTime(seconds: Long): String {
    if (seconds <= 0L) return "-"
    if (seconds < 60L) return "${seconds}s"
    if (seconds < 3600L) return "${seconds / 60L}m ${(seconds % 60L).toString().padStart(2, '0')}s"
    return "${seconds / 3600L}h ${((seconds % 3600L) / 60L).toString().padStart(2, '0')}m"
}

@Composable
private fun GameDetailScreen(
    game: GameItem,
    platform: PlatformItem?,
    language: AppLanguage = AppLanguage.EN,
    resumeFocusTick: Int = 0,
    onToggleFavorite: () -> Unit,
    onUpdateDescription: (String) -> Unit = {},
    onResetStats: () -> Unit = {},
    onLaunch: (String?) -> Unit
) {
    val s = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    var isTranslating by remember(game.id) { mutableStateOf(false) }
    var showResetConfirm by remember(game.id) { mutableStateOf(false) }
    var selectedDiscIdx by remember(game.id) { mutableStateOf(0) }
    val selectedDiscUri = game.extraDiscs.getOrNull(selectedDiscIdx)?.uri
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val detailCover = rememberFileBitmap(game.coverPath)
    val playBtnFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(game.id, resumeFocusTick) {
        delay(60)
        runCatching { playBtnFocusRequester.requestFocus() }
    }
    val detailRatio = platformCoverAspectRatio(platform)
    val cleanGenre = game.genre.takeIf { it.isNotBlank() && !it.startsWith("ROM", ignoreCase = true) }
    val cleanDesc = game.description
        .takeIf { it.isNotBlank() && !it.startsWith("File ROM rilevato", ignoreCase = true) }
        .orEmpty()

    val coverBox: @Composable (Modifier) -> Unit = { boxMod ->
        Box(
            modifier = boxMod
                .aspectRatio(detailRatio)
                .clip(RoundedCornerShape(12.dp))
                .then(
                    if (detailCover == null) {
                        Modifier.background(Brush.verticalGradient(listOf(Color(game.coverColorHex), Color(0xFF141822))))
                    } else {
                        Modifier.background(Color.Transparent)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (detailCover != null) {
                val imgRatio = (detailCover.width.toFloat() / detailCover.height.toFloat().coerceAtLeast(1f)).coerceIn(0.5f, 1.8f)
                Image(
                    bitmap = detailCover,
                    contentDescription = game.title,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .aspectRatio(imgRatio, matchHeightConstraintsFirst = imgRatio < detailRatio)
                        .clip(RoundedCornerShape(12.dp))
                )
            } else {
                Text(
                    text = platform?.shortCode ?: "ROM",
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp
                )
            }
        }
    }

    val titleHeader: @Composable (Modifier) -> Unit = { colMod ->
        Column(modifier = colMod, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = game.title,
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        }
    }

    val discSelector: @Composable () -> Unit = {
        if (game.extraDiscs.size > 1) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                game.extraDiscs.forEachIndexed { idx, disc ->
                    val selected = idx == selectedDiscIdx
                    OutlinedButton(
                        onClick = { selectedDiscIdx = idx },
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) EasyAccent.copy(alpha = 0.20f) else EasySurface,
                            contentColor = if (selected) EasyAccent else EasyTextPrimary
                        ),
                        border = BorderStroke(
                            if (selected) 1.5.dp else 1.dp,
                            if (selected) EasyAccent else Color.White.copy(alpha = 0.2f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text(disc.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
    }

    val actionButtons: @Composable () -> Unit = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { onLaunch(selectedDiscUri) },
                colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).height(46.dp).focusRequester(playBtnFocusRequester)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(s.launchGame, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            OutlinedButton(
                onClick = onToggleFavorite,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (game.isFavorite) EasyAccent else Color.White.copy(alpha = 0.2f)),
                modifier = Modifier.height(46.dp)
            ) {
                Icon(
                    if (game.isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                    contentDescription = s.favorite,
                    tint = if (game.isFavorite) EasyAccent else EasyTextPrimary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    if (game.isFavorite) s.favorite else s.add,
                    color = EasyTextPrimary,
                    maxLines = 1
                )
            }
        }
    }

    val detailsCard: @Composable () -> Unit = {
        Card(
            colors = CardDefaults.cardColors(containerColor = EasySurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.details, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                @Composable
                fun detailRow(label: String, value: String) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = EasyTextSecondary, fontSize = 13.sp)
                        Text(
                            value.ifBlank { "-" },
                            color = EasyTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 12.dp)
                        )
                    }
                }
                detailRow(s.platformLabel, platform?.name ?: "-")
                detailRow(s.genreLabel, cleanGenre ?: "-")
                detailRow(s.yearLabel, game.releaseYear.ifBlank { "-" })
                detailRow(s.developerLabel, game.developer.ifBlank { "-" })
                detailRow(s.playsLabel, if (game.playCount > 0) "${game.playCount}" else "-")
                detailRow(s.playTimeLabel, formatPlayTime(game.playTimeSeconds))
                val hasStats = game.playCount > 0 || game.playTimeSeconds > 0L
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        enabled = hasStats,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (hasStats) EasyAccent.copy(alpha = 0.65f) else EasyTextSecondary.copy(alpha = 0.2f)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text(
                            s.resetStatsBtn,
                            color = if (hasStats) EasyAccent else EasyTextSecondary.copy(alpha = 0.45f),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = EasySurface,
            title = { Text(s.resetStatsTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(s.resetStatsMsg(game.title), color = EasyTextSecondary, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetStats()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
                ) {
                    Text(s.resetStatsBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    val descriptionCard: @Composable () -> Unit = {
        Card(
            colors = CardDefaults.cardColors(containerColor = EasySurface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.descriptionPlot, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    if (cleanDesc.isNotBlank()) {
                        val alreadyInTargetLang = remember(cleanDesc, language) {
                            CoverScraper.isTextInLanguage(cleanDesc, language.code)
                        }
                        val canTranslate = !isTranslating && !alreadyInTargetLang
                        OutlinedButton(
                            enabled = canTranslate,
                            onClick = {
                                isTranslating = true
                                scope.launch(Dispatchers.IO) {
                                    val res = CoverScraper.translateWithGoogle(cleanDesc, language.code)
                                    withContext(Dispatchers.Main) {
                                        isTranslating = false
                                        if (res != null) {
                                            val (translated, detectedLang) = res
                                            if (detectedLang != language.code && translated.isNotBlank()) {
                                                onUpdateDescription(translated)
                                            } else if (translated.isNotBlank() && translated != cleanDesc) {
                                                onUpdateDescription(translated)
                                            }
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (canTranslate) EasyAccent.copy(alpha = 0.6f) else EasyTextSecondary.copy(alpha = 0.25f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = if (canTranslate) EasyAccent else EasyTextSecondary.copy(alpha = 0.38f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (isTranslating) s.translating else s.translateButton,
                                color = if (canTranslate) EasyTextPrimary else EasyTextSecondary.copy(alpha = 0.38f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
                Text(
                    text = cleanDesc.ifBlank { s.noDescription },
                    color = EasyTextSecondary,
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = if (isLandscape) 12.dp else 16.dp,
                end = if (isLandscape) 12.dp else 16.dp,
                top = if (isLandscape) 12.dp else 16.dp,
                bottom = if (isLandscape) 12.dp else 36.dp
            ),
        verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)
    ) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.width(152.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    coverBox(Modifier.fillMaxWidth())
                    Button(
                        onClick = { onLaunch(selectedDiscUri) },
                        colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth().height(38.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(s.launchGame, fontWeight = FontWeight.Bold, fontSize = 12.sp, maxLines = 1)
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        titleHeader(Modifier.weight(1f))
                        OutlinedButton(
                            onClick = onToggleFavorite,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (game.isFavorite) EasyAccent else Color.White.copy(alpha = 0.2f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                if (game.isFavorite) Icons.Default.Star else Icons.Outlined.StarOutline,
                                contentDescription = s.favorite,
                                tint = if (game.isFavorite) EasyAccent else EasyTextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                if (game.isFavorite) s.favorite else s.add,
                                color = EasyTextPrimary,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                    }
                    detailsCard()
                    discSelector()
                }
            }
            descriptionCard()
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                coverBox(Modifier.width(132.dp))
                titleHeader(Modifier.weight(1f))
            }
            discSelector()
            actionButtons()
            detailsCard()
            descriptionCard()
        }
    }
}

@Composable
private fun SearchGamesDialog(
    initialQuery: String,
    includeSubfolders: Boolean,
    hasSubfolders: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String, Boolean) -> Unit
) {
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    var query by remember { mutableStateOf(initialQuery) }
    var subChecked by remember { mutableStateOf(if (hasSubfolders) includeSubfolders else false) }
    var useSystemKeyboard by remember { mutableStateOf(false) }

    val neutralFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val firstKeyFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val searchBtnFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var focusOnButton by remember { mutableStateOf(false) }
    var hasKeySelection by remember { mutableStateOf(false) }

    LaunchedEffect(useSystemKeyboard) {
        if (!useSystemKeyboard) {
            hasKeySelection = false
            runCatching { neutralFocusRequester.requestFocus() }
        }
    }

    val keyRows = remember {
        listOf(
            listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
            listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P"),
            listOf("A", "S", "D", "F", "G", "H", "J", "K", "L", "⌫"),
            listOf("Z", "X", "C", "V", "B", "N", "M", "␣", "CLR")
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EasySurface,
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.92f else 0.96f)
                .widthIn(max = 680.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.92f).dp)
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_BUTTON_X -> {
                            if (query.isNotEmpty()) query = query.dropLast(1)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_Y,
                        android.view.KeyEvent.KEYCODE_BUTTON_START -> {
                            onConfirm(query, subChecked)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_UP,
                        android.view.KeyEvent.KEYCODE_DPAD_DOWN,
                        android.view.KeyEvent.KEYCODE_DPAD_LEFT,
                        android.view.KeyEvent.KEYCODE_DPAD_RIGHT -> {
                            if (!hasKeySelection && !useSystemKeyboard) {
                                hasKeySelection = true
                                focusOnButton = false
                                runCatching { firstKeyFocusRequester.requestFocus() }
                                true
                            } else false
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_L1,
                        android.view.KeyEvent.KEYCODE_BUTTON_R1 -> {
                            hasKeySelection = true
                            focusOnButton = !focusOnButton
                            val target = if (focusOnButton) searchBtnFocusRequester else firstKeyFocusRequester
                            runCatching { target.requestFocus() }
                            true
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_B -> {
                            onDismiss()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            Column(
                modifier = Modifier.padding(if (isLandscape) 12.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 6.dp else 8.dp)
            ) {
                Box(modifier = Modifier.size(0.dp).focusRequester(neutralFocusRequester).focusable())
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Cerca gioco",
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 15.sp else 16.sp
                    )
                    Text(
                        "X: Canc • Y: Cerca • L1/R1: Tab",
                        color = EasyTextSecondary,
                        fontSize = 10.5.sp
                    )
                }

                if (useSystemKeyboard) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        label = { Text("Titolo, genere o sviluppatore") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = EasyBg.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { useSystemKeyboard = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = if (isLandscape) 8.dp else 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (query.isEmpty()) "Titolo, genere o sviluppatore…" else "${query}_",
                                color = if (query.isEmpty()) EasyTextSecondary else EasyTextPrimary,
                                fontSize = 14.sp,
                                fontWeight = if (query.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "⌨",
                                color = EasyTextSecondary,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        keyRows.forEachIndexed { rIdx, rowKeys ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                rowKeys.forEachIndexed { cIdx, keyLabel ->
                                    val isWide = keyLabel == "␣" || keyLabel == "CLR"
                                    val keyInteraction = remember { MutableInteractionSource() }
                                    val isFocused by keyInteraction.collectIsFocusedAsState()
                                    val displayLabel = when (keyLabel) {
                                        "␣" -> "Spazio"
                                        "CLR" -> "Pulisci"
                                        else -> keyLabel
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = when {
                                            isFocused -> EasyAccent
                                            keyLabel == "⌫" || keyLabel == "CLR" -> Color(0xFF2B2230)
                                            else -> EasySurfaceVariant
                                        },
                                        border = if (isFocused) BorderStroke(1.5.dp, Color.White) else BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                                        modifier = Modifier
                                            .weight(if (isWide) 1.5f else 1f)
                                            .height(if (isLandscape) 32.dp else 36.dp)
                                            .then(if (rIdx == 1 && cIdx == 0) Modifier.focusRequester(firstKeyFocusRequester) else Modifier)
                                            .clickable(
                                                interactionSource = keyInteraction,
                                                indication = LocalIndication.current
                                            ) {
                                                focusOnButton = false
                                                when (keyLabel) {
                                                    "⌫" -> if (query.isNotEmpty()) query = query.dropLast(1)
                                                    "␣" -> query += " "
                                                    "CLR" -> query = ""
                                                    else -> query += keyLabel
                                                }
                                            }
                                    ) {
                                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                            Text(
                                                text = displayLabel,
                                                color = if (isFocused) Color(0xFF0A0D14) else EasyTextPrimary,
                                                fontSize = if (isWide) 11.sp else 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (hasSubfolders) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { subChecked = !subChecked }
                    ) {
                        Checkbox(
                            checked = subChecked,
                            onCheckedChange = { subChecked = it },
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Cerca anche nelle sottocartelle",
                            color = EasyTextPrimary,
                            fontSize = 13.sp
                        )
                    }
                }

                val searchInteraction = remember { MutableInteractionSource() }
                val searchFocused by searchInteraction.collectIsFocusedAsState()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(s.cancel, color = EasyTextSecondary, fontSize = 13.sp)
                    }
                    Button(
                        onClick = { onConfirm(query, subChecked) },
                        interactionSource = searchInteraction,
                        border = if (searchFocused) BorderStroke(2.dp, Color.White) else null,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = Color(0xFF0A0D14)),
                        modifier = Modifier.focusRequester(searchBtnFocusRequester)
                    ) {
                        Text(s.search, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteFolderActionMenuDialog(
    folder: FavoriteFolderItem,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onChangeIcon: () -> Unit,
    onDelete: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Text(
                folder.name,
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onRename)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = EasyAccent)
                    Text(s.rename, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onChangeIcon)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent)
                    Text(s.changeIcon, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF3A1E22))
                        .clickable(onClick = onDelete)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                    Text(s.delete, color = Color(0xFFFF6B6B), fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun FavoriteFolderIconPickerDialog(
    folder: FavoriteFolderItem,
    onSelectIcon: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val customIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val iconsDir = java.io.File(context.filesDir, "platform_icons").apply { mkdirs() }
                val outFile = java.io.File(iconsDir, "fav_icon_${folder.id}_${System.currentTimeMillis()}.png")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (outFile.exists() && outFile.length() > 0) {
                    onSelectIcon("file:${outFile.absolutePath}")
                }
            }
        }
    }

    val programIcons = remember {
        buildList {
            add("Tutte le piattaforme" to "all_platforms.png")
            for (preset in PlatformPresets.all) {
                add(preset.name to preset.iconAsset)
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Text(
                "Scegli icona – ${folder.name}",
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Icone del programma",
                    color = EasyTextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 64.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(programIcons, key = { "${it.first}_${it.second}" }) { (label, asset) ->
                        val bmp = rememberAssetBitmap(asset)
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (folder.iconAsset == asset) EasyAccent.copy(alpha = 0.25f)
                                    else EasySurfaceVariant
                                )
                                .clickable { onSelectIcon(asset) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp,
                                    contentDescription = label,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier.size(46.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { customIconPicker.launch(arrayOf("image/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Scegli immagine dal dispositivo…", color = EasyTextPrimary)
                }
                if (folder.iconAsset.isNotBlank()) {
                    TextButton(
                        onClick = { onSelectIcon("") },
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text("Ripristina icona cartella predefinita", color = Color(0xFFEF5350), fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Chiudi", color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun GameActionMenuDialog(
    game: GameItem,
    isAndroidApp: Boolean = false,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onManageFavorites: () -> Unit,
    onEditMetadata: () -> Unit,
    onHideOrRemove: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Text(
                game.title,
                color = EasyTextPrimary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onLaunch)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = EasyAccent)
                    Text(s.launchGame, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onManageFavorites)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = EasyAccent)
                    Text(
                        if (game.isFavorite) s.manageFavFolders else s.addToFavorites,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onEditMetadata)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = EasyAccent)
                    Text(s.editMetadata, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .clickable(onClick = onHideOrRemove)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF6B6B))
                    Text(
                        text = if (isAndroidApp) "Elimina collegamento" else "Nascondi gioco",
                        color = Color(0xFFFF8A8A),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun HiddenGamesDialog(
    hiddenGames: List<GameItem>,
    platforms: List<PlatformItem>,
    onDismiss: () -> Unit,
    onRestore: (Long) -> Unit,
    onRestoreAll: () -> Unit
) {
    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(s.hiddenGamesTitle(hiddenGames.size), color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                if (hiddenGames.size > 1) {
                    TextButton(onClick = onRestoreAll) {
                        Text(s.restoreAllBtn, color = EasyAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        },
        text = {
            if (hiddenGames.isEmpty()) {
                Text(
                    s.hiddenGamesEmpty,
                    color = EasyTextSecondary,
                    fontSize = 13.sp
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(hiddenGames, key = { it.id }) { game ->
                        val platName = platforms.firstOrNull { it.id == game.platformId }?.name.orEmpty()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EasySurfaceVariant)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = game.title,
                                    color = EasyTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (platName.isNotBlank()) {
                                    Text(
                                        text = platName,
                                        color = EasyTextSecondary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            TextButton(onClick = { onRestore(game.id) }) {
                                Text(s.restoreBtn, color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(s.close, color = EasyTextSecondary)
            }
        }
    )
}

private fun saveCoverFromUrlOrData(
    context: android.content.Context,
    gameId: Long,
    rawUrl: String
): String? {
    val src = rawUrl.trim()
    if (src.isBlank()) return null
    val coversDir = java.io.File(context.filesDir, "covers").apply { mkdirs() }
    val outFile = java.io.File(coversDir, "manual_${gameId}_${System.currentTimeMillis()}.png")
    return runCatching {
        if (src.startsWith("data:image/", ignoreCase = true)) {
            val b64Index = src.indexOf("base64,", ignoreCase = true)
            if (b64Index < 0) return null
            val b64 = src.substring(b64Index + 7)
            val bytes = android.util.Base64.decode(b64, android.util.Base64.DEFAULT)
            if (bytes.size < 200) return null
            outFile.writeBytes(bytes)
            return outFile.absolutePath
        }
        if (!src.startsWith("http://", ignoreCase = true) && !src.startsWith("https://", ignoreCase = true)) {
            return null
        }
        val conn = (java.net.URL(src).openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 12000
            readTimeout = 12000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36")
            setRequestProperty("Referer", "https://www.google.com/")
        }
        try {
            if (conn.responseCode in 200..299) {
                val bytes = conn.inputStream.use { it.readBytes() }
                if (bytes.size > 200) {
                    outFile.writeBytes(bytes)
                    return outFile.absolutePath
                }
            }
        } finally {
            conn.disconnect()
        }
        null
    }.getOrNull()
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RandomGameDialog(
    platforms: List<PlatformItem>,
    games: List<GameItem>,
    onDismiss: () -> Unit,
    onPicked: (GameItem) -> Unit
) {
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val platsAllFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val platsFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val genresAllFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val genresFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val rollFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var activeZone by remember { mutableStateOf(4) } // -1=none, 0=Plat Tutte/Nessuna, 1=Plats, 2=Genre Tutti/Nessuno, 3=Genres, 4=Bottom buttons
    var autoZoneReady by remember { mutableStateOf(false) }
    var focusedPlatIdx by remember { mutableStateOf(0) }
    var focusedGenreIdx by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        runCatching { rollFocusRequester.requestFocus() }
        delay(80)
        runCatching { rollFocusRequester.requestFocus() }
        autoZoneReady = true
    }

    val rootPlatforms = remember(platforms) {
        platforms.filter { it.parentId == null }.sortedBy { it.name.lowercase() }
    }
    val rootOfMap = remember(platforms) {
        val parentMap = platforms.associate { it.id to it.parentId }
        platforms.associate { p ->
            var cur = p.id
            val seen = mutableSetOf<Long>()
            while (parentMap[cur] != null && cur !in seen) {
                seen += cur
                cur = parentMap[cur]!!
            }
            p.id to cur
        }
    }
    val gameGenresMap = remember(games) {
        games.associate { g ->
            val parts = g.genre.split(',', ';', '/')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            g.id to parts
        }
    }
    val platCounts = remember(rootPlatforms, games, rootOfMap) {
        val counts = mutableMapOf<Long, Int>()
        for (g in games) {
            val rpid = rootOfMap[g.platformId] ?: g.platformId
            counts[rpid] = (counts[rpid] ?: 0) + 1
        }
        counts
    }

    var selectedPlats by remember(rootPlatforms) {
        mutableStateOf(rootPlatforms.map { it.id }.toSet())
    }
    val availableGenres = remember(selectedPlats, games, rootOfMap, gameGenresMap) {
        val counts = mutableMapOf<String, Int>()
        for (g in games) {
            val rpid = rootOfMap[g.platformId] ?: g.platformId
            if (rpid in selectedPlats) {
                for (genre in gameGenresMap[g.id].orEmpty()) {
                    counts[genre] = (counts[genre] ?: 0) + 1
                }
            }
        }
        counts.entries.sortedBy { it.key.lowercase() }.map { it.key to it.value }
    }
    var selectedGenres by remember {
        mutableStateOf(availableGenres.map { it.first }.toSet())
    }
    var knownGenres by remember {
        mutableStateOf(availableGenres.map { it.first }.toSet())
    }
    LaunchedEffect(availableGenres) {
        val currentNames = availableGenres.map { it.first }.toSet()
        val newlyAppeared = currentNames - knownGenres
        selectedGenres = (selectedGenres intersect currentNames) + newlyAppeared
        knownGenres = currentNames
    }

    val matchingGames = remember(selectedPlats, selectedGenres, availableGenres, games, rootOfMap, gameGenresMap) {
        val allGenresSelected = availableGenres.isEmpty() || selectedGenres.size == availableGenres.size
        games.filter { g ->
            val rpid = rootOfMap[g.platformId] ?: g.platformId
            if (rpid !in selectedPlats) return@filter false
            val gs = gameGenresMap[g.id].orEmpty()
            if (gs.isEmpty()) allGenresSelected else gs.any { it in selectedGenres }
        }
    }

    @Composable
    fun platformsPanel(modifier: Modifier = Modifier) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(s.randomDlgPlatforms, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val allBtnInteraction = remember { MutableInteractionSource() }
                val allBtnFocused by allBtnInteraction.collectIsFocusedAsState()
                val noneBtnInteraction = remember { MutableInteractionSource() }
                val noneBtnFocused by noneBtnInteraction.collectIsFocusedAsState()
                LaunchedEffect(allBtnFocused, noneBtnFocused) {
                    if (autoZoneReady && (allBtnFocused || noneBtnFocused)) activeZone = 0
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (activeZone == 0) Modifier.border(1.5.dp, EasyAccent, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            activeZone = 0
                            selectedPlats = rootPlatforms.map { it.id }.toSet()
                        },
                        interactionSource = allBtnInteraction,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .focusRequester(platsAllFocusRequester)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (allBtnFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                    ) {
                        Text(
                            s.randomSelectAll,
                            color = EasyTextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = if (allBtnFocused) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    TextButton(
                        onClick = {
                            activeZone = 0
                            selectedPlats = emptySet()
                        },
                        interactionSource = noneBtnInteraction,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (noneBtnFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                    ) {
                        Text(
                            s.randomSelectNone,
                            color = EasyTextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = if (noneBtnFocused) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EasyBg.copy(alpha = 0.65f),
                border = BorderStroke(if (activeZone == 1) 1.5.dp else 1.dp, if (activeZone == 1) EasyAccent else Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = if (isLandscape) 145.dp else 155.dp),
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(rootPlatforms, key = { it.id }) { p ->
                        val checked = p.id in selectedPlats
                        val cnt = platCounts[p.id] ?: 0
                        val itemInteraction = remember { MutableInteractionSource() }
                        val isFocused by itemInteraction.collectIsFocusedAsState()
                        LaunchedEffect(isFocused) {
                            if (autoZoneReady && isFocused) {
                                activeZone = 1
                                focusedPlatIdx = rootPlatforms.indexOfFirst { it.id == p.id }.coerceAtLeast(0)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (p.id == rootPlatforms.firstOrNull()?.id) Modifier.focusRequester(platsFocusRequester) else Modifier)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isFocused) EasySurfaceVariant else Color.Transparent)
                                .clickable(
                                    interactionSource = itemInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    activeZone = 1
                                    selectedPlats = if (checked) selectedPlats - p.id else selectedPlats + p.id
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { c ->
                                    selectedPlats = if (c) selectedPlats + p.id else selectedPlats - p.id
                                },
                                modifier = Modifier.size(30.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${p.name} ($cnt)",
                                color = EasyTextPrimary,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun genresPanel(modifier: Modifier = Modifier) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(s.randomDlgGenres, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val allGenInteraction = remember { MutableInteractionSource() }
                val allGenFocused by allGenInteraction.collectIsFocusedAsState()
                val noneGenInteraction = remember { MutableInteractionSource() }
                val noneGenFocused by noneGenInteraction.collectIsFocusedAsState()
                LaunchedEffect(allGenFocused, noneGenFocused) {
                    if (autoZoneReady && (allGenFocused || noneGenFocused)) activeZone = 2
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .then(
                            if (activeZone == 2) Modifier.border(1.5.dp, EasyAccent, RoundedCornerShape(8.dp))
                            else Modifier
                        )
                        .padding(horizontal = 3.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TextButton(
                        onClick = {
                            activeZone = 2
                            selectedGenres = availableGenres.map { it.first }.toSet()
                        },
                        interactionSource = allGenInteraction,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .focusRequester(genresAllFocusRequester)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (allGenFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                    ) {
                        Text(
                            s.randomSelectAllM,
                            color = EasyTextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = if (allGenFocused) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                    TextButton(
                        onClick = {
                            activeZone = 2
                            selectedGenres = emptySet()
                        },
                        interactionSource = noneGenInteraction,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (noneGenFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                    ) {
                        Text(
                            s.randomSelectNoneM,
                            color = EasyTextPrimary,
                            fontSize = 11.5.sp,
                            fontWeight = if (noneGenFocused) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EasyBg.copy(alpha = 0.65f),
                border = BorderStroke(if (activeZone == 3) 1.5.dp else 1.dp, if (activeZone == 3) EasyAccent else Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                if (availableGenres.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .focusRequester(genresFocusRequester),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(s.randomDlgEmpty, color = EasyTextSecondary, fontSize = 12.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().heightIn(max = if (isLandscape) 145.dp else 155.dp),
                        contentPadding = PaddingValues(6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(availableGenres, key = { it.first }) { (genre, cnt) ->
                            val checked = genre in selectedGenres
                            val itemInteraction = remember { MutableInteractionSource() }
                            val isFocused by itemInteraction.collectIsFocusedAsState()
                            LaunchedEffect(isFocused) {
                                if (autoZoneReady && isFocused) {
                                    activeZone = 3
                                    focusedGenreIdx = availableGenres.indexOfFirst { it.first == genre }.coerceAtLeast(0)
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(if (genre == availableGenres.firstOrNull()?.first) Modifier.focusRequester(genresFocusRequester) else Modifier)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (isFocused) EasySurfaceVariant else Color.Transparent)
                                    .clickable(
                                        interactionSource = itemInteraction,
                                        indication = LocalIndication.current
                                    ) {
                                        activeZone = 3
                                        selectedGenres = if (checked) selectedGenres - genre else selectedGenres + genre
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { c ->
                                        selectedGenres = if (c) selectedGenres + genre else selectedGenres - genre
                                    },
                                    modifier = Modifier.size(30.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "$genre ($cnt)",
                                    color = EasyTextPrimary,
                                    fontSize = 12.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun focusZone(zone: Int) {
        activeZone = zone
        val target = when (zone) {
            0 -> platsAllFocusRequester
            1 -> platsFocusRequester
            2 -> genresAllFocusRequester
            3 -> genresFocusRequester
            else -> rollFocusRequester
        }
        runCatching { target.requestFocus() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EasySurface,
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.90f else 0.94f)
                .widthIn(max = 720.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.90f).dp)
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_BUTTON_R1 -> {
                            focusZone(if (activeZone < 0) 0 else (activeZone + 1) % 5)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_L1 -> {
                            focusZone(if (activeZone < 0) 4 else (activeZone + 4) % 5)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                            if (activeZone == 4) {
                                focusZone(if (availableGenres.isNotEmpty()) 3 else 1)
                                true
                            } else false
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_B -> {
                            onDismiss()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            Column(
                modifier = Modifier.padding(if (isLandscape) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🎲", fontSize = 18.sp)
                    Text(
                        s.randomDlgTitle,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 16.sp else 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "L1/R1: Tab",
                        color = EasyTextSecondary,
                        fontSize = 11.sp
                    )
                }

                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        platformsPanel(Modifier.weight(1f))
                        genresPanel(Modifier.weight(1f))
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        platformsPanel(Modifier.fillMaxWidth())
                        genresPanel(Modifier.fillMaxWidth())
                    }
                }

                val rollInteraction = remember { MutableInteractionSource() }
                val rollFocused by rollInteraction.collectIsFocusedAsState()
                val closeRandomInteraction = remember { MutableInteractionSource() }
                val closeRandomFocused by closeRandomInteraction.collectIsFocusedAsState()
                LaunchedEffect(rollFocused, closeRandomFocused) {
                    if (rollFocused || closeRandomFocused) activeZone = 4
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (matchingGames.isEmpty()) s.randomDlgEmpty else s.randomDlgCount(matchingGames.size),
                        color = if (matchingGames.isEmpty()) Color(0xFFFF8A8A) else EasyAccent,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (activeZone == 4) Modifier.border(1.5.dp, EasyAccent, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            interactionSource = closeRandomInteraction,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (closeRandomFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                        ) {
                            Text(
                                s.close,
                                color = EasyTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (closeRandomFocused) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                        Button(
                            onClick = {
                                if (matchingGames.isNotEmpty()) {
                                    onPicked(matchingGames.random())
                                }
                            },
                            enabled = matchingGames.isNotEmpty(),
                            interactionSource = rollInteraction,
                            border = if (rollFocused) BorderStroke(2.dp, Color.White) else null,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = Color(0xFF0A0D14)),
                            modifier = Modifier.focusRequester(rollFocusRequester)
                        ) {
                            Text(s.randomDlgRoll, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionFiltersDialog(
    games: List<GameItem>,
    initialSortMode: String,
    initialGenres: Set<String>,
    onDismiss: () -> Unit,
    onApply: (sortMode: String, genres: Set<String>) -> Unit
) {
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE

    var selectedSort by remember(initialSortMode) { mutableStateOf(initialSortMode) }
    var selectedGenres by remember(initialGenres) { mutableStateOf(initialGenres) }

    val sortFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val genreFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val applyFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    var activeZone by remember { mutableStateOf(2) } // -1=none, 0 = Sort, 1 = Genre, 2 = Apply button
    var filterAutoZoneReady by remember { mutableStateOf(false) }
    var focusedSortIdx by remember { mutableStateOf(0) }
    var focusedGenreIdx by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        runCatching { applyFocusRequester.requestFocus() }
        delay(80)
        runCatching { applyFocusRequester.requestFocus() }
        filterAutoZoneReady = true
    }

    val sortOptions = remember(s) {
        listOf(
            "title" to s.sortByTitle,
            "year" to s.sortYear,
            "developer" to s.sortDeveloper,
            "played" to s.sortPlayed,
            "added" to s.sortAdded
        )
    }

    val availableGenres = remember(games) {
        val counts = mutableMapOf<String, Int>()
        for (g in games) {
            g.genre.split(',', ';', '/')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { genre ->
                    counts[genre] = (counts[genre] ?: 0) + 1
                }
        }
        counts.entries.sortedBy { it.key.lowercase() }.map { it.key to it.value }
    }

    fun focusZone(zone: Int) {
        activeZone = zone
        val target = when (zone) {
            0 -> sortFocusRequester
            1 -> genreFocusRequester
            else -> applyFocusRequester
        }
        runCatching { target.requestFocus() }
    }

    @Composable
    fun sortPanel(modifier: Modifier = Modifier) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(s.filtersSortTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EasyBg.copy(alpha = 0.65f),
                border = BorderStroke(if (activeZone == 0) 1.5.dp else 1.dp, if (activeZone == 0) EasyAccent else Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = if (isLandscape) 150.dp else 155.dp),
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(sortOptions, key = { it.first }) { (key, label) ->
                        val isSelected = selectedSort == key
                        val itemInteraction = remember { MutableInteractionSource() }
                        val isFocused by itemInteraction.collectIsFocusedAsState()
                        LaunchedEffect(isFocused) {
                            if (filterAutoZoneReady && isFocused) {
                                activeZone = 0
                                focusedSortIdx = sortOptions.indexOfFirst { it.first == key }.coerceAtLeast(0)
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (key == sortOptions.first().first) Modifier.focusRequester(sortFocusRequester) else Modifier)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isFocused -> EasySurfaceVariant
                                        isSelected -> EasyAccent.copy(alpha = 0.14f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(
                                    interactionSource = itemInteraction,
                                    indication = LocalIndication.current
                                ) {
                                    activeZone = 0
                                    selectedSort = key
                                }
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = isSelected,
                                onClick = {
                                    activeZone = 0
                                    selectedSort = key
                                },
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = if (isSelected) EasyAccent else EasyTextPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun genrePanel(modifier: Modifier = Modifier) {
        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(s.filtersGenreTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = EasyBg.copy(alpha = 0.65f),
                border = BorderStroke(if (activeZone == 1) 1.5.dp else 1.dp, if (activeZone == 1) EasyAccent else Color.White.copy(alpha = 0.1f)),
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
            ) {
                val entries = remember(availableGenres, s.filtersAllGenres, games.size) {
                    listOf("" to "${s.filtersAllGenres} (${games.size})") +
                        availableGenres.map { (g, c) -> g to "$g ($c)" }
                }
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = if (isLandscape) 150.dp else 155.dp),
                    contentPadding = PaddingValues(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    items(entries, key = { it.first }) { (key, label) ->
                        val isSelected = if (key == "") selectedGenres.isEmpty() else selectedGenres.any { it.equals(key, ignoreCase = true) }
                        val itemInteraction = remember { MutableInteractionSource() }
                        val isFocused by itemInteraction.collectIsFocusedAsState()
                        LaunchedEffect(isFocused) {
                            if (filterAutoZoneReady && isFocused) {
                                activeZone = 1
                                focusedGenreIdx = entries.indexOfFirst { it.first == key }.coerceAtLeast(0)
                            }
                        }
                        val toggleItem = {
                            activeZone = 1
                            if (key == "") {
                                selectedGenres = emptySet()
                            } else {
                                selectedGenres = if (isSelected) {
                                    selectedGenres.filterNot { it.equals(key, ignoreCase = true) }.toSet()
                                } else {
                                    selectedGenres + key
                                }
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(if (key == "") Modifier.focusRequester(genreFocusRequester) else Modifier)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isFocused -> EasySurfaceVariant
                                        isSelected -> EasyAccent.copy(alpha = 0.14f)
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable(
                                    interactionSource = itemInteraction,
                                    indication = LocalIndication.current,
                                    onClick = toggleItem
                                )
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = { toggleItem() },
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = label,
                                color = if (isSelected) EasyAccent else EasyTextPrimary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EasySurface,
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.90f else 0.94f)
                .widthIn(max = 720.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.90f).dp)
                .onPreviewKeyEvent { ev ->
                    if (ev.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (ev.nativeKeyEvent.keyCode) {
                        android.view.KeyEvent.KEYCODE_BUTTON_R1 -> {
                            focusZone(if (activeZone < 0) 0 else (activeZone + 1) % 3)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_L1 -> {
                            focusZone(if (activeZone < 0) 2 else (activeZone + 2) % 3)
                            true
                        }
                        android.view.KeyEvent.KEYCODE_DPAD_UP -> {
                            if (activeZone == 2) {
                                focusZone(1)
                                true
                            } else false
                        }
                        android.view.KeyEvent.KEYCODE_BUTTON_B -> {
                            onDismiss()
                            true
                        }
                        else -> false
                    }
                }
        ) {
            Column(
                modifier = Modifier.padding(if (isLandscape) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        s.filtersDlgTitle,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 16.sp else 17.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text("L1/R1: Tab", color = EasyTextSecondary, fontSize = 11.sp)
                }

                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        sortPanel(Modifier.weight(1f))
                        genrePanel(Modifier.weight(1f))
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        sortPanel(Modifier.fillMaxWidth())
                        genrePanel(Modifier.fillMaxWidth())
                    }
                }

                val applyInteraction = remember { MutableInteractionSource() }
                val applyFocused by applyInteraction.collectIsFocusedAsState()
                val closeFilterInteraction = remember { MutableInteractionSource() }
                val closeFilterFocused by closeFilterInteraction.collectIsFocusedAsState()
                val resetFilterInteraction = remember { MutableInteractionSource() }
                val resetFilterFocused by resetFilterInteraction.collectIsFocusedAsState()
                LaunchedEffect(applyFocused, closeFilterFocused, resetFilterFocused) {
                    if (applyFocused || closeFilterFocused || resetFilterFocused) activeZone = 2
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (activeZone == 2) Modifier.border(1.5.dp, EasyAccent, RoundedCornerShape(10.dp))
                                else Modifier
                            )
                            .padding(horizontal = 4.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            interactionSource = closeFilterInteraction,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (closeFilterFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                        ) {
                            Text(
                                s.close,
                                color = EasyTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (closeFilterFocused) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                        TextButton(
                            onClick = {
                                selectedSort = "title"
                                selectedGenres = emptySet()
                            },
                            interactionSource = resetFilterInteraction,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (resetFilterFocused) EasyAccent.copy(alpha = 0.28f) else Color.Transparent)
                        ) {
                            Text(
                                s.filtersReset,
                                color = EasyTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (resetFilterFocused) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                        Button(
                            onClick = { onApply(selectedSort, selectedGenres) },
                            interactionSource = applyInteraction,
                            border = if (applyFocused) BorderStroke(2.dp, Color.White) else null,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = Color(0xFF0A0D14)),
                            modifier = Modifier.focusRequester(applyFocusRequester)
                        ) {
                            Text(s.filtersApply, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditGameMetadataDialog(
    game: GameItem,
    platformName: String = "",
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        releaseYear: String,
        genre: String,
        developer: String,
        description: String,
        coverPath: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var title by remember(game.id) { mutableStateOf(game.title) }
    var releaseYear by remember(game.id) { mutableStateOf(game.releaseYear) }
    var genre by remember(game.id) { mutableStateOf(game.genre) }
    var developer by remember(game.id) { mutableStateOf(game.developer) }
    var description by remember(game.id) { mutableStateOf(game.description) }
    var coverPath by remember(game.id) { mutableStateOf(game.coverPath) }
    var showGoogleSearch by remember { mutableStateOf(false) }
    var isDraggingCover by remember { mutableStateOf(false) }
    var coverStatusMsg by remember { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val coversDir = java.io.File(context.filesDir, "covers").apply { mkdirs() }
                val outFile = java.io.File(coversDir, "manual_${game.id}_${System.currentTimeMillis()}.png")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (outFile.exists() && outFile.length() > 0) {
                    coverPath = outFile.absolutePath
                    coverStatusMsg = null
                }
            }
        }
    }

    val dragTarget = remember(game.id) {
        object : androidx.compose.ui.draganddrop.DragAndDropTarget {
            override fun onEntered(event: androidx.compose.ui.draganddrop.DragAndDropEvent) {
                isDraggingCover = true
            }

            override fun onExited(event: androidx.compose.ui.draganddrop.DragAndDropEvent) {
                isDraggingCover = false
            }

            override fun onEnded(event: androidx.compose.ui.draganddrop.DragAndDropEvent) {
                isDraggingCover = false
            }

            override fun onDrop(event: androidx.compose.ui.draganddrop.DragAndDropEvent): Boolean {
                isDraggingCover = false
                val dragEvent = event.toAndroidDragEvent()
                val clip = dragEvent.clipData ?: return false
                for (i in 0 until clip.itemCount) {
                    val item = clip.getItemAt(i)
                    val uri = item.uri
                    if (uri != null && (uri.scheme == "content" || uri.scheme == "file")) {
                        val saved = runCatching {
                            val coversDir = java.io.File(context.filesDir, "covers").apply { mkdirs() }
                            val outFile = java.io.File(coversDir, "manual_${game.id}_${System.currentTimeMillis()}.png")
                            context.contentResolver.openInputStream(uri)?.use { input ->
                                outFile.outputStream().use { output -> input.copyTo(output) }
                            }
                            if (outFile.exists() && outFile.length() > 200) outFile.absolutePath else null
                        }.getOrNull()
                        if (saved != null) {
                            coverPath = saved
                            coverStatusMsg = "Copertina ricevuta!"
                            return true
                        }
                    }
                    val urlText = item.text?.toString()?.trim()
                        ?: uri?.toString()?.trim()
                    if (!urlText.isNullOrBlank() && (urlText.startsWith("http") || urlText.startsWith("data:image/"))) {
                        coverStatusMsg = "Download copertina..."
                        scope.launch(Dispatchers.IO) {
                            val saved = saveCoverFromUrlOrData(context, game.id, urlText)
                            withContext(Dispatchers.Main) {
                                if (saved != null) {
                                    coverPath = saved
                                    coverStatusMsg = "Copertina scaricata!"
                                } else {
                                    coverStatusMsg = "Impossibile scaricare l'immagine"
                                }
                            }
                        }
                        return true
                    }
                }
                return false
            }
        }
    }

    val s = LocalAppStrings.current
    val previewBitmap = rememberFileBitmap(coverPath)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Text(s.editMetadata, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isDraggingCover) EasyAccent.copy(alpha = 0.25f) else EasySurfaceVariant)
                            .border(
                                width = if (isDraggingCover) 2.dp else 1.dp,
                                color = if (isDraggingCover) EasyAccent else EasyTextSecondary.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(10.dp)
                            )
                            .dragAndDropTarget(
                                shouldStartDragAndDrop = { true },
                                target = dragTarget
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (previewBitmap != null) {
                            Image(
                                bitmap = previewBitmap,
                                contentDescription = title,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        } else {
                            Text(
                                "Trascina qui\no scegli",
                                color = EasyTextSecondary,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showGoogleSearch = true },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f))
                        ) {
                            Icon(Icons.Default.Search, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Cerca su Google", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { coverPicker.launch(arrayOf("image/*")) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(s.chooseFromFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (coverPath.isNotBlank()) {
                            TextButton(
                                onClick = { coverPath = "" },
                                modifier = Modifier.align(Alignment.Start)
                            ) {
                                Text(s.removeCover, color = Color(0xFFEF5350), fontSize = 12.sp)
                            }
                        }
                    }
                }
                if (coverStatusMsg != null) {
                    Text(coverStatusMsg!!, color = EasyAccent, fontSize = 11.sp)
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(s.titleLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = releaseYear,
                        onValueChange = { releaseYear = it },
                        label = { Text(s.yearLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(0.9f)
                    )
                    OutlinedTextField(
                        value = genre,
                        onValueChange = { genre = it },
                        label = { Text(s.genreLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                }
                OutlinedTextField(
                    value = developer,
                    onValueChange = { developer = it },
                    label = { Text(s.developerLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.descriptionPlot) },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, releaseYear, genre, developer, description, coverPath) },
                enabled = title.isNotBlank()
            ) {
                Text(s.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(s.cancel, color = EasyTextSecondary)
            }
        }
    )

    if (showGoogleSearch) {
        GoogleCoverSearchDialog(
            initialQuery = listOf(title.trim(), platformName.trim(), "box art")
                .filter { it.isNotBlank() }
                .joinToString(" "),
            gameId = game.id,
            onCoverPicked = { newPath ->
                coverPath = newPath
                coverStatusMsg = "Copertina impostata da Google!"
                showGoogleSearch = false
            },
            onDismiss = { showGoogleSearch = false }
        )
    }
}

@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
private fun GoogleCoverSearchDialog(
    initialQuery: String,
    gameId: Long,
    onCoverPicked: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val s = LocalAppStrings.current
    var query by remember { mutableStateOf(initialQuery) }
    var webViewRef by remember { mutableStateOf<android.webkit.WebView?>(null) }
    var isDownloading by remember { mutableStateOf(false) }
    var selectedImageUrl by remember { mutableStateOf<String?>(null) }
    var statusText by remember { mutableStateOf(s.googleHint) }

    fun isValidCandidateUrl(url: String?): Boolean {
        val u = url?.trim().orEmpty()
        if (u.isBlank() || u == "null") return false
        if ("google.com/images" in u || "gstatic.com/images/branding" in u) return false
        return u.startsWith("http://", ignoreCase = true) ||
            u.startsWith("https://", ignoreCase = true) ||
            u.startsWith("data:image/", ignoreCase = true)
    }

    fun downloadImageCandidate(url: String) {
        if (isDownloading || !isValidCandidateUrl(url)) return
        isDownloading = true
        statusText = s.downloading
        scope.launch(Dispatchers.IO) {
            val saved = saveCoverFromUrlOrData(context, gameId, url)
            withContext(Dispatchers.Main) {
                isDownloading = false
                if (saved != null) {
                    onCoverPicked(saved)
                } else {
                    selectedImageUrl = null
                    statusText = s.googleHint
                }
            }
        }
    }

    val bridge = remember(gameId) {
        object {
            @android.webkit.JavascriptInterface
            fun onImageSelected(url: String?) {
                scope.launch(Dispatchers.Main) {
                    selectedImageUrl = if (isValidCandidateUrl(url)) url!!.trim() else null
                }
            }
        }
    }

    val injectPickerHookJs = """
        (function() {
            if (window.__easyCoverHooked) return;
            window.__easyCoverHooked = true;
            window.__easyCheckEnlarged = function() {
                var href = window.location.href || '';
                var hasPreviewParam = href.indexOf('imgrc=') !== -1 || href.indexOf('imgurl=') !== -1 || href.indexOf('/imgres') !== -1;
                var imgs = Array.from(document.querySelectorAll('img'));
                var best = '';
                var bestArea = 0;
                for (var i = 0; i < imgs.length; i++) {
                    var im = imgs[i];
                    var src = im.currentSrc || im.src || '';
                    if (!src) continue;
                    if (src.indexOf('google.com/images') !== -1 || src.indexOf('gstatic.com/images/branding') !== -1) continue;
                    var r = im.getBoundingClientRect();
                    if (r.top >= window.innerHeight || r.bottom <= 0) continue;
                    if (!hasPreviewParam && (r.width < 190 || r.height < 170)) continue;
                    if (hasPreviewParam && (r.width < 110 || r.height < 110)) continue;
                    var area = r.width * r.height;
                    if (src.indexOf('http') === 0 && src.indexOf('encrypted-tbn') === -1) area *= 4;
                    if (area > bestArea) { bestArea = area; best = src; }
                }
                EasyGoogleBridge.onImageSelected(best);
            };
            document.addEventListener('click', function() {
                setTimeout(window.__easyCheckEnlarged, 250);
                setTimeout(window.__easyCheckEnlarged, 650);
                setTimeout(window.__easyCheckEnlarged, 1200);
            }, true);
            window.addEventListener('hashchange', function() {
                setTimeout(window.__easyCheckEnlarged, 200);
                setTimeout(window.__easyCheckEnlarged, 600);
            });
            window.addEventListener('popstate', function() {
                setTimeout(window.__easyCheckEnlarged, 200);
            });
        })();
    """.trimIndent()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = EasySurface,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.88f)
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        label = { Text("Cerca su Google Immagini") },
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            selectedImageUrl = null
                            val enc = java.net.URLEncoder.encode(query.trim(), "UTF-8")
                            webViewRef?.loadUrl("https://www.google.com/search?tbm=isch&q=$enc")
                        }
                    ) {
                        Text(s.go)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(statusText, color = EasyAccent, fontSize = 11.sp)
                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                ) {
                    androidx.compose.ui.viewinterop.AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            android.webkit.WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                addJavascriptInterface(bridge, "EasyGoogleBridge")
                                webViewClient = object : android.webkit.WebViewClient() {
                                    override fun onPageStarted(
                                        view: android.webkit.WebView?,
                                        url: String?,
                                        favicon: android.graphics.Bitmap?
                                    ) {
                                        selectedImageUrl = null
                                    }

                                    override fun onPageFinished(view: android.webkit.WebView?, url: String?) {
                                        view?.evaluateJavascript(injectPickerHookJs, null)
                                        view?.evaluateJavascript("if(window.__easyCheckEnlarged) setTimeout(window.__easyCheckEnlarged, 300);", null)
                                    }

                                    override fun doUpdateVisitedHistory(
                                        view: android.webkit.WebView?,
                                        url: String?,
                                        isReload: Boolean
                                    ) {
                                        view?.evaluateJavascript("if(window.__easyCheckEnlarged) setTimeout(window.__easyCheckEnlarged, 300);", null)
                                    }
                                }
                                setOnLongClickListener {
                                    val hit = hitTestResult
                                    val extra = hit.extra
                                    if (isValidCandidateUrl(extra) &&
                                        (hit.type == android.webkit.WebView.HitTestResult.IMAGE_TYPE ||
                                            hit.type == android.webkit.WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE)
                                    ) {
                                        selectedImageUrl = extra
                                        downloadImageCandidate(extra!!)
                                        true
                                    } else {
                                        false
                                    }
                                }
                                val enc = java.net.URLEncoder.encode(initialQuery.trim(), "UTF-8")
                                loadUrl("https://www.google.com/search?tbm=isch&q=$enc")
                                webViewRef = this
                            }
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(s.cancel, color = EasyTextSecondary)
                    }
                    Spacer(Modifier.weight(1f))
                    val canUseImage = !isDownloading && isValidCandidateUrl(selectedImageUrl)
                    Button(
                        enabled = canUseImage,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EasyAccent,
                            contentColor = EasyBg,
                            disabledContainerColor = EasySurfaceVariant,
                            disabledContentColor = EasyTextSecondary.copy(alpha = 0.45f)
                        ),
                        onClick = {
                            val chosen = selectedImageUrl ?: return@Button
                            downloadImageCandidate(chosen)
                        }
                    ) {
                        Text(if (isDownloading) s.downloading else s.useImage)
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteFolderPickerDialog(
    game: GameItem,
    folders: List<FavoriteFolderItem>,
    onToggleFolder: (Long) -> Unit,
    onCreateFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var newFolderName by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = { Text("Cartelle Preferiti", color = EasyTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Scegli dove salvare \"${game.title}\":", color = EasyTextSecondary, fontSize = 13.sp)
                folders.forEach { folder ->
                    val checked = folder.id in game.favoriteFolderIds
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleFolder(folder.id) }
                            .padding(vertical = 2.dp)
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { onToggleFolder(folder.id) })
                        Text(folder.name, color = EasyTextPrimary, fontSize = 14.sp)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it },
                        label = { Text("Nuova cartella") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            if (newFolderName.isNotBlank()) {
                                onCreateFolder(newFolderName)
                                newFolderName = ""
                            }
                        }
                    ) {
                        Icon(Icons.Default.CreateNewFolder, contentDescription = "Crea", tint = EasyAccent)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Chiudi")
            }
        }
    )
}

@Composable
private fun EmptyStateBox(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = EasyTextSecondary, fontSize = 15.sp)
    }
}

@Composable
private fun rememberAssetBitmap(assetName: String): ImageBitmap? {
    val context = LocalContext.current
    val cacheKey = if (assetName.isBlank()) "" else "asset:$assetName"
    return produceState<ImageBitmap?>(
        initialValue = if (cacheKey.isEmpty()) null else bitmapMemCache.get(cacheKey),
        key1 = cacheKey
    ) {
        if (cacheKey.isEmpty()) {
            value = null
            return@produceState
        }
        bitmapMemCache.get(cacheKey)?.let {
            value = it
            return@produceState
        }
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                if (assetName.startsWith("file:")) {
                    val file = java.io.File(assetName.removePrefix("file:"))
                    if (file.exists()) BitmapFactory.decodeFile(file.absolutePath, opts)?.asImageBitmap() else null
                } else {
                    context.assets.open("icons/$assetName").use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
        if (decoded != null) bitmapMemCache.put(cacheKey, decoded)
        value = decoded
    }.value
}

@Composable
private fun PlatformActionMenuDialog(
    platform: PlatformItem,
    canMove: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onMove: () -> Unit,
    onScan: () -> Unit,
    onDelete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Text(platform.name, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canMove) {
                    OutlinedButton(
                        onClick = onMove,
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f))
                    ) {
                        Icon(Icons.Default.SwapVert, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sposta piattaforme", color = EasyTextPrimary, modifier = Modifier.weight(1f))
                    }
                }
                OutlinedButton(
                    onClick = onEdit,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Modifica piattaforma", color = EasyTextPrimary, modifier = Modifier.weight(1f))
                }
                OutlinedButton(
                    onClick = onScan,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Scansiona ROM", color = EasyTextPrimary, modifier = Modifier.weight(1f))
                }
                OutlinedButton(
                    onClick = onDelete,
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, Color(0xFFC93B3B).copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFE05A5A), modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Elimina piattaforma", color = Color(0xFFE05A5A), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Chiudi", color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun AndroidAppDrawerPickerDialog(
    initialSelectedPackages: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf(cachedInstalledApps ?: emptyList()) }
    var selected by remember(initialSelectedPackages) { mutableStateOf(initialSelectedPackages) }

    LaunchedEffect(context) {
        if (cachedInstalledApps == null) {
            val loaded = withContext(Dispatchers.IO) {
                queryInstalledLauncherApps(context)
            }
            cachedInstalledApps = loaded
            installedApps = loaded
        }
    }

    val filtered = remember(installedApps, search) {
        val q = search.trim()
        val list = if (q.isEmpty()) installedApps else installedApps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
        list.sortedWith(compareByDescending<InstalledAppInfo> { it.packageName in selected }.thenBy { it.label.lowercase() })
    }

    val s = LocalAppStrings.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EasySurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(s.selectAndroidAppTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text(
                    "Selezionate: ${selected.size}",
                    color = EasyAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text(s.searchAppPlaceholder, color = EasyTextSecondary, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (installedApps.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EasyAccent, modifier = Modifier.size(28.dp))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            val isChecked = app.packageName in selected
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isChecked) EasySurfaceVariant else EasyBg.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isChecked) EasyAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.06f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = if (isChecked) selected - app.packageName else selected + app.packageName
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (app.icon != null) {
                                        Image(
                                            bitmap = app.icon,
                                            contentDescription = app.label,
                                            modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp))
                                        )
                                    } else {
                                        Icon(
                                            Icons.Default.SportsEsports,
                                            contentDescription = null,
                                            tint = EasyAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            color = EasyTextPrimary,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = app.packageName,
                                            color = EasyTextSecondary,
                                            fontSize = 10.5.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Checkbox(
                                        checked = isChecked,
                                        onCheckedChange = { checked ->
                                            selected = if (checked) selected + app.packageName else selected - app.packageName
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(selected) },
                colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = Color(0xFF0A0D14))
            ) {
                Text("Salva (${selected.size})", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla", color = EasyTextSecondary)
            }
        }
    )
}

@Composable
private fun PlatformEditorDialog(
    initial: PlatformItem?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        shortCode: String,
        iconAsset: String,
        badgeColorHex: Long,
        extensions: List<String>,
        romTreeUri: String,
        romFolderLabel: String,
        emulatorPackage: String,
        emulatorCustomPath: String,
        scanSubfolders: Boolean,
        keepFolderStructure: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var isPresetMode by remember { mutableStateOf(initial == null) }
    var showPresetPicker by remember { mutableStateOf(false) }
    var selectedPreset by remember {
        mutableStateOf<PlatformPreset?>(
            if (initial != null) PlatformPresets.all.firstOrNull { it.name.equals(initial.name, ignoreCase = true) }
            else null
        )
    }

    var name by remember { mutableStateOf(initial?.name ?: "") }
    var shortCode by remember { mutableStateOf(initial?.shortCode ?: "") }
    var iconAsset by remember { mutableStateOf(initial?.iconAsset ?: "") }
    var badgeColorHex by remember { mutableStateOf(initial?.badgeColorHex ?: 0xFF3A455E) }
    var extensionsText by remember {
        mutableStateOf(
            if (initial != null) initial.romExtensions.joinToString(", ") { ".$it" }
            else ""
        )
    }
    var romTreeUri by remember { mutableStateOf(initial?.romTreeUri ?: "") }
    var romFolderLabel by remember { mutableStateOf(initial?.romFolderLabel ?: "") }
    var scanSubfolders by remember { mutableStateOf(initial?.scanSubfolders ?: true) }
    var keepFolderStructure by remember { mutableStateOf(initial?.keepFolderStructure ?: false) }
    var emulatorPackage by remember { mutableStateOf(initial?.emulatorPackage ?: "") }
    var emulatorCustomPath by remember { mutableStateOf(initial?.emulatorCustomPath ?: "") }
    var showIconPicker by remember { mutableStateOf(false) }
    var showAppPicker by remember { mutableStateOf(false) }
    var appSearchQuery by remember { mutableStateOf("") }
    var showCorePicker by remember { mutableStateOf(false) }
    var coreSearchQuery by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf(cachedInstalledApps ?: emptyList()) }
    LaunchedEffect(context) {
        if (cachedInstalledApps == null) {
            val loaded = withContext(Dispatchers.IO) {
                queryInstalledLauncherApps(context)
            }
            cachedInstalledApps = loaded
            installedApps = loaded
        }
    }

    val customIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                val iconsDir = java.io.File(context.filesDir, "platform_icons").apply { mkdirs() }
                val outFile = java.io.File(iconsDir, "icon_${System.currentTimeMillis()}.png")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    outFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (outFile.exists() && outFile.length() > 0) {
                    iconAsset = "file:${outFile.absolutePath}"
                    showIconPicker = false
                }
            }
        }
    }

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            romTreeUri = uri.toString()
            romFolderLabel = uri.lastPathSegment?.substringAfterLast(':') ?: uri.toString()
        }
    }

    val previewBitmap = rememberAssetBitmap(iconAsset)
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val modeChipsSection: @Composable () -> Unit = {
        if (initial == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = isPresetMode,
                    onClick = {
                        isPresetMode = true
                        val p = selectedPreset
                        name = p?.name ?: ""
                        shortCode = p?.shortCode ?: ""
                        iconAsset = p?.iconAsset ?: ""
                        badgeColorHex = p?.badgeColorHex ?: 0xFF3A455E
                        extensionsText = p?.romExtensions?.joinToString(", ") { ".$it" } ?: ""
                    },
                    label = { Text("Preconfigurata") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EasyAccent.copy(alpha = 0.25f),
                        selectedLabelColor = EasyAccent
                    )
                )
                FilterChip(
                    selected = !isPresetMode,
                    onClick = {
                        isPresetMode = false
                        selectedPreset = null
                        name = ""
                        shortCode = ""
                        iconAsset = ""
                        badgeColorHex = 0xFF3A455E
                        extensionsText = ""
                        emulatorPackage = ""
                    },
                    label = { Text("Personalizzata (Custom)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EasyAccent.copy(alpha = 0.25f),
                        selectedLabelColor = EasyAccent
                    )
                )
            }
        }
    }

    val presetSelectorSection: @Composable () -> Unit = {
        if (isPresetMode) {
            OutlinedButton(
                onClick = { showPresetPicker = true },
                modifier = Modifier.fillMaxWidth()
            ) {
                if (previewBitmap != null) {
                    Image(bitmap = previewBitmap, contentDescription = null, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = selectedPreset?.name ?: "Scegli la piattaforma",
                    color = if (selectedPreset != null) EasyTextPrimary else EasyTextSecondary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = EasyTextSecondary
                )
            }
        }
    }

    val iconAndNameSection: @Composable () -> Unit = {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.clickable { showIconPicker = true }
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(EasySurfaceVariant)
                        .border(1.dp, EasyAccent.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap,
                            contentDescription = "Cambia icona",
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier.size(42.dp)
                        )
                    } else {
                        Text(
                            text = shortCode.ifBlank { name.take(3).uppercase().ifBlank { "?" } },
                            color = EasyAccent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = "Icona",
                    color = EasyTextSecondary,
                    fontSize = 10.sp
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome piattaforma") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
    }

    val extensionsSection: @Composable () -> Unit = {
        OutlinedTextField(
            value = extensionsText,
            onValueChange = { extensionsText = it },
            label = { Text("Estensioni ROM (es. .gb, .zip, .7z)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
    }

    val romFolderSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Cartella ROM", color = EasyTextSecondary, fontSize = 12.sp)
            OutlinedButton(
                onClick = { folderPicker.launch(null) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (romFolderLabel.isNotBlank()) romFolderLabel else "Scegli cartella ROM…",
                    color = EasyTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                scanSubfolders = !scanSubfolders
                                if (!scanSubfolders) keepFolderStructure = false
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = scanSubfolders,
                            onCheckedChange = {
                                scanSubfolders = it
                                if (!it) keepFolderStructure = false
                            }
                        )
                        Text("Sottocartelle", color = EasyTextPrimary, fontSize = 12.sp, maxLines = 1)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (scanSubfolders) 1f else 0.45f)
                            .clickable(enabled = scanSubfolders) {
                                keepFolderStructure = !keepFolderStructure
                            },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = keepFolderStructure && scanSubfolders,
                            enabled = scanSubfolders,
                            onCheckedChange = { keepFolderStructure = it }
                        )
                        Text("Mantieni struttura", color = EasyTextPrimary, fontSize = 12.sp, maxLines = 1)
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            scanSubfolders = !scanSubfolders
                            if (!scanSubfolders) keepFolderStructure = false
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = scanSubfolders,
                        onCheckedChange = {
                            scanSubfolders = it
                            if (!it) keepFolderStructure = false
                        }
                    )
                    Text("Scansiona sottocartelle", color = EasyTextPrimary, fontSize = 13.sp)
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (scanSubfolders) 1f else 0.45f)
                        .clickable(enabled = scanSubfolders) {
                            keepFolderStructure = !keepFolderStructure
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = keepFolderStructure && scanSubfolders,
                        enabled = scanSubfolders,
                        onCheckedChange = { keepFolderStructure = it }
                    )
                    Text("Mantieni struttura cartelle", color = EasyTextPrimary, fontSize = 13.sp)
                }
            }
        }
    }

    val emulatorSection: @Composable () -> Unit = {
        val useRetroArchCore = emulatorPackage.startsWith("com.retroarch")
        val recCore = KnownEmulators.recommendedRetroArchCore(
            PlatformItem(id = 0, name = name, shortCode = shortCode)
        )
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                s.emulatorInstalledAppLabel,
                color = if (useRetroArchCore) EasyTextSecondary.copy(alpha = 0.5f) else EasyTextSecondary,
                fontSize = 12.sp
            )
            val matchedApp = installedApps.firstOrNull { it.packageName == emulatorPackage }
            val emuLabel = matchedApp?.label
                ?: KnownEmulators.presets.firstOrNull { it.packageName == emulatorPackage }?.name
                ?: emulatorPackage
            OutlinedButton(
                onClick = {
                    appSearchQuery = ""
                    showAppPicker = true
                },
                enabled = !useRetroArchCore,
                border = BorderStroke(
                    1.dp,
                    if (useRetroArchCore) EasyTextSecondary.copy(alpha = 0.15f) else EasyTextSecondary.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (!useRetroArchCore && matchedApp?.icon != null) {
                    Image(
                        bitmap = matchedApp.icon,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = if (useRetroArchCore) s.emulatorDisabledRetroArch else emuLabel.ifBlank { s.chooseEmulatorLabel },
                    color = when {
                        useRetroArchCore -> EasyTextSecondary.copy(alpha = 0.5f)
                        emuLabel.isNotBlank() -> EasyTextPrimary
                        else -> EasyTextSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (useRetroArchCore) EasyTextSecondary.copy(alpha = 0.4f) else EasyTextSecondary
                )
            }

            val toggleRetroArch: (Boolean) -> Unit = { checked ->
                if (checked) {
                    if (!emulatorPackage.startsWith("com.retroarch")) {
                        emulatorPackage = "com.retroarch.aarch64"
                    }
                    if (emulatorCustomPath.isBlank() && recCore.isNotBlank()) {
                        emulatorCustomPath = recCore
                    }
                } else {
                    if (emulatorPackage.startsWith("com.retroarch")) {
                        emulatorPackage = ""
                    }
                    emulatorCustomPath = ""
                }
            }

            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { toggleRetroArch(!useRetroArchCore) }
                    .padding(vertical = 2.dp)
            ) {
                Checkbox(
                    checked = useRetroArchCore,
                    onCheckedChange = toggleRetroArch
                )
                Text(
                    s.useRetroArchWithCore,
                    color = EasyTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            val activeCore = emulatorCustomPath.ifBlank { if (useRetroArchCore) recCore else "" }
            val matchedCore = KnownEmulators.retroArchCores.firstOrNull { it.coreFile == activeCore }
            OutlinedButton(
                onClick = {
                    coreSearchQuery = ""
                    showCorePicker = true
                },
                enabled = useRetroArchCore,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = when {
                        !useRetroArchCore -> s.checkAboveForCore
                        matchedCore != null -> matchedCore.label
                        activeCore.isNotBlank() -> activeCore
                        else -> s.chooseRetroArchCore
                    },
                    color = when {
                        !useRetroArchCore -> EasyTextSecondary.copy(alpha = 0.5f)
                        activeCore.isNotBlank() -> EasyTextPrimary
                        else -> EasyTextSecondary
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (useRetroArchCore) EasyTextSecondary else EasyTextSecondary.copy(alpha = 0.4f)
                )
            }
        }
    }

    val isAndroidAppsMode = emulatorPackage == "android.app" || selectedPreset?.emulatorPackage == "android.app"

    val doSave = {
        val parsedExts = extensionsText
            .split(',', ';', ' ')
            .map { it.trim().trimStart('.').lowercase() }
            .filter { it.isNotEmpty() }
        onSave(
            name,
            shortCode,
            iconAsset,
            badgeColorHex,
            parsedExts,
            romTreeUri,
            romFolderLabel,
            emulatorPackage,
            emulatorCustomPath.trim(),
            scanSubfolders,
            scanSubfolders && keepFolderStructure
        )
    }

    if (isLandscape) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = EasySurface,
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 740.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            if (initial == null) "Nuova Piattaforma" else "Modifica Piattaforma",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        modeChipsSection()
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            presetSelectorSection()
                            iconAndNameSection()
                            if (!isAndroidAppsMode) {
                                extensionsSection()
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isAndroidAppsMode) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = EasySurfaceVariant,
                                    border = BorderStroke(1.dp, Color(0xFF3DDC84).copy(alpha = 0.45f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Piattaforma App Android: premi Salva per scegliere dal drawer quali app o giochi installati sul dispositivo inserire.",
                                        color = EasyTextSecondary,
                                        fontSize = 13.sp,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                romFolderSection()
                                emulatorSection()
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text("Annulla", color = EasyTextSecondary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = doSave,
                            enabled = name.isNotBlank()
                        ) {
                            Text("Salva", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            containerColor = EasySurface,
            title = {
                Text(
                    if (initial == null) "Nuova Piattaforma" else "Modifica Piattaforma",
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    modeChipsSection()
                    presetSelectorSection()
                    iconAndNameSection()
                    if (isAndroidAppsMode) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = EasySurfaceVariant,
                            border = BorderStroke(1.dp, Color(0xFF3DDC84).copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Piattaforma App Android: premi Salva per scegliere dal drawer quali app o giochi installati sul dispositivo inserire.",
                                color = EasyTextSecondary,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    } else {
                        extensionsSection()
                        romFolderSection()
                        emulatorSection()
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = doSave,
                    enabled = name.isNotBlank()
                ) {
                    Text("Salva", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("Annulla", color = EasyTextSecondary)
                }
            }
        )
    }

    if (showIconPicker) {
        AlertDialog(
            onDismissRequest = { showIconPicker = false },
            containerColor = EasySurface,
            title = { Text("Scegli Icona", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { customIconPicker.launch(arrayOf("image/*")) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Scegli immagine dal dispositivo…", color = EasyTextPrimary)
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 64.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(240.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(PlatformPresets.all, key = { it.name }) { preset ->
                            val bmp = rememberAssetBitmap(preset.iconAsset)
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        if (iconAsset == preset.iconAsset) EasyAccent.copy(alpha = 0.25f)
                                        else EasySurfaceVariant
                                    )
                                    .clickable {
                                        iconAsset = preset.iconAsset
                                        showIconPicker = false
                                    }
                                    .padding(6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp,
                                        contentDescription = preset.name,
                                        contentScale = ContentScale.Fit,
                                        filterQuality = FilterQuality.High,
                                        modifier = Modifier.size(46.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showIconPicker = false }) {
                    Text("Chiudi", color = EasyTextSecondary)
                }
            }
        )
    }

    if (showPresetPicker) {
        AlertDialog(
            onDismissRequest = { showPresetPicker = false },
            containerColor = EasySurface,
            title = { Text("Scegli Piattaforma", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(PlatformPresets.all) { preset ->
                        val bmp = rememberAssetBitmap(preset.iconAsset)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EasySurfaceVariant)
                                .clickable {
                                    selectedPreset = preset
                                    name = preset.name
                                    shortCode = preset.shortCode
                                    iconAsset = preset.iconAsset
                                    badgeColorHex = preset.badgeColorHex
                                    extensionsText = preset.romExtensions.joinToString(", ") { ".$it" }
                                    emulatorPackage = preset.emulatorPackage
                                    emulatorCustomPath = if (preset.emulatorPackage.startsWith("com.retroarch")) {
                                        KnownEmulators.recommendedRetroArchCore(
                                            PlatformItem(id = 0, name = preset.name, shortCode = preset.shortCode)
                                        )
                                    } else {
                                        ""
                                    }
                                    showPresetPicker = false
                                }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (bmp != null) {
                                Image(bitmap = bmp, contentDescription = preset.name, modifier = Modifier.size(34.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(preset.name, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text(
                                    preset.romExtensions.joinToString(", ") { ".$it" },
                                    color = EasyTextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPresetPicker = false }) {
                    Text("Chiudi", color = EasyTextSecondary)
                }
            }
        )
    }

    if (showAppPicker) {
        val filteredApps = remember(installedApps, appSearchQuery) {
            val q = appSearchQuery.trim()
            if (q.isEmpty()) installedApps
            else installedApps.filter {
                it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showAppPicker = false },
            containerColor = EasySurface,
            title = { Text("Scegli App / Emulatore", color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = appSearchQuery,
                        onValueChange = { appSearchQuery = it },
                        label = { Text("Cerca app installata…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { appInfo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EasySurfaceVariant)
                                    .clickable {
                                        emulatorPackage = appInfo.packageName
                                        if (appInfo.packageName.startsWith("com.retroarch")) {
                                            if (emulatorCustomPath.isBlank()) {
                                                emulatorCustomPath = KnownEmulators.recommendedRetroArchCore(
                                                    PlatformItem(id = 0, name = name, shortCode = shortCode)
                                                )
                                            }
                                        } else {
                                            emulatorCustomPath = ""
                                        }
                                        showAppPicker = false
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (appInfo.icon != null) {
                                    Image(bitmap = appInfo.icon, contentDescription = appInfo.label, modifier = Modifier.size(34.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appInfo.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(appInfo.packageName, color = EasyTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPicker = false }) {
                    Text("Chiudi", color = EasyTextSecondary)
                }
            }
        )
    }

    if (showCorePicker) {
        val baseCores = remember(shortCode, isPresetMode, initial) {
            val isCustom = !isPresetMode && initial == null
            KnownEmulators.coresForPlatform(shortCode, isCustom = isCustom)
        }
        val filteredCores = remember(coreSearchQuery, baseCores) {
            val q = coreSearchQuery.trim()
            if (q.isEmpty()) baseCores
            else baseCores.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.coreFile.contains(q, ignoreCase = true) ||
                    it.systems.contains(q, ignoreCase = true)
            }
        }
        AlertDialog(
            onDismissRequest = { showCorePicker = false },
            containerColor = EasySurface,
            title = { Text(s.chooseRetroArchCore, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = coreSearchQuery,
                        onValueChange = { coreSearchQuery = it },
                        label = { Text(s.searchCoreHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(320.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredCores, key = { it.coreFile }) { core ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EasySurfaceVariant)
                                    .clickable {
                                        emulatorCustomPath = core.coreFile
                                        showCorePicker = false
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(core.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text("${core.systems} • ${core.coreFile}", color = EasyTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCorePicker = false }) {
                    Text("Chiudi", color = EasyTextSecondary)
                }
            }
        )
    }
}

private data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?
)

private fun queryInstalledLauncherApps(context: android.content.Context): List<InstalledAppInfo> {
    val pm = context.packageManager
    val mainIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val resolved = pm.queryIntentActivities(mainIntent, 0)
    val knownSet = KnownEmulators.presets.map { it.packageName }.toSet()
    val seen = HashSet<String>()
    val out = mutableListOf<InstalledAppInfo>()
    for (ri in resolved) {
        val pkg = ri.activityInfo?.packageName ?: continue
        if (pkg == context.packageName || !seen.add(pkg)) continue
        val label = ri.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
        val icon = runCatching {
            ri.loadIcon(pm).toBitmap(width = 144, height = 144).asImageBitmap()
        }.getOrNull()
        out += InstalledAppInfo(label = label, packageName = pkg, icon = icon)
    }
    return out.sortedWith(
        compareByDescending<InstalledAppInfo> { it.packageName in knownSet }
            .thenBy { it.label.lowercase() }
    )
}
