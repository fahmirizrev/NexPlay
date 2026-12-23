package com.nexplay.app.domain.model

data class FolderInfo(
    val name: String,
    val path: String?,
)

internal fun folderKey(
    folder: FolderInfo,
): String {
    return folder.path?.let { path ->
        "path:$path"
    } ?: "name:${folder.name}"
}
