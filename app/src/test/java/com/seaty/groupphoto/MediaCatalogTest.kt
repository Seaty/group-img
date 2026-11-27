package com.seaty.groupphoto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MediaCatalogTest {
    private val camera = FolderId("external_primary", "DCIM/Camera")

    @Test
    fun emptyLibraryHasZeroTotalsAndNoFolders() {
        val catalog = buildCatalog(emptyList())

        assertEquals(MediaTotals(0, 0, 0L, 0), catalog.totals)
        assertEquals(emptyList<MediaFolder>(), catalog.folders)
    }

    @Test
    fun totalsUseLongSizesAndCountUnavailableSizesSeparately() {
        val catalog = buildCatalog(listOf(
            item(1, bytes = 4_000_000_000L),
            item(2, kind = MediaKind.VIDEO, bytes = 3_000_000_000L),
            item(3, bytes = null),
            item(4, folder = FolderId("external_primary", "Pictures"), bytes = 0),
        ))

        assertEquals(MediaTotals(3, 1, 7_000_000_000L, 1), catalog.totals)
        assertEquals(MediaTotals(2, 1, 7_000_000_000L, 1), catalog.folders.first().totals)
        assertEquals(MediaTotals(1, 0, 0L, 0), catalog.folders.last().totals)
    }

    @Test
    fun samePathOnDifferentVolumesAndUnknownPathsStaySeparate() {
        val removableCamera = camera.copy(volume = "1234-5678")
        val unavailable = camera.copy(relativePath = null)
        val root = camera.copy(relativePath = "")
        val catalog = buildCatalog(listOf(
            item(1), item(1, folder = removableCamera), item(2, folder = unavailable), item(3, folder = root),
        ))

        assertEquals(setOf(camera, removableCamera, unavailable, root), catalog.folders.map { it.id }.toSet())
        assertNotEquals(item(1).key, item(1, folder = removableCamera).key)
        assertNotEquals(item(1).key, item(1, kind = MediaKind.VIDEO).key)
    }

    @Test
    fun folderItemsUseCaptureDateThenModificationDateAndKeepUndatedItems() {
        val catalog = buildCatalog(listOf(
            item(1, captured = 100L, modified = 700L),
            item(2, modified = 200L),
            item(3),
        ))

        assertEquals(listOf(2L, 1L, 3L), catalog.folders.single().items.map { it.id })
    }

    private fun item(
        id: Long,
        kind: MediaKind = MediaKind.PHOTO,
        folder: FolderId = camera,
        bytes: Long? = 100,
        captured: Long? = null,
        modified: Long? = null,
    ) = MediaItem(
        id = id,
        kind = kind,
        folder = folder,
        name = "file-$id",
        mimeType = null,
        bytes = bytes,
        width = null,
        height = null,
        capturedAtMillis = captured,
        modifiedAtMillis = modified,
        durationMillis = null,
    )
}
