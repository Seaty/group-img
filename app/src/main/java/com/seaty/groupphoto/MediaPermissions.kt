package com.seaty.groupphoto

import android.Manifest.permission
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build

internal fun requestedMediaPermissions(): Array<String> = when {
    Build.VERSION.SDK_INT >= 34 -> arrayOf(
        permission.READ_MEDIA_IMAGES,
        permission.READ_MEDIA_VIDEO,
        permission.READ_MEDIA_VISUAL_USER_SELECTED,
    )
    Build.VERSION.SDK_INT >= 33 -> arrayOf(
        permission.READ_MEDIA_IMAGES,
        permission.READ_MEDIA_VIDEO,
    )
    else -> arrayOf(permission.READ_EXTERNAL_STORAGE)
}

internal fun Context.currentMediaAccess(): MediaAccess {
    fun granted(name: String) = checkSelfPermission(name) == PackageManager.PERMISSION_GRANTED
    if (Build.VERSION.SDK_INT < 33) {
        val storageGranted = granted(permission.READ_EXTERNAL_STORAGE)
        return MediaAccess(allPhotos = storageGranted, allVideos = storageGranted)
    }
    return MediaAccess(
        allPhotos = granted(permission.READ_MEDIA_IMAGES),
        allVideos = granted(permission.READ_MEDIA_VIDEO),
        selectedMedia = Build.VERSION.SDK_INT >= 34 && granted(permission.READ_MEDIA_VISUAL_USER_SELECTED),
    )
}
