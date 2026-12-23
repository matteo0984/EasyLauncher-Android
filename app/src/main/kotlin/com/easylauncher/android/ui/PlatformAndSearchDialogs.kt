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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.ui.graphics.RectangleShape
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
import android.view.LayoutInflater
import androidx.compose.material.icons.filled.Check
import com.easylauncher.android.R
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
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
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


private fun copyUriToCoversSubdir(
    context: android.content.Context,
    uri: android.net.Uri,
    subDir: String?,
    fileName: String,
    platformName: String = ""
): String? = runCatching {
    val targetDir = if (platformName.isNotBlank()) {
        com.easylauncher.android.data.AndroidImportHelper.platformMediaDir(context, platformName, subDir)
    } else {
        val baseDir = java.io.File(context.filesDir, "covers").apply { mkdirs() }
        if (subDir.isNullOrBlank()) baseDir else java.io.File(baseDir, subDir).apply { mkdirs() }
    }
    val outFile = java.io.File(targetDir, fileName)
    context.contentResolver.openInputStream(uri)?.use { input ->
        outFile.outputStream().use { output -> input.copyTo(output) }
    }
    if (outFile.exists() && outFile.length() > 0) outFile.absolutePath else null
}.getOrNull()

private enum class EditMediaGoogleTarget { COVER, LOGO, SCREENSHOT }
private enum class EditMediaSubPage { COVER, LOGO, SCREENSHOTS, VIDEO }

