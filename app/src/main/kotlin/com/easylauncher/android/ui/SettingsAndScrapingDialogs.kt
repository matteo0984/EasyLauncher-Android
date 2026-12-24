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
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
internal fun SettingsDialog(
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
    onOpenControllerSettings: () -> Unit = {},
    onOpenRetroAchievements: () -> Unit = {},
    onOpenImportWindows: () -> Unit = {}
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = cfg.screenHeightDp < 540
    var showInfoDialog by remember { mutableStateOf(false) }
    var showInterfaceDialog by remember { mutableStateOf(false) }
    var showCheckUpdateDialog by remember { mutableStateOf(false) }

    @Composable
    fun settingsOptionCard(
        icon: androidx.compose.ui.graphics.vector.ImageVector,
        title: String,
        subtitle: String,
        onClick: () -> Unit,
        modifier: Modifier = Modifier,
        customIcon: (@Composable () -> Unit)? = null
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
                .padding(if (isLandscape || isCompactHeight) 10.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (customIcon != null) {
                customIcon()
            } else {
                Icon(icon, contentDescription = null, tint = EasyAccent)
            }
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

    @Composable
    fun settingsSectionBox(
        title: String,
        content: @Composable () -> Unit
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(EasyBg.copy(alpha = 0.35f))
                .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight || isLandscape) 7.dp else 8.dp)
        ) {
            Text(
                text = title,
                color = EasyAccent,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier.padding(start = 2.dp)
            )
            content()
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
                    .heightIn(max = (cfg.screenHeightDp * 0.92f).dp)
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
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        settingsSectionBox(s.settingsSecPlatforms) {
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
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        settingsSectionBox(s.settingsSecOptions) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                settingsOptionCard(
                                    icon = Icons.Default.EmojiEvents,
                                    title = s.raTitle,
                                    subtitle = s.raSettingsSub,
                                    onClick = onOpenRetroAchievements,
                                    modifier = Modifier.weight(1f)
                                )
                                settingsOptionCard(
                                    icon = Icons.Default.Visibility,
                                    title = s.hiddenGamesTitle(hiddenGamesCount),
                                    subtitle = if (hiddenGamesCount > 0) s.hiddenGamesSub else s.hiddenGamesEmpty,
                                    onClick = onOpenHiddenGames,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                settingsOptionCard(
                                    icon = Icons.Default.GridView,
                                    title = s.interfaceTitle,
                                    subtitle = s.interfaceSub,
                                    onClick = { showInterfaceDialog = true },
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
                                    icon = Icons.Default.SportsEsports,
                                    title = s.controllerSettingsTitle,
                                    subtitle = s.controllerSettingsSub,
                                    onClick = onOpenControllerSettings,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(Modifier.weight(1f))
                            }
                        }

                        settingsSectionBox(s.settingsSecTools) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                settingsOptionCard(
                                    icon = Icons.Default.FolderOpen,
                                    title = s.desktopImport.title,
                                    subtitle = s.desktopImport.sub,
                                    onClick = onOpenImportWindows,
                                    modifier = Modifier.weight(1f),
                                    customIcon = { WindowsToAndroidIcon() }
                                )
                                settingsOptionCard(
                                    icon = Icons.Default.Refresh,
                                    title = s.appUpdate.checkBtn,
                                    subtitle = "v${com.easylauncher.android.BuildConfig.VERSION_NAME}",
                                    onClick = { showCheckUpdateDialog = true },
                                    modifier = Modifier.weight(1f)
                                )
                            }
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
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showInfoDialog = true }) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.infoTitle, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = onDismiss) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                }
            }
        }
    } else {
        androidx.compose.ui.window.Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = EasySurface,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 460.dp)
                    .heightIn(max = (cfg.screenHeightDp * 0.90f).dp)
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = null, tint = EasyAccent)
                        Text(s.settings, color = EasyTextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 10.dp)
                    ) {
                        settingsSectionBox(s.settingsSecPlatforms) {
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
                        }

                        settingsSectionBox(s.settingsSecOptions) {
                            settingsOptionCard(
                                icon = Icons.Default.EmojiEvents,
                                title = s.raTitle,
                                subtitle = s.raSettingsSub,
                                onClick = onOpenRetroAchievements,
                                modifier = Modifier.fillMaxWidth()
                            )
                            settingsOptionCard(
                                icon = Icons.Default.Visibility,
                                title = s.hiddenGamesTitle(hiddenGamesCount),
                                subtitle = if (hiddenGamesCount > 0) s.hiddenGamesSub else s.hiddenGamesEmpty,
                                onClick = onOpenHiddenGames,
                                modifier = Modifier.fillMaxWidth()
                            )
                            settingsOptionCard(
                                icon = Icons.Default.GridView,
                                title = s.interfaceTitle,
                                subtitle = s.interfaceSub,
                                onClick = { showInterfaceDialog = true },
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
                                icon = Icons.Default.SportsEsports,
                                title = s.controllerSettingsTitle,
                                subtitle = s.controllerSettingsSub,
                                onClick = onOpenControllerSettings,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        settingsSectionBox(s.settingsSecTools) {
                            settingsOptionCard(
                                icon = Icons.Default.FolderOpen,
                                title = s.desktopImport.title,
                                subtitle = s.desktopImport.sub,
                                onClick = onOpenImportWindows,
                                modifier = Modifier.fillMaxWidth(),
                                customIcon = { WindowsToAndroidIcon() }
                            )
                            settingsOptionCard(
                                icon = Icons.Default.Refresh,
                                title = s.appUpdate.checkBtn,
                                subtitle = "v${com.easylauncher.android.BuildConfig.VERSION_NAME}",
                                onClick = { showCheckUpdateDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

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
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showInfoDialog = true }) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = EasyAccent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(s.infoTitle, color = EasyTextPrimary, fontWeight = FontWeight.SemiBold)
                        }
                        TextButton(onClick = onDismiss) {
                            Text(s.close, color = EasyTextSecondary)
                        }
                    }
                }
            }
        }
    }

    if (showInterfaceDialog) {
        AlertDialog(
            onDismissRequest = { showInterfaceDialog = false },
            containerColor = EasySurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.GridView, contentDescription = null, tint = EasyAccent)
                    Text(s.interfaceTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    settingsOptionCard(
                        icon = Icons.Default.Palette,
                        title = s.appearanceTitle,
                        subtitle = s.appearanceSub,
                        onClick = {
                            showInterfaceDialog = false
                            onOpenAppearance()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    settingsOptionCard(
                        icon = Icons.Default.SwapVert,
                        title = s.platformSortTitle,
                        subtitle = if (sortMode == PlatformSortMode.CUSTOM) s.sortCurrentCustom else s.sortCurrentAlpha,
                        onClick = {
                            showInterfaceDialog = false
                            onOpenPlatformSort()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInterfaceDialog = false }) {
                    Text(s.close, color = EasyAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showInfoDialog) {
        val githubUrl = "https://github.com/matteo0984/EasyLauncher-Android"
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            containerColor = EasySurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = EasyAccent)
                    Text("EasyLauncher", color = EasyTextPrimary, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(s.versionLabel, color = EasyTextSecondary, fontSize = 14.sp)
                        Text(
                            text = "v${com.easylauncher.android.BuildConfig.VERSION_NAME}",
                            color = EasyAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    Intent(Intent.ACTION_VIEW, android.net.Uri.parse(githubUrl))
                                )
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.openGithubLabel,
                            color = EasyTextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) {
                    Text(s.close, color = EasyAccent, fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    if (showCheckUpdateDialog) {
        val upd = s.appUpdate
        var checkingUpdate by remember { mutableStateOf(true) }
        var updateStatus by remember { mutableStateOf<String?>(upd.checking) }
        var foundUpdate by remember { mutableStateOf<com.easylauncher.android.data.AppUpdateInfo?>(null) }

        LaunchedEffect(Unit) {
            val res = runCatching {
                com.easylauncher.android.data.AppUpdater.checkForUpdates()
            }.getOrElse {
                checkingUpdate = false
                updateStatus = upd.errMsg
                return@LaunchedEffect
            }
            checkingUpdate = false
            if (res != null) {
                updateStatus = null
                foundUpdate = res
            } else {
                updateStatus = upd.upToDateFmt(com.easylauncher.android.BuildConfig.VERSION_NAME)
            }
        }

        if (foundUpdate != null) {
            AppUpdateDialog(
                info = foundUpdate!!,
                onDismiss = {
                    foundUpdate = null
                    showCheckUpdateDialog = false
                }
            )
        } else {
            AlertDialog(
                onDismissRequest = { if (!checkingUpdate) showCheckUpdateDialog = false },
                containerColor = EasySurface,
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = EasyAccent)
                        Text(upd.checkBtn, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (checkingUpdate) {
                            CircularProgressIndicator(
                                color = EasyAccent,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(updateStatus.orEmpty(), color = EasyTextSecondary, fontSize = 14.sp)
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !checkingUpdate,
                        onClick = { showCheckUpdateDialog = false }
                    ) {
                        Text(s.close, color = EasyAccent, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }
    }
}


@Composable
internal fun ControllerSettingsDialog(
    initial: ControllerSettings,
    onDismiss: () -> Unit,
    onSave: (ControllerSettings) -> Unit
) {
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    var current by remember(initial) { mutableStateOf(initial) }
    var listeningAction by remember { mutableStateOf<ControllerAction?>(null) }
    val hasChanges = current != initial
    var showUnsavedCtrlConfirm by remember { mutableStateOf(false) }
    val requestCtrlClose = {
        if (listeningAction != null) {
            listeningAction = null
        } else if (hasChanges) {
            showUnsavedCtrlConfirm = true
        } else {
            onDismiss()
        }
    }
    if (showUnsavedCtrlConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasChanges,
            onSave = {
                showUnsavedCtrlConfirm = false
                onSave(current)
                onDismiss()
            },
            onDiscard = {
                showUnsavedCtrlConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedCtrlConfirm = false }
        )
    }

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
        onDismissRequest = requestCtrlClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = EasySurface,
            modifier = Modifier
                .fillMaxWidth(if (isLandscape) 0.92f else 0.95f)
                .widthIn(max = 720.dp)
                .heightIn(max = (cfg.screenHeightDp * 0.94f).dp)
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
                        current = current.copy(keyBindings = nextMap)
                        listeningAction = null
                        return@onPreviewKeyEvent true
                    }
                    if (ev.type == KeyEventType.KeyDown && ev.nativeKeyEvent.keyCode == android.view.KeyEvent.KEYCODE_BUTTON_B) {
                        requestCtrlClose()
                        return@onPreviewKeyEvent true
                    }
                    false
                }
        ) {
            Column(
                modifier = Modifier.padding(if (isLandscape) 12.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        current = current.copy(layout = ControllerButtonLayout.XBOX)
                                    }
                                    .padding(end = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                androidx.compose.material3.RadioButton(
                                    selected = current.layout == ControllerButtonLayout.XBOX,
                                    onClick = {
                                        current = current.copy(layout = ControllerButtonLayout.XBOX)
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
                                        current = current.copy(swapAB = !current.swapAB)
                                    }
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = current.swapAB,
                                    enabled = current.layout == ControllerButtonLayout.XBOX,
                                    onCheckedChange = { chk ->
                                        current = current.copy(swapAB = chk)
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
                                    current = current.copy(layout = ControllerButtonLayout.PLAYSTATION)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = current.layout == ControllerButtonLayout.PLAYSTATION,
                                onClick = {
                                    current = current.copy(layout = ControllerButtonLayout.PLAYSTATION)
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
                                    current = current.copy(layout = ControllerButtonLayout.NONE)
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.RadioButton(
                                selected = current.layout == ControllerButtonLayout.NONE,
                                onClick = {
                                    current = current.copy(layout = ControllerButtonLayout.NONE)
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
                    modifier = Modifier.fillMaxWidth()
                ) {
                    @Composable
                    fun mappingRow(action: ControllerAction, modifier: Modifier = Modifier) {
                        val isListening = listeningAction == action
                        Row(
                            modifier = modifier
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
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isListening) s.controllerPressPrompt else actionLabel(action),
                                color = if (isListening) EasyAccent else EasyTextPrimary,
                                fontSize = 12.5.sp,
                                fontWeight = if (isListening) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (easyDarkTheme) Color(0xFF0B101B) else Color(0xFFE2E8F0))
                                    .border(1.dp, (if (easyDarkTheme) EasyAccent else Color(0xFFC25E00)).copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                KeySymbolGlyph(
                                    label = current.badgeFor(action),
                                    color = if (easyDarkTheme) EasyAccent else Color(0xFFC25E00),
                                    glyphSize = 11.dp,
                                    fontSize = 11.sp,
                                    lineHeight = 12.sp
                                )
                            }
                        }
                    }

                    val allActions = ControllerAction.entries.toList()
                    if (isLandscape) {
                        val half = (allActions.size + 1) / 2
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                allActions.take(half).forEach { mappingRow(it) }
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                allActions.drop(half).forEach { mappingRow(it) }
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            allActions.forEach { mappingRow(it) }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TextButton(
                        onClick = {
                            listeningAction = null
                            current = ControllerSettings(layout = current.layout, swapAB = false, keyBindings = emptyMap())
                        },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(s.controllerResetDefaults, color = EasyTextSecondary, fontSize = 12.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    EasySaveButton(
                        label = s.save,
                        enabled = hasChanges,
                        onClick = {
                            onSave(current)
                            onDismiss()
                        }
                    )
                    EasyCloseButton(
                        label = s.close,
                        onClick = requestCtrlClose
                    )
                }
            }
        }
    }
}


@Composable
internal fun LanguageDialog(
    currentLanguage: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = cfg.screenHeightDp < 540
    var showInfoDialog by remember { mutableStateOf(false) }
    var showInterfaceDialog by remember { mutableStateOf(false) }
    var showCheckUpdateDialog by remember { mutableStateOf(false) }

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
internal fun AppearanceDialog(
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
    val hasChanges = themeMode != currentTheme || bgMode != currentBgMode || bgPath != currentBgPath
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = cfg.screenHeightDp < 540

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
            Text(s.themeSection, color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            optionPill(
                title = s.darkTheme,
                subtitle = s.darkThemeSub,
                selected = themeMode == AppThemeMode.DARK,
                onClick = { themeMode = AppThemeMode.DARK }
            )
            optionPill(
                title = s.lightTheme,
                subtitle = s.lightThemeSub,
                selected = themeMode == AppThemeMode.LIGHT,
                onClick = { themeMode = AppThemeMode.LIGHT }
            )
        }
    }

    val bgSection: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(s.backgroundSection, color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            optionPill(
                title = s.bgDynamic,
                subtitle = s.bgDynamicSub,
                selected = bgMode == BackgroundMode.DYNAMIC,
                onClick = { bgMode = BackgroundMode.DYNAMIC }
            )
            optionPill(
                title = s.bgCustom,
                subtitle = if (bgPath.isNotBlank()) s.bgCustomSubSelected else s.bgCustomSubEmpty,
                selected = bgMode == BackgroundMode.CUSTOM,
                onClick = { bgMode = BackgroundMode.CUSTOM }
            )
            val isCustomBg = bgMode == BackgroundMode.CUSTOM
            OutlinedButton(
                onClick = { bgPicker.launch(arrayOf("image/*")) },
                enabled = isCustomBg,
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = if (isCustomBg) Color.Transparent else EasyBg.copy(alpha = 0.55f),
                    disabledContainerColor = EasyBg.copy(alpha = 0.55f)
                ),
                border = BorderStroke(
                    1.dp,
                    if (isCustomBg) EasyAccent.copy(alpha = 0.7f) else EasyTextSecondary.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (isCustomBg) 1f else 0.45f)
            ) {
                Icon(
                    Icons.Default.Image,
                    contentDescription = null,
                    tint = if (isCustomBg) EasyAccent else EasyTextSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    s.chooseBgImage,
                    color = if (isCustomBg) EasyTextPrimary else EasyTextSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }

    var showUnsavedAppearanceConfirm by remember { mutableStateOf(false) }
    val requestAppearanceClose = {
        if (hasChanges) showUnsavedAppearanceConfirm = true else onDismiss()
    }
    if (showUnsavedAppearanceConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasChanges,
            onSave = {
                showUnsavedAppearanceConfirm = false
                onSave(themeMode, bgMode, bgPath)
            },
            onDiscard = {
                showUnsavedAppearanceConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedAppearanceConfirm = false }
        )
    }

    AlertDialog(
        onDismissRequest = requestAppearanceClose,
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EasySaveButton(
                    label = s.save,
                    enabled = hasChanges,
                    onClick = { onSave(themeMode, bgMode, bgPath) }
                )
                EasyCloseButton(
                    label = s.close,
                    onClick = requestAppearanceClose
                )
            }
        }
    )
}


@Composable
internal fun PlatformSortDialog(
    currentMode: PlatformSortMode,
    onSelect: (PlatformSortMode) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    var selectedMode by remember { mutableStateOf(currentMode) }
    val hasChanges = selectedMode != currentMode
    var showUnsavedSortConfirm by remember { mutableStateOf(false) }
    val requestSortClose = {
        if (hasChanges) showUnsavedSortConfirm = true else onDismiss()
    }
    if (showUnsavedSortConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasChanges,
            onSave = {
                showUnsavedSortConfirm = false
                onSelect(selectedMode)
            },
            onDiscard = {
                showUnsavedSortConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedSortConfirm = false }
        )
    }

    AlertDialog(
        onDismissRequest = requestSortClose,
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
                    val selected = selectedMode == mode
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
                            .clickable { selectedMode = mode }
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
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EasySaveButton(
                    label = s.save,
                    enabled = hasChanges,
                    onClick = { onSelect(selectedMode) }
                )
                EasyCloseButton(
                    label = s.close,
                    onClick = requestSortClose
                )
            }
        }
    )
}


@Composable
internal fun ScanPlatformsDialog(
    platforms: List<PlatformItem>,
    onStartScan: (Set<Long>) -> Unit,
    onDismiss: () -> Unit
) {
    val rootPlatforms = remember(platforms) {
        platforms.filter { it.parentId == null && !it.isAndroidAppsPlatform() && it.romTreeUri.isNotBlank() }
    }
    val allIds = remember(rootPlatforms) { rootPlatforms.map { it.id }.toSet() }
    var selectedIds by remember(allIds) { mutableStateOf(allIds) }
    val s = LocalAppStrings.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val allSelected = selectedIds.size == rootPlatforms.size && rootPlatforms.isNotEmpty()

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, tint = EasyAccent)
                    Text(
                        s.refreshFoldersTitle,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLandscape) {
                        TextButton(onClick = onDismiss) {
                            Text(s.cancel, color = EasyTextSecondary)
                        }
                        Button(
                            onClick = { onStartScan(selectedIds) },
                            enabled = selectedIds.isNotEmpty()
                        ) {
                            Text(s.scanRunBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Text(s.scanSelectHint, color = EasyTextSecondary, fontSize = 12.sp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(EasySurfaceVariant)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                selectedIds = if (allSelected) emptySet() else allIds
                            }
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            s.allPlatforms,
                            color = EasyAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    androidx.compose.material3.HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isLandscape) {
                            rootPlatforms.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { p ->
                                        val isSel = p.id in selectedIds
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable {
                                                    selectedIds = if (isSel) selectedIds - p.id else selectedIds + p.id
                                                }
                                                .padding(horizontal = 4.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(checked = isSel, onCheckedChange = null)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                p.name,
                                                color = EasyTextPrimary,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            rootPlatforms.forEach { p ->
                                val isSel = p.id in selectedIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            selectedIds = if (isSel) selectedIds - p.id else selectedIds + p.id
                                        }
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = isSel, onCheckedChange = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        p.name,
                                        color = EasyTextPrimary,
                                        fontSize = 13.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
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
                        TextButton(onClick = onDismiss) {
                            Text(s.cancel, color = EasyTextSecondary)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = { onStartScan(selectedIds) },
                            enabled = selectedIds.isNotEmpty()
                        ) {
                            Text(s.scanRunBtn, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}


@Composable
internal fun ScrapeCoversDialog(
    platforms: List<PlatformItem>,
    games: List<GameItem>,
    extraApiCount: Int,
    onDismiss: () -> Unit,
    onOpenApiKeys: () -> Unit,
    onStartScrape: (Set<Long>, Boolean, Boolean, com.easylauncher.android.data.ScrapeOptions) -> Unit
) {
    val rootPlatforms = remember(platforms) { platforms.filter { it.parentId == null && !it.isAndroidAppsPlatform() } }
    val allIds = remember(rootPlatforms) { rootPlatforms.map { it.id }.toSet() }
    var selectedPlatformIds by remember(allIds) { mutableStateOf(allIds) }
    var onlyMissing by remember { mutableStateOf(true) }
    var clearBeforeScan by remember { mutableStateOf(false) }
    var optCovers by remember { mutableStateOf(true) }
    var optLogo by remember { mutableStateOf(true) }
    var optDesc by remember { mutableStateOf(true) }
    var optGenre by remember { mutableStateOf(true) }
    var optYear by remember { mutableStateOf(true) }
    var optDev by remember { mutableStateOf(true) }
    var optPub by remember { mutableStateOf(true) }
    var optPlayers by remember { mutableStateOf(true) }
    var optRating by remember { mutableStateOf(true) }
    var optScreenshots by remember { mutableStateOf(true) }
    var optMaxScreenshots by remember { mutableStateOf(1) }
    var optVideoLink by remember { mutableStateOf(true) }
    var optVideoDownload by remember { mutableStateOf(false) }
    fun buildOptions() = com.easylauncher.android.data.ScrapeOptions(
        downloadCovers = optCovers,
        downloadLogo = optLogo,
        downloadDescription = optDesc,
        downloadGenre = optGenre,
        downloadReleaseYear = optYear,
        downloadDeveloper = optDev,
        downloadPublisher = optPub,
        downloadPlayers = optPlayers,
        downloadRating = optRating,
        downloadScreenshots = optScreenshots,
        maxScreenshots = optMaxScreenshots,
        downloadVideoLink = optVideoLink,
        downloadVideoFile = optVideoDownload
    )
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = cfg.screenHeightDp < 540
    var showInfoDialog by remember { mutableStateOf(false) }
    var showInterfaceDialog by remember { mutableStateOf(false) }
    var showCheckUpdateDialog by remember { mutableStateOf(false) }

    fun familyGamesFor(pid: Long?): List<GameItem> {
        if (pid == null) return games
        val fam = CoverScraper.expandPlatformIds(platforms, setOf(pid))
        return games.filter { it.platformId in fam }
    }

    fun missingCountFor(pid: Long?): Int {
        return familyGamesFor(pid).count { it.coverPath.isBlank() || !java.io.File(it.coverPath).exists() }
    }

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
                        onStartScrape(selectedPlatformIds, true, true, buildOptions())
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

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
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
                    .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 5.dp else 8.dp)
            ) {
                val scrapeActionButtons: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = onDismiss) {
                            Text(s.cancel, color = EasyTextSecondary)
                        }
                        Button(
                            onClick = {
                                if (clearBeforeScan) {
                                    showClearConfirm = true
                                } else {
                                    onStartScrape(selectedPlatformIds, !onlyMissing, false, buildOptions())
                                }
                            },
                            enabled = games.isNotEmpty() && selectedPlatformIds.isNotEmpty()
                        ) {
                            Text(s.startDownload)
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, tint = EasyAccent)
                    Text(
                        s.downloadCoversTitle,
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLandscape) {
                        scrapeActionButtons()
                    }
                }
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

            var showPlatformPicker by remember { mutableStateOf(false) }
            val selectionHeader: @Composable () -> Unit = {
                Text(
                    "${s.selectPlatformsToScrape} (${selectedPlatformIds.size}/${rootPlatforms.size})",
                    color = EasyTextSecondary,
                    fontSize = 12.sp
                )
            }
            val platformSelectorBtn: @Composable () -> Unit = {
                val allSelected = selectedPlatformIds.size == rootPlatforms.size && rootPlatforms.isNotEmpty()
                val summaryLabel = when {
                    rootPlatforms.isEmpty() -> "-"
                    allSelected -> "${s.allPlatforms} (${rootPlatforms.size}/${rootPlatforms.size})"
                    selectedPlatformIds.isEmpty() -> "0/${rootPlatforms.size}"
                    selectedPlatformIds.size == 1 -> {
                        val single = rootPlatforms.firstOrNull { it.id in selectedPlatformIds }
                        single?.name ?: "1/${rootPlatforms.size}"
                    }
                    else -> "${selectedPlatformIds.size}/${rootPlatforms.size} ${rootPlatforms.filter { it.id in selectedPlatformIds }.joinToString(", ") { it.name }}"
                }
                OutlinedButton(
                    onClick = { showPlatformPicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, EasyAccent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = summaryLabel,
                        color = EasyTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = EasyTextSecondary)
                }
            }

            val scanModeSection: @Composable () -> Unit = {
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

            val metadataFieldsSection: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(if (isLandscape) 1.dp else 2.dp)) {
                    @Composable
                    fun optCheck(label: String, checked: Boolean, onToggle: (Boolean) -> Unit, mod: Modifier) {
                        Row(
                            modifier = mod
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onToggle(!checked) }
                                .padding(horizontal = 4.dp, vertical = if (isLandscape) 1.dp else 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = checked, onCheckedChange = null)
                            Spacer(Modifier.width(6.dp))
                            Text(label, color = EasyTextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        optCheck(s.scrapeOptCovers, optCovers, { optCovers = it }, Modifier.weight(1f))
                        optCheck(s.scrapeOptLogo, optLogo, { optLogo = it }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        optCheck(s.descriptionPlot, optDesc, { optDesc = it }, Modifier.weight(1f))
                        optCheck(s.genreLabel, optGenre, { optGenre = it }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        optCheck(s.yearLabel, optYear, { optYear = it }, Modifier.weight(1f))
                        optCheck(s.developerLabel, optDev, { optDev = it }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        optCheck(s.publisherLabel, optPub, { optPub = it }, Modifier.weight(1f))
                        optCheck(s.playersLabel, optPlayers, { optPlayers = it }, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        optCheck(s.ratingLabel, optRating, { optRating = it }, Modifier.weight(1f))
                        optCheck(s.scrapeOptScreenshots, optScreenshots, { optScreenshots = it }, Modifier.weight(1f))
                    }
                    if (optScreenshots) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 6.dp, top = if (isLandscape) 0.dp else 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(s.scrapeOptMaxScreenshots, color = EasyTextSecondary, fontSize = 11.5.sp)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { if (optMaxScreenshots > 1) optMaxScreenshots-- },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(26.dp)
                                ) { Text("-", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                                Text("$optMaxScreenshots", color = EasyAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                OutlinedButton(
                                    onClick = { if (optMaxScreenshots < 3) optMaxScreenshots++ },
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(26.dp)
                                ) { Text("+", fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                    Spacer(Modifier.height(if (isLandscape) 2.dp else 6.dp))
                    Surface(
                        color = EasyBg.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = if (isLandscape) 4.dp else 6.dp),
                            verticalArrangement = Arrangement.spacedBy(if (isLandscape) 2.dp else 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { optVideoLink = !optVideoLink }
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = optVideoLink, onCheckedChange = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(s.scrapeOptVideoLink, color = EasyTextPrimary, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text(
                                        text = s.videoSavesSpaceHint,
                                        color = EasyTextSecondary,
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(start = 2.dp)
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { optVideoDownload = !optVideoDownload }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = optVideoDownload, onCheckedChange = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(s.scrapeOptVideoDownload, color = EasyTextPrimary, fontSize = 12.sp, maxLines = 2, lineHeight = 14.sp)
                                }
                            }
                            Text(
                                text = s.scrapeOptVideoNote,
                                color = EasyTextSecondary,
                                fontSize = if (isLandscape) 11.5.sp else 12.sp,
                                lineHeight = if (isLandscape) 15.sp else 16.sp
                            )
                        }
                    }
                }
            }

            val platformList: @Composable (Modifier) -> Unit = { listMod ->
                LazyVerticalGrid(
                    columns = GridCells.Fixed(if (isLandscape) 2 else 1),
                    modifier = listMod.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        apiKeysBtn()
                        selectionHeader()
                        platformSelectorBtn()
                        scanModeSection()
                    }
                    Column(
                        modifier = Modifier
                            .weight(1.05f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        metadataFieldsSection()
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    apiKeysBtn()
                    selectionHeader()
                    platformSelectorBtn()
                    scanModeSection()
                    metadataFieldsSection()
                }
            }

            if (showPlatformPicker) {
                androidx.compose.ui.window.Dialog(
                    onDismissRequest = { showPlatformPicker = false },
                    properties = DialogProperties(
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    "${s.selectPlatformsToScrape} (${selectedPlatformIds.size}/${rootPlatforms.size})",
                                    color = EasyTextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isLandscape) {
                                    Button(onClick = { showPlatformPicker = false }) {
                                        Text(s.close, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            platformList(Modifier.weight(1f))
                            if (!isLandscape) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Button(onClick = { showPlatformPicker = false }) {
                                        Text(s.close, fontWeight = FontWeight.Bold)
                                    }
                                }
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
                    scrapeActionButtons()
                }
            }
        }
    }
    }
}


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun ApiOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isSecret: Boolean = false,
    compact: Boolean = false
) {
    var visible by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val visualTransformation = if (isSecret && !visible) PasswordVisualTransformation() else VisualTransformation.None
    val colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors()
    val textColor = EasyTextPrimary
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = androidx.compose.ui.text.TextStyle(
            color = textColor,
            fontSize = if (compact) 13.sp else 15.sp
        ),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(EasyAccent),
        visualTransformation = visualTransformation,
        interactionSource = interactionSource,
        modifier = if (compact) modifier.padding(top = 6.dp) else modifier
    ) { innerTextField ->
        androidx.compose.material3.OutlinedTextFieldDefaults.DecorationBox(
            value = value,
            innerTextField = innerTextField,
            enabled = true,
            singleLine = true,
            visualTransformation = visualTransformation,
            interactionSource = interactionSource,
            label = { Text(label, fontSize = if (compact) 11.5.sp else 12.sp) },
            trailingIcon = if (isSecret) {
                {
                    IconButton(
                        onClick = { visible = !visible },
                        modifier = Modifier.size(if (compact) 32.dp else 40.dp)
                    ) {
                        Icon(
                            imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = null,
                            tint = EasyTextSecondary,
                            modifier = Modifier.size(if (compact) 18.dp else 20.dp)
                        )
                    }
                }
            } else null,
            colors = colors,
            contentPadding = if (compact) {
                PaddingValues(horizontal = 12.dp, vertical = 8.dp)
            } else {
                androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding()
            },
            container = {
                androidx.compose.material3.OutlinedTextFieldDefaults.Container(
                    enabled = true,
                    isError = false,
                    interactionSource = interactionSource,
                    colors = colors
                )
            }
        )
    }
}

@Composable
private fun SecretOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) = ApiOutlinedField(
    value = value,
    onValueChange = onValueChange,
    label = label,
    modifier = modifier,
    isSecret = true,
    compact = compact
)

@Composable
internal fun ApiKeysDialog(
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
    val cfg = LocalConfiguration.current
    val isLandscape = cfg.orientation == Configuration.ORIENTATION_LANDSCAPE
    val isCompactHeight = cfg.screenHeightDp < 540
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
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sourceLink("Iscriviti / API Key su thegamesdb.net →", "https://thegamesdb.net/")
            SecretOutlinedTextField(
                value = theGamesDbKey,
                onValueChange = { theGamesDbKey = it },
                label = "2. TheGamesDB API Key",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sourceLink("Iscriviti su screenscraper.fr →", "https://www.screenscraper.fr/")
            Text(
                text = "Con account gratuito abilita il riconoscimento esatto tramite CRC32 + MD5 + dimensione file (con fallback per titolo).",
                fontSize = if (isLandscape) 10.5.sp else 12.sp,
                lineHeight = if (isLandscape) 13.sp else 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            ApiOutlinedField(
                value = ssUser,
                onValueChange = { ssUser = it },
                label = "3. ScreenScraper Username",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
            SecretOutlinedTextField(
                value = ssPass,
                onValueChange = { ssPass = it },
                label = "3. ScreenScraper Password",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val rightFields: @Composable () -> Unit = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sourceLink("Crea app IGDB su dev.twitch.tv →", "https://dev.twitch.tv/console/apps")
            ApiOutlinedField(
                value = igdbId,
                onValueChange = { igdbId = it },
                label = "4. IGDB Client ID",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
            SecretOutlinedTextField(
                value = igdbSecret,
                onValueChange = { igdbSecret = it },
                label = "4. IGDB Client Secret",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            sourceLink("Ottieni API Key su steamgriddb.com →", "https://www.steamgriddb.com/profile/preferences/api")
            SecretOutlinedTextField(
                value = steamGridKey,
                onValueChange = { steamGridKey = it },
                label = "5. SteamGridDB API Key",
                compact = isLandscape,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    val hasApiChanges = theGamesDbKey != initial.theGamesDbKey ||
        ssUser != initial.screenScraperUser ||
        ssPass != initial.screenScraperPassword ||
        igdbId != initial.igdbClientId ||
        igdbSecret != initial.igdbClientSecret ||
        steamGridKey != initial.steamGridKey
    var showUnsavedApiConfirm by remember { mutableStateOf(false) }
    val doSaveApi = {
        onSave(
            ScrapingApiKeys(
                theGamesDbKey = theGamesDbKey,
                screenScraperUser = ssUser,
                screenScraperPassword = ssPass,
                igdbClientId = igdbId,
                igdbClientSecret = igdbSecret,
                steamGridKey = steamGridKey,
                raUsername = initial.raUsername,
                raApiKey = initial.raApiKey
            )
        )
    }
    val requestApiClose = {
        if (hasApiChanges) showUnsavedApiConfirm = true else onDismiss()
    }
    if (showUnsavedApiConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasApiChanges,
            onSave = {
                showUnsavedApiConfirm = false
                doSaveApi()
            },
            onDiscard = {
                showUnsavedApiConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedApiConfirm = false }
        )
    }
    val apiActionButtons: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EasySaveButton(
                label = s.save,
                enabled = hasApiChanges,
                onClick = doSaveApi
            )
            EasyCloseButton(
                label = s.close,
                onClick = requestApiClose
            )
        }
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = requestApiClose,
        properties = DialogProperties(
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
                    .padding(horizontal = 16.dp, vertical = if (isLandscape) 8.dp else 12.dp),
                verticalArrangement = Arrangement.spacedBy(if (isLandscape) 5.dp else 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Chiavi API Scraping",
                        color = EasyTextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 17.sp else 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    if (isLandscape) {
                        apiActionButtons()
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 5.dp else 10.dp)
                ) {
                    Text(
                        "Le chiavi API sono opzionali e servono per scaricare metadati, copertine e video dai database esterni quando Libretro o LaunchBox non trovano un gioco. Le fonti senza chiavi vengono saltate automaticamente.",
                        color = EasyTextSecondary,
                        fontSize = if (isLandscape) 10.5.sp else 12.sp,
                        lineHeight = if (isLandscape) 13.sp else 16.sp
                    )
                    if (isLandscape) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                if (!isLandscape) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        apiActionButtons()
                    }
                }
            }
        }
    }
}


@Composable
internal fun RetroAchievementsSettingsDialog(
    initial: ScrapingApiKeys,
    platforms: List<PlatformItem>,
    games: List<GameItem>,
    onApplyScanResults: (Map<Long, Triple<Int, Int, Int>>) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    val s = LocalAppStrings.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var username by remember { mutableStateOf(initial.raUsername) }
    var apiKey by remember { mutableStateOf(initial.raApiKey) }
    val hasChanges = username.trim() != initial.raUsername.trim() ||
        apiKey.trim() != initial.raApiKey.trim()
    var showUnsavedRaConfirm by remember { mutableStateOf(false) }

    // Mappa piattaforme -> rootId per raggruppare automaticamente le sottocartelle
    val parentMap = remember(platforms) { platforms.associate { it.id to it.parentId } }
    fun rootOf(pid: Long): Long {
        var cur = pid
        val seen = HashSet<Long>()
        while (parentMap[cur] != null && seen.add(cur)) {
            cur = parentMap[cur]!!
        }
        return cur
    }
    val rootPlatforms = remember(platforms) {
        platforms.filter { it.parentId == null && it.shortCode != "AND" }
    }
    val visibleGames = remember(games) { games.filter { !it.isHidden } }
    val platCounts = remember(rootPlatforms, visibleGames) {
        val counts = HashMap<Long, Int>()
        for (p in rootPlatforms) counts[p.id] = 0
        for (g in visibleGames) {
            val rpid = rootOf(g.platformId)
            if (counts.containsKey(rpid)) counts[rpid] = (counts[rpid] ?: 0) + 1
        }
        counts
    }

    var selectedRootIds by remember(rootPlatforms) {
        mutableStateOf(rootPlatforms.map { it.id }.toSet())
    }
    var scanJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
    val isScanning = scanJob != null
    var scanDone by remember { mutableStateOf(0) }
    var scanTotal by remember { mutableStateOf(0) }
    var scanStatus by remember { mutableStateOf<String?>(null) }

    val syncedGamesCount = remember(visibleGames) {
        visibleGames.count { (it.raGameId ?: 0) > 0 || it.raAchievementsTotal > 0 }
    }
    val sumUnlocked = remember(visibleGames) { visibleGames.sumOf { it.raAchievementsUnlocked } }
    val sumTotal = remember(visibleGames) { visibleGames.sumOf { it.raAchievementsTotal } }

    val requestRaClose = {
        scanJob?.cancel()
        if (hasChanges) showUnsavedRaConfirm = true else onDismiss()
    }
    if (showUnsavedRaConfirm) {
        UnsavedChangesConfirmDialog(
            canSave = hasChanges,
            onSave = {
                showUnsavedRaConfirm = false
                onSave(username.trim(), apiKey.trim())
            },
            onDiscard = {
                showUnsavedRaConfirm = false
                onDismiss()
            },
            onCancel = { showUnsavedRaConfirm = false }
        )
    }

    AlertDialog(
        onDismissRequest = requestRaClose,
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EasyAccent)
                Text(s.raTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 500.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    s.raSettingsHint,
                    color = EasyTextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
                Text(
                    text = s.raGetKeyLink,
                    color = EasyAccent,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://retroachievements.org/controlpanel.php"))
                            )
                        }
                    }
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EasyAccent.copy(alpha = 0.08f))
                        .border(1.dp, EasyAccent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = EasyAccent,
                        modifier = Modifier.size(16.dp).padding(top = 1.dp)
                    )
                    Text(
                        s.raScan.emuHint,
                        color = EasyTextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text(s.raUsernameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                SecretOutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = s.raApiKeyLabel,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    s.raScan.statsSummaryFmt(syncedGamesCount, sumUnlocked, sumTotal),
                    color = EasyTextSecondary,
                    fontSize = 12.sp
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.08f)))
                Text(
                    s.raScan.title,
                    color = EasyTextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { selectedRootIds = rootPlatforms.map { it.id }.toSet() },
                        enabled = !isScanning,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Text(s.raScan.selectAll, fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { selectedRootIds = emptySet() },
                        enabled = !isScanning,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.weight(1f).height(32.dp)
                    ) {
                        Text(s.raScan.selectNone, fontSize = 12.sp)
                    }
                }
                val canScan = selectedRootIds.isNotEmpty() && username.isNotBlank() && apiKey.isNotBlank()
                Button(
                    onClick = {
                        if (isScanning) {
                            scanJob?.cancel()
                            scanJob = null
                            return@Button
                        }
                        val grouped = HashMap<Long, MutableList<GameItem>>()
                        for (rid in selectedRootIds) grouped[rid] = mutableListOf()
                        for (g in visibleGames) {
                            val rpid = rootOf(g.platformId)
                            grouped[rpid]?.add(g)
                        }
                        val batches = rootPlatforms.mapNotNull { rp ->
                            val list = grouped[rp.id]
                            if (list != null && list.isNotEmpty()) rp.name to list.toList() else null
                        }
                        if (batches.isEmpty()) return@Button
                        scanTotal = batches.sumOf { it.second.size }
                        scanDone = 0
                        scanStatus = s.raScan.progressFmt(0, scanTotal, batches.first().first)
                        scanJob = scope.launch {
                            try {
                                val res = com.easylauncher.android.data.RetroAchievementsClient.scanCompatibleGames(
                                    context = context,
                                    username = username.trim(),
                                    apiKey = apiKey.trim(),
                                    batches = batches
                                ) { done, tot, platName ->
                                    scanDone = done
                                    scanTotal = tot
                                    scanStatus = s.raScan.progressFmt(done, tot, platName)
                                }
                                onApplyScanResults(res)
                                val found = res.values.count { it.first > 0 }
                                scanStatus = s.raScan.doneFmt(found, res.size)
                            } finally {
                                scanJob = null
                            }
                        }
                    },
                    enabled = isScanning || canScan,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EasyAccent,
                        contentColor = EasyBg,
                        disabledContainerColor = EasyAccent.copy(alpha = 0.28f),
                        disabledContentColor = EasyTextSecondary.copy(alpha = 0.6f)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 4.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Text(
                        if (isScanning) s.raScan.stop else s.raScan.btn,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 170.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(EasyBg.copy(alpha = 0.6f))
                        .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 4.dp)
                ) {
                    for (rp in rootPlatforms) {
                        val isSel = rp.id in selectedRootIds
                        val cnt = platCounts[rp.id] ?: 0
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isScanning) {
                                    selectedRootIds = if (isSel) selectedRootIds - rp.id else selectedRootIds + rp.id
                                }
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSel,
                                onCheckedChange = if (isScanning) null else { _ ->
                                    selectedRootIds = if (isSel) selectedRootIds - rp.id else selectedRootIds + rp.id
                                }
                            )
                            Text(
                                "${rp.name} ($cnt)",
                                color = EasyTextPrimary,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
                if (isScanning && scanTotal > 0) {
                    LinearProgressIndicator(
                        progress = { (scanDone.toFloat() / scanTotal.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = EasyAccent,
                        trackColor = Color.White.copy(alpha = 0.12f),
                        drawStopIndicator = {}
                    )
                }
                if (scanStatus != null) {
                    Text(
                        scanStatus!!,
                        color = EasyTextSecondary,
                        fontSize = 12.sp
                    )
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
                    onClick = {
                        scanJob?.cancel()
                        onSave(username.trim(), apiKey.trim())
                    }
                )
                EasyCloseButton(
                    label = s.close,
                    onClick = requestRaClose
                )
            }
        }
    )
}

@Composable
internal fun AppUpdateDialog(
    info: com.easylauncher.android.data.AppUpdateInfo,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val upd = s.appUpdate
    val scope = rememberCoroutineScope()
    var downloading by remember { mutableStateOf(false) }
    var dlDone by remember { mutableStateOf(0L) }
    var dlTotal by remember { mutableStateOf(0L) }
    var statusMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!downloading) onDismiss() },
        containerColor = EasySurface,
        title = {
            Text(upd.title, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    upd.availFmt(info.version, com.easylauncher.android.BuildConfig.VERSION_NAME),
                    color = EasyAccent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp
                )
                Text(
                    info.notes.ifBlank { upd.noNotes },
                    color = EasyTextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState())
                )
                if (downloading) {
                    if (dlTotal > 0L) {
                        LinearProgressIndicator(
                            progress = { (dlDone.toFloat() / dlTotal.toFloat()).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth(),
                            color = EasyAccent,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            drawStopIndicator = {}
                        )
                    } else {
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = EasyAccent,
                            trackColor = Color.White.copy(alpha = 0.12f)
                        )
                    }
                }
                if (!statusMsg.isNullOrBlank()) {
                    Text(statusMsg!!, color = EasyTextSecondary, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (info.downloadUrl.isBlank()) {
                        runCatching {
                            context.startActivity(
                                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(info.htmlUrl))
                            )
                        }
                        onDismiss()
                        return@Button
                    }
                    downloading = true
                    statusMsg = upd.downloading
                    scope.launch {
                        val file = com.easylauncher.android.data.AppUpdater.downloadApk(
                            context = context,
                            url = info.downloadUrl,
                            onProgress = { d, t ->
                                dlDone = d
                                dlTotal = t
                                if (t > 0L) {
                                    val mbD = d / (1024f * 1024f)
                                    val mbT = t / (1024f * 1024f)
                                    statusMsg = "${upd.downloading} (%.1f / %.1f MB)".format(mbD, mbT)
                                }
                            }
                        )
                        downloading = false
                        if (file == null) {
                            statusMsg = upd.errMsg
                        } else {
                            val launched = com.easylauncher.android.data.AppUpdater.installApk(context, file)
                            if (launched) {
                                onDismiss()
                            } else {
                                statusMsg = upd.installPermHint
                            }
                        }
                    }
                },
                enabled = !downloading,
                colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
            ) {
                Text(upd.updateNowBtn, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss, enabled = !downloading) {
                Text(s.close, color = EasyTextPrimary)
            }
        }
    )
}

@Composable
private fun WindowsToAndroidIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 44.dp, height = 22.dp)) {
        val sx = size.width / 44f
        val sy = size.height / 20f
        val green = Color(0xFF3DDC84)
        val winBlue = Color(0xFF00A4EF)
        val monitorBg = Color(0xFF1E293B)
        val monitorBorder = Color(0xFF94A3B8)
        val dark = Color(0xFF111622)
        val accent = Color(0xFFF58A1F)

        // Robottino Android verde a sinistra
        drawArc(
            color = green,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(3.2f * sx, 2.4f * sy),
            size = androidx.compose.ui.geometry.Size(10.8f * sx, 10.8f * sy)
        )
        drawLine(
            color = green,
            start = Offset(5.4f * sx, 3.2f * sy),
            end = Offset(6.7f * sx, 5.4f * sy),
            strokeWidth = 1.4f * sx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = green,
            start = Offset(11.8f * sx, 3.2f * sy),
            end = Offset(10.5f * sx, 5.4f * sy),
            strokeWidth = 1.4f * sx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawCircle(color = dark, radius = 0.85f * sx, center = Offset(6.5f * sx, 6.2f * sy))
        drawCircle(color = dark, radius = 0.85f * sx, center = Offset(10.7f * sx, 6.2f * sy))
        drawRoundRect(
            color = green,
            topLeft = Offset(3.2f * sx, 9.1f * sy),
            size = androidx.compose.ui.geometry.Size(10.8f * sx, 7.2f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5f * sx, 1.5f * sy)
        )
        drawRoundRect(
            color = green,
            topLeft = Offset(0.9f * sx, 9.3f * sy),
            size = androidx.compose.ui.geometry.Size(1.7f * sx, 5.2f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.85f * sx, 0.85f * sy)
        )
        drawRoundRect(
            color = green,
            topLeft = Offset(14.6f * sx, 9.3f * sy),
            size = androidx.compose.ui.geometry.Size(1.7f * sx, 5.2f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.85f * sx, 0.85f * sy)
        )

        // Freccia al centro che punta verso sinistra (verso il robottino Android)
        drawLine(
            color = accent,
            start = Offset(24.8f * sx, 10f * sy),
            end = Offset(18.2f * sx, 10f * sy),
            strokeWidth = 1.8f * sx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = Offset(20.6f * sx, 7.2f * sy),
            end = Offset(17.8f * sx, 10f * sy),
            strokeWidth = 1.8f * sx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawLine(
            color = accent,
            start = Offset(20.6f * sx, 12.8f * sy),
            end = Offset(17.8f * sx, 10f * sy),
            strokeWidth = 1.8f * sx,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )

        // Schermo PC con simbolo Windows a destra
        drawRoundRect(
            color = monitorBg,
            topLeft = Offset(27f * sx, 2f * sy),
            size = androidx.compose.ui.geometry.Size(16f * sx, 12f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.8f * sx, 1.8f * sy)
        )
        drawRoundRect(
            color = monitorBorder,
            topLeft = Offset(27f * sx, 2f * sy),
            size = androidx.compose.ui.geometry.Size(16f * sx, 12f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.8f * sx, 1.8f * sy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.3f * sx)
        )
        drawRect(
            color = monitorBorder,
            topLeft = Offset(33f * sx, 14.2f * sy),
            size = androidx.compose.ui.geometry.Size(4f * sx, 2.2f * sy)
        )
        drawRoundRect(
            color = monitorBorder,
            topLeft = Offset(30.8f * sx, 16.5f * sy),
            size = androidx.compose.ui.geometry.Size(8.4f * sx, 1.5f * sy),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(0.7f * sx, 0.7f * sy)
        )
        drawRect(color = winBlue, topLeft = Offset(31.3f * sx, 4.5f * sy), size = androidx.compose.ui.geometry.Size(3.3f * sx, 3.1f * sy))
        drawRect(color = winBlue, topLeft = Offset(35.4f * sx, 4.5f * sy), size = androidx.compose.ui.geometry.Size(3.3f * sx, 3.1f * sy))
        drawRect(color = winBlue, topLeft = Offset(31.3f * sx, 8.4f * sy), size = androidx.compose.ui.geometry.Size(3.3f * sx, 3.1f * sy))
        drawRect(color = winBlue, topLeft = Offset(35.4f * sx, 8.4f * sy), size = androidx.compose.ui.geometry.Size(3.3f * sx, 3.1f * sy))
    }
}

@Composable
internal fun ImportFromWindowsDialog(
    repo: LauncherRepository,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val imp = s.desktopImport
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isWorking by remember { mutableStateOf(false) }
    var progressDone by remember { mutableStateOf(0) }
    var progressTotal by remember { mutableStateOf(0) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var pendingConflict by remember {
        mutableStateOf<Pair<android.net.Uri, com.easylauncher.android.data.AndroidImportPreview>?>(null)
    }
    var pendingDeleteZip by remember {
        mutableStateOf<Pair<android.net.Uri, com.easylauncher.android.data.AndroidImportResult>?>(null)
    }

    fun startExtraction(uri: android.net.Uri, preview: com.easylauncher.android.data.AndroidImportPreview, overwrite: Boolean) {
        isWorking = true
        progressDone = 0
        progressTotal = preview.totalEntries.coerceAtLeast(1)
        statusText = imp.importingFmt(0, progressTotal, "")
        scope.launch {
            val res = com.easylauncher.android.data.AndroidImportHelper.extractAndMerge(
                context = context,
                zipUri = uri,
                overwrite = overwrite,
                repo = repo,
                onProgress = { d, tot, nm ->
                    progressDone = d
                    progressTotal = tot
                    statusText = imp.importingFmt(d, tot, nm)
                },
                totalHint = preview.totalEntries
            )
            isWorking = false
            pendingDeleteZip = uri to res
        }
    }

    var pendingStorageZip by remember {
        mutableStateOf<Pair<android.net.Uri, com.easylauncher.android.data.AndroidImportPreview>?>(null)
    }

    fun proceedAfterStorageCheck(
        uri: android.net.Uri,
        preview: com.easylauncher.android.data.AndroidImportPreview
    ) {
        if (preview.existingConflicts > 0) {
            isWorking = false
            pendingConflict = uri to preview
        } else {
            startExtraction(uri, preview, overwrite = true)
        }
    }

    val storagePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        val pending = pendingStorageZip
        pendingStorageZip = null
        if (pending != null) {
            proceedAfterStorageCheck(pending.first, pending.second)
        }
    }
    val allFilesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        val pending = pendingStorageZip
        pendingStorageZip = null
        if (pending != null) {
            proceedAfterStorageCheck(pending.first, pending.second)
        }
    }

    val zipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        isWorking = true
        statusText = imp.importingFmt(0, 1, "manifest.json")
        scope.launch {
            val preview = com.easylauncher.android.data.AndroidImportHelper.inspectZip(context, uri)
            if (preview == null) {
                isWorking = false
                statusText = imp.invalidZip
                return@launch
            }
            val currentPlats = repo.state.value.platforms
            val needsNewPlatDir = preview.platforms.any { pName ->
                val m = com.easylauncher.android.data.AndroidImportHelper.findMatchingRootPlatform(currentPlats, pName)
                m == null || m.romTreeUri.isBlank()
            }
            if (needsNewPlatDir && !com.easylauncher.android.data.AndroidImportHelper.hasAllFilesAccess(context)) {
                isWorking = false
                pendingStorageZip = uri to preview
            } else {
                proceedAfterStorageCheck(uri, preview)
            }
        }
    }

    if (pendingStorageZip != null) {
        val (sUri, sPrev) = pendingStorageZip!!
        AlertDialog(
            onDismissRequest = {
                pendingStorageZip = null
                proceedAfterStorageCheck(sUri, sPrev)
            },
            containerColor = EasySurface,
            title = { Text(imp.storagePromptTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = { Text(imp.storagePromptMsg, color = EasyTextSecondary, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                            val intent = android.content.Intent(
                                android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                                android.net.Uri.parse("package:${context.packageName}")
                            )
                            allFilesLauncher.launch(intent)
                        } else {
                            storagePermLauncher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
                ) {
                    Text(imp.allowBtn, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        pendingStorageZip = null
                        proceedAfterStorageCheck(sUri, sPrev)
                    }
                ) {
                    Text(imp.laterBtn, color = EasyTextPrimary)
                }
            }
        )
    }

    if (pendingConflict != null) {
        val (cUri, cPrev) = pendingConflict!!
        AlertDialog(
            onDismissRequest = { pendingConflict = null },
            containerColor = EasySurface,
            title = { Text(imp.conflictTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    imp.conflictMsgFmt(cPrev.existingConflicts, cPrev.platforms.joinToString(", ")),
                    color = EasyTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            pendingConflict = null
                            startExtraction(cUri, cPrev, overwrite = true)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
                    ) {
                        Text(imp.overwriteBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingConflict = null
                            startExtraction(cUri, cPrev, overwrite = false)
                        }
                    ) {
                        Text(imp.skipBtn, color = EasyTextPrimary)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingConflict = null }) {
                    Text(s.cancel, color = EasyTextSecondary)
                }
            }
        )
    }

    if (pendingDeleteZip != null) {
        val (dUri, dRes) = pendingDeleteZip!!
        AlertDialog(
            onDismissRequest = {
                pendingDeleteZip = null
                onDismiss()
            },
            containerColor = EasySurface,
            title = { Text(imp.doneTitle, color = EasyTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    imp.doneAskDeleteFmt(dRes.importedGames, dRes.updatedGames, dRes.skippedFiles),
                    color = EasyTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            com.easylauncher.android.data.AndroidImportHelper.deleteZipUri(context, dUri)
                            pendingDeleteZip = null
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg)
                    ) {
                        Text(imp.deleteZipBtn, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            pendingDeleteZip = null
                            onDismiss()
                        }
                    ) {
                        Text(imp.keepZipBtn, color = EasyTextPrimary)
                    }
                }
            }
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isWorking) onDismiss() },
        containerColor = EasySurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WindowsToAndroidIcon()
                Text(imp.title, color = EasyTextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EasyAccent.copy(alpha = 0.08f))
                        .border(1.dp, EasyAccent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = EasyAccent,
                        modifier = Modifier.size(16.dp).padding(top = 1.dp)
                    )
                    Text(
                        imp.emuHint,
                        color = EasyTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(EasyAccent.copy(alpha = 0.08f))
                        .border(1.dp, EasyAccent.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = EasyAccent,
                        modifier = Modifier.size(16.dp).padding(top = 1.dp)
                    )
                    Text(
                        imp.existingPlatHint,
                        color = EasyTextSecondary,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Button(
                    onClick = { zipPicker.launch(arrayOf("application/zip", "application/x-zip-compressed", "*/*")) },
                    enabled = !isWorking,
                    colors = ButtonDefaults.buttonColors(containerColor = EasyAccent, contentColor = EasyBg),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(imp.pickZipBtn, fontWeight = FontWeight.Bold)
                }
                if (isWorking && progressTotal > 0) {
                    LinearProgressIndicator(
                        progress = { (progressDone.toFloat() / progressTotal.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth(),
                        color = EasyAccent,
                        trackColor = Color.White.copy(alpha = 0.12f),
                        drawStopIndicator = {}
                    )
                }
                if (statusText != null) {
                    Text(statusText!!, color = EasyTextSecondary, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            EasyCloseButton(
                label = s.close,
                onClick = { if (!isWorking) onDismiss() }
            )
        }
    )
}

@Composable
internal fun HiddenGamesDialog(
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

