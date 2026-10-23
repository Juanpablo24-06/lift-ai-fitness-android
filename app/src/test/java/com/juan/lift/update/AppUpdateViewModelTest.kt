package com.juan.lift.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateViewModelTest {
    @Test
    fun `perfil comprueba una sola vez sin autenticacion`() {
        val fixture = fixture(release = null)

        fixture.viewModel.onProfileVisibilityChanged(true)
        fixture.viewModel.onProfileVisibilityChanged(true)

        assertEquals(1, fixture.repository.checkCalls)
        assertEquals(AppUpdateStatus.UpToDate, fixture.state.status)
    }

    @Test
    fun `comprobacion conserva los datos de la release`() {
        val fixture = fixture(release)

        fixture.viewModel.onProfileVisibilityChanged(true)

        assertEquals(AppUpdateStatus.UpdateAvailable, fixture.state.status)
        assertEquals("1.1", fixture.state.release?.displayVersion)
        assertEquals(3L, fixture.state.release?.versionCode)
        assertEquals("Cambios", fixture.state.release?.releaseNotes)
        assertEquals("APK debug", fixture.state.release?.binaryType)
        assertFalse(fixture.state.showUpdateConfirmation)
    }

    @Test
    fun `actualizar comprueba pide confirmacion descarga y abre instalador`() {
        val fixture = fixture(release)

        fixture.viewModel.onUpdateClicked()
        assertTrue(fixture.state.showUpdateConfirmation)
        fixture.viewModel.onUpdateConfirmationAccepted()

        assertEquals(1, fixture.repository.downloadCalls)
        assertEquals(1, fixture.navigator.installerCalls)
        assertEquals(AppUpdateStatus.PreparingInstallation, fixture.state.status)
    }

    @Test
    fun `progreso usa bytes reales`() {
        val fixture = fixture(release)
        fixture.repository.progress = AppUpdateProgress(50, 100)

        fixture.viewModel.onUpdateClicked()
        fixture.viewModel.onUpdateConfirmationAccepted()

        assertEquals(0.5f, fixture.state.downloadProgress)
    }

    @Test
    fun `instalacion limpia descarga dentro de la app antes de habilitar desinstalacion`() {
        val fixture = fixture(release)

        fixture.viewModel.onCleanInstallClicked()
        assertEquals(CleanInstallStage.ConfirmDownload, fixture.state.cleanInstallStage)
        fixture.viewModel.onCleanDownloadConfirmed()

        assertEquals(1, fixture.repository.downloadCalls)
        assertEquals(0, fixture.navigator.installerCalls)
        assertEquals(CleanInstallStage.Uninstall, fixture.state.cleanInstallStage)
    }

    @Test
    fun `sin actualizacion informa resultado y no descarga`() {
        val fixture = fixture(null)

        fixture.viewModel.onCleanInstallClicked()

        assertEquals(AppUpdateStatus.UpToDate, fixture.state.status)
        assertEquals("No hay una versión nueva disponible.", fixture.state.errorMessage)
        assertEquals(0, fixture.repository.downloadCalls)
    }

    @Test
    fun `error de red se presenta sin detalles tecnicos`() {
        val fixture = fixture(null)
        fixture.repository.checkResult = Result.failure(AppUpdateFailure(AppUpdateFailureKind.Network))

        fixture.viewModel.onUpdateClicked()

        assertEquals(AppUpdateStatus.Error, fixture.state.status)
        assertEquals("No se pudo comprobar la actualización", fixture.state.errorMessage)
    }

    @Test
    fun `permiso de instalaciones reintenta al volver a la app`() {
        val fixture = fixture(release)
        fixture.navigator.installResult = InstallLaunchResult.PermissionRequired
        fixture.viewModel.onUpdateClicked()
        fixture.viewModel.onUpdateConfirmationAccepted()

        fixture.navigator.canInstall = true
        fixture.navigator.installResult = InstallLaunchResult.Opened
        fixture.viewModel.onHostResumed()

        assertEquals(2, fixture.navigator.installerCalls)
    }

    @Test
    fun `permiso rechazado no reabre ajustes en bucle`() {
        val fixture = fixture(release)
        fixture.navigator.canInstall = false
        fixture.navigator.installResult = InstallLaunchResult.PermissionRequired
        fixture.viewModel.onUpdateClicked()
        fixture.viewModel.onUpdateConfirmationAccepted()

        fixture.viewModel.onHostResumed()

        assertEquals(1, fixture.navigator.installerCalls)
        assertEquals(AppUpdateStatus.Error, fixture.state.status)
        assertEquals(AppUpdateViewModel.INSTALL_PERMISSION_MESSAGE, fixture.state.errorMessage)
    }

    @Test
    fun `error al abrir instalador ofrece instalacion limpia`() {
        val fixture = fixture(release)
        fixture.navigator.installResult = InstallLaunchResult.Failed

        fixture.viewModel.onUpdateClicked()
        fixture.viewModel.onUpdateConfirmationAccepted()

        assertEquals(AppUpdateStatus.Error, fixture.state.status)
        assertTrue(fixture.state.suggestCleanInstall)
        assertEquals(AppUpdateViewModel.INSTALL_FAILURE_MESSAGE, fixture.state.errorMessage)
    }

    @Test
    fun `error al abrir desinstalacion se mantiene dentro de Lift`() {
        val fixture = fixture(release)
        fixture.navigator.uninstallResult = false
        fixture.viewModel.onCleanInstallClicked()
        fixture.viewModel.onCleanDownloadConfirmed()

        fixture.viewModel.openUninstallScreen()

        assertEquals(AppUpdateStatus.Error, fixture.state.status)
        assertEquals("No se pudo abrir la pantalla de desinstalación", fixture.state.errorMessage)
    }

    @Test
    fun `doble pulsacion no inicia dos comprobaciones simultaneas`() {
        val fixture = fixture(release)
        fixture.repository.deferCheck = true

        fixture.viewModel.onUpdateClicked()
        fixture.viewModel.onUpdateClicked()

        assertEquals(1, fixture.repository.checkCalls)
        assertEquals(AppUpdateStatus.Checking, fixture.state.status)
    }

    @Test
    fun `dos confirmaciones no inician dos descargas simultaneas`() {
        val fixture = fixture(release)
        fixture.repository.deferDownload = true
        fixture.viewModel.onUpdateClicked()

        fixture.viewModel.onUpdateConfirmationAccepted()
        fixture.viewModel.onUpdateConfirmationAccepted()

        assertEquals(1, fixture.repository.downloadCalls)
    }

    private fun fixture(release: AppUpdateRelease?): Fixture {
        val repository = FakeRepository(release)
        val navigator = FakeNavigator()
        return Fixture(
            AppUpdateViewModel(repository, navigator, installedVersion = "1.0", installedVersionCode = 2),
            repository,
            navigator,
        )
    }

    private data class Fixture(
        val viewModel: AppUpdateViewModel,
        val repository: FakeRepository,
        val navigator: FakeNavigator,
    ) {
        val state: AppUpdateUiState get() = viewModel.uiState.value
    }

    private class FakeRepository(private val release: AppUpdateRelease?) : AppUpdateRepository {
        var checkCalls = 0
        var downloadCalls = 0
        var checkResult: Result<AppUpdateRelease?>? = null
        var progress = AppUpdateProgress(25, 100)
        var deferCheck = false
        var deferDownload = false

        override fun checkForNewRelease(onResult: (Result<AppUpdateRelease?>) -> Unit) {
            checkCalls += 1
            if (!deferCheck) onResult(checkResult ?: Result.success(release))
        }

        override fun downloadRelease(
            release: AppUpdateRelease,
            onProgress: (AppUpdateProgress) -> Unit,
            onResult: (Result<DownloadedApk>) -> Unit,
        ) {
            downloadCalls += 1
            onProgress(progress)
            if (!deferDownload) onResult(Result.success(DownloadedApk("content://downloads/apk")))
        }
    }

    private class FakeNavigator : AppUpdateNavigator {
        var installerCalls = 0
        var uninstallCalls = 0
        var installResult = InstallLaunchResult.Opened
        var uninstallResult = true
        var canInstall = true

        override fun canInstallPackages(): Boolean = canInstall

        override fun openInstaller(contentUri: String): InstallLaunchResult {
            installerCalls += 1
            return installResult
        }

        override fun openUninstallScreen(): Boolean {
            uninstallCalls += 1
            return uninstallResult
        }
    }

    private companion object {
        val release = AppUpdateRelease(
            displayVersion = "1.1",
            versionCode = 3,
            releaseNotes = "Cambios",
            binaryType = "APK debug",
            downloadUrl = "https://github.com/example/app.apk",
        )
    }
}
