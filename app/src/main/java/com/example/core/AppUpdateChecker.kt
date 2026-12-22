package com.example.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AppUpdateInfo(
    val latestVersionCode: Int,
    val latestVersionName: String,
    val releaseUrl: String,
    val notes: String,
    val hasUpdate: Boolean,
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersionName: String, val currentVersionCode: Int) : UpdateCheckState
    data class UpdateAvailable(val info: AppUpdateInfo) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

/**
 * Google Play Policy compliant update checker.
 * Fetches release metadata only (version.json) and opens the external release / Play Store URL
 * via Intent.ACTION_VIEW — never requests REQUEST_INSTALL_PACKAGES or downloads APKs in-app.
 */
object AppUpdateChecker {
    private const val VERSION_JSON_URL =
        "https://github.com/gurjarrajesh490-stack/School-ERP-/releases/latest/download/version.json"
    private const val DEFAULT_RELEASE_URL =
        "https://github.com/gurjarrajesh490-stack/School-ERP-/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun checkForUpdate(): Result<AppUpdateInfo> = withContext(Dispatchers.IO) {
        try {
            val request = Request.Builder()
                .url(VERSION_JSON_URL)
                .header("Accept", "application/json")
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        IllegalStateException("Update info not available yet (HTTP ${response.code}).")
                    )
                }
                val body = response.body?.string().orEmpty()
                val json = JSONObject(body)
                val latestCode = json.optInt("versionCode", BuildConfig.VERSION_CODE)
                val latestName = json.optString("versionName", BuildConfig.VERSION_NAME)
                val releaseUrl = json.optString("releaseUrl", DEFAULT_RELEASE_URL)
                    .takeIf { it.startsWith("https://") } ?: DEFAULT_RELEASE_URL
                val notes = json.optString("notes", "Bug fixes and improvements.")
                Result.success(
                    AppUpdateInfo(
                        latestVersionCode = latestCode,
                        latestVersionName = latestName,
                        releaseUrl = releaseUrl,
                        notes = notes,
                        hasUpdate = latestCode > BuildConfig.VERSION_CODE
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openUpdatePage(context: Context, url: String = DEFAULT_RELEASE_URL) {
        val safeUrl = url.takeIf { it.startsWith("https://") } ?: DEFAULT_RELEASE_URL
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No browser app found to open update link.", Toast.LENGTH_SHORT).show()
        }
    }
}
