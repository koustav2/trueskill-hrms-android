package com.trueskill.hrms.feature.attendance.presentation

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    onBack: () -> Unit,
    viewModel: AttendanceViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Holds the FileProvider Uri the camera writes the captured selfie into.
    var selfieUri by remember { mutableStateOf<Uri?>(null) }

    // Camera result: on a successful capture, check in with the selfie + location.
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        val uri = selfieUri
        if (success && uri != null) viewModel.checkIn(uri.toString())
        else viewModel.reportError("Selfie capture was cancelled")
    }

    fun launchCamera() {
        val uri = createSelfieUri(context)
        selfieUri = uri
        cameraLauncher.launch(uri)
    }

    // Check-in: needs CAMERA (mandatory) + location (best-effort).
    val checkInPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        if (result[Manifest.permission.CAMERA] == true) launchCamera()
        else viewModel.reportError("Camera permission is required to check in with a selfie")
    }

    // Check-out: only needs location (best-effort) — proceed regardless of grant.
    val checkOutPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
    ) { _ -> viewModel.checkOut() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Attendance") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::refresh) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().background(ScreenBg).padding(padding).padding(16.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Today's Attendance", style = MaterialTheme.typography.titleMedium, color = NavyText)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Stat("Check-in", state.today?.checkIn?.take(16)?.replace("T", " ") ?: "--:--")
                        Stat("Check-out", state.today?.checkOut?.take(16)?.replace("T", " ") ?: "--:--")
                    }
                    state.today?.checkInAddress?.let { LocationRow("Check-in", it) }
                    state.today?.checkOutAddress?.let { LocationRow("Check-out", it) }
                    Spacer(Modifier.height(16.dp))

                    val checkedIn = state.today?.checkIn != null
                    val checkedOut = state.today?.checkOut != null

                    when {
                        !checkedIn -> PrimaryButton(
                            text = "Check-in with Selfie",
                            onClick = {
                                checkInPermLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.CAMERA,
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            },
                            loading = state.actionInProgress,
                        )
                        !checkedOut -> PrimaryButton(
                            text = "Check-out Now",
                            onClick = {
                                checkOutPermLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION,
                                    ),
                                )
                            },
                            loading = state.actionInProgress,
                        )
                        else -> PrimaryButton(text = "Completed for today", onClick = {}, enabled = false)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (!checkedIn) Icons.Default.CameraAlt else Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = GreyText,
                            modifier = Modifier.height(16.dp),
                        )
                        Spacer(Modifier.height(0.dp))
                        Text(
                            if (!checkedIn) "  A live selfie and your location are captured at check-in."
                            else "  Your location is captured at check-out.",
                            color = GreyText,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }

                    state.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("History", style = MaterialTheme.typography.titleMedium, color = NavyText)
            Spacer(Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(state.history) { a ->
                    Card(colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(a.date, color = NavyText, fontWeight = FontWeight.SemiBold)
                                Text("In: ${a.checkIn?.take(16)?.replace("T", " ") ?: "—"}  •  Out: ${a.checkOut?.take(16)?.replace("T", " ") ?: "—"}", color = GreyText, style = MaterialTheme.typography.labelMedium)
                            }
                            a.status?.let { StatusChip(it) }
                        }
                    }
                }
            }
        }
    }
}

/** Creates a FileProvider Uri in the app cache for the camera to write the selfie into. */
private fun createSelfieUri(context: Context): Uri {
    val dir = File(context.cacheDir, "selfies").apply { mkdirs() }
    val file = File(dir, "selfie_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

@Composable
private fun LocationRow(label: String, address: String) {
    Spacer(Modifier.height(8.dp))
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Default.LocationOn, contentDescription = null, tint = BluePrimary, modifier = Modifier.height(18.dp))
        Text(
            "$label location: $address",
            color = GreyText,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 4.dp),
        )
    }
}

@Composable
private fun Stat(label: String, value: String) {
    Column {
        Text(label, color = GreyText, style = MaterialTheme.typography.labelMedium)
        Text(value, color = BluePrimary, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
