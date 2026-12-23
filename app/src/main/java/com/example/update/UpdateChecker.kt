package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String) : UpdateCheckState
    data class UpdateAvailable(
        val currentVersion: String,
        val latestVersion: String,
        val releaseNotes: String,
        val downloadUrl: String,
        val isDirectApk: Boolean,
    ) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

object UpdateChecker {
    private val REPO_SLUG_REGEX = Regex("""^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$""")
    private const val CONNECT_TIMEOUT_MS = 6_000
    private const val READ_TIMEOUT_MS = 6_000
    private const val MAX_RESPONSE_BYTES = 256 * 1024

    fun isValidRepoSlug(slug: String): Boolean = REPO_SLUG_REGEX.matches(slug.trim())

    fun isSafeReleaseUrl(urlString: String): Boolean {
        return try {
            val uri = URI(urlString)
            uri.scheme.equals("https", ignoreCase = true) &&
                uri.host.equals("github.com", ignoreCase = true) &&
                uri.userInfo == null
        } catch (_: Throwable) {
            false
        }
    }

    /**
     * Compares numeric version segments (e.g., "1.0" vs "v1.0.2").
     */
    fun isNewerVersion(currentVersion: String, latestTag: String): Boolean {
        val currentParts = parseVersionParts(currentVersion)
        val latestParts = parseVersionParts(latestTag)
        if (currentParts.isEmpty() || latestParts.isEmpty()) return false
        val maxLen = maxOf(currentParts.size, latestParts.size)
        for (i in 0 until maxLen) {
            val c = currentParts.getOrElse(i) { 0 }
            val l = latestParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun parseVersionParts(raw: String): List<Int> {
        val cleaned = raw.trim()
            .removePrefix("v")
            .removePrefix("V")
            .substringBefore('-')
            .substringBefore('+')
        return cleaned.split('.')
            .mapNotNull { it.trim().toIntOrNull() }
    }

    fun extractBestDownloadUrl(json: JSONObject): Pair<String, Boolean> {
        val assets = json.optJSONArray("assets")
        if (assets != null) {
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                val contentType = asset.optString("content_type")
                val url = asset.optString("browser_download_url").trim()
                val looksLikeApk = name.endsWith(".apk", ignoreCase = true) ||
                    contentType.equals("application/vnd.android.package-archive", ignoreCase = true)
                if (looksLikeApk && isSafeReleaseUrl(url)) {
                    return url to true
                }
            }
        }
        return json.optString("html_url").trim() to false
    }

    suspend fun checkLatestRelease(
        repoSlug: String,
        currentVersion: String,
    ): UpdateCheckState = withContext(Dispatchers.IO) {
        val trimmed = repoSlug.trim()
        if (!isValidRepoSlug(trimmed)) {
            return@withContext UpdateCheckState.Error("Update service is not available right now.")
        }

        val apiUrl = "https://api.github.com/repos/$trimmed/releases/latest"
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(apiUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = false
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "ChimePay-Android/$currentVersion")
            }

            val code = connection.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                return@withContext UpdateCheckState.Error("No updates published yet.")
            }
            if (code !in 200..299) {
                return@withContext UpdateCheckState.Error("Could not check for updates right now. Try again shortly.")
            }

            val payload = connection.inputStream.bufferedReader().use { reader ->
                val buffer = CharArray(4096)
                val sb = StringBuilder()
                var read: Int
                while (reader.read(buffer).also { read = it } != -1 && sb.length < MAX_RESPONSE_BYTES) {
                    sb.append(buffer, 0, read)
                }
                sb.toString()
            }

            val json = JSONObject(payload)
            val tagName = json.optString("tag_name").trim()
            val (downloadUrl, isDirectApk) = extractBestDownloadUrl(json)
            val body = json.optString("body").trim().take(280)

            if (tagName.isEmpty() || !isSafeReleaseUrl(downloadUrl)) {
                return@withContext UpdateCheckState.Error("Could not verify the latest update.")
            }

            if (isNewerVersion(currentVersion, tagName)) {
                UpdateCheckState.UpdateAvailable(
                    currentVersion = currentVersion,
                    latestVersion = tagName,
                    releaseNotes = body.ifEmpty { "A newer version is ready to install over your current app." },
                    downloadUrl = downloadUrl,
                    isDirectApk = isDirectApk,
                )
            } else {
                UpdateCheckState.UpToDate(currentVersion = currentVersion)
            }
        } catch (_: Throwable) {
            UpdateCheckState.Error("Unable to check for updates. Check your internet connection.")
        } finally {
            connection?.disconnect()
        }
    }

    fun openReleaseInBrowser(context: Context, releaseUrl: String) {
        if (!isSafeReleaseUrl(releaseUrl)) return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(releaseUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }
}
