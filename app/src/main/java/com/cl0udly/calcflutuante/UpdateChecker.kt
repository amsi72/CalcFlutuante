package com.cl0udly.calcflutuante

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class UpdateInfo(
    val latestVersion: String,
    val tagName: String,
    val releaseName: String,
    val notes: String,
    val apkUrl: String?,
    val releasePageUrl: String
)

@Immutable
data class VersionHistoryEntry(
    val version: String,
    val notes: List<String>
)

private data class LocalizedText(
    val en: String,
    val es: String
)

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class Available(val info: UpdateInfo) : UpdateCheckResult
    data class Error(val message: String) : UpdateCheckResult
}

sealed interface ApkInstallResult {
    data object Started : ApkInstallResult
    data object PermissionRequired : ApkInstallResult
    data class Error(val message: String) : ApkInstallResult
}

object UpdateChecker {

    private const val REPO_OWNER = "amsi72"
    private const val REPO_NAME = "CalcFlutuante"
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases/latest"
    private const val ALL_RELEASES_API =
        "https://api.github.com/repos/$REPO_OWNER/$REPO_NAME/releases"
    private const val RAW_BASE_URL =
        "https://raw.githubusercontent.com/$REPO_OWNER/$REPO_NAME/main"
    private const val PREFS_NAME = "calcflutuante_update_prefs"
    private const val KEY_LAST_AUTO_CHECK_MS = "last_auto_check_ms"
    private const val KEY_AUTO_CHECK_ENABLED = "auto_check_enabled"
    private const val KEY_HISTORY_CACHE_PREFIX = "version_history_cache_"
    private const val AUTO_CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L

    private val versionHeaderRegex = Regex(
        pattern = """^#{0,3}\s*(v\d+(?:\.\d+)+)\s*$""",
        option = RegexOption.IGNORE_CASE
    )

    private val knownHistoryTranslations: Map<String, LocalizedText> = mapOf(
        "Botão de fechar (X) e histórico de versões expansível via GitHub na tela Sobre." to LocalizedText(
            en = "Close button (X) and collapsible GitHub-backed version history on the About screen.",
            es = "Botón de cerrar (X) e historial de versiones desplegable desde GitHub en Acerca de."
        ),
        "Expansão máxima com restauração de tamanho/posição e suporte a Português, Inglês e Espanhol com ícones no menu." to LocalizedText(
            en = "Maximize/restore toggle for window size and position, plus Portuguese, English, and Spanish support with menu icons.",
            es = "Expansión máxima con restauración de tamaño/posición y soporte para Portugués, Inglés y Español con iconos en el menú."
        ),
        "Toque único no controle de transparência compacto para restaurar opacidade e contraste com borda/sombra nas teclas e no display." to LocalizedText(
            en = "Single-tap opacity restore on compact widths and contrasting border/shadow on keypad and display digits.",
            es = "Toque único en el control de transparencia compacto para restaurar opacidad y contraste con borde/sombra en teclas y visor."
        ),
        "Remoção do botão \"Concluir e voltar ao teclado\" e do controle de opacidade de dentro da tela Cores." to LocalizedText(
            en = "Removed the \"Done and back to keypad\" button and opacity slider from inside the Colors screen.",
            es = "Eliminación del botón \"Listo y volver al teclado\" y del control de opacidad dentro de la pantalla Colores."
        ),
        "Atualização interna direta no aplicativo com verificação automática diária opcional (seletor \"Verificação automática\") e verificação manual mantida na tela Sobre." to LocalizedText(
            en = "Direct in-app updates with optional daily automatic check toggle and manual update check on the About screen.",
            es = "Actualización interna directa con verificación automática diaria opcional y búsqueda manual en Acerca de."
        )
    )

