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
                startScraping(targetIds, overwrite, clearBefore)
            }
        }
        return START_NOT_STICKY
    }

    private fun startScraping(
        targetPlatformIds: Set<Long>?,
        overwriteExisting: Boolean,
        clearBeforeScan: Boolean = false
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
                    isCancelled = { cancelFlag },
                    onProgress = { cur, tot, title, dlCount ->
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
                        repo.updateGameCoverPath(gameId, coverPath)
                    },
                    onMetadataSaved = { gameId, meta ->
                        repo.updateGameScrapedMetadata(gameId, meta)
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
                    summary = summary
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

        @Volatile
        private var cancelFlag = false

        private val _status = MutableStateFlow(CoverScrapeStatus())
        val status: StateFlow<CoverScrapeStatus> = _status.asStateFlow()

        fun start(
            context: Context,
            platformIds: Set<Long>?,
            overwriteExisting: Boolean,
            clearBeforeScan: Boolean = false
        ) {
            val intent = Intent(context, CoverScrapeService::class.java).apply {
                action = ACTION_START
                if (platformIds != null) {
                    putExtra(EXTRA_PLATFORM_IDS, platformIds.toLongArray())
                }
                putExtra(EXTRA_OVERWRITE, overwriteExisting)
                putExtra(EXTRA_CLEAR_BEFORE, clearBeforeScan)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun cancel(context: Context) {
            cancelFlag = true
            val intent = Intent(context, CoverScrapeService::class.java).apply {
                action = ACTION_CANCEL
            }
            context.startService(intent)
        }

        fun clearSummary() {
            _status.update { it.copy(summary = null, wasCancelled = false) }
        }
    }
}
