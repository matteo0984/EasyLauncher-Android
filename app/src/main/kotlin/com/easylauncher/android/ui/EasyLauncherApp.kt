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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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


internal sealed interface LauncherScreen {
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
    var startupUpdateInfo by remember { mutableStateOf<com.easylauncher.android.data.AppUpdateInfo?>(null) }
    LaunchedEffect(Unit) {
        delay(100)
        hostView.requestFocus()
        resumeFocusTick++
        delay(2500)
        val upd = runCatching { com.easylauncher.android.data.AppUpdater.checkForUpdates() }.getOrNull()
        if (upd != null) startupUpdateInfo = upd
    }
    if (startupUpdateInfo != null) {
        AppUpdateDialog(
            info = startupUpdateInfo!!,
            onDismiss = { startupUpdateInfo = null }
        )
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
                    val keys = repo.state.value.apiKeys
                    if (keys.hasRetroAchievements()) {
                        val playedGame = repo.state.value.games.firstOrNull { it.id == session.first }
                        val playedPlat = playedGame?.let { pg -> repo.state.value.platforms.firstOrNull { it.id == pg.platformId } }
                        val isRaCompat = playedGame != null && ((playedGame.raGameId ?: 0) > 0 || playedGame.raAchievementsTotal > 0)
                        if (playedGame != null && playedPlat?.shortCode != "AND" && isRaCompat) {
                            scope.launch {
                                val res = com.easylauncher.android.data.RetroAchievementsClient.fetchGameProgress(
                                    context = context,
                                    username = keys.raUsername,
                                    apiKey = keys.raApiKey,
                                    platformName = playedPlat?.name.orEmpty(),
                                    title = playedGame.title,
                                    romUri = playedGame.romUri,
                                    knownRaId = playedGame.raGameId
                                )
                                if (res != null) {
                                    repo.updateGameRetroAchievements(playedGame.id, res.raGameId, res.total, res.unlocked)
                                }
                            }
                        }
                    }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showScanPlatformsDialog by remember { mutableStateOf(false) }
    var showControllerSettingsDialog by remember { mutableStateOf(false) }
    var showRaSettingsDialog by remember { mutableStateOf(false) }
    var showImportWindowsDialog by remember { mutableStateOf(false) }
    var showHiddenGamesDialog by remember { mutableStateOf(false) }
    var showRandomGameDialog by remember { mutableStateOf(false) }
    var showAppDrawerDialog by remember { mutableStateOf(false) }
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
        }
    }
    var showApiKeysDialog by remember { mutableStateOf(false) }
    var showPlatformSortDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var isReorderingPlatforms by remember { mutableStateOf(false) }
    var portraitColumns by remember { mutableStateOf(2) }
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactLandscape = isLandscape && cfg.screenWidthDp < 600
    var landscapeColumns by remember(isCompactLandscape) { mutableStateOf(if (isCompactLandscape) 3 else 4) }
    val viewPrefs = remember(context) { context.getSharedPreferences("easylauncher_ui_prefs", android.content.Context.MODE_PRIVATE) }
    var isListView by remember { mutableStateOf(viewPrefs.getBoolean("section_list_view", false)) }
    var editingPlatform by remember { mutableStateOf<PlatformItem?>(null) }
    var androidAppsPickerPlatformId by remember { mutableStateOf<Long?>(null) }
    val minCols = when {
        isCompactLandscape -> 3
        isLandscape -> 4
        else -> 2
    }
    val maxCols = when {
        isCompactLandscape -> 6
        isLandscape -> 8
        else -> 4
    }
    val currentColumns = if (isLandscape) landscapeColumns.coerceIn(minCols, maxCols) else portraitColumns.coerceIn(minCols, maxCols)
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
                        if (isLandscape) landscapeColumns = (landscapeColumns + 1).coerceIn(minCols, maxCols)
                        else portraitColumns = (portraitColumns + 1).coerceIn(2, 4)
                        true
                    } else false
                }
                code == ctrl.keyCodeFor(ControllerAction.ZOOM_FEWER_COLS) -> {
                    if (screen !is LauncherScreen.GameDetail && !(screen is LauncherScreen.Section && isListView)) {
                        if (isLandscape) landscapeColumns = (landscapeColumns - 1).coerceIn(minCols, maxCols)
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
                    val cur = screen
                    if (cur is LauncherScreen.Section && !(cur.isFavorites && cur.favFolderId == null)) {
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
                showFilters = (screen as? LauncherScreen.Section)?.let { !(it.isFavorites && it.favFolderId == null) } == true,
                activeFiltersCount = (if (gameSortMode != "title") 1 else 0) + filterGenres.size,
                onFiltersClick = { showFiltersDialog = true },
                showRandom = screen is LauncherScreen.Platforms,
                onRandomClick = { showRandomGameDialog = true },
                showAppDrawer = screen is LauncherScreen.Platforms,
                onAppDrawerClick = { showAppDrawerDialog = true },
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
                    if (isLandscape) landscapeColumns = newCols.coerceIn(minCols, maxCols)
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
            AnimatedContent(
                targetState = screen,
                contentKey = { sc ->
                    when (sc) {
                        LauncherScreen.Platforms -> "platforms"
                        is LauncherScreen.Section -> "section_${sc.platformId}_${sc.isFavorites}_${sc.favFolderId}"
                        is LauncherScreen.GameDetail -> "detail_${sc.gameId}"
                    }
                },
                transitionSpec = {
                    fun depth(sc: LauncherScreen): Int = when (sc) {
                        LauncherScreen.Platforms -> 0
                        is LauncherScreen.Section -> 1
                        is LauncherScreen.GameDetail -> 2
                    }
                    val dFrom = depth(initialState)
                    val dTo = depth(targetState)
                    if (dTo > dFrom) {
                        (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 14 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { -it / 16 })
                    } else if (dTo < dFrom) {
                        (fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 14 }) togetherWith
                            (fadeOut(tween(160)) + slideOutHorizontally(tween(160)) { it / 16 })
                    } else {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                    }
                },
                label = "screen_transition"
            ) { cur ->
            when (cur) {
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
                            apiKeys = lib.apiKeys,
                            resumeFocusTick = resumeFocusTick,
                            onToggleFavorite = { favPickerGameId = game.id },
                            onUpdateDescription = { newDesc -> repo.updateGameDescription(game.id, newDesc) },
                            onResetStats = { repo.resetGamePlayStats(game.id) },
                            onUpdateStatus = { newStatus -> repo.setGameStatus(game.id, newStatus) },
                            onUpdateRetroAchievements = { raId, total, unlocked ->
                                repo.updateGameRetroAchievements(game.id, raId, total, unlocked)
                            },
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
                            val isBannerFirstScan = scrapeStatus.currentTitle.startsWith("__FIRST_SCAN_")
                            Text(
                                text = if (isBannerFirstScan) "${s.firstScanHeaderTitle} (${scrapeStatus.percent}%)" else "${s.downloadingCoversPct(scrapeStatus.percent)} (${scrapeStatus.current}/${scrapeStatus.total})",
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
                            progress = { (scrapeStatus.percent / 100f).coerceIn(0f, 1f) },
                            color = EasyAccent,
                            trackColor = EasySurfaceVariant,
                            gapSize = 0.dp,
                            drawStopIndicator = {},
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
        val platObj = lib.platforms.firstOrNull { it.id == game.platformId }
        val platName = platObj?.name.orEmpty()
        EditGameMetadataDialog(
            game = game,
            platformName = platName,
            platform = platObj,
            onDismiss = { editMetadataTarget = null },
            onSave = { title, year, genre, dev, pub, players, rating, desc, coverPath, logoPath, logoCrop, ssPaths, vidUrl, vidPath, customEmuPkg, customEmuCore ->
                repo.updateGameMetadata(
                    gameId = game.id,
                    title = title,
                    releaseYear = year,
                    genre = genre,
                    developer = dev,
                    publisher = pub,
                    players = players,
                    rating = rating,
                    description = desc,
                    coverPath = coverPath,
                    logoPath = logoPath,
                    logoCrop = logoCrop,
                    screenshotPaths = ssPaths,
                    videoUrl = vidUrl,
                    videoPath = vidPath,
                    customEmulatorPackage = customEmuPkg,
                    customEmulatorCore = customEmuCore
                )
                editMetadataTarget = null
                scope.launch {
                    snackbarHostState.showSnackbar("Metadati aggiornati")
                }
            }
        )
    }

    if (showCreateFavFolderDialog) {
        CreateFavoriteFolderDialog(
            onDismiss = { showCreateFavFolderDialog = false },
            onCreate = { folderName ->
                val createdId = repo.createFavoriteFolder(folderName)
                showCreateFavFolderDialog = false
                if (createdId != null) {
                    scope.launch {
                        snackbarHostState.showSnackbar("Cartella \"${folderName.trim()}\" creata")
                    }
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
                showScanPlatformsDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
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
            },
            onOpenRetroAchievements = {
                showRaSettingsDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            },
            onOpenImportWindows = {
                showImportWindowsDialog = true
                scope.launch {
                    delay(90)
                    showSettingsDialog = false
                }
            }
        )
    }

    if (showRaSettingsDialog) {
        RetroAchievementsSettingsDialog(
            initial = lib.apiKeys,
            platforms = lib.platforms,
            games = lib.games,
            onApplyScanResults = { updates ->
                repo.updateGamesRetroAchievementsBatch(updates)
            },
            onDismiss = { showRaSettingsDialog = false },
            onSave = { raUser, raKey ->
                repo.saveApiKeys(lib.apiKeys.copy(raUsername = raUser, raApiKey = raKey))
                showRaSettingsDialog = false
            }
        )
    }

    if (showImportWindowsDialog) {
        ImportFromWindowsDialog(
            repo = repo,
            onDismiss = { showImportWindowsDialog = false }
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

    if (showAppDrawerDialog) {
        AllAndroidAppsDrawerDialog(
            onDismiss = { showAppDrawerDialog = false },
            onLaunchApp = { app ->
                showAppDrawerDialog = false
                runCatching {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                    if (launchIntent != null) {
                        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(launchIntent)
                    }
                }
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

    if (showScanPlatformsDialog) {
        ScanPlatformsDialog(
            platforms = lib.platforms,
            onStartScan = { selectedIds ->
                showScanPlatformsDialog = false
                isSyncingPlatforms = true
                scope.launch {
                    val results = withContext(Dispatchers.IO) {
                        repo.syncAllPlatformRoms(context, selectedIds)
                    }
                    isSyncingPlatforms = false
                    syncResultsDialog = results
                }
            },
            onDismiss = { showScanPlatformsDialog = false }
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
            },
            onStartScrape = { selectedPlatformIds, overwrite, clearBefore, scrapeOpts ->
                showScrapeProgressDialog = true
                CoverScrapeService.start(context, selectedPlatformIds, overwrite, clearBefore, scrapeOpts)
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
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { /* Usa il pulsante Continua in background */ },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Surface(
                color = EasySurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth(if (isLandscape) 0.86f else 0.92f)
                    .widthIn(max = 500.dp)
                    .heightIn(max = (cfg.screenHeightDp * 0.90f).dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = s.downloadCoversTitle,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${scrapeStatus.percent}%",
                            color = EasyAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (scrapeStatus.total <= 0) {
                            LinearProgressIndicator(
                                color = EasyAccent,
                                trackColor = EasySurfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                            )
                        } else {
                            LinearProgressIndicator(
                                progress = { (scrapeStatus.percent / 100f).coerceIn(0f, 1f) },
                                color = EasyAccent,
                                trackColor = EasySurfaceVariant,
                                gapSize = 0.dp,
                                drawStopIndicator = {},
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp))
                            )
                        }
                        val isFirstScanMsg = scrapeStatus.currentTitle.startsWith("__FIRST_SCAN_")
                        Text(
                            text = if (isFirstScanMsg) s.firstScanHeaderTitle else s.downloadProgressStats(scrapeStatus.current, scrapeStatus.total, scrapeStatus.downloaded),
                            color = EasyTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = if (scrapeStatus.etaText.isNotBlank()) s.etaRemainingLabel(scrapeStatus.etaText) else " ",
                            color = EasyAccent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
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
                            text = displayStatus.ifBlank { " " },
                            color = EasyTextSecondary,
                            fontSize = 12.sp,
                            minLines = 2,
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = {
                                CoverScrapeService.cancel(context)
                                showScrapeProgressDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93B3B))
                        ) {
                            Text(s.stop, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { showScrapeProgressDialog = false }
                        ) {
                            Text(s.continueInBackground, color = EasyTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    coverSummaryDialog?.let { summary ->
        val fieldLabels = linkedMapOf(
            "cover" to s.scrapeOptCovers,
            "logo" to s.scrapeOptLogo,
            "description" to s.descriptionPlot,
            "genre" to s.genreLabel,
            "releaseYear" to s.yearLabel,
            "developer" to s.developerLabel,
            "publisher" to s.publisherLabel,
            "players" to s.playersLabel,
            "rating" to s.ratingLabel,
            "screenshots" to s.scrapeOptScreenshots,
            "videoLink" to s.scrapeOptVideoLink,
            "videoFile" to s.scrapeOptVideoDownload
        )
        AlertDialog(
            onDismissRequest = {
                coverSummaryDialog = null
                CoverScrapeService.clearSummary()
            },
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
                        summary.missingCounts.forEach { (key, cnt) ->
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
                                summary.missingCounts.forEach { (k, cnt) ->
                                    appendLine("- ${fieldLabels[k] ?: k}: $cnt")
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
                Button(onClick = {
                    coverSummaryDialog = null
                    CoverScrapeService.clearSummary()
                }) {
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
            onSave = { name, shortCode, iconAsset, badgeColorHex, exts, romUri, romLabel, emuPkg, emuCustom, scanSub, keepStruct, vidMode ->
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
                    keepFolderStructure = keepStruct,
                    videoStorageMode = vidMode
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

