package com.seaty.groupphoto

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaAccessTest {
    @Test
    fun deniedAccessQueriesNeitherCollection() {
        val access = MediaAccess(allPhotos = false, allVideos = false)

        assertFalse(access.isGranted)
        assertFalse(access.canReadPhotos)
        assertFalse(access.canReadVideos)
    }

    @Test
    fun photoOnlyAccessSkipsVideos() {
        val access = MediaAccess(allPhotos = true, allVideos = false)

        assertTrue(access.isLimited)
        assertTrue(access.canReadPhotos)
        assertFalse(access.canReadVideos)
    }

    @Test
    fun selectedAccessLetsMediaStoreFilterBothCollections() {
        val access = MediaAccess(allPhotos = false, allVideos = false, selectedMedia = true)

        assertTrue(access.isLimited)
        assertTrue(access.canReadPhotos)
        assertTrue(access.canReadVideos)
    }

    @Test
    fun fullAccessCoversBothCollections() {
        val access = MediaAccess(allPhotos = true, allVideos = true)

        assertTrue(access.isGranted)
        assertTrue(access.canReadPhotos)
        assertTrue(access.canReadVideos)
        assertFalse(access.isLimited)
    }
}
