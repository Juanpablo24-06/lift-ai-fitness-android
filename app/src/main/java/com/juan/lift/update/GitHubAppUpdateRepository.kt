package com.juan.lift.update

import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.juan.lift.BuildConfig
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

class GitHubAppUpdateRepository(
    context: Context,
) : AppUpdateRepository {
    private val applicationContext = context.applicationContext
    private val downloadManager = applicationContext.getSystemService(DownloadManager::class.java)
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun checkForNewRelease(onResult: (Result<AppUpdateRelease?>) -> Unit) {
        executor.execute {
            val result = runCatching { fetchLatestRelease() }
            mainHandler.post { onResult(result) }
        }
    }

    override fun downloadRelease(
        release: AppUpdateRelease,
        onProgress: (AppUpdateProgress) -> Unit,
        onResult: (Result<DownloadedApk>) -> Unit,
    ) {
        val fileName = "Lift-${release.displayVersion}-${release.versionCode}-debug.apk"
        val request = DownloadManager.Request(Uri.parse(release.downloadUrl))
            .setTitle("Actualizando Lift")
            .setDescription("Descargando versión ${release.displayVersion}")
            .setMimeType(APK_MIME_TYPE)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)

        val downloadId = runCatching { downloadManager.enqueue(request) }.getOrElse { error ->
            Log.w(TAG, "No se pudo iniciar la descarga (${error::class.java.simpleName})")
            onResult(Result.failure(AppUpdateFailure(AppUpdateFailureKind.DownloadFailed, error)))
            return
        }

        executor.execute {
            monitorDownload(downloadId, onProgress, onResult)
        }
    }

    private fun fetchLatestRelease(): AppUpdateRelease? {
        val connection = (URL(BuildConfig.GITHUB_LATEST_RELEASE_API_URL).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 12_000
            readTimeout = 12_000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Lift-Android/${BuildConfig.VERSION_NAME}")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            if (connection.responseCode == HttpURLConnection.HTTP_NOT_FOUND) return null
            if (connection.responseCode !in 200..299) {
                throw AppUpdateFailure(AppUpdateFailureKind.Network)
            }
            val json = connection.inputStream.bufferedReader().use { it.readText() }
            return parseRelease(JSONObject(json))
        } finally {
            connection.disconnect()
        }
    }

    private fun parseRelease(json: JSONObject): AppUpdateRelease? {
        val match = DEBUG_TAG.matchEntire(json.getString("tag_name"))
            ?: throw AppUpdateFailure(AppUpdateFailureKind.InvalidRelease)
        val versionName = match.groupValues[1]
        val versionCode = match.groupValues[2].toLongOrNull()
            ?: throw AppUpdateFailure(AppUpdateFailureKind.InvalidRelease)
        if (versionCode <= BuildConfig.VERSION_CODE) return null

        val assets = json.getJSONArray("assets")
        val asset = (0 until assets.length())
            .asSequence()
            .map(assets::getJSONObject)
            .firstOrNull { it.optString("name").endsWith(".apk", ignoreCase = true) }
            ?: throw AppUpdateFailure(AppUpdateFailureKind.InvalidRelease)
        val downloadUrl = asset.optString("browser_download_url").takeIf { it.startsWith("https://") }
            ?: throw AppUpdateFailure(AppUpdateFailureKind.InvalidRelease)

        Log.i(TAG, "GitHub Release nueva detectada (versionCode=$versionCode)")
        return AppUpdateRelease(
            displayVersion = versionName,
            versionCode = versionCode,
            releaseNotes = json.optString("body"),
            binaryType = "APK debug",
            downloadUrl = downloadUrl,
        )
    }

    private fun monitorDownload(
        downloadId: Long,
        onProgress: (AppUpdateProgress) -> Unit,
        onResult: (Result<DownloadedApk>) -> Unit,
    ) {
        while (true) {
            val snapshot = queryDownload(downloadId)
            if (snapshot == null) {
                postResult(onResult, Result.failure(AppUpdateFailure(AppUpdateFailureKind.DownloadCanceled)))
                return
            }
            when (snapshot.status) {
                DownloadManager.STATUS_PENDING,
                DownloadManager.STATUS_PAUSED,
                DownloadManager.STATUS_RUNNING,
                -> {
                    mainHandler.post {
                        onProgress(AppUpdateProgress(snapshot.downloadedBytes, snapshot.totalBytes))
                    }
                }
                DownloadManager.STATUS_SUCCESSFUL -> {
                    val uri = downloadManager.getUriForDownloadedFile(downloadId)
                    if (uri == null) {
                        postResult(onResult, Result.failure(AppUpdateFailure(AppUpdateFailureKind.DownloadFailed)))
                    } else {
                        Log.i(TAG, "APK descargado mediante DownloadManager")
                        postResult(onResult, Result.success(DownloadedApk(uri.toString())))
                    }
                    return
                }
                DownloadManager.STATUS_FAILED -> {
                    Log.w(TAG, "DownloadManager falló (reason=${snapshot.reason})")
                    postResult(onResult, Result.failure(AppUpdateFailure(AppUpdateFailureKind.DownloadFailed)))
                    return
                }
            }
            Thread.sleep(POLL_INTERVAL_MS)
        }
    }

    private fun queryDownload(downloadId: Long): DownloadSnapshot? {
        val query = DownloadManager.Query().setFilterById(downloadId)
        return downloadManager.query(query)?.use { cursor ->
            if (!cursor.moveToFirst()) return@use null
            DownloadSnapshot(
                status = cursor.long(DownloadManager.COLUMN_STATUS).toInt(),
                downloadedBytes = cursor.long(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR),
                totalBytes = cursor.long(DownloadManager.COLUMN_TOTAL_SIZE_BYTES),
                reason = cursor.long(DownloadManager.COLUMN_REASON).toInt(),
            )
        }
    }

    private fun Cursor.long(column: String): Long = getLong(getColumnIndexOrThrow(column))

    private fun postResult(callback: (Result<DownloadedApk>) -> Unit, result: Result<DownloadedApk>) {
        mainHandler.post { callback(result) }
    }

    private data class DownloadSnapshot(
        val status: Int,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val reason: Int,
    )

    private companion object {
        const val TAG = "LiftAppUpdate"
        const val APK_MIME_TYPE = "application/vnd.android.package-archive"
        const val POLL_INTERVAL_MS = 400L
        val DEBUG_TAG = Regex("^v(.+)-debug-(\\d+)$")
    }
}
