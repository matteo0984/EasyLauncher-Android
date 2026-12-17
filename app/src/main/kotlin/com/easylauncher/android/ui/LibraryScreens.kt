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


@Composable
internal fun PlatformsGridScreen(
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
internal fun SectionTileCard(
    title: String,
    subtitle: String,
    badgeText: String,
    badgeColor: Color,
    iconAsset: String,
    isStar: Boolean,
    highlightBorder: Boolean = false,
    coverAspectRatio: Float? = null,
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
    if (coverAspectRatio != null) {
        Column(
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
                border = if (isFocused || highlightBorder) {
                    BorderStroke(2.5.dp, EasyAccent)
                } else {
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.10f))
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (iconBitmap != null) Color.Transparent else badgeColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            isStar -> Icon(Icons.Default.Star, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(30.dp))
                            iconBitmap != null -> Image(
                                bitmap = iconBitmap,
                                contentDescription = title,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier.size(52.dp)
                            )
                            else -> Text(
                                text = badgeText,
                                color = badgeColor,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        color = EasyTextSecondary,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                text = title,
                color = EasyTextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            )
        }
        return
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
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isCompactTile = maxWidth < 125.dp
            val tilePad = if (isCompactTile) 8.dp else 14.dp
            val iconBoxSize = if (isCompactTile) 48.dp else 64.dp
            val iconImgSize = if (isCompactTile) 44.dp else 60.dp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(tilePad),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(iconBoxSize)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (iconBitmap != null) Color.Transparent else badgeColor.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isStar -> Icon(Icons.Default.Star, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(if (isCompactTile) 26.dp else 34.dp))
                        iconBitmap != null -> Image(
                            bitmap = iconBitmap,
                            contentDescription = title,
                            contentScale = ContentScale.Fit,
                            filterQuality = FilterQuality.High,
                            modifier = Modifier.size(iconImgSize)
                        )
                        else -> Text(
                            text = badgeText,
                            color = badgeColor,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = if (isCompactTile) 15.sp else 18.sp
                        )
                    }
                }
                Spacer(Modifier.height(if (isCompactTile) 6.dp else 10.dp))
                Text(
                    text = title,
                    color = EasyTextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isCompactTile) 12.sp else 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = EasyTextSecondary,
                    fontSize = if (isCompactTile) 10.sp else 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}


@Composable
internal fun SectionGridScreen(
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
            "recent" -> genreFiltered.sortedWith(
                compareByDescending<GameItem> { it.lastPlayedAt }
                    .thenByDescending { it.playCount }
                    .thenBy { it.title.lowercase() }
            )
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
        if (showFavFolders) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, top = 0.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onCreateFavFolder,
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(34.dp)
                ) {
                    Icon(Icons.Default.CreateNewFolder, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(s.newFavFolder, color = EasyTextPrimary, fontSize = 12.5.sp)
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
                contentPadding = PaddingValues(
                    start = 10.dp,
                    end = 10.dp,
                    top = if (showFavFolders) 4.dp else 12.dp,
                    bottom = 36.dp
                ),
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
                val rootSpPlat = resolveRootPlatform(lib.platforms, sp.id)
                SectionTileCard(
                    title = sp.name,
                    subtitle = LocalAppStrings.current.gamesCount(cnt),
                    badgeText = sp.shortCode.ifEmpty { sp.name.take(3).uppercase() },
                    badgeColor = Color(sp.badgeColorHex),
                    iconAsset = sp.iconAsset,
                    isStar = false,
                    coverAspectRatio = platformCoverAspectRatio(rootSpPlat ?: sp),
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
internal fun FolderTileCard(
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
internal fun FolderListRow(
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
internal fun SectionListRow(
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
internal fun GameListRow(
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


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun GameCoverCard(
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
                if (game.raAchievementsTotal > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xC20B101B))
                            .border(1.dp, EasyAccent.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "🏆 ${game.raAchievementsUnlocked}/${game.raAchievementsTotal}",
                            color = EasyAccent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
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

