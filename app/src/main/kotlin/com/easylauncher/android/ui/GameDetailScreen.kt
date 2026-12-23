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
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.Close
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


@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun GameDetailScreen(
    game: GameItem,
    platform: PlatformItem?,
    language: AppLanguage = AppLanguage.EN,
    apiKeys: ScrapingApiKeys = ScrapingApiKeys(),
    resumeFocusTick: Int = 0,
    onToggleFavorite: () -> Unit,
    onUpdateDescription: (String) -> Unit = {},
    onResetStats: () -> Unit = {},
    onUpdateStatus: (com.easylauncher.android.data.GameStatus) -> Unit = {},
    onUpdateRetroAchievements: (Int, Int, Int) -> Unit = { _, _, _ -> },
    onLaunch: (String?) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isTranslating by remember(game.id) { mutableStateOf(false) }
    var showResetConfirm by remember(game.id) { mutableStateOf(false) }
    var isSyncingRa by remember(game.id) { mutableStateOf(false) }
    var raProgress by remember(game.id) { mutableStateOf<com.easylauncher.android.data.RaGameProgress?>(null) }
    var showRaDialog by remember(game.id) { mutableStateOf(false) }
    var raTranslations by remember(game.id) { mutableStateOf<Map<String, List<Pair<String, String>>>>(emptyMap()) }
    var showRaTranslated by remember(game.id) { mutableStateOf(false) }
    var isTranslatingRa by remember(game.id) { mutableStateOf(false) }
    var raErrorMsg by remember(game.id) { mutableStateOf<String?>(null) }
    var showRaNotConfigured by remember(game.id) { mutableStateOf(false) }
    LaunchedEffect(game.id, apiKeys.raUsername, apiKeys.raApiKey) {
        if (apiKeys.hasRetroAchievements() && platform?.shortCode != "AND" && game.raAchievementsTotal == 0 && !isSyncingRa) {
            isSyncingRa = true
            val res = com.easylauncher.android.data.RetroAchievementsClient.fetchGameProgress(
                context = context,
                username = apiKeys.raUsername,
                apiKey = apiKeys.raApiKey,
                platformName = platform?.name.orEmpty(),
                title = game.title,
                romUri = game.romUri,
                knownRaId = game.raGameId
            )
            isSyncingRa = false
            if (res != null) {
                raProgress = res
                onUpdateRetroAchievements(res.raGameId, res.total, res.unlocked)
            }
        }
    }
    LaunchedEffect(game.id, apiKeys.raUsername, apiKeys.raApiKey) {
        if (apiKeys.hasRetroAchievements() && platform?.shortCode != "AND" && game.raAchievementsTotal == 0 && !isSyncingRa) {
            isSyncingRa = true
            val res = com.easylauncher.android.data.RetroAchievementsClient.fetchGameProgress(
                context = context,
                username = apiKeys.raUsername,
                apiKey = apiKeys.raApiKey,
                platformName = platform?.name.orEmpty(),
                title = game.title,
                romUri = game.romUri,
                knownRaId = game.raGameId
            )
            isSyncingRa = false
            if (res != null) {
                raProgress = res
                onUpdateRetroAchievements(res.raGameId, res.total, res.unlocked)
            }
        }
    }
    var selectedDiscIdx by remember(game.id) { mutableStateOf(0) }
    val selectedDiscUri = game.extraDiscs.getOrNull(selectedDiscIdx)?.uri
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val detailCover = rememberFileBitmap(game.coverPath)
    var showZoomedCover by remember(game.id) { mutableStateOf(false) }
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
        Column(
            modifier = boxMod,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(detailRatio)
                    .clip(RoundedCornerShape(12.dp))
                    .then(
                        if (detailCover != null) {
                            Modifier.clickable { showZoomedCover = true }
                        } else {
                            Modifier
                        }
                    )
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
            if (detailCover != null) {
                Text(
                    text = s.tapToZoomHint,
                    color = EasyTextSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                detailRow(s.publisherLabel, game.publisher.ifBlank { "-" })
                detailRow(s.playersLabel, game.players.ifBlank { "-" })
                detailRow(s.ratingLabel, if (game.rating > 0.0) String.format(java.util.Locale.US, "%.1f / 5", game.rating) else "-")
                val statusText = when (game.status) {
                    com.easylauncher.android.data.GameStatus.NONE -> s.statusNone
                    com.easylauncher.android.data.GameStatus.TO_PLAY -> s.statusToPlay
                    com.easylauncher.android.data.GameStatus.IN_PROGRESS -> s.statusInProgress
                    com.easylauncher.android.data.GameStatus.COMPLETED -> s.statusCompleted
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(s.statusLabel, color = EasyTextSecondary, fontSize = 13.sp)
                    Surface(
                        color = if (game.status != com.easylauncher.android.data.GameStatus.NONE) EasyAccent.copy(alpha = 0.16f) else EasySurfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (game.status != com.easylauncher.android.data.GameStatus.NONE) EasyAccent.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.12f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val entries = com.easylauncher.android.data.GameStatus.entries
                                val next = entries[(entries.indexOf(game.status) + 1) % entries.size]
                                onUpdateStatus(next)
                            }
                    ) {
                        Text(
                            text = statusText,
                            color = if (game.status != com.easylauncher.android.data.GameStatus.NONE) EasyAccent else EasyTextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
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
                if (platform?.shortCode != "AND") {
                    val raCompatible = (game.raGameId ?: 0) > 0 || game.raAchievementsTotal > 0
                    if (raCompatible) {
                    val raTotal = raProgress?.total ?: game.raAchievementsTotal
                    val raUnlocked = raProgress?.unlocked ?: game.raAchievementsUnlocked
                    val raPct = if (raTotal > 0) ((raUnlocked * 100.0 / raTotal).toInt().coerceIn(0, 100)) else 0
                    val raText = if (raTotal > 0) "🏆 ${s.raProgressFmt(raUnlocked, raTotal, raPct)}" else "-"
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
                    Spacer(Modifier.height(2.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.raTitle, color = EasyTextSecondary, fontSize = 13.sp)
                        Text(
                            text = if (isSyncingRa) s.raSyncing else raText,
                            color = if (raTotal > 0) EasyAccent else EasyTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!apiKeys.hasRetroAchievements()) {
                                    showRaNotConfigured = true
                                    return@OutlinedButton
                                }
                                if (isSyncingRa) return@OutlinedButton
                                isSyncingRa = true
                                raErrorMsg = null
                                scope.launch {
                                    val res = com.easylauncher.android.data.RetroAchievementsClient.fetchGameProgress(
                                        context = context,
                                        username = apiKeys.raUsername,
                                        apiKey = apiKeys.raApiKey,
                                        platformName = platform?.name.orEmpty(),
                                        title = game.title,
                                        romUri = game.romUri,
                                        knownRaId = game.raGameId
                                    )
                                    isSyncingRa = false
                                    if (res != null) {
                                        raProgress = res
                                        onUpdateRetroAchievements(res.raGameId, res.total, res.unlocked)
                                    } else {
                                        onUpdateRetroAchievements(0, 0, 0)
                                        raErrorMsg = s.raNotFound
                                    }
                                }
                            },
                            enabled = !isSyncingRa,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                if (isSyncingRa) s.raSyncing else s.raSyncBtn,
                                color = EasyTextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                if (raProgress != null) {
                                    showRaDialog = true
                                } else if (!apiKeys.hasRetroAchievements()) {
                                    showRaNotConfigured = true
                                } else if (!isSyncingRa) {
                                    isSyncingRa = true
                                    raErrorMsg = null
                                    scope.launch {
                                        val res = com.easylauncher.android.data.RetroAchievementsClient.fetchGameProgress(
                                            context = context,
                                            username = apiKeys.raUsername,
                                            apiKey = apiKeys.raApiKey,
                                            platformName = platform?.name.orEmpty(),
                                            title = game.title,
                                            romUri = game.romUri,
                                            knownRaId = game.raGameId
                                        )
                                        isSyncingRa = false
                                        if (res != null) {
                                            raProgress = res
                                            onUpdateRetroAchievements(res.raGameId, res.total, res.unlocked)
                                            showRaDialog = true
                                        } else {
                                            onUpdateRetroAchievements(0, 0, 0)
                                            raErrorMsg = s.raNotFound
                                        }
                                    }
                                }
                            },
                            enabled = raTotal > 0 || raProgress != null,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (raTotal > 0 || raProgress != null) Color.White.copy(alpha = 0.25f) else EasyTextSecondary.copy(alpha = 0.2f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(
                                s.raViewBtn,
                                color = if (raTotal > 0 || raProgress != null) EasyTextPrimary else EasyTextSecondary.copy(alpha = 0.45f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (raErrorMsg != null) {
                        Text(raErrorMsg!!, color = Color(0xFFEF5350), fontSize = 11.sp)
                    }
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

    if (showRaNotConfigured) {
        AlertDialog(
            onDismissRequest = { showRaNotConfigured = false },
            containerColor = EasySurface,
            title = { Text(s.raTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(s.raNotConfigured, color = EasyTextSecondary, fontSize = 13.sp) },
            confirmButton = {
                Button(onClick = { showRaNotConfigured = false }) {
                    Text(s.ok)
                }
            }
        )
    }

    if (showRaDialog && raProgress != null) {
        val prog = raProgress!!
        val pct = if (prog.total > 0) ((prog.unlocked * 100.0 / prog.total).toInt().coerceIn(0, 100)) else 0
        val canTranslateRa = language.code != "en" && prog.achievements.isNotEmpty()
        val cachedRaTr = raTranslations[language.code]
        val activeRaPairs = if (showRaTranslated && cachedRaTr != null) cachedRaTr else null
        AlertDialog(
            onDismissRequest = { showRaDialog = false },
            containerColor = EasySurface,
            title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("${s.raTitle} — ${prog.title}", color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(s.raProgressFmt(prog.unlocked, prog.total, pct), color = EasyAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(prog.achievements.size, key = { prog.achievements[it].id }) { idx ->
                        val ach = prog.achievements[idx]
                        val dispTitle = activeRaPairs?.getOrNull(idx)?.first?.ifBlank { ach.title } ?: ach.title
                        val dispDesc = activeRaPairs?.getOrNull(idx)?.second?.ifBlank { ach.description } ?: ach.description
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (ach.unlocked) EasyAccent.copy(alpha = 0.14f) else EasyBg.copy(alpha = 0.65f))
                                .border(1.dp, if (ach.unlocked) EasyAccent.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(if (ach.unlocked) "🏆" else "🔒", fontSize = 15.sp)
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        dispTitle,
                                        color = if (ach.unlocked) EasyTextPrimary else EasyTextSecondary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        s.raPointsFmt(ach.points),
                                        color = if (ach.unlocked) EasyAccent else EasyTextSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(start = 6.dp)
                                    )
                                }
                                if (dispDesc.isNotBlank()) {
                                    Text(
                                        dispDesc,
                                        color = EasyTextSecondary,
                                        fontSize = 11.5.sp,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            },
            dismissButton = if (canTranslateRa) {
                {
                    OutlinedButton(
                        enabled = !isTranslatingRa,
                        onClick = {
                            if (cachedRaTr != null) {
                                showRaTranslated = !showRaTranslated
                            } else {
                                isTranslatingRa = true
                                val achs = prog.achievements
                                scope.launch(Dispatchers.IO) {
                                    val flatInputs = mutableListOf<String>()
                                    achs.forEach { a ->
                                        flatInputs += a.title
                                        flatInputs += a.description
                                    }
                                    val translatedFlat = CoverScraper.translateBatchWithGoogle(flatInputs, language.code)
                                    withContext(Dispatchers.Main) {
                                        isTranslatingRa = false
                                        if (translatedFlat != null && translatedFlat.size == flatInputs.size) {
                                            val pairs = achs.indices.map { i ->
                                                val trTitle = translatedFlat[i * 2].ifBlank { achs[i].title }
                                                val trDesc = translatedFlat[i * 2 + 1].ifBlank { achs[i].description }
                                                trTitle to trDesc
                                            }
                                            raTranslations = raTranslations + (language.code to pairs)
                                            showRaTranslated = true
                                        }
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = if (!isTranslatingRa) 0.6f else 0.25f)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Icon(
                            Icons.Default.Language,
                            contentDescription = null,
                            tint = if (!isTranslatingRa) EasyAccent else EasyTextSecondary.copy(alpha = 0.4f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when {
                                isTranslatingRa -> s.translating
                                showRaTranslated && cachedRaTr != null -> s.restoreOriginalButton
                                else -> s.translateButton
                            },
                            color = if (!isTranslatingRa) EasyTextPrimary else EasyTextSecondary.copy(alpha = 0.4f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            } else null,
            confirmButton = {
                TextButton(onClick = { showRaDialog = false }) {
                    Text(s.close, color = EasyAccent, fontWeight = FontWeight.Bold)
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
                        var preTranslateDesc by remember(game.id) { mutableStateOf<String?>(null) }
                        val alreadyInTargetLang = remember(cleanDesc, language) {
                            CoverScraper.isTextInLanguage(cleanDesc, language.code)
                        }
                        val hasPrevious = preTranslateDesc != null
                        val canClick = !isTranslating && (hasPrevious || !alreadyInTargetLang)
                        OutlinedButton(
                            enabled = canClick,
                            onClick = {
                                if (hasPrevious) {
                                    onUpdateDescription(preTranslateDesc!!)
                                    preTranslateDesc = null
                                } else {
                                    val before = cleanDesc
                                    isTranslating = true
                                    scope.launch(Dispatchers.IO) {
                                        val res = CoverScraper.translateWithGoogle(before, language.code)
                                        withContext(Dispatchers.Main) {
                                            isTranslating = false
                                            if (res != null) {
                                                val (translated, detectedLang) = res
                                                if ((detectedLang != language.code && translated.isNotBlank()) ||
                                                    (translated.isNotBlank() && translated != before)
                                                ) {
                                                    preTranslateDesc = before
                                                    onUpdateDescription(translated)
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(
                                1.dp,
                                if (canClick) EasyAccent.copy(alpha = 0.6f) else EasyTextSecondary.copy(alpha = 0.25f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                Icons.Default.Language,
                                contentDescription = null,
                                tint = if (canClick) EasyAccent else EasyTextSecondary.copy(alpha = 0.38f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = when {
                                    isTranslating -> s.translating
                                    hasPrevious -> s.restoreOriginalButton
                                    else -> s.translateButton
                                },
                                color = if (canClick) EasyTextPrimary else EasyTextSecondary.copy(alpha = 0.38f),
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

    val existingScreenshots = remember(game.id, game.screenshotPaths) {
        game.screenshotPaths.filter { java.io.File(it).exists() }
    }
    val resolvedVideoSource = remember(game.id, game.videoPath, game.videoUrl, platform?.videoStorageMode) {
        val localUri = game.videoPath
            .takeIf { it.isNotBlank() && java.io.File(it).exists() }
            ?.let { android.net.Uri.fromFile(java.io.File(it)).toString() }
        val linkUrl = game.videoUrl.takeIf { it.isNotBlank() }
        if (platform?.videoStorageMode == com.easylauncher.android.data.VideoStorageMode.LINK) {
            linkUrl ?: localUri
        } else {
            localUri ?: linkUrl
        }
    }
    val hasScreenshots = existingScreenshots.isNotEmpty()
    val hasVideo = !resolvedVideoSource.isNullOrBlank()
    var ssIndex by remember(game.id) { mutableStateOf(0) }
    var isVideoMode by remember(game.id) { mutableStateOf(!hasScreenshots && hasVideo) }
    var isMuted by remember(game.id) { mutableStateOf(true) }

    LaunchedEffect(game.id, hasVideo, hasScreenshots) {
        if (hasVideo) {
            if (hasScreenshots) {
                delay(3000)
            }
            isVideoMode = true
        }
    }

    val logoBitmap = rememberFileBitmap(game.logoPath)
    val mediaGalleryCard: @Composable (Modifier) -> Unit = { cardModifier ->
        if (logoBitmap != null || hasScreenshots || hasVideo) {
            Card(
                colors = CardDefaults.cardColors(containerColor = EasySurface),
                shape = RoundedCornerShape(12.dp),
                modifier = cardModifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isLandscape) Modifier.fillMaxHeight() else Modifier)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (logoBitmap != null) {
                        if (game.logoCrop) {
                            val logoRatio = (logoBitmap.width.toFloat() / logoBitmap.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 8f)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(84.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Image(
                                    bitmap = logoBitmap,
                                    contentDescription = game.title,
                                    contentScale = ContentScale.FillWidth,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(logoRatio)
                                )
                            }
                        } else {
                            Image(
                                bitmap = logoBitmap,
                                contentDescription = game.title,
                                contentScale = ContentScale.Fit,
                                filterQuality = FilterQuality.High,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 72.dp)
                                    .align(Alignment.CenterHorizontally)
                            )
                        }
                    }
                    if (hasScreenshots || hasVideo) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(if (isLandscape) Modifier.weight(1f) else Modifier)
                            .heightIn(min = if (isLandscape) 210.dp else 300.dp, max = if (isLandscape) 420.dp else 360.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isVideoMode && resolvedVideoSource != null) {
                            var playableDetailUri by remember(game.id, resolvedVideoSource) { mutableStateOf<String?>(null) }
                            LaunchedEffect(game.id, resolvedVideoSource) {
                                playableDetailUri = resolvePlayableVideoUri(context, resolvedVideoSource)
                            }
                            val readyUri = playableDetailUri
                            if (readyUri == null) {
                                CircularProgressIndicator(color = EasyAccent, modifier = Modifier.size(28.dp))
                            } else {
                                val exoPlayer = remember(game.id, readyUri) {
                                    buildLauncherExoPlayer(
                                        context = context,
                                        sourceUri = readyUri,
                                        muted = isMuted,
                                        autoPlay = true
                                    )
                                }
                                LaunchedEffect(exoPlayer, isMuted) {
                                    exoPlayer.volume = if (isMuted) 0f else 1f
                                }
                                DisposableEffect(exoPlayer) {
                                    onDispose {
                                        exoPlayer.release()
                                    }
                                }
                                androidx.compose.ui.viewinterop.AndroidView(
                                    factory = { ctx ->
                                        (android.view.LayoutInflater.from(ctx).inflate(com.easylauncher.android.R.layout.view_texture_player, null) as androidx.media3.ui.PlayerView).apply {
                                            useController = false
                                            setShutterBackgroundColor(android.graphics.Color.TRANSPARENT)
                                            setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                            player = exoPlayer
                                        }
                                    },
                                    update = { pv ->
                                        if (pv.player !== exoPlayer) pv.player = exoPlayer
                                    },
                                    modifier = Modifier.fillMaxWidth().then(
                                        if (isLandscape) Modifier.fillMaxHeight() else Modifier.height(300.dp)
                                    )
                                )
                            }
                        } else if (hasScreenshots) {
                            val safeIdx = ssIndex.coerceIn(0, existingScreenshots.lastIndex)
                            val ssBmp = rememberFileBitmap(existingScreenshots[safeIdx])
                            if (ssBmp != null) {
                                Image(
                                    bitmap = ssBmp,
                                    contentDescription = game.title,
                                    contentScale = ContentScale.Fit,
                                    filterQuality = FilterQuality.High,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (isLandscape) Modifier.fillMaxHeight() else Modifier)
                                        .heightIn(min = if (isLandscape) 210.dp else 300.dp, max = if (isLandscape) 420.dp else 360.dp)
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasVideo) {
                            OutlinedButton(
                                onClick = { isVideoMode = true },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (isVideoMode) EasyAccent else Color.White.copy(alpha = 0.2f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    "▶ ${s.videoTabLabel}",
                                    color = if (isVideoMode) EasyAccent else EasyTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            OutlinedButton(
                                onClick = { isMuted = !isMuted },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    if (isMuted) "🔇" else "🔊",
                                    fontSize = 12.sp
                                )
                            }
                        }
                        if (hasScreenshots) {
                            if (existingScreenshots.size > 1) {
                                OutlinedButton(
                                    onClick = {
                                        isVideoMode = false
                                        ssIndex = if (ssIndex <= 0) existingScreenshots.lastIndex else ssIndex - 1
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) { Text("◀", color = EasyTextPrimary, fontSize = 11.sp) }
                            }
                            OutlinedButton(
                                onClick = { isVideoMode = false },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, if (!isVideoMode) EasyAccent else Color.White.copy(alpha = 0.2f)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    "${s.photoTabLabel} ${(ssIndex.coerceIn(0, existingScreenshots.lastIndex)) + 1}/${existingScreenshots.size}",
                                    color = if (!isVideoMode) EasyAccent else EasyTextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (existingScreenshots.size > 1) {
                                OutlinedButton(
                                    onClick = {
                                        isVideoMode = false
                                        ssIndex = (ssIndex + 1) % existingScreenshots.size
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.height(28.dp)
                                ) { Text("▶", color = EasyTextPrimary, fontSize = 11.sp) }
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (isLandscape) {
                    Modifier
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                        .padding(horizontal = 12.dp)
                } else {
                    Modifier
                }
            )
            .verticalScroll(rememberScrollState())
            .padding(
                start = if (isLandscape) 4.dp else 16.dp,
                end = if (isLandscape) 4.dp else 16.dp,
                top = if (isLandscape) 12.dp else 16.dp,
                bottom = if (isLandscape) 16.dp else 36.dp
            ),
        verticalArrangement = Arrangement.spacedBy(if (isLandscape) 10.dp else 14.dp)
    ) {
        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.width(148.dp),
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
                    OutlinedButton(
                        onClick = onToggleFavorite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (game.isFavorite) EasyAccent else Color.White.copy(alpha = 0.2f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier.fillMaxWidth().height(34.dp)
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
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    titleHeader(Modifier.fillMaxWidth())
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(androidx.compose.foundation.layout.IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (logoBitmap != null || hasScreenshots || hasVideo) {
                            mediaGalleryCard(Modifier.weight(1.15f).fillMaxHeight())
                        }
                        Column(
                            modifier = Modifier.weight(0.85f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            detailsCard()
                            discSelector()
                        }
                    }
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
            mediaGalleryCard(Modifier)
            descriptionCard()
            detailsCard()
        }
    }

    if (showZoomedCover && detailCover != null) {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showZoomedCover = false },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            var scale by remember { mutableStateOf(1f) }
            var offsetX by remember { mutableStateOf(0f) }
            var offsetY by remember { mutableStateOf(0f) }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            if (newScale > 1f) {
                                offsetX += pan.x
                                offsetY += pan.y
                            } else {
                                offsetX = 0f
                                offsetY = 0f
                            }
                        }
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (scale <= 1.05f) showZoomedCover = false
                        else {
                            scale = 1f
                            offsetX = 0f
                            offsetY = 0f
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = detailCover,
                    contentDescription = game.title,
                    contentScale = ContentScale.Fit,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                        .padding(16.dp)
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                )
                IconButton(
                    onClick = { showZoomedCover = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top))
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = s.close,
                        tint = Color.White
                    )
                }
            }
        }
    }
}

