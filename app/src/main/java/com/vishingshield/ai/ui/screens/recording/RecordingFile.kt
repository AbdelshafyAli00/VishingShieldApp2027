package com.vishingshield.ai.ui.screens.recording

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale

// Data class representing the selected recording file.
data class RecordingFile(
    val name: String = "",
    val sizeBytes: Long = 0L,
    val durationMs: Long = 0L
) {
    val format: String
        get() = name.substringAfterLast('.', "").uppercase(Locale.US)
}

// Reads recording metadata from the device.
// This function should be called on Dispatchers.IO.
fun readRecordingFile(
    context: Context,
    uri: Uri
): RecordingFile {
    var name = uri.lastPathSegment.orEmpty()
    var size = 0L

    runCatching {
        context.contentResolver
            .query(uri, null, null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(
                        OpenableColumns.DISPLAY_NAME
                    )

                    val sizeIndex = cursor.getColumnIndex(
                        OpenableColumns.SIZE
                    )

                    if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                        name = cursor.getString(nameIndex)
                    }

                    if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        size = cursor.getLong(sizeIndex)
                    }
                }
            }
    }

    val retriever = MediaMetadataRetriever()

    val duration = try {
        retriever.setDataSource(context, uri)

        retriever.extractMetadata(
            MediaMetadataRetriever.METADATA_KEY_DURATION
        )?.toLongOrNull() ?: 0L
    } catch (e: Exception) {
        0L
    } finally {
        runCatching {
            retriever.release()
        }
    }

    return RecordingFile(
        name = name,
        sizeBytes = size,
        durationMs = duration
    )
}

fun formatDuration(ms: Long): String {
    val total = ms / 1000
    val hours = total / 3600
    val minutes = (total % 3600) / 60
    val seconds = total % 60

    return if (hours > 0) {
        String.format(
            Locale.US,
            "%d:%02d:%02d",
            hours,
            minutes,
            seconds
        )
    } else {
        String.format(
            Locale.US,
            "%02d:%02d",
            minutes,
            seconds
        )
    }
}

fun formatSize(bytes: Long): String {
    return when {
        bytes >= 1024 * 1024 -> {
            String.format(
                Locale.US,
                "%.1f MB",
                bytes / (1024.0 * 1024.0)
            )
        }

        bytes >= 1024 -> "${bytes / 1024} KB"

        else -> "$bytes B"
    }
}