package com.trueskill.hrms.feature.onboarding.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg

@Composable
fun PendingApprovalScreen(
    onApproved: () -> Unit,
    onLoggedOut: () -> Unit,
    onReupload: () -> Unit,
    viewModel: PendingApprovalViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Cannot go back into the onboarding flow.
    BackHandler(enabled = true) { /* no-op */ }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PendingEvent.Approved -> onApproved()
                PendingEvent.LoggedOut -> onLoggedOut()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(BluePrimary.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.HourglassTop,
                contentDescription = null,
                tint = BluePrimary,
                modifier = Modifier.size(48.dp),
            )
        }

        Spacer(24)
        Text(
            if (state.hasRejections) "Action needed" else "Application under review",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = NavyText,
            textAlign = TextAlign.Center,
        )
        Spacer(12)
        Text(
            if (state.hasRejections)
                "Some of your documents were rejected. Please re-upload them so HR can verify your account."
            else
                "Your documents have been submitted and are awaiting verification by HR. " +
                    "You'll get access to your dashboard once they're approved.",
            style = MaterialTheme.typography.bodyMedium,
            color = GreyText,
            textAlign = TextAlign.Center,
        )

        Spacer(16)
        Text(
            "${state.verifiedCount} of ${state.totalRequired} documents verified",
            style = MaterialTheme.typography.labelLarge,
            color = BluePrimary,
            fontWeight = FontWeight.SemiBold,
        )

        // Rejected documents with the HR remark, if any.
        if (state.hasRejections) {
            Spacer(16)
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(16.dp),
            ) {
                state.rejected.forEach { doc ->
                    Text(
                        doc.type,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Text(
                        doc.remarks ?: "Rejected — please re-upload a clearer copy.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                    Spacer(8)
                }
            }
        }

        state.message?.let {
            Spacer(16)
            Text(it, color = GreyText, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
        }

        Spacer(32)
        when {
            state.checking -> CircularProgressIndicator(color = BluePrimary)
            state.hasRejections -> PrimaryButton(text = "Re-upload documents", onClick = onReupload)
            else -> PrimaryButton(text = "Check status", onClick = viewModel::refresh)
        }

        if (!state.checking && state.hasRejections) {
            Spacer(8)
            androidx.compose.material3.TextButton(onClick = viewModel::refresh) {
                Text("Check status", color = BluePrimary, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(12)
        OutlinedButton(
            onClick = viewModel::logout,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            Text("Log out", color = BluePrimary, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Spacer(height: Int) {
    androidx.compose.foundation.layout.Spacer(Modifier.height(height.dp))
}
