package com.nexplay.app.update

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.os.Build

/**
 * Receives PackageInstaller session results. When Android needs
 * user confirmation (older Android, or the silent self-update
 * conditions are not met), it hands back a confirmation intent
 * that must be started. Success and failure need no UI: the
 * pending update is cleared either way so a failed install is
 * retried from a fresh check, not from a stale file.
 */
internal class InstallStatusReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val status =
            intent.getIntExtra(
                PackageInstaller.EXTRA_STATUS,
                PackageInstaller.STATUS_FAILURE,
            )
        when (status) {
            PackageInstaller.STATUS_PENDING_USER_ACTION -> {
                val confirmIntent =
                    if (
                        Build.VERSION.SDK_INT >=
                        Build.VERSION_CODES.TIRAMISU
                    ) {
                        intent.getParcelableExtra(
                            Intent.EXTRA_INTENT,
                            Intent::class.java,
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        intent.getParcelableExtra(
                            Intent.EXTRA_INTENT,
                        )
                    }
                confirmIntent?.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK,
                )
                confirmIntent?.let {
                    context.startActivity(it)
                }
            }

            PackageInstaller.STATUS_SUCCESS ->
                UpdatePrefs.clearPending(context)

            else -> UpdatePrefs.clearPending(context)
        }
    }
}