@Composable
internal fun EditGameMetadataDialog(
    game: GameItem,
    platformName: String = "",
    platform: PlatformItem? = null,
    onDismiss: () -> Unit,
    onSave: (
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
        customEmulatorPackage: String,
        customEmulatorCore: String
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    var title by remember(game.id) { mutableStateOf(game.title) }
    var releaseYear by remember(game.id) { mutableStateOf(game.releaseYear) }
    var genre by remember(game.id) { mutableStateOf(game.genre) }
    var developer by remember(game.id) { mutableStateOf(game.developer) }
    var publisher by remember(game.id) { mutableStateOf(game.publisher) }
    var players by remember(game.id) { mutableStateOf(game.players) }
    val initialRatingText = remember(game.id) {
        if (game.rating > 0.0) String.format(java.util.Locale.US, "%.1f", game.rating) else ""
    }
    var ratingText by remember(game.id) { mutableStateOf(initialRatingText) }
    var description by remember(game.id) { mutableStateOf(game.description) }
    var coverPath by remember(game.id) { mutableStateOf(game.coverPath) }
    var logoPath by remember(game.id) { mutableStateOf(game.logoPath) }
    var logoCrop by remember(game.id) { mutableStateOf(game.logoCrop) }
    var screenshotPaths by remember(game.id) { mutableStateOf(game.screenshotPaths) }
    var videoUrl by remember(game.id) { mutableStateOf(game.videoUrl) }
    var videoPath by remember(game.id) { mutableStateOf(game.videoPath) }
    var customEmulatorPackage by remember(game.id) { mutableStateOf(game.customEmulatorPackage) }
    var customEmulatorCore by remember(game.id) { mutableStateOf(game.customEmulatorCore) }
    var activeEditTab by remember(game.id) { mutableStateOf(0) }
    var showEmuAppPicker by remember { mutableStateOf(false) }
    var emuAppQuery by remember { mutableStateOf("") }
    var showEmuCorePicker by remember { mutableStateOf(false) }
    var emuCoreQuery by remember { mutableStateOf("") }
    var installedApps by remember { mutableStateOf(cachedInstalledApps ?: emptyList()) }
    LaunchedEffect(Unit) {
        if (cachedInstalledApps == null) {
            val loaded = withContext(Dispatchers.IO) { queryInstalledLauncherApps(context) }
            cachedInstalledApps = loaded
            installedApps = loaded
        }
    }
    val hasChanges = title != game.title ||
        releaseYear != game.releaseYear ||
        genre != game.genre ||
        developer != game.developer ||
        publisher != game.publisher ||
        players != game.players ||
        ratingText != initialRatingText ||
        description != game.description ||
        coverPath != game.coverPath ||
        logoPath != game.logoPath ||
        logoCrop != game.logoCrop ||
        screenshotPaths != game.screenshotPaths ||
        videoUrl != game.videoUrl ||
        videoPath != game.videoPath ||
        customEmulatorPackage != game.customEmulatorPackage ||
        customEmulatorCore != game.customEmulatorCore
    var googleTarget by remember { mutableStateOf<EditMediaGoogleTarget?>(null) }
    var activeMediaSubPage by remember { mutableStateOf<EditMediaSubPage?>(null) }
    var pendingDelete by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
    var isDraggingCover by remember { mutableStateOf(false) }
    var coverStatusMsg by remember { mutableStateOf<String?>(null) }

    val coverPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            copyUriToCoversSubdir(context, uri, null, "manual_${game.id}_${System.currentTimeMillis()}.png", platformName)?.let {
                coverPath = it
                coverStatusMsg = null
            }
        }
    }
    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            copyUriToCoversSubdir(context, uri, "logos", "logo_manual_${game.id}_${System.currentTimeMillis()}.png", platformName)?.let {
                logoPath = it
            }
        }
    }
    val screenshotPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            copyUriToCoversSubdir(context, uri, "screenshots", "ss_manual_${game.id}_${System.currentTimeMillis()}.png", platformName)?.let {
                if (screenshotPaths.size < 3) {
                    screenshotPaths = (screenshotPaths + it).take(3)
                }
            }
        }
    }
    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            copyUriToCoversSubdir(context, uri, "videos", "vid_manual_${game.id}_${System.currentTimeMillis()}.mp4", platformName)?.let {
                videoPath = it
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
                            val coversDir = if (platformName.isNotBlank()) {
                                com.easylauncher.android.data.AndroidImportHelper.platformMediaDir(context, platformName, "covers")
                            } else {
                                java.io.File(context.filesDir, "covers").apply { mkdirs() }
                            }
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
                            val saved = saveCoverFromUrlOrData(context, game.id, urlText, platformName = platformName)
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
    val logoBitmap = rememberFileBitmap(logoPath)
    var showUnsavedMetaConfirm by remember { mutableStateOf(false) }
    val doSaveMeta = {
        val parsedRating = ratingText.trim().replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, 5.0) ?: 0.0
        onSave(
            title,
            releaseYear,
            genre,
            developer,
            publisher,
            players,
            parsedRating,
            description,
            coverPath,
            logoPath,
            logoCrop,
            screenshotPaths,
            videoUrl,
            videoPath,
            customEmulatorPackage,
            customEmulatorCore
        )
    }
    val requestMetaClose = {
        if (hasChanges) showUnsavedMetaConfirm = true else onDismiss()
    }

    if (showUnsavedMetaConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = title.isNotBlank() && hasChanges,
            onSave = {
                showUnsavedMetaConfirm = false
                doSaveMeta()
            },
            onDiscard = {
                showUnsavedMetaConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedMetaConfirm = false }
        )
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = requestMetaClose,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        HideDialogStatusBar()
        Surface(
            color = EasySurface,
            shape = RectangleShape,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val actionButtons: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EasySaveButton(
                            label = s.save,
                            enabled = title.isNotBlank() && hasChanges,
                            onClick = doSaveMeta
                        )
                        EasyCloseButton(
                            label = s.close,
                            onClick = requestMetaClose
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        s.editMetadata,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLandscape) {
                        actionButtons()
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to s.tabMetadata, 1 to s.tabEmulator).forEach { (tabIdx, tabLbl) ->
                        val selected = activeEditTab == tabIdx
                        OutlinedButton(
                            onClick = { activeEditTab = tabIdx },
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) EasyAccent.copy(alpha = 0.16f) else Color.Transparent
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (selected) EasyAccent else EasyTextSecondary.copy(alpha = 0.35f)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text(
                                tabLbl,
                                color = if (selected) EasyAccent else EasyTextPrimary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                val mediaSection: @Composable () -> Unit = {
                    @Composable
                    fun mediaLauncherBtn(
                        icon: androidx.compose.ui.graphics.vector.ImageVector,
                        label: String,
                        status: String,
                        isSet: Boolean,
                        onClick: () -> Unit,
                        modifier: Modifier = Modifier
                    ) {
                        OutlinedButton(
                            onClick = onClick,
                            border = BorderStroke(
                                1.dp,
                                if (isSet) EasyAccent.copy(alpha = 0.7f) else EasyTextSecondary.copy(alpha = 0.35f)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            modifier = modifier
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (isSet) EasyAccent else EasyTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = label,
                                    color = EasyTextPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = status,
                                    color = if (isSet) EasyAccent else EasyTextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    val coverSet = coverPath.isNotBlank() && java.io.File(coverPath).exists()
                    val logoSet = logoPath.isNotBlank() && java.io.File(logoPath).exists()
                    val ssCount = screenshotPaths.count { it.isNotBlank() && java.io.File(it).exists() }
                    val videoSet = (videoPath.isNotBlank() && java.io.File(videoPath).exists()) || videoUrl.isNotBlank()

                    if (isLandscape) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            mediaLauncherBtn(
                                icon = Icons.Default.Image,
                                label = s.scrapeOptCovers,
                                status = if (coverSet) "OK" else "—",
                                isSet = coverSet,
                                onClick = { activeMediaSubPage = EditMediaSubPage.COVER },
                                modifier = Modifier.fillMaxWidth()
                            )
                            mediaLauncherBtn(
                                icon = Icons.Default.Star,
                                label = s.scrapeOptLogo,
                                status = if (logoSet) "OK" else "—",
                                isSet = logoSet,
                                onClick = { activeMediaSubPage = EditMediaSubPage.LOGO },
                                modifier = Modifier.fillMaxWidth()
                            )
                            mediaLauncherBtn(
                                icon = Icons.Default.Image,
                                label = s.scrapeOptScreenshots,
                                status = if (ssCount > 0) "$ssCount" else "—",
                                isSet = ssCount > 0,
                                onClick = { activeMediaSubPage = EditMediaSubPage.SCREENSHOTS },
                                modifier = Modifier.fillMaxWidth()
                            )
                            mediaLauncherBtn(
                                icon = Icons.Default.PlayArrow,
                                label = "Video",
                                status = if (videoSet) "OK" else "—",
                                isSet = videoSet,
                                onClick = { activeMediaSubPage = EditMediaSubPage.VIDEO },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                mediaLauncherBtn(
                                    icon = Icons.Default.Image,
                                    label = s.scrapeOptCovers,
                                    status = if (coverSet) "OK" else "—",
                                    isSet = coverSet,
                                    onClick = { activeMediaSubPage = EditMediaSubPage.COVER },
                                    modifier = Modifier.weight(1f)
                                )
                                mediaLauncherBtn(
                                    icon = Icons.Default.Star,
                                    label = s.scrapeOptLogo,
                                    status = if (logoSet) "OK" else "—",
                                    isSet = logoSet,
                                    onClick = { activeMediaSubPage = EditMediaSubPage.LOGO },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                mediaLauncherBtn(
                                    icon = Icons.Default.Image,
                                    label = s.scrapeOptScreenshots,
                                    status = if (ssCount > 0) "$ssCount" else "—",
                                    isSet = ssCount > 0,
                                    onClick = { activeMediaSubPage = EditMediaSubPage.SCREENSHOTS },
                                    modifier = Modifier.weight(1f)
                                )
                                mediaLauncherBtn(
                                    icon = Icons.Default.PlayArrow,
                                    label = "Video",
                                    status = if (videoSet) "OK" else "—",
                                    isSet = videoSet,
                                    onClick = { activeMediaSubPage = EditMediaSubPage.VIDEO },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // 7. Tutti i metadati testuali
                val textMetadataSection: @Composable () -> Unit = {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = developer,
                        onValueChange = { developer = it },
                        label = { Text(s.developerLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = publisher,
                        onValueChange = { publisher = it },
                        label = { Text(s.publisherLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = players,
                        onValueChange = { players = it },
                        label = { Text(s.playersLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ratingText,
                        onValueChange = { ratingText = it },
                        label = { Text("${s.ratingLabel} (0-5)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(s.descriptionPlot) },
                    minLines = 3,
                    maxLines = Int.MAX_VALUE,
                    modifier = Modifier.fillMaxWidth()
                )
                }

                if (activeEditTab == 1) {
                    val hasOverride = customEmulatorPackage.isNotBlank() || customEmulatorCore.isNotBlank()
                    val effPkg = when {
                        customEmulatorPackage.isNotBlank() -> customEmulatorPackage
                        customEmulatorCore.isNotBlank() -> "com.retroarch.aarch64"
                        else -> platform?.emulatorPackage?.ifBlank { "com.retroarch.aarch64" } ?: ""
                    }
                    val useRaCore = effPkg.startsWith("com.retroarch") &&
                        (customEmulatorPackage.startsWith("com.retroarch") || customEmulatorCore.isNotBlank())
                    val effCore = customEmulatorCore.ifBlank {
                        if (useRaCore && platform != null) KnownEmulators.recommendedRetroArchCore(platform) else ""
                    }
                    val matchedApp = installedApps.firstOrNull { it.packageName == customEmulatorPackage }
                    val emuLabel = matchedApp?.label
                        ?: KnownEmulators.presets.firstOrNull { it.packageName == customEmulatorPackage }?.name
                        ?: customEmulatorPackage
                    val matchedCore = KnownEmulators.retroArchCores.firstOrNull { it.coreFile == effCore }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        EasyInfoBanner(text = s.gameEmuOverrideHint)

                        if (hasOverride) {
                            OutlinedButton(
                                onClick = {
                                    customEmulatorPackage = ""
                                    customEmulatorCore = ""
                                },
                                border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(s.usePlatformDefaultEmu, color = EasyAccent, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                s.emulatorInstalledAppLabel,
                                color = if (useRaCore) EasyTextSecondary.copy(alpha = 0.5f) else EasyTextSecondary,
                                fontSize = 12.sp
                            )
                            OutlinedButton(
                                onClick = {
                                    emuAppQuery = ""
                                    showEmuAppPicker = true
                                },
                                enabled = !useRaCore,
                                border = BorderStroke(
                                    1.dp,
                                    if (useRaCore) EasyTextSecondary.copy(alpha = 0.15f) else EasyTextSecondary.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (!useRaCore && matchedApp?.icon != null) {
                                    Image(bitmap = matchedApp.icon, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(
                                    text = when {
                                        useRaCore -> s.emulatorDisabledRetroArch
                                        emuLabel.isNotBlank() -> emuLabel
                                        else -> s.usePlatformDefaultEmu
                                    },
                                    color = when {
                                        useRaCore -> EasyTextSecondary.copy(alpha = 0.5f)
                                        emuLabel.isNotBlank() -> EasyTextPrimary
                                        else -> EasyTextSecondary
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = EasyTextSecondary)
                            }
                        }

                        val toggleRa: (Boolean) -> Unit = { checked ->
                            if (checked) {
                                customEmulatorPackage = "com.retroarch.aarch64"
                                if (customEmulatorCore.isBlank() && platform != null) {
                                    customEmulatorCore = KnownEmulators.recommendedRetroArchCore(platform)
                                }
                            } else {
                                if (customEmulatorPackage.startsWith("com.retroarch")) {
                                    customEmulatorPackage = ""
                                }
                                customEmulatorCore = ""
                            }
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { toggleRa(!useRaCore) }
                                .padding(vertical = 2.dp)
                        ) {
                            Checkbox(checked = useRaCore, onCheckedChange = toggleRa)
                            Spacer(Modifier.width(6.dp))
                            Text(s.useRetroArchWithCore, color = EasyTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }

                        OutlinedButton(
                            onClick = {
                                emuCoreQuery = ""
                                showEmuCorePicker = true
                            },
                            enabled = useRaCore,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = when {
                                    !useRaCore -> s.checkAboveForCore
                                    matchedCore != null -> matchedCore.label
                                    effCore.isNotBlank() -> effCore
                                    else -> s.chooseRetroArchCore
                                },
                                color = when {
                                    !useRaCore -> EasyTextSecondary.copy(alpha = 0.5f)
                                    effCore.isNotBlank() -> EasyTextPrimary
                                    else -> EasyTextSecondary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = EasyTextSecondary)
                        }
                    }
                } else if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.58f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            mediaSection()
                        }
                        Column(
                            modifier = Modifier
                                .weight(1.42f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            textMetadataSection()
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        mediaSection()
                        textMetadataSection()
                    }
                }

            if (!isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    actionButtons()
                }
            }
        }
    }
    }

    if (showEmuAppPicker) {
        val filteredApps = remember(installedApps, emuAppQuery) {
            val q = emuAppQuery.trim()
            if (q.isEmpty()) installedApps
            else installedApps.filter {
                it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
            }
        }
        Dialog(
            onDismissRequest = { showEmuAppPicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            HideDialogStatusBar()
            Surface(shape = RectangleShape, color = EasySurface, modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(s.chooseEmulatorLabel, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showEmuAppPicker = false }) { Text(s.close, color = EasyTextSecondary) }
                    }
                    OutlinedTextField(
                        value = emuAppQuery,
                        onValueChange = { emuAppQuery = it },
                        label = { Text(s.searchHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 3 else 1),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { appInfo ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EasySurfaceVariant)
                                    .clickable {
                                        customEmulatorPackage = appInfo.packageName
                                        if (appInfo.packageName.startsWith("com.retroarch")) {
                                            if (customEmulatorCore.isBlank() && platform != null) {
                                                customEmulatorCore = KnownEmulators.recommendedRetroArchCore(platform)
                                            }
                                        } else {
                                            customEmulatorCore = ""
                                        }
                                        showEmuAppPicker = false
                                    }
                                    .padding(if (isLandscape) 8.dp else 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (appInfo.icon != null) {
                                    Image(bitmap = appInfo.icon, contentDescription = appInfo.label, modifier = Modifier.size(32.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appInfo.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(appInfo.packageName, color = EasyTextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmuCorePicker) {
        val baseCores = remember(platform?.shortCode) {
            KnownEmulators.coresForPlatform(platform?.shortCode.orEmpty(), isCustom = true)
        }
        val filteredCores = remember(emuCoreQuery, baseCores) {
            val q = emuCoreQuery.trim()
            if (q.isEmpty()) baseCores
            else baseCores.filter {
                it.label.contains(q, ignoreCase = true) ||
                    it.coreFile.contains(q, ignoreCase = true) ||
                    it.systems.contains(q, ignoreCase = true)
            }
        }
        Dialog(
            onDismissRequest = { showEmuCorePicker = false },
            properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
        ) {
            HideDialogStatusBar()
            Surface(shape = RectangleShape, color = EasySurface, modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(s.chooseRetroArchCore, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { showEmuCorePicker = false }) { Text(s.close, color = EasyTextSecondary) }
                    }
                    OutlinedTextField(
                        value = emuCoreQuery,
                        onValueChange = { emuCoreQuery = it },
                        label = { Text(s.searchCoreHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filteredCores, key = { it.coreFile }) { core ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(EasySurfaceVariant)
                                    .clickable {
                                        if (!customEmulatorPackage.startsWith("com.retroarch")) {
                                            customEmulatorPackage = "com.retroarch.aarch64"
                                        }
                                        customEmulatorCore = core.coreFile
                                        showEmuCorePicker = false
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(core.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                    Text("${core.coreFile} • ${core.systems}", color = EasyTextSecondary, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeMediaSubPage?.let { subPage ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { activeMediaSubPage = null },
            properties = androidx.compose.ui.window.DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            Surface(
                color = EasySurface,
                shape = RectangleShape,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val subTitle = when (subPage) {
                        EditMediaSubPage.COVER -> s.scrapeOptCovers
                        EditMediaSubPage.LOGO -> s.scrapeOptLogo
                        EditMediaSubPage.SCREENSHOTS -> "${s.scrapeOptScreenshots} (${screenshotPaths.size})"
                        EditMediaSubPage.VIDEO -> s.videoPreviewLabel
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = subTitle,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (isLandscape) {
                            Button(onClick = { activeMediaSubPage = null }) {
                                Text(s.close, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    @Composable
                    fun subActionButtons(
                        onPickFile: () -> Unit,
                        onSearchGoogle: () -> Unit,
                        hasMedia: Boolean,
                        deleteLabelTarget: String,
                        onDeleteConfirmed: () -> Unit,
                        modifier: Modifier = Modifier
                    ) {
                        Column(
                            modifier = modifier,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPickFile,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(s.chooseFromFile, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = onSearchGoogle,
                                modifier = Modifier.fillMaxWidth(),
                                border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.7f))
                            ) {
                                Icon(Icons.Default.Search, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(s.googleSearchBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (hasMedia) {
                                OutlinedButton(
                                    onClick = { pendingDelete = deleteLabelTarget to onDeleteConfirmed },
                                    modifier = Modifier.fillMaxWidth(),
                                    border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.7f))
                                ) {
                                    Text(s.delete, color = Color(0xFFEF5350), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    when (subPage) {
                        EditMediaSubPage.COVER -> {
                            val coverPreviewBox: @Composable (Modifier) -> Unit = { boxMod ->
                                Box(
                                    modifier = boxMod
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isDraggingCover) EasyAccent.copy(alpha = 0.25f) else EasyBg.copy(alpha = 0.75f))
                                        .border(
                                            width = if (isDraggingCover) 2.dp else 1.dp,
                                            color = if (isDraggingCover) EasyAccent else EasyTextSecondary.copy(alpha = 0.25f),
                                            shape = RoundedCornerShape(12.dp)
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
                                            modifier = Modifier.fillMaxSize().padding(6.dp)
                                        )
                                    } else {
                                        Text(
                                            "Trascina qui\no scegli",
                                            color = EasyTextSecondary,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            if (isLandscape) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    coverPreviewBox(Modifier.weight(1.45f).fillMaxHeight())
                                    Column(
                                        modifier = Modifier.weight(0.55f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        subActionButtons(
                                            onPickFile = { coverPicker.launch(arrayOf("image/*")) },
                                            onSearchGoogle = { googleTarget = EditMediaGoogleTarget.COVER },
                                            hasMedia = coverPath.isNotBlank(),
                                            deleteLabelTarget = s.scrapeOptCovers,
                                            onDeleteConfirmed = { coverPath = "" }
                                        )
                                        if (coverStatusMsg != null) {
                                            Text(coverStatusMsg!!, color = EasyAccent, fontSize = 12.sp)
                                        }
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    coverPreviewBox(Modifier.fillMaxWidth().weight(1f))
                                    if (coverStatusMsg != null) {
                                        Text(coverStatusMsg!!, color = EasyAccent, fontSize = 12.sp)
                                    }
                                    subActionButtons(
                                        onPickFile = { coverPicker.launch(arrayOf("image/*")) },
                                        onSearchGoogle = { googleTarget = EditMediaGoogleTarget.COVER },
                                        hasMedia = coverPath.isNotBlank(),
                                        deleteLabelTarget = s.scrapeOptCovers,
                                        onDeleteConfirmed = { coverPath = "" }
                                    )
                                }
                            }
                        }

                        EditMediaSubPage.LOGO -> {
                            val logoScrollState = rememberScrollState()
                            val logoPreviewBox: @Composable (Modifier) -> Unit = { boxMod ->
                                Box(
                                    modifier = boxMod
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(EasyBg.copy(alpha = 0.75f))
                                        .border(1.dp, EasyTextSecondary.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (logoBitmap != null) {
                                        if (logoCrop) {
                                            val logoRatio = (logoBitmap.width.toFloat() / logoBitmap.height.coerceAtLeast(1).toFloat()).coerceIn(0.25f, 8f)
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp)
                                                    .height(84.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .border(1.5.dp, EasyAccent.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                                                    .pointerInput(logoPath, logoCrop) {
                                                        detectVerticalDragGestures { change, dragAmount ->
                                                            change.consume()
                                                            scope.launch {
                                                                logoScrollState.scrollBy(-dragAmount)
                                                            }
                                                        }
                                                    }
                                            ) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .verticalScroll(logoScrollState)
                                                ) {
                                                    Image(
                                                        bitmap = logoBitmap,
                                                        contentDescription = s.scrapeOptLogo,
                                                        contentScale = ContentScale.FillWidth,
                                                        filterQuality = FilterQuality.High,
                                                        modifier = Modifier.fillMaxWidth().aspectRatio(logoRatio)
                                                    )
                                                }
                                            }
                                        } else {
                                            Image(
                                                bitmap = logoBitmap,
                                                contentDescription = s.scrapeOptLogo,
                                                contentScale = ContentScale.Fit,
                                                filterQuality = FilterQuality.High,
                                                modifier = Modifier.fillMaxSize().padding(8.dp)
                                            )
                                        }
                                    } else {
                                        Text(s.scrapeOptLogo, color = EasyTextSecondary, fontSize = 13.sp)
                                    }
                                }
                            }
                            val logoCropToggle: @Composable () -> Unit = {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { logoCrop = !logoCrop }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = logoCrop, onCheckedChange = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(s.logoCropLabel, color = EasyTextPrimary, fontSize = 12.5.sp)
                                }
                            }
                            if (isLandscape) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    logoPreviewBox(Modifier.weight(1.45f).fillMaxHeight())
                                    Column(
                                        modifier = Modifier.weight(0.55f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        logoCropToggle()
                                        subActionButtons(
                                            onPickFile = { logoPicker.launch(arrayOf("image/*")) },
                                            onSearchGoogle = { googleTarget = EditMediaGoogleTarget.LOGO },
                                            hasMedia = logoPath.isNotBlank(),
                                            deleteLabelTarget = s.scrapeOptLogo,
                                            onDeleteConfirmed = { logoPath = "" }
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    logoPreviewBox(Modifier.fillMaxWidth().weight(1f))
                                    logoCropToggle()
                                    subActionButtons(
                                        onPickFile = { logoPicker.launch(arrayOf("image/*")) },
                                        onSearchGoogle = { googleTarget = EditMediaGoogleTarget.LOGO },
                                        hasMedia = logoPath.isNotBlank(),
                                        deleteLabelTarget = s.scrapeOptLogo,
                                        onDeleteConfirmed = { logoPath = "" }
                                    )
                                }
                            }
                        }

                        EditMediaSubPage.SCREENSHOTS -> {
                            val canAddMore = screenshotPaths.size < 3
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { screenshotPicker.launch(arrayOf("image/*")) },
                                        enabled = canAddMore,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("+ ${s.chooseFromFile}", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    OutlinedButton(
                                        onClick = { googleTarget = EditMediaGoogleTarget.SCREENSHOT },
                                        enabled = canAddMore,
                                        modifier = Modifier.weight(1f),
                                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = if (canAddMore) 0.7f else 0.25f))
                                    ) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.googleSearchBtn, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                Text(
                                    text = "${s.maxScreenshotsHint} (${screenshotPaths.size}/3)",
                                    color = if (canAddMore) EasyTextSecondary else EasyAccent,
                                    fontSize = 11.sp
                                )
                            }
                            if (screenshotPaths.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("—", color = EasyTextSecondary, fontSize = 15.sp)
                                }
                            } else {
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(screenshotPaths.size) { idx ->
                                        val ssPath = screenshotPaths[idx]
                                        val ssBmp = rememberFileBitmap(ssPath)
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(EasySurfaceVariant.copy(alpha = 0.55f))
                                                .padding(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(16f / 10f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(EasyBg),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (ssBmp != null) {
                                                    Image(
                                                        bitmap = ssBmp,
                                                        contentDescription = null,
                                                        contentScale = ContentScale.Fit,
                                                        filterQuality = FilterQuality.High,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    pendingDelete = "${s.scrapeOptScreenshots} #${idx + 1}" to {
                                                        screenshotPaths = screenshotPaths.filterIndexed { i, _ -> i != idx }
                                                    }
                                                },
                                                border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.7f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(s.delete, color = Color(0xFFEF5350), fontWeight = FontWeight.SemiBold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        EditMediaSubPage.VIDEO -> {
                            val localVideoFile = remember(videoPath) {
                                videoPath.takeIf { it.isNotBlank() }?.let { java.io.File(it) }?.takeIf { it.exists() }
                            }
                            val hasLocalVideo = localVideoFile != null
                            val hasLinkVideo = videoUrl.isNotBlank()
                            var previewUseLink by remember(hasLocalVideo, hasLinkVideo) {
                                mutableStateOf(!hasLocalVideo && hasLinkVideo)
                            }
                            var isPreviewMuted by remember { mutableStateOf(false) }
                            val rawPreviewSource = remember(localVideoFile, videoUrl, previewUseLink) {
                                when {
                                    previewUseLink && videoUrl.isNotBlank() -> videoUrl.trim()
                                    localVideoFile != null -> android.net.Uri.fromFile(localVideoFile).toString()
                                    videoUrl.isNotBlank() -> videoUrl.trim()
                                    else -> null
                                }
                            }
                            val videoControlsSection: @Composable () -> Unit = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = videoUrl,
                                        onValueChange = { videoUrl = it },
                                        label = { Text(s.scrapeOptVideoLink) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(EasySurfaceVariant.copy(alpha = 0.55f))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(s.scrapeOptVideoDownload, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                        Text(
                                            text = if (videoPath.isNotBlank()) java.io.File(videoPath).name else "—",
                                            color = EasyTextSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { videoPicker.launch(arrayOf("video/*")) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(s.chooseFromFile, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            if (videoPath.isNotBlank()) {
                                                OutlinedButton(
                                                    onClick = { pendingDelete = s.scrapeOptVideoDownload to { videoPath = "" } },
                                                    border = BorderStroke(1.dp, Color(0xFFEF5350).copy(alpha = 0.7f)),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(s.delete, color = Color(0xFFEF5350), fontSize = 12.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            val videoPlayerSection: @Composable (Modifier) -> Unit = { playerMod ->
                                Column(
                                    modifier = playerMod,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (rawPreviewSource != null) {
                                        val bothAvailable = hasLocalVideo && hasLinkVideo
                                        val linkActive = previewUseLink || (!hasLocalVideo && hasLinkVideo)
                                        val chipColors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = EasyAccent.copy(alpha = 0.22f),
                                            selectedLabelColor = EasyTextPrimary,
                                            selectedLeadingIconColor = EasyAccent,
                                            containerColor = EasyBg.copy(alpha = 0.45f),
                                            labelColor = EasyTextPrimary,
                                            disabledContainerColor = EasyBg.copy(alpha = 0.25f),
                                            disabledLabelColor = EasyTextSecondary.copy(alpha = 0.50f),
                                            disabledSelectedContainerColor = EasyBg.copy(alpha = 0.35f),
                                            disabledLeadingIconColor = EasyAccent.copy(alpha = 0.65f)
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            listOf(
                                                Triple(s.scrapeOptVideoDownload, !linkActive && hasLocalVideo, false),
                                                Triple(s.scrapeOptVideoLink, linkActive, true)
                                            ).forEach { (chipLabel, isChipSelected, useLinkTarget) ->
                                                FilterChip(
                                                    selected = isChipSelected,
                                                    enabled = bothAvailable,
                                                    onClick = { previewUseLink = useLinkTarget },
                                                    colors = chipColors,
                                                    leadingIcon = if (isChipSelected) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Default.Check,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    } else null,
                                                    label = {
                                                        Text(
                                                            text = chipLabel,
                                                            fontSize = 11.sp,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            OutlinedButton(
                                                onClick = { isPreviewMuted = !isPreviewMuted },
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text(
                                                    text = if (isPreviewMuted) "🔇" else "🔊",
                                                    fontSize = 13.sp
                                                )
                                            }
                                        }
                                        var resolvedPreviewUri by remember(rawPreviewSource) { mutableStateOf<String?>(null) }
                                        var isResolvingVideo by remember(rawPreviewSource) { mutableStateOf(true) }
                                        var videoErrorMsg by remember(rawPreviewSource) { mutableStateOf<String?>(null) }
                                        LaunchedEffect(rawPreviewSource) {
                                            isResolvingVideo = true
                                            videoErrorMsg = null
                                            resolvedPreviewUri = resolvePlayableVideoUri(context, rawPreviewSource)
                                            isResolvingVideo = false
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF0A0D14)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            val playableUri = resolvedPreviewUri
                                            if (isResolvingVideo || playableUri == null) {
                                                CircularProgressIndicator(color = EasyAccent, modifier = Modifier.size(28.dp))
                                            } else {
                                                val exoPlayer = remember(playableUri) {
                                                    buildLauncherExoPlayer(
                                                        context = context,
                                                        sourceUri = playableUri,
                                                        muted = isPreviewMuted,
                                                        autoPlay = false
                                                    )
                                                }
                                                LaunchedEffect(exoPlayer, isPreviewMuted) {
                                                    exoPlayer.volume = if (isPreviewMuted) 0f else 1f
                                                }
                                                DisposableEffect(exoPlayer) {
                                                    val listener = object : androidx.media3.common.Player.Listener {
                                                        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                                                            videoErrorMsg = error.localizedMessage ?: "Errore video"
                                                        }
                                                    }
                                                    exoPlayer.addListener(listener)
                                                    onDispose {
                                                        exoPlayer.removeListener(listener)
                                                        exoPlayer.release()
                                                    }
                                                }
                                                androidx.compose.ui.viewinterop.AndroidView(
                                                    factory = { ctx ->
                                                        (LayoutInflater.from(ctx).inflate(R.layout.view_texture_player, null) as androidx.media3.ui.PlayerView).apply {
                                                            player = exoPlayer
                                                        }
                                                    },
                                                    update = { pv ->
                                                        if (pv.player !== exoPlayer) {
                                                            pv.player = exoPlayer
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            if (videoErrorMsg != null) {
                                                Text(
                                                    text = videoErrorMsg!!,
                                                    color = Color(0xFFEF5350),
                                                    fontSize = 11.sp,
                                                    modifier = Modifier
                                                        .align(Alignment.TopCenter)
                                                        .background(Color.Black.copy(alpha = 0.7f))
                                                        .padding(6.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF0A0D14)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("—", color = EasyTextSecondary, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                            if (isLandscape) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(modifier = Modifier.weight(0.85f).verticalScroll(rememberScrollState())) {
                                        videoControlsSection()
                                    }
                                    videoPlayerSection(Modifier.weight(1.15f).fillMaxHeight())
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxWidth().weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    videoControlsSection()
                                    videoPlayerSection(Modifier.fillMaxWidth().weight(1f))
                                }
                            }
                        }
                    }

                    if (!isLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Button(onClick = { activeMediaSubPage = null }) {
                                Text(s.close, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { (targetLabel, confirmAction) ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = EasySurface,
            title = { Text(s.confirmDeleteMediaTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(s.confirmDeleteMediaMsg(targetLabel), color = EasyTextSecondary, fontSize = 14.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        confirmAction()
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC93B3B))
                ) {
                    Text(s.delete, color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    googleTarget?.let { target ->
        val (suffix, subDir, prefix) = when (target) {
            EditMediaGoogleTarget.COVER -> Triple("box art", null, "manual")
            EditMediaGoogleTarget.LOGO -> Triple("logo transparent png", "logos", "logo_manual")
            EditMediaGoogleTarget.SCREENSHOT -> Triple("gameplay screenshot", "screenshots", "ss_manual")
        }
        GoogleCoverSearchDialog(
            initialQuery = listOf(title.trim(), platformName.trim(), suffix)
                .filter { it.isNotBlank() }
                .joinToString(" "),
            gameId = game.id,
            subDir = subDir,
            filePrefix = prefix,
            platformName = platformName,
            onCoverPicked = { newPath ->
                when (target) {
                    EditMediaGoogleTarget.COVER -> {
                        coverPath = newPath
                        coverStatusMsg = "Copertina impostata da Google!"
                    }
                    EditMediaGoogleTarget.LOGO -> logoPath = newPath
                    EditMediaGoogleTarget.SCREENSHOT -> if (screenshotPaths.size < 3) {
                        screenshotPaths = (screenshotPaths + newPath).take(3)
                    }
                }
                googleTarget = null
            },
            onDismiss = { googleTarget = null }
        )
    }
}


@SuppressLint("SetJavaScriptEnabled", "JavascriptInterface")
@Composable
internal fun GoogleCoverSearchDialog(
    initialQuery: String,
    gameId: Long,
    subDir: String? = null,
    filePrefix: String = "manual",
    platformName: String = "",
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
            val saved = saveCoverFromUrlOrData(context, gameId, url, subDir = subDir, filePrefix = filePrefix, platformName = platformName)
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
internal fun CreateFavoriteFolderDialog(
    onDismiss: () -> Unit,
    onCreate: (String) -> Unit
) {
    val s = LocalAppStrings.current
    var folderName by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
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
                onClick = { onCreate(folderName) },
                enabled = folderName.isNotBlank()
            ) {
                Text(s.create)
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
internal fun FavoriteFolderPickerDialog(
    game: GameItem,
    folders: List<FavoriteFolderItem>,
    onToggleFolder: (Long) -> Unit,
    onCreateFolder: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var showNewFolderDialog by remember { mutableStateOf(false) }
    val initialFolderIds = remember(game.id) { game.favoriteFolderIds.toSet() }
    var selectedFolderIds by remember(game.id) { mutableStateOf(initialFolderIds) }
    val hasChanges = selectedFolderIds != initialFolderIds
    var showUnsavedFavConfirm by remember { mutableStateOf(false) }
    val doSaveFavs = {
        folders.forEach { folder ->
            val want = folder.id in selectedFolderIds
            val had = folder.id in game.favoriteFolderIds
            if (want != had) {
                onToggleFolder(folder.id)
            }
        }
        onDismiss()
    }
    val requestFavClose = {
        if (hasChanges) showUnsavedFavConfirm = true else onDismiss()
    }

    if (showUnsavedFavConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasChanges,
            onSave = {
                showUnsavedFavConfirm = false
                doSaveFavs()
            },
            onDiscard = {
                showUnsavedFavConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedFavConfirm = false }
        )
    }

    if (showNewFolderDialog) {
        CreateFavoriteFolderDialog(
            onDismiss = { showNewFolderDialog = false },
            onCreate = { folderName ->
                onCreateFolder(folderName)
                showNewFolderDialog = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = requestFavClose,
        containerColor = EasySurface,
        title = { Text(s.manageFavFolders, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = s.favFoldersChoosePrompt.replace("%s", game.title),
                    color = EasyTextSecondary,
                    fontSize = 13.sp
                )
                EasyInfoBanner(text = s.favFoldersInfoBanner)
                androidx.compose.runtime.CompositionLocalProvider(
                    androidx.compose.material3.LocalMinimumInteractiveComponentSize provides androidx.compose.ui.unit.Dp.Unspecified
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        folders.forEach { folder ->
                            val checked = folder.id in selectedFolderIds
                            val toggleLocal = {
                                selectedFolderIds = if (checked) {
                                    selectedFolderIds - folder.id
                                } else {
                                    selectedFolderIds + folder.id
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { toggleLocal() }
                                    .padding(vertical = 3.dp, horizontal = 2.dp)
                            ) {
                                Checkbox(
                                    checked = checked,
                                    onCheckedChange = { toggleLocal() },
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(folder.name, color = EasyTextPrimary, fontSize = 14.sp)
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    OutlinedButton(
                        onClick = { showNewFolderDialog = true },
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
        },
        confirmButton = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EasySaveButton(
                    label = s.save,
                    enabled = hasChanges,
                    onClick = doSaveFavs
                )
                EasyCloseButton(
                    label = s.close,
                    onClick = requestFavClose
                )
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
        keepFolderStructure: Boolean,
        videoStorageMode: com.easylauncher.android.data.VideoStorageMode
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
    var videoStorageMode by remember {
        mutableStateOf(initial?.videoStorageMode ?: com.easylauncher.android.data.VideoStorageMode.LINK)
    }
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = if (isLandscape) 2.dp else 8.dp),
                modifier = Modifier.fillMaxWidth().then(if (isLandscape) Modifier.height(34.dp) else Modifier)
            ) {
                if (previewBitmap != null) {
                    Image(bitmap = previewBitmap, contentDescription = null, modifier = Modifier.size(if (isLandscape) 22.dp else 28.dp))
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
                        .size(if (isLandscape) 40.dp else 48.dp)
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
                            modifier = Modifier.size(if (isLandscape) 34.dp else 42.dp)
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

    @Composable
    fun sectionCard(
        title: String,
        content: @Composable () -> Unit
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = EasySurfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isLandscape) 10.dp else 12.dp, vertical = if (isLandscape) 6.dp else 10.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 4.dp else 8.dp)
            ) {
                Text(
                    text = title,
                    color = EasyAccent,
                    fontSize = if (isLandscape) 13.sp else 14.sp,
                    fontWeight = FontWeight.Bold
                )
                content()
            }
        }
    }

    val romFolderSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 2.dp else 4.dp)) {
            OutlinedButton(
                onClick = { folderPicker.launch(null) },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = if (isLandscape) 2.dp else 8.dp),
                modifier = Modifier.fillMaxWidth().then(if (isLandscape) Modifier.height(34.dp) else Modifier)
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
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                scanSubfolders = !scanSubfolders
                                if (!scanSubfolders) keepFolderStructure = false
                            }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = scanSubfolders,
                            onCheckedChange = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Sottocartelle", color = EasyTextPrimary, fontSize = 12.sp, maxLines = 1)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (scanSubfolders) 1f else 0.45f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(enabled = scanSubfolders) {
                                keepFolderStructure = !keepFolderStructure
                            }
                            .padding(vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = keepFolderStructure && scanSubfolders,
                            enabled = scanSubfolders,
                            onCheckedChange = null
                        )
                        Spacer(Modifier.width(6.dp))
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
        Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 2.dp else 4.dp)) {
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = if (isLandscape) 2.dp else 8.dp),
                border = BorderStroke(
                    1.dp,
                    if (useRetroArchCore) EasyTextSecondary.copy(alpha = 0.15f) else EasyTextSecondary.copy(alpha = 0.45f)
                ),
                modifier = Modifier.fillMaxWidth().then(if (isLandscape) Modifier.height(34.dp) else Modifier)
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

            if (!isLandscape) Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { toggleRetroArch(!useRetroArchCore) }
                    .padding(vertical = if (isLandscape) 3.dp else 2.dp)
            ) {
                Checkbox(
                    checked = useRetroArchCore,
                    onCheckedChange = if (isLandscape) null else toggleRetroArch
                )
                if (isLandscape) Spacer(Modifier.width(6.dp))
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
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = if (isLandscape) 2.dp else 8.dp),
                modifier = Modifier.fillMaxWidth().then(if (isLandscape) Modifier.height(34.dp) else Modifier)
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

    val videoSection: @Composable () -> Unit = {
        if (emulatorPackage != "android.app") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilterChip(
                        selected = videoStorageMode == com.easylauncher.android.data.VideoStorageMode.LINK,
                        onClick = { videoStorageMode = com.easylauncher.android.data.VideoStorageMode.LINK },
                        label = { Text(s.videoModeLink, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.fillMaxWidth().then(if (isLandscape) Modifier.height(30.dp) else Modifier)
                    )
                    Text(
                        text = s.videoSavesSpaceHint,
                        color = EasyTextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilterChip(
                    selected = videoStorageMode == com.easylauncher.android.data.VideoStorageMode.DOWNLOAD,
                    onClick = { videoStorageMode = com.easylauncher.android.data.VideoStorageMode.DOWNLOAD },
                    label = { Text(s.videoModeDownload, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    modifier = Modifier.weight(1f).then(if (isLandscape) Modifier.height(30.dp) else Modifier)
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
            scanSubfolders && keepFolderStructure,
            videoStorageMode
        )
    }

    val initialExtsText = remember(initial?.id) {
        if (initial != null) initial.romExtensions.joinToString(", ") { ".$it" } else ""
    }
    val hasPlatformChanges = if (initial == null) {
        selectedPreset != null ||
            name.isNotBlank() ||
            shortCode.isNotBlank() ||
            iconAsset.isNotBlank() ||
            extensionsText.isNotBlank() ||
            romTreeUri.isNotBlank() ||
            emulatorPackage.isNotBlank() ||
            emulatorCustomPath.isNotBlank() ||
            videoStorageMode != com.easylauncher.android.data.VideoStorageMode.LINK
    } else {
        name != initial.name ||
            shortCode != initial.shortCode ||
            iconAsset != initial.iconAsset ||
            badgeColorHex != initial.badgeColorHex ||
            extensionsText != initialExtsText ||
            romTreeUri != initial.romTreeUri ||
            scanSubfolders != initial.scanSubfolders ||
            keepFolderStructure != initial.keepFolderStructure ||
            emulatorPackage != initial.emulatorPackage ||
            emulatorCustomPath != initial.emulatorCustomPath ||
            videoStorageMode != initial.videoStorageMode
    }
    val canSavePlatform = if (initial == null) {
        if (isPresetMode) (selectedPreset != null && name.isNotBlank()) else name.isNotBlank()
    } else {
        name.isNotBlank() && hasPlatformChanges
    }
    var showUnsavedPlatformConfirm by remember { mutableStateOf(false) }
    val requestPlatformClose = {
        if (hasPlatformChanges) showUnsavedPlatformConfirm = true else onDismiss()
    }

    if (showUnsavedPlatformConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = canSavePlatform,
            onSave = {
                showUnsavedPlatformConfirm = false
                doSave()
            },
            onDiscard = {
                showUnsavedPlatformConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedPlatformConfirm = false }
        )
    }

    Dialog(
        onDismissRequest = requestPlatformClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        HideDialogStatusBar()
        Surface(
            shape = RectangleShape,
            color = EasySurface,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 16.dp, vertical = if (isLandscape) 4.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 4.dp else 10.dp)
            ) {
                val platformActionButtons: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        EasySaveButton(
                            label = s.save,
                            enabled = canSavePlatform,
                            onClick = doSave
                        )
                        EasyCloseButton(
                            label = s.close,
                            onClick = requestPlatformClose
                        )
                    }
                }
                if (isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            if (initial == null) "Nuova Piattaforma" else "Modifica Piattaforma",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        modeChipsSection()
                        platformActionButtons()
                    }
                    androidx.compose.runtime.CompositionLocalProvider(
                        androidx.compose.material3.LocalMinimumInteractiveComponentSize provides androidx.compose.ui.unit.Dp.Unspecified
                    ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            sectionCard("Piattaforma") {
                                presetSelectorSection()
                                iconAndNameSection()
                                if (!isAndroidAppsMode) {
                                    extensionsSection()
                                }
                            }
                            if (!isAndroidAppsMode) {
                                sectionCard("Cartella ROM") {
                                    romFolderSection()
                                }
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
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
                                sectionCard("Emulatore") {
                                    emulatorSection()
                                }
                                if (emulatorPackage != "android.app") {
                                    sectionCard(s.videoModeLabel) {
                                        videoSection()
                                    }
                                }
                            }
                        }
                    }
                    }
                } else {
                    Text(
                        if (initial == null) "Nuova Piattaforma" else "Modifica Piattaforma",
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        modeChipsSection()
                        sectionCard("Piattaforma") {
                            presetSelectorSection()
                            iconAndNameSection()
                            if (!isAndroidAppsMode) {
                                extensionsSection()
                            }
                        }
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
                            sectionCard("Cartella ROM") {
                                romFolderSection()
                            }
                            sectionCard("Emulatore") {
                                emulatorSection()
                            }
                            if (emulatorPackage != "android.app") {
                                sectionCard(s.videoModeLabel) {
                                    videoSection()
                                }
                            }
                        }
                    }
                }
                if (!isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        platformActionButtons()
                    }
                }
            }
        }
    }

    if (showIconPicker) {
        Dialog(
            onDismissRequest = { showIconPicker = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            Surface(
                shape = RectangleShape,
                color = EasySurface,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Scegli Icona",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (isLandscape) {
                            OutlinedButton(
                                onClick = { customIconPicker.launch(arrayOf("image/*")) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.6f)),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Scegli immagine dal dispositivo…", color = EasyTextPrimary, fontSize = 12.sp)
                            }
                        }
                        TextButton(onClick = { showIconPicker = false }) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                    if (!isLandscape) {
                        OutlinedButton(
                            onClick = { customIconPicker.launch(arrayOf("image/*")) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Scegli immagine dal dispositivo…", color = EasyTextPrimary)
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = if (isLandscape) 72.dp else 64.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(PlatformPresets.all, key = { it.name }) { preset ->
                            val bmp = rememberAssetBitmap(preset.iconAsset)
                            Box(
                                modifier = Modifier
                                    .size(if (isLandscape) 72.dp else 64.dp)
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
                                        modifier = Modifier.size(if (isLandscape) 52.dp else 46.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPresetPicker) {
        Dialog(
            onDismissRequest = { showPresetPicker = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            Surface(
                shape = RectangleShape,
                color = EasySurface,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 8.dp else 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Scegli Piattaforma",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showPresetPicker = false }) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 3 else 1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(PlatformPresets.all, key = { it.name }) { preset ->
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
                                        emulatorPackage = if (preset.emulatorPackage.startsWith("com.retroarch")) "" else preset.emulatorPackage
                                        emulatorCustomPath = ""
                                        showPresetPicker = false
                                    }
                                    .padding(if (isLandscape) 8.dp else 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (bmp != null) {
                                    Image(bitmap = bmp, contentDescription = preset.name, modifier = Modifier.size(32.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(preset.name, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        preset.romExtensions.joinToString(", ") { ".$it" },
                                        color = EasyTextSecondary,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAppPicker) {
        val filteredApps = remember(installedApps, appSearchQuery) {
            val q = appSearchQuery.trim()
            if (q.isEmpty()) installedApps
            else installedApps.filter {
                it.label.contains(q, ignoreCase = true) || it.packageName.contains(q, ignoreCase = true)
            }
        }
        Dialog(
            onDismissRequest = { showAppPicker = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            Surface(
                shape = RectangleShape,
                color = EasySurface,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Scegli App / Emulatore",
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showAppPicker = false }) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                    OutlinedTextField(
                        value = appSearchQuery,
                        onValueChange = { appSearchQuery = it },
                        label = { Text("Cerca app installata…") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 3 else 1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    .padding(if (isLandscape) 8.dp else 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (appInfo.icon != null) {
                                    Image(bitmap = appInfo.icon, contentDescription = appInfo.label, modifier = Modifier.size(32.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(appInfo.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(appInfo.packageName, color = EasyTextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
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
        Dialog(
            onDismissRequest = { showCorePicker = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            HideDialogStatusBar()
            Surface(
                shape = RectangleShape,
                color = EasySurface,
                modifier = Modifier.fillMaxSize()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            s.chooseRetroArchCore,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { showCorePicker = false }) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                    OutlinedTextField(
                        value = coreSearchQuery,
                        onValueChange = { coreSearchQuery = it },
                        label = { Text(s.searchCoreHint) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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
                                    .padding(if (isLandscape) 8.dp else 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(core.label, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${core.systems} • ${core.coreFile}", color = EasyTextSecondary, fontSize = 10.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

