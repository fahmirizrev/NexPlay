package com.nexplay.app.ui.shell

import androidx.compose.ui.unit.dp

internal enum class NexPlayRootTab {
    HOME,
    FOLDERS,
    PLAYHUB,
}

internal enum class NexPlayNestedLayer {
    FOLDER_DETAIL,
    PLAYLIST_DETAIL,
    QUEUE,
    VIDEO_LIBRARY,
    AUDIO_LIBRARY,
}

internal enum class NexPlayOverlayLayer {
    SEARCH,
}

internal enum class NexPlayVerticalLayer {
    AUDIO_PLAYER,
    VIDEO_PLAYER,
}


internal const val NexPlayMotionDurationMillis = 200
internal const val NexPlayRootTabMotionDurationMillis = 230
internal const val NexPlayFolderDetailMotionDurationMillis = 230
internal const val NexPlayPlaylistDetailMotionDurationMillis = 320
internal const val NexPlaySearchMotionDurationMillis = 220
internal const val NexPlayBottomBarMotionDurationMillis = 190

internal val NexPlayBottomBarHeight = 72.dp
internal val NexPlayBottomBarSurfaceHeight = 56.dp
