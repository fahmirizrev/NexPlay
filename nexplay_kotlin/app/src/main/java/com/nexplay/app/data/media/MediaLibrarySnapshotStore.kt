package com.nexplay.app.data.media

import android.content.Context
import com.nexplay.app.domain.model.AudioItem
import com.nexplay.app.domain.model.FolderInfo
import com.nexplay.app.domain.model.MediaItem
import com.nexplay.app.domain.model.VideoItem
import java.io.File
import org.json.JSONArray
import org.json.JSONObject

internal class MediaLibrarySnapshotStore(
    context: Context,
) {
    private val file =
        File(
            context.filesDir,
            "media-library-snapshot.json",
        )

    fun load(): List<MediaItem> {
        if (!file.isFile) {
            return emptyList()
        }

        return try {
            val array =
                JSONArray(
                    file.readText(
                        Charsets.UTF_8,
                    ),
                )

            buildList {
                for (index in 0 until array.length()) {
                    array
                        .optJSONObject(index)
                        ?.let(::decode)
                        ?.let(::add)
                }
            }
        } catch (error: RuntimeException) {
            emptyList()
        } catch (error: java.io.IOException) {
            emptyList()
        }
    }

    fun save(items: List<MediaItem>) {
        try {
            val array = JSONArray()

            items.forEach { item ->
                array.put(encode(item))
            }

            val temporary =
                File(
                    file.parentFile,
                    "${file.name}.tmp",
                )

            temporary.writeText(
                array.toString(),
                Charsets.UTF_8,
            )

            if (!temporary.renameTo(file)) {
                temporary.copyTo(
                    file,
                    overwrite = true,
                )
                temporary.delete()
            }
        } catch (error: RuntimeException) {
            // Snapshot is best-effort.
        } catch (error: java.io.IOException) {
            // Snapshot is best-effort.
        }
    }

    private fun encode(item: MediaItem): JSONObject {
        val json =
            JSONObject()
                .put("id", item.id)
                .put("uri", item.uri)
                .put("displayName", item.displayName)
                .put("title", item.title)
                .put(
                    "durationMs",
                    item.durationMs ?: JSONObject.NULL,
                )
                .put(
                    "mimeType",
                    item.mimeType ?: JSONObject.NULL,
                )
                .put(
                    "folderName",
                    item.folder?.name ?: JSONObject.NULL,
                )
                .put(
                    "folderPath",
                    item.folder?.path ?: JSONObject.NULL,
                )
                .put(
                    "sizeBytes",
                    item.sizeBytes ?: JSONObject.NULL,
                )
                .put(
                    "dateAdded",
                    item.dateAddedEpochSeconds
                        ?: JSONObject.NULL,
                )
                .put(
                    "dateModified",
                    item.dateModifiedEpochSeconds
                        ?: JSONObject.NULL,
                )

        when (item) {
            is AudioItem ->
                json
                    .put("type", "audio")
                    .put(
                        "artist",
                        item.artist ?: JSONObject.NULL,
                    )
                    .put(
                        "album",
                        item.album ?: JSONObject.NULL,
                    )
                    .put(
                        "albumId",
                        item.albumId ?: JSONObject.NULL,
                    )
                    .put(
                        "track",
                        item.track ?: JSONObject.NULL,
                    )

            is VideoItem ->
                json
                    .put("type", "video")
                    .put(
                        "width",
                        item.width ?: JSONObject.NULL,
                    )
                    .put(
                        "height",
                        item.height ?: JSONObject.NULL,
                    )
        }

        return json
    }

    private fun decode(json: JSONObject): MediaItem? {
        val folderName =
            json.optStringOrNull("folderName")

        val folder =
            folderName?.let { name ->
                FolderInfo(
                    name = name,
                    path =
                        json.optStringOrNull(
                            "folderPath",
                        ),
                )
            }

        val id = json.optString("id")
        val uri = json.optString("uri")

        if (id.isBlank() || uri.isBlank()) {
            return null
        }

        return when (json.optString("type")) {
            "audio" ->
                AudioItem(
                    id = id,
                    uri = uri,
                    displayName =
                        json.optString("displayName"),
                    title = json.optString("title"),
                    durationMs =
                        json.optLongOrNull("durationMs"),
                    mimeType =
                        json.optStringOrNull("mimeType"),
                    folder = folder,
                    sizeBytes =
                        json.optLongOrNull("sizeBytes"),
                    dateAddedEpochSeconds =
                        json.optLongOrNull("dateAdded"),
                    dateModifiedEpochSeconds =
                        json.optLongOrNull(
                            "dateModified",
                        ),
                    artist =
                        json.optStringOrNull("artist"),
                    album =
                        json.optStringOrNull("album"),
                    albumId =
                        json.optStringOrNull("albumId"),
                    track =
                        json.optIntOrNull("track"),
                )

            "video" ->
                VideoItem(
                    id = id,
                    uri = uri,
                    displayName =
                        json.optString("displayName"),
                    title = json.optString("title"),
                    durationMs =
                        json.optLongOrNull("durationMs"),
                    mimeType =
                        json.optStringOrNull("mimeType"),
                    folder = folder,
                    sizeBytes =
                        json.optLongOrNull("sizeBytes"),
                    dateAddedEpochSeconds =
                        json.optLongOrNull("dateAdded"),
                    dateModifiedEpochSeconds =
                        json.optLongOrNull(
                            "dateModified",
                        ),
                    width =
                        json.optIntOrNull("width"),
                    height =
                        json.optIntOrNull("height"),
                )

            else -> null
        }
    }

    private fun JSONObject.optStringOrNull(
        name: String,
    ): String? {
        return if (isNull(name)) {
            null
        } else {
            optString(name).takeIf { it.isNotEmpty() }
        }
    }

    private fun JSONObject.optLongOrNull(
        name: String,
    ): Long? {
        return if (isNull(name)) {
            null
        } else {
            optLong(name)
        }
    }

    private fun JSONObject.optIntOrNull(
        name: String,
    ): Int? {
        return if (isNull(name)) {
            null
        } else {
            optInt(name)
        }
    }
}
