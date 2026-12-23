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
internal fun rememberClockAndBattery(): Pair<String, Int> {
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
internal fun KeySymbolGlyph(
    label: String,
    color: Color = EasyAccent,
    glyphSize: androidx.compose.ui.unit.Dp = 10.dp,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
    lineHeight: androidx.compose.ui.unit.TextUnit = 11.sp
) {
    when (label) {
        "XBOX_VIEW" -> {
            Canvas(modifier = Modifier.size(width = glyphSize * 1.1f, height = glyphSize * 1.05f)) {
                val stroke = 1.35.dp.toPx()
                val w = size.width
                val h = size.height
                val backPath = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.10f, h * 0.64f)
                    lineTo(w * 0.10f, h * 0.10f)
                    lineTo(w * 0.66f, h * 0.10f)
                    lineTo(w * 0.66f, h * 0.32f)
                }
                drawPath(
                    path = backPath,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = stroke,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )
                drawRoundRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(w * 0.34f, h * 0.34f),
                    size = androidx.compose.ui.geometry.Size(w * 0.56f, h * 0.56f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.2.dp.toPx(), 1.2.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke)
                )
            }
        }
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
internal fun EasyTopBar(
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
    showAppDrawer: Boolean = false,
    onAppDrawerClick: () -> Unit = {},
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
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactLandscape = isLandscape && cfg.screenWidthDp < 600
    val (clockText, batteryPct) = rememberClockAndBattery()
    val pillBg = if (easyDarkTheme) Color(0xFF1A2232).copy(alpha = 0.92f) else EasySurface
    val pillBorder = if (easyDarkTheme) Color(0xFF334155) else Color(0xFFCBD5E1)
    val badgeBg = if (easyDarkTheme) Color(0xFF0B101B) else Color(0xFFE2E8F0)
    val badgeBorder = if (easyDarkTheme) Color(0xFF475569) else Color(0xFF94A3B8)
    val badgeAccent = if (easyDarkTheme) EasyAccent else Color(0xFFC25E00)

    @Composable
    fun keyHintBadge(label: String) {
        if (ctrl.layout == ControllerButtonLayout.NONE) return
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(badgeBg)
                .border(1.dp, badgeBorder, RoundedCornerShape(5.dp))
                .padding(horizontal = 4.dp, vertical = 1.5.dp),
            contentAlignment = Alignment.Center
        ) {
            KeySymbolGlyph(
                label = label,
                color = badgeAccent,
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
                    .background(pillBg, CircleShape)
                    .border(1.dp, pillBorder, CircleShape)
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
                        if (hasActive) Color(0xFFEF4444).copy(alpha = if (easyDarkTheme) 0.22f else 0.14f)
                        else pillBg
                    )
                    .border(
                        1.dp,
                        if (hasActive) Color(0xFFEF4444) else pillBorder,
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
                    color = if (hasActive) (if (easyDarkTheme) Color(0xFFFF8A8A) else Color(0xFFB91C1C)) else EasyTextPrimary,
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
            val trackWidth = when {
                isCompactLandscape -> 72.dp
                isLandscape -> 108.dp
                else -> 86.dp
            }
            val thumbSize = 22.dp
            val maxThumbOffset = trackWidth - thumbSize

            Row(
                modifier = Modifier
                    .height(28.dp)
                    .background(
                        if (zoomEnabled) pillBg
                        else if (easyDarkTheme) Color(0xFF0E131D).copy(alpha = 0.85f)
                        else Color(0xFFE2E8F0).copy(alpha = 0.85f),
                        CircleShape
                    )
                    .border(
                        1.dp,
                        if (zoomEnabled) pillBorder else if (easyDarkTheme) Color(0xFF1E293B) else Color(0xFFCBD5E1),
                        CircleShape
                    )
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
                                currentColumns < maxCols -> badgeAccent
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
                            .background(
                                if (zoomEnabled) pillBorder
                                else if (easyDarkTheme) Color(0xFF1E293B) else Color(0xFFE2E8F0)
                            )
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceAtLeast(0.08f))
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (zoomEnabled) EasyAccent.copy(alpha = 0.75f) else pillBorder)
                    )
                    Box(
                        modifier = Modifier
                            .offset(x = maxThumbOffset * fraction)
                            .size(thumbSize)
                            .clip(CircleShape)
                            .background(if (zoomEnabled) EasyAccent else pillBorder)
                            .border(1.dp, if (zoomEnabled) Color(0xFFFFD8A8) else badgeBorder, CircleShape),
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
                                currentColumns > minCols -> badgeAccent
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
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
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

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to EasyHeaderBg,
                    0.76f to EasyHeaderBg.copy(alpha = 0.90f),
                    1.0f to Color.Transparent
                )
            )
            .padding(bottom = 10.dp)
    ) {
        if (isLandscape && cfg.screenWidthDp >= 640) {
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
                    if (showAppDrawer) {
                        Row(
                            modifier = Modifier
                                .height(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(pillBg)
                                .border(1.dp, pillBorder, RoundedCornerShape(8.dp))
                                .clickable(onClick = onAppDrawerClick)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.GridView,
                                contentDescription = s.appDrawerTitle,
                                tint = badgeAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = s.appDrawerBtn,
                                color = EasyTextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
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
                                .background(pillBg)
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
            var hasTopRightCutout by remember { mutableStateOf(false) }
            LaunchedEffect(view, screenWidthPx) {
                // Attende il ricalcolo degli insets dopo la rotazione per evitare rect stantie
                kotlinx.coroutines.delay(60)
                hasTopRightCutout = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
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
                    if (showAppDrawer && isCompactLandscape) {
                        Row(
                            modifier = Modifier
                                .height(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(pillBg)
                                .border(1.dp, pillBorder, RoundedCornerShape(8.dp))
                                .clickable(onClick = onAppDrawerClick)
                                .padding(horizontal = if (isCompactLandscape) 7.dp else 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.GridView,
                                contentDescription = s.appDrawerTitle,
                                tint = badgeAccent,
                                modifier = Modifier.size(15.dp)
                            )
                            if (!isCompactLandscape) {
                                Text(
                                    text = s.appDrawerBtn,
                                    color = EasyTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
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
                if (showZoom || showViewToggle || showFilters || showRandom || (showAppDrawer && !isLandscape)) {
                    val isHomeControlsRow = showAppDrawer && !isLandscape && showRandom && !showViewToggle && !showFilters
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
                        horizontalArrangement = if (isHomeControlsRow) {
                            Arrangement.SpaceBetween
                        } else {
                            Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (showAppDrawer && !isLandscape) {
                            Row(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(pillBg)
                                    .border(1.dp, pillBorder, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onAppDrawerClick)
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.GridView,
                                    contentDescription = s.appDrawerTitle,
                                    tint = badgeAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = s.appDrawerBtn,
                                    color = EasyTextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        viewModeToggle()
                        zoomControls()
                        if (showRandom) {
                            Row(
                                modifier = Modifier
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(pillBg)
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
                        filtersChip()
                    }
                }
            }
        }
    }
}


internal fun formatLegendText(raw: String, ctrl: ControllerSettings): String {
    fun legendBadge(action: ControllerAction): String = when (val b = ctrl.badgeFor(action)) {
        "PS_TOUCH" -> "Touchpad"
        "PS_OPT" -> "Options"
        "XBOX_VIEW" -> "View"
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


internal val bitmapMemCache = android.util.LruCache<String, ImageBitmap>(180)
@Volatile
internal var cachedInstalledApps: List<InstalledAppInfo>? = null


@Composable
internal fun rememberFileBitmap(path: String): ImageBitmap? {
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


internal fun resolveRootPlatform(platforms: List<PlatformItem>, platformId: Long): PlatformItem? {
    var current = platforms.firstOrNull { it.id == platformId } ?: return null
    val visited = mutableSetOf(current.id)
    while (current.parentId != null) {
        val parent = platforms.firstOrNull { it.id == current.parentId } ?: break
        if (!visited.add(parent.id)) break
        current = parent
    }
    return current
}


internal fun platformCoverAspectRatio(platform: PlatformItem?): Float {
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


internal fun formatPlayTime(seconds: Long): String {
    if (seconds <= 0L) return "-"
    if (seconds < 60L) return "${seconds}s"
    if (seconds < 3600L) return "${seconds / 60L}m ${(seconds % 60L).toString().padStart(2, '0')}s"
    return "${seconds / 3600L}h ${((seconds % 3600L) / 60L).toString().padStart(2, '0')}m"
}


@Composable
internal fun HideDialogStatusBar() {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val win = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window ?: return@SideEffect
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            win.attributes = win.attributes.apply {
                layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(win, false)
        val controller = androidx.core.view.WindowCompat.getInsetsController(win, view)
        controller.hide(androidx.core.view.WindowInsetsCompat.Type.statusBars())
        controller.systemBarsBehavior =
            androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    }
}

internal suspend fun resolvePlayableVideoUri(
    context: android.content.Context,
    rawSource: String
): String? = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
    val src = rawSource.trim()
    if (src.isBlank()) return@withContext null
    if (!src.startsWith("http://", ignoreCase = true) && !src.startsWith("https://", ignoreCase = true)) {
        return@withContext src
    }
    val cacheDir = java.io.File(context.cacheDir, "video_previews").apply { mkdirs() }
    val outFile = java.io.File(cacheDir, "vid_${src.hashCode().toUInt()}.mp4")
    if (outFile.exists() && outFile.length() > 1024L) {
        return@withContext android.net.Uri.fromFile(outFile).toString()
    }
    // Keep cache bounded to max 5 recent previews
    cacheDir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(4)?.forEach { it.delete() }
    val tmpFile = java.io.File(cacheDir, "${outFile.name}.tmp")
    val ok = runCatching {
        val conn = (java.net.URL(src).openConnection() as java.net.HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 25_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
        }
        try {
            if (conn.responseCode in 200..299) {
                conn.inputStream.use { input ->
                    tmpFile.outputStream().use { output -> input.copyTo(output) }
                }
                if (tmpFile.exists() && tmpFile.length() > 1024L) {
                    tmpFile.renameTo(outFile)
                    true
                } else {
                    tmpFile.delete()
                    false
                }
            } else {
                false
            }
        } finally {
            conn.disconnect()
        }
    }.getOrDefault(false)
    if (ok && outFile.exists()) android.net.Uri.fromFile(outFile).toString() else src
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
internal fun buildLauncherExoPlayer(
    context: android.content.Context,
    sourceUri: String,
    muted: Boolean,
    autoPlay: Boolean
): androidx.media3.exoplayer.ExoPlayer {
    val httpFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
        .setAllowCrossProtocolRedirects(true)
        .setUserAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36")
    val dataSourceFactory = androidx.media3.datasource.DefaultDataSource.Factory(context, httpFactory)
    val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(dataSourceFactory)
    val mediaItem = androidx.media3.common.MediaItem.Builder()
        .setUri(sourceUri)
        .apply {
            if (sourceUri.contains("screenscraper", ignoreCase = true) ||
                sourceUri.endsWith(".mp4", ignoreCase = true)
            ) {
                setMimeType(androidx.media3.common.MimeTypes.VIDEO_MP4)
            }
        }
        .build()
    val renderersFactory = io.github.anilbeesetti.nextlib.media3ext.ffdecoder.NextRenderersFactory(context)
        .setExtensionRendererMode(androidx.media3.exoplayer.DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON)
        .setEnableDecoderFallback(true)
    return androidx.media3.exoplayer.ExoPlayer.Builder(context, renderersFactory)
        .setMediaSourceFactory(mediaSourceFactory)
        .build()
        .apply {
            setMediaItem(mediaItem)
            repeatMode = androidx.media3.common.Player.REPEAT_MODE_ONE
            volume = if (muted) 0f else 1f
            playWhenReady = autoPlay
            prepare()
        }
}

internal fun saveCoverFromUrlOrData(
    context: android.content.Context,
    gameId: Long,
    rawUrl: String,
    subDir: String? = null,
    filePrefix: String = "manual",
    platformName: String = ""
): String? {
    val src = rawUrl.trim()
    if (src.isBlank()) return null
    val coversDir = if (platformName.isNotBlank()) {
        com.easylauncher.android.data.AndroidImportHelper.platformMediaDir(context, platformName, subDir)
    } else {
        val baseDir = java.io.File(context.filesDir, "covers").apply { mkdirs() }
        if (subDir.isNullOrBlank()) baseDir else java.io.File(baseDir, subDir).apply { mkdirs() }
    }
    val outFile = java.io.File(coversDir, "${filePrefix}_${gameId}_${System.currentTimeMillis()}.png")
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


@Composable
internal fun EmptyStateBox(message: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, color = EasyTextSecondary, fontSize = 15.sp)
    }
}


@Composable
internal fun rememberAssetBitmap(assetName: String): ImageBitmap? {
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


internal data class InstalledAppInfo(
    val label: String,
    val packageName: String,
    val icon: ImageBitmap?
)


internal fun queryInstalledLauncherApps(context: android.content.Context): List<InstalledAppInfo> {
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

@Composable
internal fun EasySaveButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = EasyAccent,
            contentColor = EasyBg,
            disabledContainerColor = EasyTextSecondary.copy(alpha = 0.18f),
            disabledContentColor = EasyTextSecondary.copy(alpha = 0.45f)
        )
    ) {
        Text(label, fontWeight = FontWeight.Bold)
    }
}

@Composable
internal fun EasyCloseButton(
    label: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.dp, EasyTextSecondary.copy(alpha = 0.35f)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = EasySurfaceVariant,
            contentColor = EasyTextPrimary
        )
    ) {
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun UnsavedChangesConfirmDialog(
    canSave: Boolean,
    onSave: () -> Unit,
    onDiscard: () -> Unit,
    onCancel: () -> Unit
) {
    val s = LocalAppStrings.current
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = EasySurface,
        title = { Text(s.unsavedChangesTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
        text = { Text(s.unsavedChangesMsg, color = EasyTextSecondary) },
        confirmButton = {
            if (isLandscape) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onCancel) {
                        Text(s.cancel, color = EasyTextSecondary, maxLines = 1, softWrap = false)
                    }
                    OutlinedButton(
                        onClick = onDiscard,
                        border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350))
                    ) {
                        Text(s.discardChanges, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                    }
                    if (canSave) {
                        EasySaveButton(label = s.save, enabled = true, onClick = onSave)
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onDiscard,
                            border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFEF5350))
                        ) {
                            Text(s.discardChanges, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        if (canSave) {
                            EasySaveButton(label = s.save, enabled = true, onClick = onSave)
                        }
                    }
                    TextButton(onClick = onCancel) {
                        Text(s.cancel, color = EasyTextSecondary, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    )
}

@Composable
internal fun EasyInfoBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = EasyBg.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, EasyTextSecondary.copy(alpha = 0.18f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 1.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(EasyAccent.copy(alpha = 0.14f))
                    .border(1.3.dp, EasyAccent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "i",
                    color = EasyAccent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 10.sp
                )
            }
            Text(
                text = text,
                color = EasyAccent,
                fontSize = 11.5.sp,
                lineHeight = 15.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
