package com.nexplay.app.ui.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexplay.app.BuildConfig
import com.nexplay.app.update.AppUpdater
import com.nexplay.app.update.UpdatePrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Background self-update host. With the kill switch on, checks
 * GitHub Releases once a day, downloads and verifies the APK,
 * then installs it in the background. Install is deferred while
 * playback is running because updating replaces the app
 * process. Debug builds never self-update: their package name
 * differs from the release package.
 */
@Composable
internal fun UpdateHost(
    isPlaying: Boolean,
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (BuildConfig.DEBUG) {
            return@LaunchedEffect
        }
        if (!UpdatePrefs.autoUpdate(context)) {
            return@LaunchedEffect
        }
        val now = System.currentTimeMillis()
        if (
            now - UpdatePrefs.lastCheckMillis(context) <
            AppUpdater.CHECK_INTERVAL_MILLIS
        ) {
            return@LaunchedEffect
        }
        UpdatePrefs.setLastCheckMillis(context, now)
        withContext(Dispatchers.IO) {
            runCatching {
                val update =
                    AppUpdater.checkForUpdate(
                        BuildConfig.VERSION_NAME,
                    ) ?: return@runCatching
                val (apk, sha256) =
                    AppUpdater.downloadAndVerify(
                        context,
                        update,
                    )
                UpdatePrefs.setPending(
                    context,
                    apk,
                    sha256,
                )
            }
        }
    }

    LaunchedEffect(isPlaying) {
        if (BuildConfig.DEBUG || isPlaying) {
            return@LaunchedEffect
        }
        if (!UpdatePrefs.autoUpdate(context)) {
            return@LaunchedEffect
        }
        val path =
            UpdatePrefs.pendingApkPath(context)
                ?: return@LaunchedEffect
        val expected =
            UpdatePrefs.pendingSha256(context)
                ?: return@LaunchedEffect
        if (
            !canInstallPackages(context)
        ) {
            return@LaunchedEffect
        }
        withContext(Dispatchers.IO) {
            runCatching {
                val apk = File(path)
                check(apk.exists()) {
                    "Pending update file is gone."
                }
                check(
                    AppUpdater.sha256Hex(apk) == expected,
                ) {
                    "Pending update failed verification."
                }
                AppUpdater.install(context, apk)
            }.onFailure {
                UpdatePrefs.clearPending(context)
            }
        }
    }
}

/** Update settings shown inside the About dialog. */
@Composable
internal fun UpdateSettingsSection() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var autoUpdate by remember {
        mutableStateOf(
            UpdatePrefs.autoUpdate(context),
        )
    }
    var canInstall by remember {
        mutableStateOf(
            canInstallPackages(context),
        )
    }
    var status by remember {
        mutableStateOf<String?>(null)
    }
    var checking by remember {
        mutableStateOf(false)
    }

    Column {
        Row(
            verticalAlignment =
                Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
            ) {
                Text(
                    text = "Automatic updates",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                )
                Text(
                    text =
                        "Check GitHub daily and install " +
                            "updates in the background. " +
                            "Turn this off and NexPlay " +
                            "never checks.",
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
            Switch(
                checked = autoUpdate,
                onCheckedChange = {
                    autoUpdate = it
                    UpdatePrefs.setAutoUpdate(
                        context,
                        it,
                    )
                },
            )
        }

        if (!canInstall) {
            Spacer(Modifier.height(12.dp))
            Text(
                text =
                    "Android needs your permission " +
                        "before NexPlay can install " +
                        "its own updates.",
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
                fontSize = 12.sp,
            )
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    openInstallPermissionSettings(
                        context,
                    )
                    canInstall =
                        canInstallPackages(context)
                },
            ) {
                Text("Allow updates")
            }
        }

        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !checking,
            onClick = {
                checking = true
                status = null
                scope.launch {
                    val result =
                        withContext(Dispatchers.IO) {
                            runCatching {
                                val update =
                                    AppUpdater
                                        .checkForUpdate(
                                            BuildConfig
                                                .VERSION_NAME,
                                        )
                                if (
                                    update == null ||
                                    BuildConfig.DEBUG
                                ) {
                                    update
                                } else {
                                    val (apk, sha256) =
                                        AppUpdater
                                            .downloadAndVerify(
                                                context,
                                                update,
                                            )
                                    UpdatePrefs.setPending(
                                        context,
                                        apk,
                                        sha256,
                                    )
                                    if (
                                        canInstallPackages(context)
                                    ) {
                                        AppUpdater.install(
                                            context,
                                            apk,
                                        )
                                    }
                                    update
                                }
                            }
                        }
                    checking = false
                    status =
                        result.fold(
                            onSuccess = {
                                when {
                                    it == null ->
                                        "You are up to date."
                                    BuildConfig.DEBUG ->
                                        "NexPlay " +
                                            "${it.versionName} " +
                                            "is available. " +
                                            "Debug builds " +
                                            "do not " +
                                            "self-update."
                                    else ->
                                        "NexPlay " +
                                            "${it.versionName} " +
                                            "is installing."
                                }
                            },
                            onFailure = {
                                "Check failed: " +
                                    "${it.message}"
                            },
                        )
                }
            },
        ) {
            Text(
                if (checking) {
                    "Checking…"
                } else {
                    "Check now"
                },
            )
        }

        status?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = it,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant,
                fontSize = 12.sp,
            )
        }
    }
}

private fun openInstallPermissionSettings(
    context: Context,
) {
    context.startActivity(
        Intent(
            Settings
                .ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse(
                "package:${context.packageName}",
            ),
        ),
    )
}

/**
 * Below Android 8 there is no per-app install permission;
 * installs follow the global unknown-sources setting and the
 * system confirmation sheet.
 */
private fun canInstallPackages(
    context: Context,
): Boolean {
    if (
        Build.VERSION.SDK_INT <
        Build.VERSION_CODES.O
    ) {
        return true
    }
    return context.packageManager
        .canRequestPackageInstalls()
}
