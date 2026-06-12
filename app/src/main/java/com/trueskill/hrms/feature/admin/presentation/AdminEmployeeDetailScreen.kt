package com.trueskill.hrms.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.trueskill.hrms.BuildConfig
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.StatusApproved
import com.trueskill.hrms.core.ui.theme.StatusRejected
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.feature.admin.domain.AdminDocument

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEmployeeDetailScreen(
    onBack: () -> Unit,
    viewModel: AdminEmployeeDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val origin = com.trueskill.hrms.core.network.SERVER_ORIGIN
    var viewerUrl by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employee Details") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {
            when {
                state.loading -> CircularProgressIndicator(color = BluePrimary, modifier = Modifier.align(Alignment.Center))
                state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                state.detail != null -> {
                    val d = state.detail!!
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(14.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(d.employee.fullName ?: d.employee.email, color = NavyText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                Text(d.employee.email, color = GreyText, style = MaterialTheme.typography.bodyMedium)
                                d.employee.designation?.let { Text(it, color = GreyText, style = MaterialTheme.typography.bodyMedium) }
                                d.employee.department?.let { Text(it, color = GreyText, style = MaterialTheme.typography.bodyMedium) }
                                Spacer(Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${d.employee.employeeCode ?: "—"}  ", color = GreyText)
                                    StatusChip(d.employee.status)
                                }
                                // Offboarding: suspend an active employee or reactivate a suspended one.
                                when (d.employee.status) {
                                    "ACTIVE" -> {
                                        Spacer(Modifier.height(12.dp))
                                        OutlinedButton(
                                            onClick = { viewModel.setStatus("SUSPEND") },
                                            enabled = !state.working,
                                            modifier = Modifier.fillMaxWidth(),
                                        ) { Text("Suspend employee", color = StatusRejected) }
                                    }
                                    "SUSPENDED" -> {
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = { viewModel.setStatus("REACTIVATE") },
                                            enabled = !state.working,
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) { Text("Reactivate employee") }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text("Documents (${d.documents.size})", style = MaterialTheme.typography.titleMedium, color = NavyText)
                        Spacer(Modifier.height(8.dp))
                        if (d.documents.isEmpty()) {
                            Text("No documents uploaded", color = GreyText)
                        } else {
                            d.documents.forEach { doc ->
                                DocumentCard(
                                    doc = doc,
                                    origin = origin,
                                    working = state.working,
                                    onView = { url -> viewerUrl = url },
                                    onReview = { status -> viewModel.review(doc.id, status) },
                                )
                            }
                        }
                        state.message?.let { Spacer(Modifier.height(8.dp)); Text(it, color = StatusApproved) }
                        Spacer(Modifier.height(24.dp))
                    }
                }
            }
        }
    }

    viewerUrl?.let { url ->
        FullScreenImageViewer(url = url, onDismiss = { viewerUrl = null })
    }
}

@Composable
private fun DocumentCard(
    doc: AdminDocument,
    origin: String,
    working: Boolean,
    onView: (String) -> Unit,
    onReview: (String) -> Unit,
) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(prettyType(doc.type), color = NavyText, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                StatusChip(doc.status)
            }
            doc.number?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(6.dp))
                Text("Number: $it", color = GreyText, style = MaterialTheme.typography.bodyMedium)
            }
            doc.remarks?.takeIf { it.isNotBlank() }?.let {
                Spacer(Modifier.height(4.dp))
                Text("Remarks: $it", color = GreyText, style = MaterialTheme.typography.bodyMedium)
            }

            // Document images (tap to enlarge).
            val front = doc.fileUrl?.let { origin + it }
            val back = doc.fileUrlBack?.let { origin + it }
            if (front != null || back != null) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    front?.let { Thumb(it, if (back != null) "Front" else "Document", onView) }
                    back?.let { Thumb(it, "Back", onView) }
                }
            }

            if (doc.status == "PENDING") {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onReview("VERIFIED") },
                        enabled = !working,
                        colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                        modifier = Modifier.weight(1f),
                    ) { Text("Verify") }
                    OutlinedButton(
                        onClick = { onReview("REJECTED") },
                        enabled = !working,
                        modifier = Modifier.weight(1f),
                    ) { Text("Reject", color = StatusRejected) }
                }
            }
        }
    }
}

@Composable
private fun Thumb(url: String, label: String, onView: (String) -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(10.dp)).background(BlueLight).clickable { onView(url) },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = url,
                contentDescription = label,
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = GreyText, style = MaterialTheme.typography.labelSmall)
    }
}

/** Full-screen, pinch-to-zoom / pan image viewer. */
@Composable
private fun FullScreenImageViewer(url: String, onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        var scale by remember { mutableStateOf(1f) }
        var offsetX by remember { mutableStateOf(0f) }
        var offsetY by remember { mutableStateOf(0f) }

        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        scale = (scale * zoom).coerceIn(1f, 5f)
                        offsetX += pan.x
                        offsetY += pan.y
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = url,
                contentDescription = "Document",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offsetX,
                        translationY = offsetY,
                    ),
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp),
            ) { Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White) }
        }
    }
}

private fun prettyType(type: String): String = when (type) {
    "AADHAR" -> "Aadhar Card"
    "PAN" -> "PAN Card"
    "BANK" -> "Bank Account Details"
    "QUALIFICATION" -> "Qualification Certificate"
    else -> type
}
