package com.trueskill.hrms.feature.auth.presentation.register

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.ScreenBg

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { if (it is RegisterEvent.Registered) onRegistered() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Account") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            AppTextField(state.fullName, viewModel::onFullName, "Full Name", "Enter your full name")
            Spacer(Modifier.height(16.dp))
            AppTextField(state.email, viewModel::onEmail, "Email", "Enter your email", keyboardType = KeyboardType.Email)
            Spacer(Modifier.height(16.dp))
            AppTextField(state.phone, viewModel::onPhone, "Phone", "Enter your phone", keyboardType = KeyboardType.Phone)
            Spacer(Modifier.height(16.dp))
            AppTextField(state.password, viewModel::onPassword, "Password", "Create a password", isPassword = true)

            Spacer(Modifier.height(16.dp))
            Text("Password must contain:", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            state.passwordRules.forEach { rule ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = if (rule.passed) BluePrimary else GreyText.copy(alpha = 0.4f),
                        modifier = Modifier.height(20.dp),
                    )
                    Spacer(Modifier.height(0.dp))
                    Text("  ${rule.label}", color = if (rule.passed) MaterialTheme.colorScheme.onBackground else GreyText)
                }
            }

            state.error?.let {
                Spacer(Modifier.height(8.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(Modifier.height(20.dp))
            PrimaryButton("Register", viewModel::register, loading = state.loading)
        }
    }
}
