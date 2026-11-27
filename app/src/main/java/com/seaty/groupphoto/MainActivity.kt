package com.seaty.groupphoto

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CancellationException

class MainActivity : ComponentActivity() {
    private var scanRevision by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val scanner = MediaStoreScanner(contentResolver)

        setContent {
            val revision = scanRevision
            val access = remember(revision) { currentMediaAccess() }
            var result by remember(revision) { mutableStateOf<ScanResult>(ScanResult.Loading) }
            val permissionRequest = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { scanRevision++ }

            LaunchedEffect(revision) {
                if (access.isGranted) {
                    result = try {
                        ScanResult.Ready(scanner.scan(access))
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (_: Exception) {
                        ScanResult.Failed
                    }
                }
            }

            MaterialTheme(colorScheme = if (isSystemInDarkTheme()) darkColors else lightColors) {
                OrganizerScreen(
                    access = access,
                    result = result,
                    onRefresh = { scanRevision++ },
                    onPermissionRequest = { permissionRequest.launch(requestedMediaPermissions()) },
                    onSettings = {
                        startActivity(
                            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                .setData(Uri.fromParts("package", packageName, null))
                        )
                    },
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Android can change selected media or permission scope while this app is away.
        scanRevision++
    }
}

internal sealed interface ScanResult {
    data object Loading : ScanResult
    data object Failed : ScanResult
    data class Ready(val catalog: MediaCatalog) : ScanResult
}

private val lightColors = lightColorScheme(
    primary = Color(0xFF176A52),
    primaryContainer = Color(0xFFC5EFDF),
    onPrimaryContainer = Color(0xFF063C2D),
    secondary = Color(0xFF42635A),
    surface = Color(0xFFF7FAF7),
    onSurface = Color(0xFF18211D),
    surfaceContainer = Color(0xFFE8F1EC),
)

private val darkColors = darkColorScheme(
    primary = Color(0xFF8ED6BD),
    primaryContainer = Color(0xFF17483D),
    onPrimaryContainer = Color(0xFFC5EFDF),
    secondary = Color(0xFFA8CDC0),
    surface = Color(0xFF101915),
    onSurface = Color(0xFFE0EAE4),
    surfaceContainer = Color(0xFF202E27),
)
