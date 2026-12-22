package com.easylauncher.android.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import kotlin.math.max

object RetroAchievementsClient {
    private const val RA_API_BASE = "https://retroachievements.org/API"
    private const val CACHE_TTL_MS = 7L * 24L * 60L * 60L * 1000L
    private const val MAX_HASH_BYTES = 64L * 1024L * 1024L

    private val consoleIds: Map<String, Int> = mapOf(
        "mega drive" to 1,
        "genesis" to 1,
        "sega genesis" to 1,
        "sega mega drive" to 1,
        "nintendo 64" to 2,
        "n64" to 2,
        "super nintendo" to 3,
        "snes" to 3,
        "super famicom" to 3,
        "super nintendo entertainment system" to 3,
        "game boy" to 4,
        "gb" to 4,
        "game boy advance" to 5,
        "gba" to 5,
        "game boy color" to 6,
        "gbc" to 6,
        "nintendo entertainment system" to 7,
        "nes" to 7,
        "famicom" to 7,
        "pc engine" to 8,
        "turbografx" to 8,
        "sega cd" to 9,
        "mega cd" to 9,
        "sega 32x" to 10,
        "32x" to 10,
        "master system" to 11,
        "sega master system" to 11,
        "playstation" to 12,
        "ps1" to 12,
        "psx" to 12,
        "sony playstation" to 12,
        "atari lynx" to 13,
        "lynx" to 13,
        "game gear" to 15,
        "sega game gear" to 15,
        "nintendo ds" to 18,
        "nds" to 18,
        "playstation 2" to 21,
        "ps2" to 21,
        "sony playstation 2" to 21,
        "atari 2600" to 25,
        "arcade" to 27,
        "mame" to 27,
        "fbneo" to 27,
        "final burn" to 27,
        "neo geo" to 27,
        "neogeo" to 27,
        "msx" to 29,
        "sega saturn" to 39,
        "saturn" to 39,
        "dreamcast" to 40,
        "sega dreamcast" to 40,
        "psp" to 41,
        "playstation portable" to 41,
        "wonderswan" to 53
    )

    fun resolveConsoleId(platformName: String): Int? {
        val key = normalizeName(platformName)
        if (key.isEmpty()) return null
        consoleIds[key]?.let { return it }
        for ((k, cid) in consoleIds) {
            if (key.contains(k) || k.contains(key)) return cid
        }
        return null
    }

    internal fun normalizeName(raw: String): String =
        raw.lowercase()
            .replace(Regex("\\([^)]*\\)|\\[[^]]*\\]"), " ")
            .replace(Regex("[^a-z0-9]+"), " ")
            .trim()

    internal fun titleSimilarity(a: String, b: String): Double {
        val na = normalizeName(a)
        val nb = normalizeName(b)
        if (na.isEmpty() || nb.isEmpty()) return 0.0
        if (na == nb) return 1.0
        val ta = na.split(" ").filter { it.isNotEmpty() }.toSet()
        val tb = nb.split(" ").filter { it.isNotEmpty() }.toSet()
        val overlap = ta.intersect(tb).size.toDouble()
        val tokenScore = (2.0 * overlap) / (ta.size + tb.size).coerceAtLeast(1)
        val dist = levenshtein(na, nb)
        val charScore = 1.0 - (dist.toDouble() / max(na.length, nb.length).coerceAtLeast(1))
        return max(tokenScore * 0.92, charScore)
    }

