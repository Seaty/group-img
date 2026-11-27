package com.seaty.groupphoto

import android.content.ContentResolver
import android.database.Cursor
import android.provider.MediaStore
import android.provider.MediaStore.MediaColumns
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

internal class MediaStoreScanner(private val resolver: ContentResolver) {
    suspend fun scan(access: MediaAccess): MediaCatalog = withContext(Dispatchers.IO) {
        val items = buildList {
            if (access.canReadPhotos) addAll(read(MediaKind.PHOTO))
            if (access.canReadVideos) addAll(read(MediaKind.VIDEO))
        }
        buildCatalog(items)
    }

    private suspend fun read(kind: MediaKind): List<MediaItem> {
        val volume = MediaStore.VOLUME_EXTERNAL
        val uri = when (kind) {
            MediaKind.PHOTO -> MediaStore.Images.Media.getContentUri(volume)
            MediaKind.VIDEO -> MediaStore.Video.Media.getContentUri(volume)
        }
        val columns = arrayOf(
            MediaColumns._ID,
            MediaColumns.VOLUME_NAME,
            MediaColumns.RELATIVE_PATH,
            MediaColumns.DISPLAY_NAME,
            MediaColumns.MIME_TYPE,
            MediaColumns.SIZE,
            MediaColumns.WIDTH,
            MediaColumns.HEIGHT,
            MediaColumns.DATE_TAKEN,
            MediaColumns.DATE_MODIFIED,
        )
        val projection = if (kind == MediaKind.VIDEO) columns + MediaColumns.DURATION else columns
        val context = coroutineContext
        context.ensureActive()
        // MediaStore's default query excludes pending and trashed items.
        return checkNotNull(resolver.query(uri, projection, null, null, null)).use { cursor ->
            val id = cursor.getColumnIndexOrThrow(MediaColumns._ID)
            val volumeName = cursor.getColumnIndexOrThrow(MediaColumns.VOLUME_NAME)
            val relativePath = cursor.getColumnIndexOrThrow(MediaColumns.RELATIVE_PATH)
            val name = cursor.getColumnIndexOrThrow(MediaColumns.DISPLAY_NAME)
            val mimeType = cursor.getColumnIndexOrThrow(MediaColumns.MIME_TYPE)
            val size = cursor.getColumnIndexOrThrow(MediaColumns.SIZE)
            val width = cursor.getColumnIndexOrThrow(MediaColumns.WIDTH)
            val height = cursor.getColumnIndexOrThrow(MediaColumns.HEIGHT)
            val dateTaken = cursor.getColumnIndexOrThrow(MediaColumns.DATE_TAKEN)
            val dateModified = cursor.getColumnIndexOrThrow(MediaColumns.DATE_MODIFIED)
            val duration = if (kind == MediaKind.VIDEO) {
                cursor.getColumnIndexOrThrow(MediaColumns.DURATION)
            } else {
                null
            }
            buildList {
                while (cursor.moveToNext()) {
                    context.ensureActive()
                    add(
                        MediaItem(
                            id = cursor.getLong(id),
                            kind = kind,
                            folder = FolderId(
                                volume = cursor.getString(volumeName) ?: volume,
                                relativePath = cursor.getString(relativePath)?.trimEnd('/'),
                            ),
                            name = cursor.getString(name),
                            mimeType = cursor.getString(mimeType),
                            bytes = cursor.nonNegativeLong(size),
                            width = cursor.positiveInt(width),
                            height = cursor.positiveInt(height),
                            capturedAtMillis = cursor.nonNegativeLong(dateTaken)?.takeIf { it > 0 },
                            modifiedAtMillis = cursor.nonNegativeLong(dateModified)
                                ?.takeIf { it in 1..Long.MAX_VALUE / 1000 }?.times(1000),
                            durationMillis = duration?.let { cursor.nonNegativeLong(it) },
                        )
                    )
                }
            }
        }
    }

    private fun Cursor.nonNegativeLong(index: Int): Long? =
        if (isNull(index)) null else getLong(index).takeIf { it >= 0 }

    private fun Cursor.positiveInt(index: Int): Int? = getInt(index).takeIf { it > 0 }
}
