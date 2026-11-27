package com.seaty.groupphoto

enum class MediaKind { PHOTO, VIDEO }

data class MediaAccess(
    val allPhotos: Boolean,
    val allVideos: Boolean,
    val selectedMedia: Boolean = false,
) {
    val canReadPhotos: Boolean get() = allPhotos || selectedMedia
    val canReadVideos: Boolean get() = allVideos || selectedMedia
    val isGranted: Boolean get() = canReadPhotos || canReadVideos
    val isLimited: Boolean get() = isGranted && !(allPhotos && allVideos)
}

data class FolderId(val volume: String, val relativePath: String?)

data class MediaItem(
    val id: Long,
    val kind: MediaKind,
    val folder: FolderId,
    val name: String?,
    val mimeType: String?,
    val bytes: Long?,
    val width: Int?,
    val height: Int?,
    val capturedAtMillis: Long?,
    val modifiedAtMillis: Long?,
    val durationMillis: Long?,
) {
    val key: String get() = "${folder.volume}/${kind.name}/$id"
}

data class MediaTotals(
    val photos: Int,
    val videos: Int,
    val knownBytes: Long,
    val unknownSizes: Int,
) {
    val count: Int get() = photos + videos
}

data class MediaFolder(val id: FolderId, val items: List<MediaItem>, val totals: MediaTotals)

data class MediaCatalog(val totals: MediaTotals, val folders: List<MediaFolder>)

internal fun buildCatalog(items: List<MediaItem>): MediaCatalog {
    val folders = items.groupBy(MediaItem::folder).map { (id, folderItems) ->
        val sortedItems = folderItems.sortedWith(
            compareByDescending<MediaItem> { it.capturedAtMillis ?: it.modifiedAtMillis }
                .thenBy { it.name }
                .thenBy { it.key }
        )
        MediaFolder(id, sortedItems, folderItems.totals())
    }.sortedWith(
        compareByDescending<MediaFolder> { it.totals.count }
            .thenBy { it.id.relativePath }
            .thenBy { it.id.volume }
    )
    return MediaCatalog(items.totals(), folders)
}

private fun List<MediaItem>.totals(): MediaTotals {
    var photos = 0
    var knownBytes = 0L
    var unknownSizes = 0
    for (item in this) {
        if (item.kind == MediaKind.PHOTO) photos++
        if (item.bytes == null) {
            unknownSizes++
        } else {
            knownBytes += item.bytes
        }
    }
    return MediaTotals(photos, size - photos, knownBytes, unknownSizes)
}
