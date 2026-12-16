package com.anchor.app.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ReleaseUpdate(
    val tag: String,
    val versionName: String,
    val releaseUrl: String,
    val releaseNotes: String,
    val apkUrl: String,
    val checksumsUrl: String,
    val sha256: String,
)

sealed interface UpdateCheckResult {
    data class Available(val release: ReleaseUpdate) : UpdateCheckResult
    data class Current(val versionName: String) : UpdateCheckResult
}

sealed interface UpdateInstallResult {
    data object ReadyForSystemConfirmation : UpdateInstallResult
    data object PermissionRequired : UpdateInstallResult
}

class GitHubUpdater(private val context: Context) {
    companion object {
        const val REPOSITORY = "Pelissa2245/anchor-android"
        private const val APK_ASSET = "anchor-release.apk"
        private const val CHECKSUM_ASSET = "checksums.txt"
    }

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val currentVersion = context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "0.0.0"
        val json = JSONObject(getText("https://api.github.com/repos/$REPOSITORY/releases/latest"))
        val tag = json.optString("tag_name")
        val assets = json.optJSONArray("assets") ?: throw IllegalStateException("The release has no downloadable assets.")
        var apkUrl: String? = null
        var checksumsUrl: String? = null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            when (asset.optString("name")) {
                APK_ASSET -> apkUrl = asset.optString("browser_download_url")
                CHECKSUM_ASSET -> checksumsUrl = asset.optString("browser_download_url")
            }
        }
        val apk = apkUrl ?: throw IllegalStateException("This release is missing $APK_ASSET.")
        val sumsUrl = checksumsUrl ?: throw IllegalStateException("This release is missing $CHECKSUM_ASSET.")
        val sums = getText(sumsUrl)
        val checksum = sums.lineSequence().firstOrNull { it.trim().endsWith(APK_ASSET) }
            ?.trim()?.substringBefore(' ')?.lowercase()
            ?.takeIf { it.matches(Regex("[0-9a-f]{64}")) }
            ?: throw IllegalStateException("The APK SHA-256 checksum was not found in the release.")
        val latestName = tag.removePrefix("v").removePrefix("V")
        if (compareVersion(latestName, currentVersion) <= 0) UpdateCheckResult.Current(currentVersion)
        else UpdateCheckResult.Available(
            ReleaseUpdate(
                tag = tag,
                versionName = latestName,
                releaseUrl = json.optString("html_url"),
                releaseNotes = json.optString("body"),
                apkUrl = apk,
                checksumsUrl = sumsUrl,
                sha256 = checksum,
            ),
        )
    }

    suspend fun downloadAndVerify(release: ReleaseUpdate): File = withContext(Dispatchers.IO) {
        val directory = File(context.cacheDir, "verified-updates").apply { mkdirs() }
        val apk = File(directory, "anchor-${release.tag}.apk")
        download(release.apkUrl, apk)
        val actualHash = MessageDigest.getInstance("SHA-256").digest(apk.readBytes()).joinToString("") { "%02x".format(it) }
        check(actualHash.equals(release.sha256, ignoreCase = true)) { "The downloaded APK checksum does not match the published checksum." }
        val archive = context.packageManager.getPackageArchiveInfo(apk.absolutePath, android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES)
            ?: throw IllegalStateException("The downloaded file is not a valid Android package.")
        check(archive.packageName == context.packageName) { "The release belongs to a different application." }
        val versionCode = if (Build.VERSION.SDK_INT >= 28) archive.longVersionCode else @Suppress("DEPRECATION") archive.versionCode.toLong()
        val installedCode = context.packageManager.getPackageInfo(context.packageName, 0).let { if (Build.VERSION.SDK_INT >= 28) it.longVersionCode else @Suppress("DEPRECATION") it.versionCode.toLong() }
        check(versionCode > installedCode) { "The release is not newer than the installed version." }
        verifySameSigner(apk, archive.signingInfo)
        apk
    }

    fun requestInstall(apk: File): UpdateInstallResult {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !context.packageManager.canRequestPackageInstalls()) {
            val settingsIntent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${context.packageName}"))
            context.startActivity(settingsIntent)
            return UpdateInstallResult.PermissionRequired
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", apk)
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(installIntent)
        return UpdateInstallResult.ReadyForSystemConfirmation
    }

    fun requestInstallPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    private fun verifySameSigner(apk: File, archiveSigningInfo: android.content.pm.SigningInfo?) {
        if (Build.VERSION.SDK_INT < 28 || archiveSigningInfo == null) return
        val installed = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_SIGNING_CERTIFICATES,
        ).signingInfo ?: throw IllegalStateException("The installed signing certificate could not be verified.")
        val installedSigners = installed.apkContentsSigners.map { it.toCharsString() }.toSet()
        val releaseSigners = archiveSigningInfo.apkContentsSigners.map { it.toCharsString() }.toSet()
        check(installedSigners.isNotEmpty() && installedSigners == releaseSigners) {
            "The downloaded update was signed with a different key and cannot safely replace this installation."
        }
    }

    private fun getText(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 20_000
            connection.setRequestProperty("Accept", "application/vnd.github+json")
            connection.setRequestProperty("User-Agent", "Anchor-Android-Updater")
            val status = connection.responseCode
            if (status !in 200..299) throw IllegalStateException("GitHub release request failed (HTTP $status).")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun download(address: String, target: File) {
        val connection = URL(address).openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 60_000
            connection.setRequestProperty("User-Agent", "Anchor-Android-Updater")
            if (connection.responseCode !in 200..299) throw IllegalStateException("The APK download failed (HTTP ${connection.responseCode}).")
            connection.inputStream.use { input -> target.outputStream().use { output -> input.copyTo(output) } }
        } finally {
            connection.disconnect()
        }
    }

    private fun compareVersion(left: String, right: String): Int {
        val a = left.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
        val b = right.split('.', '-', '+').map { it.toIntOrNull() ?: 0 }
        for (index in 0 until maxOf(a.size, b.size)) {
            val delta = (a.getOrNull(index) ?: 0).compareTo(b.getOrNull(index) ?: 0)
            if (delta != 0) return delta
        }
        return 0
    }
}
