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
internal fun SearchGamesDialog(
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
internal fun FavoriteFolderActionMenuDialog(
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
internal fun FavoriteFolderIconPickerDialog(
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
internal fun GameActionMenuDialog(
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


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RandomGameDialog(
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
internal fun SectionFiltersDialog(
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
            "recent" to s.sortRecent,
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
internal fun EditGameMetadataDialog(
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
internal fun GoogleCoverSearchDialog(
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
internal fun FavoriteFolderPickerDialog(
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
internal fun PlatformActionMenuDialog(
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
internal fun AllAndroidAppsDrawerDialog(
    onDismiss: () -> Unit,
    onLaunchApp: (InstalledAppInfo) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    var search by remember { mutableStateOf("") }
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

    val filtered = remember(installedApps, search) {
        val q = search.trim()
        val list = if (q.isEmpty()) installedApps else installedApps.filter {
            it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
        }
        list.sortedBy { it.label.lowercase() }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = EasySurface,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = if (isLandscape) 700.dp else 460.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.88f).dp)
        ) {
            Column(
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.GridView, contentDescription = null, tint = EasyAccent)
                    Text(
                        "${s.appDrawerTitle} (${filtered.size})",
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 4 else 3),
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(filtered, key = { it.packageName }) { app ->
                            val interactionSource = remember { MutableInteractionSource() }
                            val isFocused by interactionSource.collectIsFocusedAsState()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isFocused) EasySurfaceVariant else EasyBg.copy(alpha = 0.55f))
                                    .border(
                                        width = if (isFocused) 2.dp else 1.dp,
                                        color = if (isFocused) EasyAccent else Color.White.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable(
                                        interactionSource = interactionSource,
                                        indication = LocalIndication.current
                                    ) { onLaunchApp(app) }
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (app.icon != null) {
                                    Image(
                                        bitmap = app.icon,
                                        contentDescription = app.label,
                                        contentScale = ContentScale.Fit,
                                        filterQuality = FilterQuality.High,
                                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Icon(
                                        Icons.Default.SportsEsports,
                                        contentDescription = app.label,
                                        tint = EasyAccent,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = app.label,
                                    color = EasyTextPrimary,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(s.close, color = EasyTextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
internal fun AndroidAppDrawerPickerDialog(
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
internal fun PlatformEditorDialog(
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

