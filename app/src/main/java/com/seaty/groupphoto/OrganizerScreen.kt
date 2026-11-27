package com.seaty.groupphoto

import android.text.format.DateFormat
import android.text.format.Formatter
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OrganizerScreen(
    access: MediaAccess,
    result: ScanResult,
    onRefresh: () -> Unit,
    onPermissionRequest: () -> Unit,
    onSettings: () -> Unit,
) {
    var folderId by remember(access) { mutableStateOf<FolderId?>(null) }
    var mediaKey by remember(access) { mutableStateOf<String?>(null) }
    val catalog = (result as? ScanResult.Ready)?.catalog
    val folder = remember(catalog, folderId) { catalog?.folders?.find { it.id == folderId } }
    val media = remember(folder, mediaKey) { folder?.items?.find { it.key == mediaKey } }
    LaunchedEffect(catalog, folderId, mediaKey) {
        if (catalog != null && folder == null) folderId = null
        if (catalog != null && media == null) mediaKey = null
    }
    val goBack = {
        if (mediaKey != null) mediaKey = null else folderId = null
    }
    BackHandler(enabled = folderId != null, onBack = goBack)

    Scaffold(topBar = {
        TopAppBar(
            title = {
                val title = when {
                    media != null -> stringResource(R.string.details_title)
                    folder != null -> folderName(folder.id)
                    else -> stringResource(R.string.app_name)
                }
                Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            },
            navigationIcon = {
                if (folderId != null) {
                    TextButton(onClick = goBack) { Text(stringResource(R.string.back)) }
                }
            },
            actions = {
                if (access.isGranted && result != ScanResult.Loading && folderId == null) {
                    TextButton(onClick = onRefresh) { Text(stringResource(R.string.refresh)) }
                }
            },
        )
    }) { insets ->
        Box(Modifier.fillMaxSize().padding(insets)) {
            when {
                !access.isGranted -> CenteredContent(Modifier.align(Alignment.Center)) {
                    Heading(stringResource(R.string.permission_title))
                    Text(stringResource(R.string.permission_explanation))
                    Button(onClick = onPermissionRequest) {
                        Text(stringResource(R.string.allow_access))
                    }
                    TextButton(onClick = onSettings) { Text(stringResource(R.string.settings)) }
                }
                result == ScanResult.Loading -> CenteredContent(Modifier.align(Alignment.Center)) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.scanning))
                }
                result == ScanResult.Failed -> CenteredContent(Modifier.align(Alignment.Center)) {
                    Heading(stringResource(R.string.scan_failed))
                    Text(stringResource(R.string.scan_failed_message))
                    Button(onClick = onRefresh) { Text(stringResource(R.string.retry)) }
                    TextButton(onClick = onSettings) { Text(stringResource(R.string.settings)) }
                }
                media != null -> MediaDetails(media)
                folder != null -> FolderContents(folder, onOpen = { mediaKey = it.key })
                catalog != null -> Dashboard(catalog, access, onPermissionRequest, onSettings) {
                    mediaKey = null
                    folderId = it.id
                }
            }
        }
    }
}

