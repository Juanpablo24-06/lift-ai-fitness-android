package com.juan.lift.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import com.juan.lift.BuildConfig

class AndroidAppUpdateNavigator(
    context: Context,
) : AppUpdateNavigator {
    private val applicationContext = context.applicationContext

    override fun canInstallPackages(): Boolean =
        applicationContext.packageManager.canRequestPackageInstalls()

    override fun openInstaller(contentUri: String): InstallLaunchResult {
        if (!canInstallPackages()) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${BuildConfig.APPLICATION_ID}"),
            )
            return if (open(settingsIntent)) InstallLaunchResult.PermissionRequired else InstallLaunchResult.Failed
        }

        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(Uri.parse(contentUri), APK_MIME_TYPE)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return if (open(installIntent)) InstallLaunchResult.Opened else InstallLaunchResult.Failed
    }

    override fun openUninstallScreen(): Boolean = open(
        Intent(Intent.ACTION_DELETE, Uri.parse("package:${BuildConfig.APPLICATION_ID}")),
    )

    private fun open(intent: Intent): Boolean {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (intent.resolveActivity(applicationContext.packageManager) == null) return false
        return runCatching {
            applicationContext.startActivity(intent)
            true
        }.getOrElse { error ->
            Log.w(TAG, "No se pudo abrir una acción del sistema (${error::class.java.simpleName})")
            false
        }
    }

    private companion object {
        const val TAG = "LiftAppUpdate"
        const val APK_MIME_TYPE = "application/vnd.android.package-archive"
    }
}
