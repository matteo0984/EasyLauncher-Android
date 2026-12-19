package com.easylauncher.android.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import com.easylauncher.android.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoverScrapeStatus(
    val isRunning: Boolean = false,
    val current: Int = 0,
    val total: Int = 0,
    val currentTitle: String = "",
    val downloaded: Int = 0,
    val etaText: String = "",
    val wasCancelled: Boolean = false,
    val summary: CoverScrapeSummary? = null
) {
    val percent: Int
        get() = if (total <= 0) 0 else ((current * 100f) / total).toInt().coerceIn(0, 100)
}

class CoverScrapeService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var scrapeJob: Job? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancelFlag = true
                scrapeJob?.cancel()
                finishStopped()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val idsArray = intent.getLongArrayExtra(EXTRA_PLATFORM_IDS)
                val targetIds = idsArray?.toSet()
                val overwrite = intent.getBooleanExtra(EXTRA_OVERWRITE, false)
                val clearBefore = intent.getBooleanExtra(EXTRA_CLEAR_BEFORE, false)
                val scrapeOpts = ScrapeOptions(
                    downloadCovers = intent.getBooleanExtra(EXTRA_OPT_COVERS, true),
                    downloadLogo = intent.getBooleanExtra(EXTRA_OPT_LOGO, true),
                    downloadDescription = intent.getBooleanExtra(EXTRA_OPT_DESC, true),
                    downloadGenre = intent.getBooleanExtra(EXTRA_OPT_GENRE, true),
                    downloadReleaseYear = intent.getBooleanExtra(EXTRA_OPT_YEAR, true),
                    downloadDeveloper = intent.getBooleanExtra(EXTRA_OPT_DEV, true),
                    downloadPublisher = intent.getBooleanExtra(EXTRA_OPT_PUB, true),
                    downloadPlayers = intent.getBooleanExtra(EXTRA_OPT_PLAYERS, true),
                    downloadRating = intent.getBooleanExtra(EXTRA_OPT_RATING, true),
                    downloadScreenshots = intent.getBooleanExtra(EXTRA_OPT_SS, true),
                    maxScreenshots = intent.getIntExtra(EXTRA_OPT_MAX_SS, 1),
                    downloadVideoLink = intent.getBooleanExtra(EXTRA_OPT_VIDEO_LINK, true),
                    downloadVideoFile = intent.getBooleanExtra(EXTRA_OPT_VIDEO_FILE, false)
                )
                startScraping(targetIds, overwrite, clearBefore, scrapeOpts)
            }
        }
        return START_NOT_STICKY
    }

    private fun startScraping(
        targetPlatformIds: Set<Long>?,
        overwriteExisting: Boolean,
        clearBeforeScan: Boolean = false,
        scrapeOptions: ScrapeOptions = ScrapeOptions()
    ) {
        if (scrapeJob?.isActive == true) return
        cancelFlag = false
        ensureChannel()

        val repo = LauncherRepository.getInstance(applicationContext)
        if (clearBeforeScan) {
            repo.clearMetadataForPlatforms(targetPlatformIds)
        }
        val snapshot = repo.state.value
        val expandedIds = targetPlatformIds?.let { CoverScraper.expandPlatformIds(snapshot.platforms, it) }
        val totalCount = if (expandedIds == null) {
            snapshot.games.size
        } else {
            snapshot.games.count { it.platformId in expandedIds }
        }

        _status.value = CoverScrapeStatus(
            isRunning = true,
            current = 0,
            total = totalCount,
            currentTitle = "",
            downloaded = 0,
            wasCancelled = false,
            summary = null
        )

        val initialNotif = buildNotification(0, totalCount, "Preparazione…")
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIF_ID, initialNotif, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
            } else {
                startForeground(NOTIF_ID, initialNotif)
            }
        }

        scrapeJob = serviceScope.launch {
            var etaAnchorMs = 0L
            var etaAnchorCur = 0
            val result = runCatching {
                CoverScraper.scrapeMissingCovers(
                    context = applicationContext,
                    platforms = snapshot.platforms,
                    games = snapshot.games,
                    apiKeys = snapshot.apiKeys,
                    targetPlatformIds = targetPlatformIds,
                    overwriteExisting = overwriteExisting || clearBeforeScan,
                    language = snapshot.language,
                    scrapeOptions = scrapeOptions,
                    isCancelled = { cancelFlag },
                    onProgress = { cur, tot, title, dlCount ->
                        if (cancelFlag) return@scrapeMissingCovers
                        val now = System.currentTimeMillis()
                        if (cur >= 2 && etaAnchorMs == 0L) {
                            etaAnchorMs = now
                            etaAnchorCur = cur
                        }
                        val doneSinceAnchor = cur - etaAnchorCur
                        val etaStr = if (etaAnchorMs > 0L && doneSinceAnchor >= 5 && tot > cur) {
                            val elapsedMs = (now - etaAnchorMs).coerceAtLeast(1L)
                            val etaSec = ((elapsedMs.toDouble() / doneSinceAnchor) * (tot - cur) / 1000.0)
                                .toLong()
                                .coerceAtLeast(0L)
                            when {
                                etaSec >= 3600L -> "${etaSec / 3600L}h ${(etaSec % 3600L) / 60L}m"
                                etaSec >= 60L -> "${etaSec / 60L}m ${etaSec % 60L}s"
                                else -> "${etaSec}s"
                            }
                        } else ""
                        if (cancelFlag) return@scrapeMissingCovers
                        _status.update {
                            it.copy(
                                isRunning = true,
                                current = cur,
                                total = tot,
                                currentTitle = title,
                                downloaded = dlCount,
                                etaText = etaStr
                            )
                        }
                        val nm = getSystemService(NotificationManager::class.java)
                        nm?.notify(NOTIF_ID, buildNotification(cur, tot, title))
                    },
                    onCoverSaved = { gameId, coverPath ->
                        if (!cancelFlag) repo.updateGameCoverPath(gameId, coverPath)
                    },
                    onMetadataSaved = { gameId, meta ->
                        if (!cancelFlag) repo.updateGameScrapedMetadata(gameId, meta)
                    },
                    onMediaSaved = { gameId, ssPaths, vidUrl, vidPath, logoPath ->
                        if (!cancelFlag) repo.updateGameMedia(gameId, ssPaths, vidUrl, vidPath, logoPath)
                    }
                )
            }

            result.onSuccess { (summary, _) ->
                _status.value = CoverScrapeStatus(
                    isRunning = false,
                    current = totalCount,
                    total = totalCount,
                    currentTitle = "",
                    downloaded = summary.downloaded,
                    wasCancelled = cancelFlag,
                    summary = if (cancelFlag) null else summary
                )
            }.onFailure {
                _status.update {
                    it.copy(
                        isRunning = false,
                        wasCancelled = cancelFlag
                    )
                }
            }
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun finishStopped() {
        _status.update {
            it.copy(
                isRunning = false,
                wasCancelled = true
            )
        }
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun ensureChannel() {
        val nm = getSystemService(NotificationManager::class.java) ?: return
        val existing = nm.getNotificationChannel(CHANNEL_ID)
        if (existing == null) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Download metadati",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Avanzamento download metadati in background"
            }
            nm.createNotificationChannel(ch)
        }
    }

    private fun buildNotification(current: Int, total: Int, title: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val pct = if (total <= 0) 0 else ((current * 100f) / total).toInt().coerceIn(0, 100)
        return Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Download metadati ($pct%)")
            .setContentText(if (title.isNotBlank()) "$current/$total • $title" else "$current/$total")
            .setProgress(100, pct, total <= 0)
            .setOngoing(true)
            .setContentIntent(pi)
            .build()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "cover_scrape_channel"
        private const val NOTIF_ID = 4041
        private const val ACTION_START = "com.easylauncher.android.action.START_SCRAPE"
        private const val ACTION_CANCEL = "com.easylauncher.android.action.CANCEL_SCRAPE"
        private const val EXTRA_PLATFORM_IDS = "extra_platform_ids"
        private const val EXTRA_OVERWRITE = "extra_overwrite"
        private const val EXTRA_CLEAR_BEFORE = "extra_clear_before"
        private const val EXTRA_OPT_COVERS = "extra_opt_covers"
        private const val EXTRA_OPT_LOGO = "extra_opt_logo"
        private const val EXTRA_OPT_DESC = "extra_opt_desc"
        private const val EXTRA_OPT_GENRE = "extra_opt_genre"
        private const val EXTRA_OPT_YEAR = "extra_opt_year"
        private const val EXTRA_OPT_DEV = "extra_opt_dev"
        private const val EXTRA_OPT_PUB = "extra_opt_pub"
        private const val EXTRA_OPT_PLAYERS = "extra_opt_players"
        private const val EXTRA_OPT_RATING = "extra_opt_rating"
        private const val EXTRA_OPT_SS = "extra_opt_ss"
        private const val EXTRA_OPT_MAX_SS = "extra_opt_max_ss"
        private const val EXTRA_OPT_VIDEO_LINK = "extra_opt_video_link"
        private const val EXTRA_OPT_VIDEO_FILE = "extra_opt_video_file"

        @Volatile
        private var cancelFlag = false

        private val _status = MutableStateFlow(CoverScrapeStatus())
        val status: StateFlow<CoverScrapeStatus> = _status.asStateFlow()

        fun start(
            context: Context,
            platformIds: Set<Long>?,
            overwriteExisting: Boolean,
            clearBeforeScan: Boolean = false,
            scrapeOptions: ScrapeOptions = ScrapeOptions()
        ) {
            cancelFlag = false
            _status.update {
                if (it.isRunning) it
                else CoverScrapeStatus(isRunning = true, current = 0, total = 0, currentTitle = "")
            }
            val intent = Intent(context, CoverScrapeService::class.java).apply {
                action = ACTION_START
                if (platformIds != null) {
                    putExtra(EXTRA_PLATFORM_IDS, platformIds.toLongArray())
                }
                putExtra(EXTRA_OVERWRITE, overwriteExisting)
                putExtra(EXTRA_CLEAR_BEFORE, clearBeforeScan)
                putExtra(EXTRA_OPT_COVERS, scrapeOptions.downloadCovers)
                putExtra(EXTRA_OPT_LOGO, scrapeOptions.downloadLogo)
                putExtra(EXTRA_OPT_DESC, scrapeOptions.downloadDescription)
                putExtra(EXTRA_OPT_GENRE, scrapeOptions.downloadGenre)
                putExtra(EXTRA_OPT_YEAR, scrapeOptions.downloadReleaseYear)
                putExtra(EXTRA_OPT_DEV, scrapeOptions.downloadDeveloper)
                putExtra(EXTRA_OPT_PUB, scrapeOptions.downloadPublisher)
                putExtra(EXTRA_OPT_PLAYERS, scrapeOptions.downloadPlayers)
                putExtra(EXTRA_OPT_RATING, scrapeOptions.downloadRating)
                putExtra(EXTRA_OPT_SS, scrapeOptions.downloadScreenshots)
                putExtra(EXTRA_OPT_MAX_SS, scrapeOptions.maxScreenshots)
                putExtra(EXTRA_OPT_VIDEO_LINK, scrapeOptions.downloadVideoLink)
                putExtra(EXTRA_OPT_VIDEO_FILE, scrapeOptions.downloadVideoFile)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun cancel(context: Context) {
            cancelFlag = true
            _status.update {
                it.copy(
                    isRunning = false,
                    wasCancelled = true
                )
            }
            runCatching {
                context.getSystemService(NotificationManager::class.java)?.cancel(NOTIF_ID)
            }
            val intent = Intent(context, CoverScrapeService::class.java).apply {
                action = ACTION_CANCEL
            }
            runCatching { context.startService(intent) }
        }

        fun clearSummary() {
            _status.update { it.copy(summary = null, wasCancelled = false) }
        }
    }
}