@Composable
private fun Dashboard(
    catalog: MediaCatalog,
    access: MediaAccess,
    onPermissionRequest: () -> Unit,
    onSettings: () -> Unit,
    onOpen: (MediaFolder) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (access.isLimited) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Heading(stringResource(R.string.limited_access))
                        Text(stringResource(R.string.limited_explanation))
                        FilledTonalButton(onClick = onPermissionRequest) {
                            Text(stringResource(R.string.change_access))
                        }
                        TextButton(onClick = onSettings) { Text(stringResource(R.string.settings)) }
                    }
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Heading(stringResource(R.string.library))
                    Text(
                        pluralStringResource(R.plurals.media_items, catalog.totals.count, catalog.totals.count),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(totalsText(catalog.totals))
                    Text(pluralStringResource(R.plurals.folder_count, catalog.folders.size, catalog.folders.size))
                }
            }
        }
        if (catalog.folders.isEmpty()) {
            item { Text(stringResource(R.string.empty_library), Modifier.padding(vertical = 8.dp)) }
        } else {
            item { Heading(stringResource(R.string.folders), Modifier.padding(top = 4.dp)) }
            items(catalog.folders) { folder ->
                Card(onClick = { onOpen(folder) }, modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(folderName(folder.id), style = MaterialTheme.typography.titleMedium)
                        Text(volumeName(folder.id), style = MaterialTheme.typography.bodySmall)
                        Text(totalsText(folder.totals), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderContents(folder: MediaFolder, onOpen: (MediaItem) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Heading(volumeName(folder.id))
                Text(totalsText(folder.totals))
            }
        }
        items(folder.items, key = MediaItem::key) { media ->
            Card(onClick = { onOpen(media) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(displayName(media), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(R.string.media_summary, kindName(media), formattedSize(media.bytes)),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaDetails(media: MediaItem) {
    val context = LocalContext.current
    val unknown = stringResource(R.string.unavailable)
    fun timestamp(millis: Long?): String {
        val date = millis?.let(::Date) ?: return unknown
        return DateFormat.getDateFormat(context).format(date) + " " +
            DateFormat.getTimeFormat(context).format(date)
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Heading(displayName(media))
        Detail(R.string.kind, kindName(media))
        Detail(R.string.mime_type, media.mimeType ?: unknown)
        Detail(R.string.size, formattedSize(media.bytes))
        Detail(R.string.folder, folderName(media.folder))
        Detail(R.string.volume, volumeName(media.folder))
        Detail(
            R.string.dimensions,
            if (media.width != null && media.height != null) {
                stringResource(R.string.pixel_dimensions, media.width, media.height)
            } else {
                unknown
            },
        )
        Detail(R.string.date_taken, timestamp(media.capturedAtMillis))
        Detail(R.string.date_modified, timestamp(media.modifiedAtMillis))
        if (media.kind == MediaKind.VIDEO) {
            val seconds = media.durationMillis?.div(1000)
            Detail(
                R.string.duration,
                if (seconds == null) unknown else stringResource(
                    R.string.video_duration, seconds / 3600, seconds / 60 % 60, seconds % 60
                ),
            )
        }
    }
}

@Composable
private fun Detail(label: Int, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge)
        Text(value)
        HorizontalDivider(Modifier.padding(top = 6.dp))
    }
}

@Composable
private fun CenteredContent(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) { content() }
}

@Composable
private fun Heading(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
}

@Composable
private fun folderName(folder: FolderId): String = when (folder.relativePath) {
    null -> stringResource(R.string.unavailable_folder)
    "" -> stringResource(R.string.storage_root)
    else -> folder.relativePath
}

@Composable
private fun volumeName(folder: FolderId): String =
    if (folder.volume == "external_primary") stringResource(R.string.primary_storage) else folder.volume

@Composable
private fun displayName(media: MediaItem): String = media.name ?: stringResource(R.string.unnamed)

@Composable
private fun kindName(media: MediaItem): String =
    stringResource(if (media.kind == MediaKind.PHOTO) R.string.photo else R.string.video)

@Composable
private fun formattedSize(bytes: Long?): String =
    if (bytes == null) stringResource(R.string.unavailable) else Formatter.formatFileSize(LocalContext.current, bytes)

@Composable
private fun totalsText(totals: MediaTotals): String {
    val photos = pluralStringResource(R.plurals.photo_count, totals.photos, totals.photos)
    val videos = pluralStringResource(R.plurals.video_count, totals.videos, totals.videos)
    val knownSize = formattedSize(totals.knownBytes)
    val size = if (totals.unknownSizes > 0) {
        pluralStringResource(R.plurals.partial_size, totals.unknownSizes, knownSize, totals.unknownSizes)
    } else {
        knownSize
    }
    return stringResource(R.string.totals_summary, photos, videos, size)
}