    fun isAutoCheckEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_AUTO_CHECK_ENABLED, true)
    }

    fun setAutoCheckEnabled(context: Context, enabled: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_AUTO_CHECK_ENABLED, enabled).apply()
    }

    fun shouldAutoCheck(context: Context): Boolean {
        if (!isAutoCheckEnabled(context)) return false
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val last = prefs.getLong(KEY_LAST_AUTO_CHECK_MS, 0L)
        return (System.currentTimeMillis() - last) >= AUTO_CHECK_INTERVAL_MS
    }

    fun markAutoChecked(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putLong(KEY_LAST_AUTO_CHECK_MS, System.currentTimeMillis()).apply()
    }

    fun loadCachedVersionHistory(
        context: Context,
        language: AppLanguage
    ): List<VersionHistoryEntry> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString("$KEY_HISTORY_CACHE_PREFIX${language.code}", null)
        if (!raw.isNullOrBlank()) {
            val parsed = deserializeHistoryJson(raw)
            if (parsed.isNotEmpty()) return parsed
        }
        return defaultVersionHistory(language)
    }

    suspend fun fetchVersionHistory(
        context: Context,
        language: AppLanguage
    ): List<VersionHistoryEntry> = withContext(Dispatchers.IO) {
        val rawFileCandidates = when (language) {
            AppLanguage.PT -> listOf("$RAW_BASE_URL/CHANGELOG.md")
            AppLanguage.EN -> listOf("$RAW_BASE_URL/CHANGELOG_EN.md", "$RAW_BASE_URL/CHANGELOG.md")
            AppLanguage.ES -> listOf("$RAW_BASE_URL/CHANGELOG_ES.md", "$RAW_BASE_URL/CHANGELOG.md")
        }

        for ((index, candidateUrl) in rawFileCandidates.withIndex()) {
            val text = httpGetText(candidateUrl)
            if (!text.isNullOrBlank()) {
                val parsed = parseChangelogMarkdown(text)
                if (parsed.isNotEmpty()) {
                    val localized = if (language != AppLanguage.PT && index > 0) {
                        parsed.map { entry ->
                            entry.copy(notes = entry.notes.map { translateHistoryLine(it, language) })
                        }
                    } else {
                        parsed
                    }
                    saveCachedVersionHistory(context, language, localized)
                    return@withContext localized
                }
            }
        }

        val releasesArray = httpGetJsonArray(ALL_RELEASES_API)
        if (releasesArray != null && releasesArray.length() > 0) {
            val fromReleases = mutableListOf<VersionHistoryEntry>()
            for (i in 0 until releasesArray.length()) {
                val item = releasesArray.optJSONObject(i) ?: continue
                if (item.optBoolean("draft", false)) continue
                val tag = item.optString("tag_name", "").trim()
                    .ifBlank { item.optString("name", "").trim() }
                if (tag.isBlank()) continue
                val versionLabel = if (tag.startsWith("v", ignoreCase = true)) tag else "v$tag"
                val body = item.optString("body", "").trim()
                val notes = parseReleaseBodyNotes(body, language)
                if (notes.isNotEmpty()) {
                    fromReleases.add(VersionHistoryEntry(version = versionLabel, notes = notes))
                }
            }
            if (fromReleases.isNotEmpty()) {
                saveCachedVersionHistory(context, language, fromReleases)
                return@withContext fromReleases
            }
        }

        loadCachedVersionHistory(context, language)
    }

    private fun saveCachedVersionHistory(
        context: Context,
        language: AppLanguage,
        entries: List<VersionHistoryEntry>
    ) {
        try {
            val arr = JSONArray()
            entries.forEach { entry ->
                val obj = JSONObject()
                obj.put("version", entry.version)
                val notesArr = JSONArray()
                entry.notes.forEach { notesArr.put(it) }
                obj.put("notes", notesArr)
                arr.put(obj)
            }
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("$KEY_HISTORY_CACHE_PREFIX${language.code}", arr.toString())
                .apply()
        } catch (_: Exception) {
        }
    }

    private fun deserializeHistoryJson(raw: String): List<VersionHistoryEntry> {
        return try {
            val arr = JSONArray(raw)
            val result = mutableListOf<VersionHistoryEntry>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val ver = obj.optString("version", "").trim()
                val notesArr = obj.optJSONArray("notes") ?: continue
                val notes = mutableListOf<String>()
                for (j in 0 until notesArr.length()) {
                    val line = notesArr.optString(j, "").trim()
                    if (line.isNotEmpty()) notes.add(line)
                }
                if (ver.isNotEmpty() && notes.isNotEmpty()) {
                    result.add(VersionHistoryEntry(version = ver, notes = notes))
                }
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }

    internal fun parseChangelogMarkdown(markdown: String): List<VersionHistoryEntry> {
        val entries = mutableListOf<VersionHistoryEntry>()
        var currentVersion: String? = null
        val currentNotes = mutableListOf<String>()

        markdown.lines().forEach { rawLine ->
            val line = rawLine.trim()
            val match = versionHeaderRegex.matchEntire(line)
            if (match != null) {
                val prevVer = currentVersion
                if (prevVer != null && currentNotes.isNotEmpty()) {
                    entries.add(VersionHistoryEntry(version = prevVer, notes = currentNotes.toList()))
                }
                currentVersion = match.groupValues[1]
                currentNotes.clear()
            } else if (currentVersion != null && (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• "))) {
                val cleaned = line.drop(2).trim()
                if (cleaned.isNotEmpty()) {
                    currentNotes.add(cleaned)
                }
            }
        }
        val lastVer = currentVersion
        if (lastVer != null && currentNotes.isNotEmpty()) {
            entries.add(VersionHistoryEntry(version = lastVer, notes = currentNotes.toList()))
        }
        return entries
    }

    private fun parseReleaseBodyNotes(body: String, language: AppLanguage): List<String> {
        if (body.isBlank()) return emptyList()
        val bullets = body.lines()
            .map { it.trim() }
            .filter { it.startsWith("- ") || it.startsWith("* ") || it.startsWith("• ") }
            .map { it.drop(2).trim() }
            .filter { it.isNotEmpty() }
        val lines = if (bullets.isNotEmpty()) {
            bullets
        } else {
            body.lines().map { it.trim() }.filter { it.isNotEmpty() }.take(6)
        }
        return if (language == AppLanguage.PT) {
            lines
        } else {
            lines.map { translateHistoryLine(it, language) }
        }
    }

    private fun translateHistoryLine(line: String, language: AppLanguage): String {
        if (language == AppLanguage.PT) return line
        val exact = knownHistoryTranslations[line] ?: return line
        return when (language) {
            AppLanguage.EN -> exact.en
            AppLanguage.ES -> exact.es
            AppLanguage.PT -> line
        }
    }

    fun defaultVersionHistory(language: AppLanguage): List<VersionHistoryEntry> = when (language) {
        AppLanguage.PT -> listOf(
            VersionHistoryEntry(
                "v1.0.5",
                listOf(
                    "Botão de fechar (X) e histórico de versões expansível via GitHub na tela Sobre.",
                    "Expansão máxima com restauração de tamanho/posição e suporte a Português, Inglês e Espanhol com ícones no menu.",
                    "Toque único no controle de transparência compacto para restaurar opacidade e contraste com borda/sombra nas teclas e no display."
                )
            ),
            VersionHistoryEntry(
                "v1.0.4",
                listOf(
                    "Display dinâmico ampliado, novo ícone na tela Sobre e tema AMOLED com cores personalizáveis por grupo.",
                    "Controle de transparência discreto na barra superior, verificação automática diária e Política de Privacidade."
                )
            ),
            VersionHistoryEntry(
                "v1.0.3",
                listOf(
                    "Ícone Saturno Órbita, alça de redimensionamento isolada e cores distintas por grupo de teclas."
                )
            ),
            VersionHistoryEntry(
                "v1.0.2",
                listOf(
                    "Atualização interna direta no app e menu superior simplificado."
                )
            ),
            VersionHistoryEntry(
                "v1.0.1",
                listOf(
                    "Acesso ao GitHub, envio de sugestões/erros e histórico de versões na tela Sobre."
                )
            ),
            VersionHistoryEntry(
                "v1.0",
                listOf(
                    "Lançamento inicial com calculadora flutuante redimensionável, histórico contínuo e temas."
                )
            )
        )

        AppLanguage.EN -> listOf(
            VersionHistoryEntry(
                "v1.0.5",
                listOf(
                    "Close button (X) and collapsible GitHub-backed version history on the About screen.",
                    "Maximize/restore toggle for window size and position, plus Portuguese, English, and Spanish support with menu icons.",
                    "Single-tap opacity restore on compact widths and contrasting border/shadow on keypad and display digits."
                )
            ),
            VersionHistoryEntry(
                "v1.0.4",
                listOf(
                    "Dynamic enlarged display, updated About icon, and AMOLED theme with per-group color customization.",
                    "Compact top-bar transparency slider, daily automatic update check, and Privacy Policy."
                )
            ),
            VersionHistoryEntry(
                "v1.0.3",
                listOf(
                    "Saturn Orbit icon, isolated resize handle, and distinct colors per key group."
                )
            ),
            VersionHistoryEntry(
                "v1.0.2",
                listOf(
                    "Direct in-app updates and simplified top menu."
                )
            ),
            VersionHistoryEntry(
                "v1.0.1",
                listOf(
                    "GitHub link, feedback email, and version history on the About screen."
                )
            ),
            VersionHistoryEntry(
                "v1.0",
                listOf(
                    "Initial release with resizable floating calculator, continuous history, and themes."
                )
            )
        )

        AppLanguage.ES -> listOf(
            VersionHistoryEntry(
                "v1.0.5",
                listOf(
                    "Botón de cerrar (X) e historial de versiones desplegable desde GitHub en Acerca de.",
                    "Expansión máxima con restauración de tamaño/posición y soporte para Portugués, Inglés y Español con iconos en el menú.",
                    "Toque único en el control de transparencia compacto para restaurar opacidad y contraste con borde/sombra en teclas y visor."
                )
            ),
            VersionHistoryEntry(
                "v1.0.4",
                listOf(
                    "Visor dinámico ampliado, nuevo icono en Acerca de y tema AMOLED con colores personalizables por grupo.",
                    "Control discreto de transparencia en la barra superior, verificación automática diaria y Política de Privacidad."
                )
            ),
            VersionHistoryEntry(
                "v1.0.3",
                listOf(
                    "Icono Órbita de Saturno, asa de redimensionamiento aislada y colores diferenciados por grupo de teclas."
                )
            ),
            VersionHistoryEntry(
                "v1.0.2",
                listOf(
                    "Actualización interna directa en la app y menú superior simplificado."
                )
            ),
            VersionHistoryEntry(
                "v1.0.1",
                listOf(
                    "Acceso a GitHub, envío de sugerencias/errores e historial de versiones en Acerca de."
                )
            ),
            VersionHistoryEntry(
                "v1.0",
                listOf(
                    "Lanzamiento inicial con calculadora flotante redimensionable, historial continuo y temas."
                )
            )
        )
    }

    suspend fun checkForUpdate(
        currentVersionName: String = BuildConfig.VERSION_NAME,
        language: AppLanguage = AppLanguage.PT
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val strings = AppLocalization.strings(language)
        try {
            val jsonObject = fetchLatestReleaseJson()
                ?: return@withContext UpdateCheckResult.UpToDate

            val tagName = jsonObject.optString("tag_name", "").trim()
            val cleanRemote = normalizeVersionString(
                tagName.ifBlank { jsonObject.optString("name", "") }
            )
            if (cleanRemote.isBlank()) {
                return@withContext UpdateCheckResult.UpToDate
            }

            if (!isRemoteNewer(current = currentVersionName, remote = cleanRemote)) {
                return@withContext UpdateCheckResult.UpToDate
            }

            val releasePageUrl = jsonObject.optString(
                "html_url",
                "https://github.com/$REPO_OWNER/$REPO_NAME/releases"
            )
            val releaseName = jsonObject.optString("name", "").trim()
                .ifBlank { "CalcFlutuante v$cleanRemote" }
            val notes = jsonObject.optString("body", "").trim()
            val apkUrl = extractApkDownloadUrl(jsonObject.optJSONArray("assets"))

            UpdateCheckResult.Available(
                UpdateInfo(
                    latestVersion = cleanRemote,
                    tagName = tagName.ifBlank { "v$cleanRemote" },
                    releaseName = releaseName,
                    notes = notes,
                    apkUrl = apkUrl,
                    releasePageUrl = releasePageUrl
                )
            )
        } catch (_: Exception) {
            UpdateCheckResult.Error(strings.updateCheckError)
        }
    }

    suspend fun downloadApk(
        context: Context,
        info: UpdateInfo,
        onProgress: (Int) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        val downloadUrl = info.apkUrl?.takeIf { it.isNotBlank() }
            ?: return@withContext Result.failure(IllegalStateException("APK indisponível na release."))

        var connection: HttpURLConnection? = null
        try {
            var currentUrl = downloadUrl
            var redirects = 0
            while (redirects < 5) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    instanceFollowRedirects = false
                    connectTimeout = 12000
                    readTimeout = 20000
                    setRequestProperty("Accept", "application/octet-stream")
                    setRequestProperty("User-Agent", "CalcFlutuante-Android")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val location = conn.getHeaderField("Location")
                    conn.disconnect()
                    if (location.isNullOrBlank()) {
                        return@withContext Result.failure(IllegalStateException("Redirecionamento inválido."))
                    }
                    currentUrl = location
                    redirects++
                } else {
                    connection = conn
                    break
                }
            }

            val activeConn = connection
                ?: return@withContext Result.failure(IllegalStateException("Falha ao conectar ao servidor."))

            if (activeConn.responseCode !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Erro HTTP ${activeConn.responseCode} ao baixar APK.")
                )
            }

            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { it.delete() }
            val apkFile = File(updatesDir, "CalcFlutuante-v${info.latestVersion}.apk")

            val totalBytes = activeConn.contentLengthLong
            var downloadedBytes = 0L
            var lastReported = -1

            activeConn.inputStream.use { input ->
                FileOutputStream(apkFile).use { output ->
                    val buffer = ByteArray(8192)
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloadedBytes += read
                        if (totalBytes > 0L) {
                            val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            if (pct != lastReported) {
                                lastReported = pct
                                withContext(Dispatchers.Main) { onProgress(pct) }
                            }
                        }
                    }
                    output.flush()
                }
            }

            if (!apkFile.exists() || apkFile.length() == 0L) {
                return@withContext Result.failure(IllegalStateException("Arquivo APK vazio."))
            }

            Result.success(apkFile)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun installApk(
        context: Context,
        apkFile: File,
        language: AppLanguage = AppLanguage.PT
    ): ApkInstallResult {
        val strings = AppLocalization.strings(language)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            return try {
                val permIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(permIntent)
                ApkInstallResult.PermissionRequired
            } catch (_: Exception) {
                ApkInstallResult.Error(strings.unknownSourcesPermissionRequired)
            }
        }

        return try {
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(contentUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            ApkInstallResult.Started
        } catch (_: Exception) {
            ApkInstallResult.Error(strings.installerOpenError)
        }
    }

    private fun fetchLatestReleaseJson(): JSONObject? {
        val latestResponse = httpGetJsonObject(LATEST_RELEASE_API)
        if (latestResponse != null) return latestResponse

        val listResponse = httpGetJsonArray(ALL_RELEASES_API)
        if (listResponse != null && listResponse.length() > 0) {
            for (i in 0 until listResponse.length()) {
                val item = listResponse.optJSONObject(i) ?: continue
                val isDraft = item.optBoolean("draft", false)
                if (!isDraft) return item
            }
        }
        return null
    }

    private fun httpGetText(urlString: String): String? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("User-Agent", "CalcFlutuante-Android")
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            conn.inputStream.bufferedReader().use { it.readText() }
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun httpGetJsonObject(urlString: String): JSONObject? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "CalcFlutuante-Android")
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(body)
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun httpGetJsonArray(urlString: String): JSONArray? {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "CalcFlutuante-Android")
        }
        return try {
            if (conn.responseCode !in 200..299) return null
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            JSONArray(body)
        } catch (_: Exception) {
            null
        } finally {
            conn.disconnect()
        }
    }

    private fun extractApkDownloadUrl(assets: JSONArray?): String? {
        if (assets == null) return null
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name", "").lowercase()
            val url = asset.optString("browser_download_url", "")
            if (name.endsWith(".apk") && url.isNotBlank()) {
                return url
            }
        }
        return null
    }

    internal fun normalizeVersionString(raw: String): String {
        val trimmed = raw.trim()
        val withoutPrefix = if (trimmed.startsWith("v", ignoreCase = true)) {
            trimmed.drop(1)
        } else {
            trimmed
        }
        return withoutPrefix.substringBefore("-").substringBefore("+").trim()
    }

    internal fun isRemoteNewer(current: String, remote: String): Boolean {
        val curParts = parseVersionParts(normalizeVersionString(current))
        val remParts = parseVersionParts(normalizeVersionString(remote))
        if (curParts.isEmpty() || remParts.isEmpty()) return false

        val maxLen = maxOf(curParts.size, remParts.size)
        for (i in 0 until maxLen) {
            val c = curParts.getOrElse(i) { 0 }
            val r = remParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        return version.split(".")
            .mapNotNull { part -> part.filter { it.isDigit() }.toIntOrNull() }
    }
}
