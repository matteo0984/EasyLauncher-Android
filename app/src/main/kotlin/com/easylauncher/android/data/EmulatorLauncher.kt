package com.easylauncher.android.data

import android.content.Context
import android.content.Intent
import android.net.Uri

sealed interface LaunchResult {
    data class Launched(val emulatorName: String) : LaunchResult
    data class EmulatorNotInstalled(val packageName: String, val gameTitle: String) : LaunchResult
    data class Error(val message: String) : LaunchResult
}

object EmulatorLauncher {
    fun launchGame(
        context: Context,
        game: GameItem,
        platform: PlatformItem?,
        romUriOverride: String? = null
    ): LaunchResult {
        val targetUri = romUriOverride?.takeIf { it.isNotBlank() } ?: game.romUri
        val custom = platform?.emulatorCustomPath?.trim().orEmpty()
        val pkg = when {
            custom.isNotBlank() && !custom.contains("/") && !custom.contains(":") -> custom
            else -> platform?.emulatorPackage?.ifBlank { "com.retroarch.aarch64" } ?: "com.retroarch.aarch64"
        }
        val pm = context.packageManager

        val candidates = listOf(pkg, "com.retroarch.aarch64", "com.retroarch", "com.swordfish.lemuroid").distinct()
        val installedPkg = candidates.firstOrNull { candidate ->
            pm.getLaunchIntentForPackage(candidate) != null
        } ?: return LaunchResult.EmulatorNotInstalled(pkg, game.title)

        return try {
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
