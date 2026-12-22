package com.easylauncher.android.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import java.io.File

sealed interface LaunchResult {
    data class Launched(val emulatorName: String) : LaunchResult
    data class EmulatorNotInstalled(val packageName: String, val gameTitle: String) : LaunchResult
    data class Error(val message: String) : LaunchResult
}

object EmulatorLauncher {

    private fun resolveFilePathFromUri(uriStr: String): String? {
        if (uriStr.isBlank()) return null
        if (uriStr.startsWith("/")) return uriStr
        if (uriStr.startsWith("file://", ignoreCase = true)) {
            return Uri.parse(uriStr).path
        }
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return null
        if (uri.scheme != "content") return null

        val docId = runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()
            ?: runCatching { Uri.decode(uri.lastPathSegment ?: "") }.getOrNull()
            ?: return null

        val parts = docId.split(":", limit = 2)
        if (parts.size != 2) return null
        val volume = parts[0]
        val relPath = parts[1].trimStart('/')
        val candidate = if (volume.equals("primary", ignoreCase = true)) {
            "/storage/emulated/0/$relPath"
        } else {
            "/storage/$volume/$relPath"
        }
        return if (File(candidate).exists()) candidate else candidate
    }

    fun launchGame(
        context: Context,
        game: GameItem,
        platform: PlatformItem?,
        romUriOverride: String? = null
    ): LaunchResult {
        val targetUri = romUriOverride?.takeIf { it.isNotBlank() } ?: game.romUri
        if (targetUri.startsWith("androidapp://") || platform?.emulatorPackage == "android.app") {
            val appPkg = targetUri.removePrefix("androidapp://").trim()
            val pm = context.packageManager
            val launchIntent = if (appPkg.isNotBlank()) pm.getLaunchIntentForPackage(appPkg) else null
            if (launchIntent == null) {
                return LaunchResult.EmulatorNotInstalled(appPkg.ifBlank { "Android App" }, game.title)
            }
            return try {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                LaunchResult.Launched(appPkg)
            } catch (t: Throwable) {
                LaunchResult.Error(t.message ?: "Errore avvio app Android")
            }
        }
        val gamePkgOverride = game.customEmulatorPackage.trim()
        val gameCoreOverride = game.customEmulatorCore.trim()
        val custom = when {
            gameCoreOverride.isNotBlank() -> gameCoreOverride
            gamePkgOverride.isNotBlank() -> ""
            else -> platform?.emulatorCustomPath?.trim().orEmpty()
        }
        val pkg = when {
            gamePkgOverride.isNotBlank() -> gamePkgOverride
            gameCoreOverride.isNotBlank() -> "com.retroarch.aarch64"
            custom.isNotBlank() && custom.contains(".") && !custom.contains("/") && !custom.contains(":") && !custom.endsWith(".so") -> custom
            else -> platform?.emulatorPackage?.ifBlank { "com.retroarch.aarch64" } ?: "com.retroarch.aarch64"
        }
        val pm = context.packageManager

        val candidates = listOf(pkg, "com.retroarch.aarch64", "com.retroarch", "com.swordfish.lemuroid").distinct()
        val installedPkg = candidates.firstOrNull { candidate ->
            pm.getLaunchIntentForPackage(candidate) != null
        } ?: return LaunchResult.EmulatorNotInstalled(pkg, game.title)

        val resolvedPath = resolveFilePathFromUri(targetUri)

        return try {
            // 1. Custom explicit ComponentName (package/activity) if configured
            if (custom.contains("/")) {
                val (cPkg, cAct) = custom.split("/", limit = 2)
                val fullAct = if (cAct.startsWith(".")) cPkg + cAct else cAct
                val customIntent = Intent(Intent.ACTION_VIEW).apply {
                    component = ComponentName(cPkg.trim(), fullAct.trim())
                    if (targetUri.isNotBlank()) {
                        setDataAndType(Uri.parse(targetUri), "*/*")
                    }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                if (customIntent.resolveActivity(pm) != null) {
                    context.startActivity(customIntent)
                    return LaunchResult.Launched(cPkg.trim())
                }
            }

            // 2. RetroArch preset with LIBRETRO core + ROM + CONFIGFILE
            if (installedPkg.startsWith("com.retroarch")) {
                val coreName = when {
                    custom.endsWith(".so", ignoreCase = true) -> custom
                    else -> KnownEmulators.recommendedRetroArchCore(platform)
                }
                if (coreName.isNotBlank() && targetUri.isNotBlank()) {
                    val corePath = if (coreName.startsWith("/")) {
                        coreName
                    } else {
                        "/data/data/$installedPkg/cores/$coreName"
                    }
                    val raIntent = Intent(Intent.ACTION_MAIN).apply {
                        component = ComponentName(
                            installedPkg,
                            "com.retroarch.browser.retroactivity.RetroActivityFuture"
                        )
                        putExtra("LIBRETRO", corePath)
                        putExtra("ROM", resolvedPath ?: targetUri)
                        putExtra("CONFIGFILE", "/storage/emulated/0/Android/data/$installedPkg/files/retroarch.cfg")
                        putExtra("IME", "com.android.inputmethod.latin/.LatinIME")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (raIntent.resolveActivity(pm) != null) {
                        context.startActivity(raIntent)
                        return LaunchResult.Launched("$installedPkg ($coreName)")
                    }
                }
            }

            // 3. Known emulator preset (Dolphin, DuckStation, NetherSX2, melonDS, DraStic, etc.)
            val preset = KnownEmulators.findPreset(installedPkg)
            if (preset != null && targetUri.isNotBlank() && (preset.activityClass.isNotBlank() || preset.romExtraKey.isNotBlank())) {
                val presetIntent = Intent(preset.action).apply {
                    if (preset.activityClass.isNotBlank()) {
                        component = ComponentName(installedPkg, preset.activityClass)
                    } else {
                        setPackage(installedPkg)
                    }
                    val parsedUri = Uri.parse(targetUri)
                    if (preset.action == Intent.ACTION_VIEW) {
                        setDataAndType(parsedUri, "*/*")
                    }
                    if (preset.romExtraKey.isNotBlank()) {
                        val extraVal = if (preset.needsFilePath) (resolvedPath ?: targetUri) else targetUri
                        putExtra(preset.romExtraKey, extraVal)
                    }
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                if (presetIntent.resolveActivity(pm) != null) {
                    context.startActivity(presetIntent)
                    return LaunchResult.Launched(preset.name)
                }
            }

            // 4. Generic ACTION_VIEW (works for PPSSPP, Lemuroid, Redream, custom/unlisted apps, etc.)
            if (targetUri.isNotBlank()) {
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(Uri.parse(targetUri), "*/*")
                    setPackage(installedPkg)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                if (viewIntent.resolveActivity(pm) != null) {
                    context.startActivity(viewIntent)
                    return LaunchResult.Launched(installedPkg)
                }
            }

            // 5. Fallback: launch the emulator app itself
            val launchIntent = pm.getLaunchIntentForPackage(installedPkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (launchIntent != null) {
                context.startActivity(launchIntent)
                LaunchResult.Launched(installedPkg)
            } else {
                LaunchResult.EmulatorNotInstalled(installedPkg, game.title)
            }
        } catch (t: Throwable) {
            LaunchResult.Error(t.message ?: "Errore avvio emulatore")
        }
    }
}
