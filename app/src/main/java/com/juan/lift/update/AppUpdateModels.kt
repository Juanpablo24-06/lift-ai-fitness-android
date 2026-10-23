package com.juan.lift.update

data class AppUpdateRelease(
    val displayVersion: String,
    val versionCode: Long,
    val releaseNotes: String,
    val binaryType: String,
    val downloadUrl: String,
)

enum class AppUpdateStatus {
    Idle,
    Checking,
    UpToDate,
    UpdateAvailable,
    StartingDownload,
    Downloading,
    PreparingInstallation,
    InstallationCanceled,
    DownloadCanceled,
    Error,
}

enum class CleanInstallStage {
    None,
    ConfirmDownload,
    Downloading,
    Uninstall,
}

data class AppUpdateUiState(
    val installedVersion: String,
    val installedVersionCode: Int,
    val status: AppUpdateStatus = AppUpdateStatus.Idle,
    val release: AppUpdateRelease? = null,
    val downloadedBytes: Long? = null,
    val totalBytes: Long? = null,
    val errorMessage: String? = null,
    val showUpdateConfirmation: Boolean = false,
    val cleanInstallStage: CleanInstallStage = CleanInstallStage.None,
    val suggestCleanInstall: Boolean = false,
) {
    val downloadProgress: Float?
        get() = if (downloadedBytes != null && totalBytes != null && totalBytes > 0L) {
            (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f)
        } else {
            null
        }
}

enum class AppUpdateFailureKind {
    DownloadCanceled,
    DownloadFailed,
    InstallationFailed,
    Network,
    InvalidRelease,
    Other,
}

class AppUpdateFailure(
    val kind: AppUpdateFailureKind,
    cause: Throwable? = null,
) : Exception(cause)

data class AppUpdateProgress(
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
)

data class DownloadedApk(val contentUri: String)

interface AppUpdateRepository {
    fun checkForNewRelease(onResult: (Result<AppUpdateRelease?>) -> Unit)

    fun downloadRelease(
        release: AppUpdateRelease,
        onProgress: (AppUpdateProgress) -> Unit,
        onResult: (Result<DownloadedApk>) -> Unit,
    )
}

enum class InstallLaunchResult {
    Opened,
    PermissionRequired,
    Failed,
}

interface AppUpdateNavigator {
    fun canInstallPackages(): Boolean = true
    fun openInstaller(contentUri: String): InstallLaunchResult
    fun openUninstallScreen(): Boolean
}

interface AppUpdateActions {
    fun onProfileVisibilityChanged(isVisible: Boolean)
    fun onUpdateClicked()
    fun onCleanInstallClicked()
    fun onUpdateConfirmationDismissed()
    fun onUpdateConfirmationAccepted()
    fun onCleanDownloadConfirmed()
    fun onHostResumed()
    fun openUninstallScreen()
    fun retry()
}
