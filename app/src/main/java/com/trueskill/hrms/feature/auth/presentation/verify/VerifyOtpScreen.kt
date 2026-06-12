package com.trueskill.hrms.feature.auth.presentation.verify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.StatusApproved

@Composable
fun VerifyOtpScreen(
    onVerified: () -> Unit,
    viewModel: VerifyOtpViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { if (it is VerifyEvent.Verified) onVerified() }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(ScreenBg).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = BluePrimary, modifier = Modifier.size(88.dp))
        Spacer(Modifier.height(20.dp))
        Text("Verify your email", style = MaterialTheme.typography.headlineMedium, color = NavyText, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(
            "Enter the 6-digit code we sent to ${state.email}.",
            color = GreyText,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(24.dp))
        AppTextField(
            value = state.otp,
            onValueChange = viewModel::onOtp,
            label = "Verification Code",
            placeholder = "______",
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
        )
        state.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
        state.message?.let { Spacer(Modifier.height(8.dp)); Text(it, color = StatusApproved) }
        Spacer(Modifier.height(20.dp))
        PrimaryButton("Verify", viewModel::verify, loading = state.loading, enabled = state.otp.length >= 4)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = viewModel::resend) {
            Text("Didn't get the code? Resend", color = BluePrimary)
        }
    }
}
