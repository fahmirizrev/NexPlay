package com.nexplay.app.ui.videoplayer

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@Composable
internal fun VideoPlayerSystemBarsEffect(
    activity: Activity?,
    isFullscreen: Boolean,
    areControlsVisible: Boolean,
    isControlsLocked: Boolean,
) {
    DisposableEffect(
        activity,
        isFullscreen,
    ) {
        val window =
            activity?.window

        val insetsController =
            window?.let { activityWindow ->
                WindowCompat.getInsetsController(
                    activityWindow,
                    activityWindow.decorView,
                )
            }

        val previousLightStatusBars =
            insetsController
                ?.isAppearanceLightStatusBars

        val previousLightNavigationBars =
            insetsController
                ?.isAppearanceLightNavigationBars

        val previousStatusBarColor =
            window?.statusBarColor

        val previousNavigationBarColor =
            window?.navigationBarColor

        window?.statusBarColor =
            AndroidColor.BLACK

        window?.navigationBarColor =
            AndroidColor.BLACK

        insetsController
            ?.isAppearanceLightStatusBars =
            false

        insetsController
            ?.isAppearanceLightNavigationBars =
            false

        if (
            activity != null &&
            isFullscreen
        ) {
            activity.requestedOrientation =
                ActivityInfo
                    .SCREEN_ORIENTATION_SENSOR_LANDSCAPE

            insetsController
                ?.systemBarsBehavior =
                WindowInsetsControllerCompat
                    .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            insetsController?.hide(
                WindowInsetsCompat
                    .Type
                    .systemBars(),
            )
        } else {
            insetsController?.show(
                WindowInsetsCompat
                    .Type
                    .systemBars(),
            )

            activity?.requestedOrientation =
                ActivityInfo
                    .SCREEN_ORIENTATION_UNSPECIFIED
        }

        onDispose {
            insetsController?.show(
                WindowInsetsCompat
                    .Type
                    .systemBars(),
            )

            previousStatusBarColor
                ?.let { color ->
                    window.statusBarColor =
                        color
                }

            previousNavigationBarColor
                ?.let { color ->
                    window.navigationBarColor =
                        color
                }

            previousLightStatusBars
                ?.let { wasLight ->
                    insetsController
                        ?.isAppearanceLightStatusBars =
                        wasLight
                }

            previousLightNavigationBars
                ?.let { wasLight ->
                    insetsController
                        ?.isAppearanceLightNavigationBars =
                        wasLight
                }

            activity?.requestedOrientation =
                ActivityInfo
                    .SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(
        activity,
        isFullscreen,
        areControlsVisible,
        isControlsLocked,
    ) {
        val window =
            activity?.window
                ?: return@LaunchedEffect

        val insetsController =
            WindowCompat.getInsetsController(
                window,
                window.decorView,
            )

        when {
            isFullscreen -> {
                return@LaunchedEffect
            }

            isControlsLocked -> {
                insetsController
                    .systemBarsBehavior =
                    WindowInsetsControllerCompat
                        .BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

                insetsController.hide(
                    WindowInsetsCompat
                        .Type
                        .systemBars(),
                )
            }

            else -> {
                insetsController.show(
                    WindowInsetsCompat
                        .Type
                        .navigationBars(),
                )

                if (areControlsVisible) {
                    insetsController.show(
                        WindowInsetsCompat
                            .Type
                            .statusBars(),
                    )
                } else {
                    insetsController.hide(
                        WindowInsetsCompat
                            .Type
                            .statusBars(),
                    )
                }
            }
        }
    }
}
