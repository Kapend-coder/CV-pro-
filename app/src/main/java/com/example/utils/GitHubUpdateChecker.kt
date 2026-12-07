package com.example.utils

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val latestVersion: String,
    val releaseUrl: String,
    val apkDownloadUrl: String = "",
    val releaseNotes: String
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckResult()
    object UpToDate : UpdateCheckResult()
    object NoRepoConfigured : UpdateCheckResult()
    object OfflineOrError : UpdateCheckResult()
}

object GitHubUpdateChecker {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(6, TimeUnit.SECONDS)
            .build()
    }

    fun normalizeRepoInput(input: String): String {
        var cleaned = input.trim()
            .removePrefix("https://")
            .removePrefix("http://")
            .removePrefix("www.")
        if (cleaned.startsWith("github.com/", ignoreCase = true)) {
            cleaned = cleaned.substring("github.com/".length)
        }
        cleaned = cleaned.trim('/')
        val segments = cleaned.split('/').filter { it.isNotBlank() }
        if (segments.size < 2) return ""
        val owner = segments[0].trim()
        val repo = segments[1].trim().removeSuffix(".git")
        if (owner.isBlank() || repo.isBlank()) return ""
        return "$owner/$repo"
    }

    suspend fun checkForUpdate(
        repo: String = BuildConfig.GITHUB_REPO,
        currentVersion: String = BuildConfig.VERSION_NAME
    ): UpdateCheckResult = withContext(Dispatchers.IO) {
        val cleanRepo = normalizeRepoInput(repo)
        if (cleanRepo.isBlank()) {
            return@withContext UpdateCheckResult.NoRepoConfigured
        }

        val apiUrl = "https://api.github.com/repos/$cleanRepo/releases/latest"
        try {
            val request = Request.Builder()
                .url(apiUrl)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "CVPro-Android/$currentVersion")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.OfflineOrError
                }

                val body = response.body?.string().orEmpty()
                if (body.isBlank()) {
                    return@withContext UpdateCheckResult.OfflineOrError
                }

                return@withContext parseReleaseJson(body, cleanRepo, currentVersion)
            }
        } catch (_: Exception) {
            UpdateCheckResult.OfflineOrError
        }
    }

    internal fun parseReleaseJson(
        body: String,
        cleanRepo: String,
        currentVersion: String
    ): UpdateCheckResult {
        return try {
            val json = JSONObject(body)
            val tagName = json.optString("tag_name", "").trim()
            val latestVersion = normalizeVersion(tagName)
            if (latestVersion.isBlank()) {
                return UpdateCheckResult.OfflineOrError
            }

            val htmlUrl = json.optString("html_url", "").trim()
                .ifBlank { "https://github.com/$cleanRepo/releases/latest" }
            val releaseNotes = json.optString("body", "").trim()

            var apkDownloadUrl = ""
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "").trim()
                    val downloadUrl = asset.optString("browser_download_url", "").trim()
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                        apkDownloadUrl = downloadUrl
                        break
                    }
                }
            }

            if (isNewerVersion(latestVersion, currentVersion)) {
                UpdateCheckResult.UpdateAvailable(
                    AppUpdateInfo(
                        latestVersion = latestVersion,
                        releaseUrl = htmlUrl,
                        apkDownloadUrl = apkDownloadUrl,
                        releaseNotes = releaseNotes
                    )
                )
            } else {
                UpdateCheckResult.UpToDate
            }
        } catch (_: Exception) {
            UpdateCheckResult.OfflineOrError
        }
    }

    internal fun normalizeVersion(version: String): String {
        return version.trim()
            .removePrefix("v")
            .removePrefix("V")
            .trim()
    }

    internal fun isNewerVersion(latest: String, current: String): Boolean {
        val latestParts = parseVersionParts(latest)
        val currentParts = parseVersionParts(current)
        if (latestParts.isEmpty() || currentParts.isEmpty()) return false

        val maxLen = maxOf(latestParts.size, currentParts.size)
        for (i in 0 until maxLen) {
            val l = latestParts.getOrElse(i) { 0 }
            val c = currentParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun parseVersionParts(version: String): List<Int> {
        val normalized = normalizeVersion(version)
        if (normalized.isBlank()) return emptyList()
        return normalized
            .split('.', '-', '_')
            .mapNotNull { segment ->
                val digits = segment.takeWhile { it.isDigit() }
                digits.toIntOrNull()
            }
    }
}
