package com.juan.lift.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.juan.lift.ui.components.LiftCard
import com.juan.lift.ui.components.LiftPrimaryButton
import com.juan.lift.ui.components.LiftSecondaryButton
import com.juan.lift.update.AppUpdateActions
import com.juan.lift.update.AppUpdateStatus
import com.juan.lift.update.AppUpdateUiState
import com.juan.lift.update.CleanInstallStage

@Composable
internal fun AppUpdateSection(
    state: AppUpdateUiState,
    actions: AppUpdateActions,
) {
    val operationInProgress = state.status in setOf(
        AppUpdateStatus.Checking,
        AppUpdateStatus.StartingDownload,
        AppUpdateStatus.Downloading,
        AppUpdateStatus.PreparingInstallation,
    )
    val primaryActionLabel = when {
        state.release != null -> "Actualizar Lift"
        state.status == AppUpdateStatus.Error -> "Volver a comprobar"
        else -> "Buscar actualización"
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LiftCard {
            Text(
                "Versión ${state.installedVersion} (${state.installedVersionCode})",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Distribución debug mediante GitHub Releases",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            state.release?.let { release ->
                Spacer(Modifier.height(12.dp))
                Text(
                    "Nueva versión ${release.displayVersion} (${release.versionCode}) disponible",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    "Formato ${release.binaryType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (release.releaseNotes.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        release.releaseNotes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
            UpdateStatus(state)

            state.errorMessage?.let { message ->
                Spacer(Modifier.height(8.dp))
                Text(
                    message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            CleanInstallContent(state = state, actions = actions)

            Spacer(Modifier.height(14.dp))
            if (!operationInProgress && state.cleanInstallStage == CleanInstallStage.None) {
                LiftPrimaryButton(
                    text = primaryActionLabel,
                    onClick = actions::onUpdateClicked,
                    icon = null,
                )
                LiftSecondaryButton(
                    text = "Instalación limpia",
                    onClick = actions::onCleanInstallClicked,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (state.showUpdateConfirmation) {
        AlertDialog(
            onDismissRequest = actions::onUpdateConfirmationDismissed,
            title = { Text("Actualizar Lift") },
            text = {
                Text("La nueva versión se instalará encima de la actual e intentará conservar tus datos.")
            },
            confirmButton = {
                TextButton(onClick = actions::onUpdateConfirmationAccepted) { Text("Continuar") }
            },
            dismissButton = {
                TextButton(onClick = actions::onUpdateConfirmationDismissed) { Text("Cancelar") }
            },
        )
    }

}

@Composable
private fun UpdateStatus(state: AppUpdateUiState) {
    val text = when (state.status) {
        AppUpdateStatus.Idle -> "Listo para comprobar actualizaciones"
        AppUpdateStatus.Checking -> "Buscando actualizaciones…"
        AppUpdateStatus.UpToDate -> "La aplicación está actualizada"
        AppUpdateStatus.UpdateAvailable -> "Nueva versión disponible"
        AppUpdateStatus.StartingDownload -> "Iniciando descarga…"
        AppUpdateStatus.Downloading -> "Descargando actualización…"
        AppUpdateStatus.PreparingInstallation -> "Preparando instalación…"
        AppUpdateStatus.InstallationCanceled -> "Instalación cancelada"
        AppUpdateStatus.DownloadCanceled -> "Descarga cancelada"
        AppUpdateStatus.Error -> "La operación no pudo completarse"
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (state.status in setOf(AppUpdateStatus.Checking, AppUpdateStatus.StartingDownload)) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        }
        Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (state.status == AppUpdateStatus.Downloading) {
        Spacer(Modifier.height(8.dp))
        val progress = state.downloadProgress
        if (progress != null) {
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
            Text(
                "${(progress * 100).toInt()} %",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun CleanInstallContent(state: AppUpdateUiState, actions: AppUpdateActions) {
    when (state.cleanInstallStage) {
        CleanInstallStage.None -> Unit
        CleanInstallStage.ConfirmDownload -> {
            Spacer(Modifier.height(16.dp))
            Text("La instalación limpia eliminará Lift y todos sus datos locales.", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(12.dp))
            Text("1. Descargar la nueva versión", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "Lift descargará el APK desde GitHub dentro de la aplicación y lo guardará en Descargas. No desinstales Lift hasta que termine.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            LiftSecondaryButton(
                text = "Descargar nueva versión",
                onClick = actions::onCleanDownloadConfirmed,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        CleanInstallStage.Downloading -> {
            Spacer(Modifier.height(12.dp))
            Text(
                "Descargando el APK en la carpeta Descargas. No desinstales Lift todavía.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        CleanInstallStage.Uninstall -> {
            Spacer(Modifier.height(16.dp))
            Text("2. Desinstalar la versión actual", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text(
                "El APK ya está en Descargas. Android eliminará Lift y sus datos; después abre el APK desde la notificación de descarga o tu administrador de archivos.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = actions::openUninstallScreen,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
            ) {
                Text("Desinstalar Lift")
            }
        }
    }
}