    private fun levenshtein(a: String, b: String): Int {
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val cur = dp[j]
                dp[j] = if (a[i - 1] == b[j - 1]) prev else 1 + minOf(prev, dp[j], dp[j - 1])
                prev = cur
            }
        }
        return dp[b.length]
    }

    fun computeStreamMd5(stream: InputStream): String? {
        return runCatching {
            val md = MessageDigest.getInstance("MD5")
            val buf = ByteArray(64 * 1024)
            var total = 0L
            while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > MAX_HASH_BYTES) return null
                md.update(buf, 0, read)
            }
            md.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }

    private fun computeRomMd5(context: Context, romUri: String): String? {
        if (romUri.isBlank()) return null
        return runCatching {
            val parsed = Uri.parse(romUri)
            if (parsed.scheme == "content" || parsed.scheme == "file") {
                context.contentResolver.openInputStream(parsed)?.use { computeStreamMd5(it) }
            } else {
                val f = File(romUri)
                if (f.isFile && f.length() <= MAX_HASH_BYTES) f.inputStream().use { computeStreamMd5(it) } else null
            }
        }.getOrNull()
    }

    internal fun parseGameProgressJson(rawJson: String, fallbackRaId: Int, fallbackTitle: String): RaGameProgress? {
        val data = runCatching { JSONObject(rawJson) }.getOrNull() ?: return null
        val achObj = data.optJSONObject("Achievements")
        val list = mutableListOf<RaAchievementItem>()
        if (achObj != null) {
            val keys = achObj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = achObj.optJSONObject(key) ?: continue
                val dateHardcore = item.optString("DateEarnedHardcore", "").takeIf { it != "null" }.orEmpty()
                val dateNormal = item.optString("DateEarned", "").takeIf { it != "null" }.orEmpty()
                val unlocked = dateHardcore.isNotBlank() || dateNormal.isNotBlank()
                list += RaAchievementItem(
                    id = item.optInt("ID", 0),
                    title = item.optString("Title", ""),
                    description = item.optString("Description", ""),
                    points = item.optInt("Points", 0),
                    unlocked = unlocked,
                    dateEarned = dateHardcore.ifBlank { dateNormal },
                    order = item.optInt("DisplayOrder", 0)
                )
            }
        }
        val sorted = list.sortedWith(
            compareBy<RaAchievementItem>({ !it.unlocked }, { it.order }, { it.id })
        )
        val total = data.optInt("NumAchievements", 0).takeIf { it > 0 } ?: sorted.size
        val unlocked = data.optInt("NumAwardedToUser", -1).takeIf { it >= 0 }
            ?: sorted.count { it.unlocked }
        return RaGameProgress(
            raGameId = fallbackRaId,
            title = data.optString("Title", "").takeIf { it.isNotBlank() && it != "null" } ?: fallbackTitle,
            total = total,
            unlocked = unlocked,
            achievements = sorted
        )
    }

    private fun httpGet(urlString: String): String? {
        return runCatching {
            val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 15_000
                readTimeout = 20_000
                requestMethod = "GET"
                setRequestProperty("User-Agent", "EasyLauncherAndroid/1.1")
            }
            try {
                if (conn.responseCode in 200..299) {
                    conn.inputStream.bufferedReader().use { it.readText() }
                } else null
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun loadConsoleGameList(
        context: Context,
        consoleId: Int,
        apiKey: String,
        forceRefresh: Boolean = false
    ): JSONArray? {
        val cacheFile = File(context.filesDir, "ra_console_${consoleId}.json")
        if (!forceRefresh && cacheFile.isFile && (System.currentTimeMillis() - cacheFile.lastModified()) < CACHE_TTL_MS) {
            runCatching { JSONArray(cacheFile.readText()) }.getOrNull()?.let { return it }
        }
        val url = "$RA_API_BASE/API_GetGameList.php?i=$consoleId&h=1&f=1&y=${URLEncoder.encode(apiKey, "UTF-8")}"
        val raw = httpGet(url) ?: return null
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return null
        runCatching { cacheFile.writeText(raw) }
        return arr
    }

    internal fun matchGameInfoFromList(games: JSONArray, title: String, romMd5: String?): Pair<Int, Int>? {
        if (!romMd5.isNullOrBlank()) {
            val targetHash = romMd5.lowercase()
            for (i in 0 until games.length()) {
                val g = games.optJSONObject(i) ?: continue
                val hashes = g.optJSONArray("Hashes") ?: continue
                for (j in 0 until hashes.length()) {
                    if (hashes.optString(j, "").lowercase() == targetHash) {
                        val id = g.optInt("ID", 0)
                        if (id > 0) return id to g.optInt("NumAchievements", 0)
                    }
                }
            }
        }
        var bestId: Int? = null
        var bestTotal = 0
        var bestScore = 0.0
        for (i in 0 until games.length()) {
            val g = games.optJSONObject(i) ?: continue
            val gTitle = g.optString("Title", "")
            val id = g.optInt("ID", 0)
            if (id <= 0 || gTitle.isBlank()) continue
            val score = titleSimilarity(title, gTitle)
            if (score >= 0.80 && score > bestScore) {
                bestScore = score
                bestId = id
                bestTotal = g.optInt("NumAchievements", 0)
            }
        }
        return bestId?.let { it to bestTotal }
    }

    internal fun matchGameIdFromList(games: JSONArray, title: String, romMd5: String?): Int? =
        matchGameInfoFromList(games, title, romMd5)?.first

    private fun fetchUserCompletionProgress(username: String, apiKey: String): Map<Int, Pair<Int, Int>> {
        val user = username.trim()
        val key = apiKey.trim()
        if (user.isEmpty() || key.isEmpty()) return emptyMap()
        val out = HashMap<Int, Pair<Int, Int>>()
        var offset = 0
        val count = 500
        runCatching {
            while (true) {
                val url = "$RA_API_BASE/API_GetUserCompletionProgress.php" +
                    "?u=${URLEncoder.encode(user, "UTF-8")}" +
                    "&y=${URLEncoder.encode(key, "UTF-8")}" +
                    "&c=$count&o=$offset"
                val raw = httpGet(url) ?: break
                val data = runCatching { JSONObject(raw) }.getOrNull() ?: break
                val results = data.optJSONArray("Results") ?: break
                if (results.length() == 0) break
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val gid = item.optInt("GameID", 0)
                    if (gid <= 0) continue
                    val awarded = item.optInt("NumAwarded", 0)
                    val maxPos = item.optInt("MaxPossible", 0)
                    out[gid] = awarded to maxPos
                }
                val total = data.optInt("Total", 0)
                offset += results.length()
                if (offset >= total || results.length() < count) break
            }
        }
        return out
    }

    suspend fun scanCompatibleGames(
        context: Context,
        username: String,
        apiKey: String,
        batches: List<Pair<String, List<GameItem>>>,
        onProgress: (done: Int, total: Int, platformName: String) -> Unit
    ): Map<Long, Triple<Int, Int, Int>> = withContext(Dispatchers.IO) {
        val user = username.trim()
        val key = apiKey.trim()
        if (user.isEmpty() || key.isEmpty()) return@withContext emptyMap()

        val userProgress = fetchUserCompletionProgress(user, key)
        val total = batches.sumOf { it.second.size }
        var done = 0
        val consoleLists = HashMap<Int, JSONArray?>()
        val results = HashMap<Long, Triple<Int, Int, Int>>(total)

        for ((platName, games) in batches) {
            val cid = resolveConsoleId(platName)
            val raGames = if (cid != null) {
                consoleLists.getOrPut(cid) { loadConsoleGameList(context, cid, key, forceRefresh = true) }
            } else null

            for (g in games) {
                kotlinx.coroutines.currentCoroutineContext().let { ctx ->
                    if (!kotlinx.coroutines.Job.Key.let { ctx[it]?.isActive != false }) {
                        return@withContext results
                    }
                }
                val info = if (raGames != null) {
                    val md5 = computeRomMd5(context, g.romUri)
                    matchGameInfoFromList(raGames, g.title, md5)
                } else null

                if (info != null && info.first > 0) {
                    val (raId, listTotal) = info
                    val (uUnl, uTot) = userProgress[raId] ?: (0 to 0)
                    val achTot = maxOf(listTotal, uTot)
                    val achUnl = if (achTot > 0) uUnl.coerceAtMost(achTot) else 0
                    results[g.id] = Triple(raId, achTot, achUnl)
                } else {
                    results[g.id] = Triple(0, 0, 0)
                }
                done += 1
                if (done % 10 == 0 || done == total) {
                    withContext(Dispatchers.Main) { onProgress(done, total, platName) }
                }
            }
        }
        results
    }

    suspend fun fetchGameProgress(
        context: Context,
        username: String,
        apiKey: String,
        platformName: String,
        title: String,
        romUri: String,
        knownRaId: Int?
    ): RaGameProgress? = withContext(Dispatchers.IO) {
        val user = username.trim()
        val key = apiKey.trim()
        if (user.isEmpty() || key.isEmpty()) return@withContext null

        val raId = knownRaId?.takeIf { it > 0 } ?: run {
            val cid = resolveConsoleId(platformName) ?: return@withContext null
            val list = loadConsoleGameList(context, cid, key) ?: return@withContext null
            val md5 = computeRomMd5(context, romUri)
            matchGameIdFromList(list, title, md5)
        } ?: return@withContext null

        val url = "$RA_API_BASE/API_GetGameInfoAndUserProgress.php" +
            "?u=${URLEncoder.encode(user, "UTF-8")}" +
            "&y=${URLEncoder.encode(key, "UTF-8")}" +
            "&g=$raId"
        val raw = httpGet(url) ?: return@withContext null
        parseGameProgressJson(raw, raId, title)
    }
}
