package com.juan.lift.update

import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class AppUpdateViewModel(
    private val repository: AppUpdateRepository,
    private val navigator: AppUpdateNavigator,
    installedVersion: String,
    installedVersionCode: Int,
) : ViewModel(), AppUpdateActions {
    private val mutableUiState = MutableStateFlow(
        AppUpdateUiState(
            installedVersion = installedVersion,
            installedVersionCode = installedVersionCode,
        ),
    )
    val uiState = mutableUiState.asStateFlow()

    private var automaticCheckDone = false
    private var operationInProgress = false
    private var activeFlow: Flow? = null
    private var pendingInstallUri: String? = null
    private var waitingForInstallPermission = false

    override fun onProfileVisibilityChanged(isVisible: Boolean) {
        if (!isVisible || automaticCheckDone) return
        automaticCheckDone = true
        checkForRelease(flow = null)
    }

    override fun onUpdateClicked() = beginFlow(Flow.Update)

    override fun onCleanInstallClicked() = beginFlow(Flow.CleanInstall)

    override fun onUpdateConfirmationDismissed() {
        mutableUiState.value = mutableUiState.value.copy(showUpdateConfirmation = false)
    }

    override fun onUpdateConfirmationAccepted() {
        if (!mutableUiState.value.showUpdateConfirmation || operationInProgress) return
        mutableUiState.value = mutableUiState.value.copy(showUpdateConfirmation = false)
        download(installAfterDownload = true)
    }

    override fun onCleanDownloadConfirmed() {
        if (mutableUiState.value.cleanInstallStage != CleanInstallStage.ConfirmDownload || operationInProgress) return
        download(installAfterDownload = false)
    }

    override fun onHostResumed() {
        if (!waitingForInstallPermission) return
        waitingForInstallPermission = false
        val uri = pendingInstallUri ?: return
        if (navigator.canInstallPackages()) {
            openInstaller(uri)
        } else {
            setState(AppUpdateStatus.Error, INSTALL_PERMISSION_MESSAGE)
        }
    }

    override fun openUninstallScreen() {
        if (operationInProgress || mutableUiState.value.cleanInstallStage != CleanInstallStage.Uninstall) return
        if (!navigator.openUninstallScreen()) fail("No se pudo abrir la pantalla de desinstalación")
    }

    override fun retry() {
        if (mutableUiState.value.errorMessage == INSTALL_PERMISSION_MESSAGE) {
            pendingInstallUri?.let(::openInstaller)
            return
        }
        when (activeFlow) {
            Flow.Update -> onUpdateClicked()
            Flow.CleanInstall -> onCleanInstallClicked()
            null -> checkForRelease(flow = null)
        }
    }

    private fun beginFlow(flow: Flow) {
        if (operationInProgress) return
        activeFlow = flow
        mutableUiState.value = mutableUiState.value.copy(
            errorMessage = null,
            suggestCleanInstall = false,
            showUpdateConfirmation = false,
            cleanInstallStage = CleanInstallStage.None,
        )
        checkForRelease(flow)
    }

    private fun checkForRelease(flow: Flow?) {
        if (!startOperation(AppUpdateStatus.Checking)) return
        repository.checkForNewRelease { result ->
            finishOperation()
            result.fold(
                onSuccess = { release ->
                    if (release == null) {
                        mutableUiState.value = mutableUiState.value.copy(
                            status = AppUpdateStatus.UpToDate,
                            release = null,
                            errorMessage = if (flow == Flow.CleanInstall) "No hay una versión nueva disponible." else null,
                            cleanInstallStage = CleanInstallStage.None,
                        )
                    } else {
                        mutableUiState.value = mutableUiState.value.copy(
                            status = AppUpdateStatus.UpdateAvailable,
                            release = release,
                            errorMessage = null,
                            showUpdateConfirmation = flow == Flow.Update,
                            cleanInstallStage = if (flow == Flow.CleanInstall) CleanInstallStage.ConfirmDownload else CleanInstallStage.None,
                        )
                    }
                },
                onFailure = { fail("No se pudo comprobar la actualización") },
            )
        }
    }

    private fun download(installAfterDownload: Boolean) {
        val release = mutableUiState.value.release ?: return
        if (!startOperation(AppUpdateStatus.StartingDownload)) return
        if (!installAfterDownload) {
            mutableUiState.value = mutableUiState.value.copy(cleanInstallStage = CleanInstallStage.Downloading)
        }
        repository.downloadRelease(
            release = release,
            onProgress = { progress ->
                mutableUiState.value = mutableUiState.value.copy(
                    status = AppUpdateStatus.Downloading,
                    downloadedBytes = progress.downloadedBytes.takeIf { it >= 0L },
                    totalBytes = progress.totalBytes.takeIf { it > 0L },
                )
            },
            onResult = { result ->
                finishOperation()
                result.fold(
                    onSuccess = { apk ->
                        if (installAfterDownload) {
                            pendingInstallUri = apk.contentUri
                            openInstaller(apk.contentUri)
                        } else {
                            mutableUiState.value = mutableUiState.value.copy(
                                status = AppUpdateStatus.UpdateAvailable,
                                cleanInstallStage = CleanInstallStage.Uninstall,
                                errorMessage = null,
                            )
                        }
                    },
                    onFailure = { error ->
                        val canceled = (error as? AppUpdateFailure)?.kind == AppUpdateFailureKind.DownloadCanceled
                        setState(
                            if (canceled) AppUpdateStatus.DownloadCanceled else AppUpdateStatus.Error,
                            if (canceled) null else "No se pudo descargar la actualización",
                        )
                    },
                )
            },
        )
    }

    private fun openInstaller(contentUri: String) {
        mutableUiState.value = mutableUiState.value.copy(status = AppUpdateStatus.PreparingInstallation)
        when (navigator.openInstaller(contentUri)) {
            InstallLaunchResult.Opened -> Unit
            InstallLaunchResult.PermissionRequired -> waitingForInstallPermission = true
            InstallLaunchResult.Failed -> {
                mutableUiState.value = mutableUiState.value.copy(
                    status = AppUpdateStatus.Error,
                    errorMessage = INSTALL_FAILURE_MESSAGE,
                    suggestCleanInstall = true,
                )
            }
        }
    }

    private fun startOperation(status: AppUpdateStatus): Boolean {
        if (operationInProgress) return false
        operationInProgress = true
        setState(status, null)
        return true
    }

    private fun finishOperation() {
        operationInProgress = false
    }

    private fun fail(message: String) {
        finishOperation()
        setState(AppUpdateStatus.Error, message)
    }

    private fun setState(status: AppUpdateStatus, errorMessage: String?) {
        mutableUiState.value = mutableUiState.value.copy(status = status, errorMessage = errorMessage)
    }

    private enum class Flow { Update, CleanInstall }

    companion object {
        const val INSTALL_FAILURE_MESSAGE =
            "No se pudo instalar la actualización encima de la versión actual. " +
                "Puede deberse a una firma diferente, un versionCode no válido o una instalación incompatible. " +
                "Usa Instalación limpia para continuar."
        const val INSTALL_PERMISSION_MESSAGE =
            "Android no concedió permiso para instalar esta actualización. Puedes reintentarlo cuando quieras."
    }
}

class AppUpdateViewModelFactory(
    private val repository: AppUpdateRepository,
    private val navigator: AppUpdateNavigator,
    private val installedVersion: String,
    private val installedVersionCode: Int,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(AppUpdateViewModel::class.java))
        return AppUpdateViewModel(repository, navigator, installedVersion, installedVersionCode) as T
    }
}
