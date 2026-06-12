package com.trueskill.hrms.feature.documents.presentation

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.StatusApproved
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.core.ui.theme.TileBlue
import com.trueskill.hrms.core.ui.theme.TileOrange
import com.trueskill.hrms.core.ui.theme.TilePurple

private data class DocSpec(val type: String, val title: String, val subtitle: String, val icon: ImageVector, val tint: Color)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    onBack: () -> Unit,
    onSubmitted: () -> Unit = onBack,
    mandatory: Boolean = false,
    viewModel: DocumentsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // In the onboarding (mandatory) flow the user cannot skip: block system back.
    BackHandler(enabled = mandatory) { /* no-op: must complete document upload */ }
    val specs = listOf(
        DocSpec("AADHAR", "Aadhar Card", "Upload front and back", Icons.Default.Badge, TileBlue),
        DocSpec("PAN", "PAN Card", "Upload PAN card", Icons.Default.CreditCard, TilePurple),
        DocSpec("BANK", "Bank Account Details", "Upload bank passbook / details", Icons.Default.AccountBalance, TileBlue),
        DocSpec("QUALIFICATION", "Qualification Certificate", "Upload your certificate", Icons.Default.WorkspacePremium, TileOrange),
    )

    // Remembers which document type was tapped + the Aadhar front while awaiting the back.
    var pendingType by remember { mutableStateOf<String?>(null) }
    var aadharFront by remember { mutableStateOf<String?>(null) }

    // Second step for Aadhar: pick the back side, then upload both.
    val backPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { back ->
        val front = aadharFront
        if (front != null) viewModel.upload("AADHAR", front, back?.toString())
        aadharFront = null
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val t = pendingType
        pendingType = null
        if (uri == null || t == null) return@rememberLauncherForActivityResult
        if (t == "AADHAR") {
            aadharFront = uri.toString()
            backPicker.launch("*/*") // prompt for the back side
        } else {
            viewModel.upload(t, uri.toString())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Document Upload") },
                navigationIcon = {
                    if (!mandatory) {
                        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                    }
                },
                actions = {
                    if (!mandatory) {
                        IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite, titleContentColor = NavyText, navigationIconContentColor = BluePrimary, actionIconContentColor = BluePrimary),
            )
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(ScreenBg).padding(padding).padding(16.dp)) {
            Text("Please upload the following documents", color = GreyText)
            Spacer(Modifier.height(16.dp))

            specs.forEach { spec ->
                val doc = state.byType[spec.type]
                val uploading = state.uploadingType == spec.type
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceWhite)
                        .clickable(enabled = !uploading) { pendingType = spec.type; picker.launch("*/*") }
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(spec.tint),
                            contentAlignment = Alignment.Center,
                        ) { Icon(spec.icon, null, tint = Color.White) }
                        Spacer(Modifier.size(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(spec.title, fontWeight = FontWeight.Bold, color = NavyText)
                            Text(spec.subtitle, color = GreyText, style = MaterialTheme.typography.bodyMedium)
                        }
                        when {
                            uploading -> CircularProgressIndicator(color = BluePrimary, strokeWidth = 2.dp, modifier = Modifier.size(22.dp))
                            doc != null -> StatusChip(doc.status)
                            else -> Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GreyText)
                        }
                    }
                }
            }

            state.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }

            Spacer(Modifier.height(16.dp))
            Box(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BlueLight).padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, null, tint = if (state.allUploaded) StatusApproved else BluePrimary)
                    Spacer(Modifier.size(8.dp))
                    Text(
                        "After verification, you will receive your Employee ID on your registered email.",
                        color = BluePrimary,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton(
                text = if (state.allUploaded) "Submit Documents" else "Upload all documents to continue",
                onClick = onSubmitted,
                enabled = state.allUploaded,
            )
        }
    }
}
