package com.easylauncher.android.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipInputStream

data class AndroidImportPreview(
    val platforms: List<String>,
    val existingConflicts: Int,
    val totalEntries: Int
)

data class AndroidImportResult(
    val importedPlatforms: Int,
    val importedGames: Int,
    val updatedGames: Int,
    val skippedFiles: Int
)

object AndroidImportHelper {
    private const val ROOT_PREFIX = "EasyLauncher Backup Android/"

    fun easyLauncherDir(context: Context): File {
        return File(context.filesDir, "EasyLauncher").apply { mkdirs() }
    }

    fun hasAllFilesAccess(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun easyLauncherRomRoot(context: Context): File {
        val base = if (hasAllFilesAccess(context)) {
            Environment.getExternalStorageDirectory()
        } else {
            context.getExternalFilesDir(null) ?: context.filesDir
        }
        return File(base, "EasyLauncherAndroid").apply { mkdirs() }
    }

    fun sanitizePlatformName(name: String): String =
        name.trim().replace(Regex("""[<>:"/\\|?*\x00-\x1f]"""), "_").trim('.', ' ').ifBlank { "Platform" }

    fun platformMediaDir(context: Context, platformName: String, kind: String? = "covers"): File {
        val safePlat = sanitizePlatformName(platformName)
        val sub = when (kind?.lowercase()?.trim()) {
            "logo", "logos" -> "logos"
            "screenshot", "screenshots" -> "screenshots"
            "video", "videos" -> "videos"
            else -> "covers"
        }
        return File(File(File(easyLauncherDir(context), safePlat), "media"), sub).apply { mkdirs() }
    }

    private fun safeRelPath(entryName: String): String? {
        val normalized = entryName.replace('\\', '/')
        if (!normalized.startsWith(ROOT_PREFIX)) return null
        val rel = normalized.removePrefix(ROOT_PREFIX).trimStart('/')
        if (rel.isEmpty() || rel.contains("..")) return null
        return rel
    }

    fun findMatchingRootPlatform(platforms: List<PlatformItem>, platName: String): PlatformItem? {
        val preset = PlatformPresets.all.firstOrNull {
            it.name.equals(platName, ignoreCase = true) ||
                platName.contains(it.name, ignoreCase = true) ||
                it.name.contains(platName, ignoreCase = true)
        }
        return platforms.firstOrNull {
            it.parentId == null && (
                it.name.equals(platName, ignoreCase = true) ||
                    (preset != null && it.shortCode.equals(preset.shortCode, ignoreCase = true))
                )
        }
    }

    private fun findSafChild(context: Context, treeUri: Uri, parentDocId: String, name: String): Pair<String, Boolean>? {
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE
        )
        return runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { c ->
                val idIdx = c.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = c.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = c.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                while (c.moveToNext()) {
                    val dn = c.getString(nameIdx) ?: continue
                    if (dn.equals(name, ignoreCase = true)) {
                        val docId = c.getString(idIdx) ?: continue
                        val mime = c.getString(mimeIdx) ?: ""
                        return@use docId to (mime == DocumentsContract.Document.MIME_TYPE_DIR)
                    }
                }
                null
            }
        }.getOrNull()
    }

    private fun ensureSafSubdir(context: Context, treeUri: Uri, relDir: String): String? {
        var curDocId = DocumentsContract.getTreeDocumentId(treeUri)
        for (part in relDir.split('/').filter { it.isNotBlank() }) {
            val existing = findSafChild(context, treeUri, curDocId, part)
            curDocId = if (existing != null && existing.second) {
                existing.first
            } else {
                val parentUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, curDocId)
                val created = runCatching {
                    DocumentsContract.createDocument(
                        context.contentResolver,
                        parentUri,
                        DocumentsContract.Document.MIME_TYPE_DIR,
                        part
                    )
                }.getOrNull() ?: return null
                DocumentsContract.getDocumentId(created)
            }
        }
        return curDocId
    }

    suspend fun inspectZip(context: Context, zipUri: Uri): AndroidImportPreview? = withContext(Dispatchers.IO) {
        val mediaRoot = easyLauncherDir(context)
        val romRoot = easyLauncherRomRoot(context)
        val platforms = mutableListOf<String>()
        var conflicts = 0
        var entries = 0
        runCatching {
            context.contentResolver.openInputStream(zipUri)?.use { raw ->
                ZipInputStream(BufferedInputStream(raw)).use { zis ->
                    while (true) {
                        val entry = zis.nextEntry ?: break
                        if (!entry.isDirectory) {
                            val rel = safeRelPath(entry.name)
                            if (rel != null) {
                                entries += 1
                                if (rel == "manifest.json") {
                                    val txt = zis.bufferedReader().readText()
                                    val obj = runCatching { JSONObject(txt) }.getOrNull()
                                    val arr = obj?.optJSONArray("platforms")
                                    if (arr != null) {
                                        for (i in 0 until arr.length()) {
                                            val p = arr.optString(i, "").trim()
                                            if (p.isNotEmpty() && p !in platforms) platforms += p
                                        }
                                    }
                                } else if (!rel.endsWith("/metadata.json")) {
                                    val slash = rel.indexOf('/')
                                    val platDirRel = if (slash > 0) rel.substring(0, slash) else ""
                                    val subRel = if (slash > 0) rel.substring(slash + 1) else rel
                                    val outFile = if (subRel.startsWith("roms/") && platDirRel.isNotEmpty()) {
                                        File(File(romRoot, platDirRel), subRel.removePrefix("roms/"))
                                    } else {
                                        File(mediaRoot, rel)
                                    }
                                    if (outFile.exists()) conflicts += 1
                                }
                            }
                        }
                        zis.closeEntry()
                    }
                }
            }
        }.getOrNull() ?: return@withContext null

        if (entries == 0) return@withContext null
        AndroidImportPreview(
            platforms = platforms,
            existingConflicts = conflicts,
            totalEntries = entries
        )
    }

    suspend fun extractAndMerge(
        context: Context,
        zipUri: Uri,
        overwrite: Boolean,
        repo: LauncherRepository,
        onProgress: (done: Int, total: Int, currentName: String) -> Unit,
        totalHint: Int
    ): AndroidImportResult = withContext(Dispatchers.IO) {
        val mediaRoot = easyLauncherDir(context)
        val romRoot = easyLauncherRomRoot(context)
        val currentPlatforms = repo.state.value.platforms
        val metadataJsonByDir = LinkedHashMap<String, String>()
        val romUrisByPlatRel = HashMap<Pair<String, String>, String>()
        val defaultRomDirByPlatRel = LinkedHashMap<String, File>()
        var done = 0
        var skippedFiles = 0
        val buf = ByteArray(64 * 1024)

        context.contentResolver.openInputStream(zipUri)?.use { raw ->
            ZipInputStream(BufferedInputStream(raw)).use { zis ->
                while (true) {
                    val entry = zis.nextEntry ?: break
                    if (!entry.isDirectory) {
                        val rel = safeRelPath(entry.name)
                        if (rel != null) {
                            if (rel == "manifest.json") {
                                // già ispezionato
                            } else if (rel.endsWith("/metadata.json")) {
                                val platDirRel = rel.removeSuffix("/metadata.json")
                                metadataJsonByDir[platDirRel] = zis.bufferedReader().readText()
                            } else {
                                val slash = rel.indexOf('/')
                                val platDirRel = if (slash > 0) rel.substring(0, slash) else ""
                                val subRel = if (slash > 0) rel.substring(slash + 1) else rel
                                if (subRel.startsWith("roms/") && platDirRel.isNotEmpty()) {
                                    val romRelInside = subRel.removePrefix("roms/")
                                    val existingPlat = findMatchingRootPlatform(currentPlatforms, platDirRel)
                                    val targetTreeStr = existingPlat?.romTreeUri?.trim().orEmpty()
                                    val targetTreeUri = if (targetTreeStr.isNotEmpty()) runCatching { Uri.parse(targetTreeStr) }.getOrNull() else null

                                    if (targetTreeUri != null && targetTreeUri.scheme == "content") {
                                        val parentRel = romRelInside.substringBeforeLast('/', "")
                                        val fileName = romRelInside.substringAfterLast('/')
                                        val parentDocId = ensureSafSubdir(context, targetTreeUri, parentRel)
                                        if (parentDocId != null) {
                                            val existingDoc = findSafChild(context, targetTreeUri, parentDocId, fileName)
                                            if (existingDoc != null && !existingDoc.second && !overwrite) {
                                                val docUri = DocumentsContract.buildDocumentUriUsingTree(targetTreeUri, existingDoc.first)
                                                romUrisByPlatRel[platDirRel to subRel] = docUri.toString()
                                                skippedFiles += 1
                                            } else {
                                                val docUri = if (existingDoc != null && !existingDoc.second) {
                                                    DocumentsContract.buildDocumentUriUsingTree(targetTreeUri, existingDoc.first)
                                                } else {
                                                    val parentUri = DocumentsContract.buildDocumentUriUsingTree(targetTreeUri, parentDocId)
                                                    DocumentsContract.createDocument(
                                                        context.contentResolver,
                                                        parentUri,
                                                        "application/octet-stream",
                                                        fileName
                                                    )
                                                }
                                                if (docUri != null) {
                                                    context.contentResolver.openOutputStream(docUri, "wt")?.use { out ->
                                                        while (true) {
                                                            val n = zis.read(buf)
                                                            if (n <= 0) break
                                                            out.write(buf, 0, n)
                                                        }
                                                    }
                                                    romUrisByPlatRel[platDirRel to subRel] = docUri.toString()
                                                }
                                            }
                                        }
                                    } else {
                                        val platRomBase = if (targetTreeUri != null && targetTreeUri.scheme == "file" && !targetTreeUri.path.isNullOrBlank()) {
                                            File(targetTreeUri.path!!)
                                        } else {
                                            defaultRomDirByPlatRel.getOrPut(platDirRel) {
                                                File(romRoot, platDirRel).apply { mkdirs() }
                                            }
                                        }
                                        val outFile = File(platRomBase, romRelInside)
                                        outFile.parentFile?.mkdirs()
                                        if (outFile.exists() && !overwrite) {
                                            skippedFiles += 1
                                        } else {
                                            FileOutputStream(outFile).use { fos ->
                                                while (true) {
                                                    val n = zis.read(buf)
                                                    if (n <= 0) break
                                                    fos.write(buf, 0, n)
                                                }
                                            }
                                        }
                                        romUrisByPlatRel[platDirRel to subRel] = Uri.fromFile(outFile).toString()
                                    }
                                } else {
                                    val outFile = File(mediaRoot, rel)
                                    outFile.parentFile?.mkdirs()
                                    if (outFile.exists() && !overwrite) {
                                        skippedFiles += 1
                                    } else {
                                        FileOutputStream(outFile).use { fos ->
                                            while (true) {
                                                val n = zis.read(buf)
                                                if (n <= 0) break
                                                fos.write(buf, 0, n)
                                            }
                                        }
                                    }
                                }
                            }
                            done += 1
                            if (done % 10 == 0 || done == totalHint) {
                                val shortName = rel.substringAfterLast('/')
                                withContext(Dispatchers.Main) {
                                    onProgress(done, totalHint.coerceAtLeast(done), shortName)
                                }
                            }
                        }
                    }
                    zis.closeEntry()
                }
            }
        }

        val (platsAdded, gamesAdded, gamesUpdated) = repo.importDesktopExport(
            easyRoot = mediaRoot,
            metadataByPlatDir = metadataJsonByDir,
            overwrite = overwrite,
            romUrisByPlatRel = romUrisByPlatRel,
            defaultRomDirByPlatRel = defaultRomDirByPlatRel
        )
        AndroidImportResult(
            importedPlatforms = platsAdded,
            importedGames = gamesAdded,
            updatedGames = gamesUpdated,
            skippedFiles = skippedFiles
        )
    }

    fun deleteZipUri(context: Context, zipUri: Uri): Boolean {
        return runCatching {
            DocumentsContract.deleteDocument(context.contentResolver, zipUri)
        }.getOrDefault(false)
    }
}
