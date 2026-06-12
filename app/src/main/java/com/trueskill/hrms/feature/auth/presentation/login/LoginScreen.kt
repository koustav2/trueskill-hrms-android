package com.trueskill.hrms.feature.auth.presentation.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.R
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyBorder
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.SurfaceWhite

@Composable
fun LoginScreen(
    onLoggedIn: (isAdmin: Boolean, status: String) -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { if (it is LoginEvent.NavigateHome) onLoggedIn(it.isAdmin, it.status) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceWhite)
            .verticalScroll(rememberScrollState()),
    ) {
        // ── Header: logo + hero illustration ────────────
        Column(
            modifier = Modifier.fillMaxWidth().background(Color(0xFFEAF1FB)),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Push content below the status bar while the blue background still fills the top.
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(Modifier.height(12.dp))
            Image(
                painter = painterResource(R.drawable.app_logo),
                contentDescription = "TrueSkill HRMS",
                modifier = Modifier.size(88.dp),
            )
            Image(
                painter = painterResource(R.drawable.login_hero),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.FillWidth,
            )
        }

        // ── White card (overlaps hero) ──────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = (-20).dp)
                .background(SurfaceWhite, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .padding(horizontal = 24.dp)
                .padding(top = 28.dp, bottom = 24.dp),
        ) {
            Text("Welcome Back! 👋", style = MaterialTheme.typography.headlineMedium, color = NavyText)
            Spacer(Modifier.height(4.dp))
            Text("Login to your account to continue", color = GreyText, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(24.dp))

            AppTextField(
                value = state.identifier,
                onValueChange = viewModel::onIdentifierChange,
                label = "Employee ID",
                placeholder = "Enter Employee ID",
                leadingIcon = Icons.Default.Person,
            )
            Spacer(Modifier.height(16.dp))
            AppTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Password",
                placeholder = "Enter Password",
                leadingIcon = Icons.Default.Lock,
                isPassword = true,
                keyboardType = KeyboardType.Password,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = state.rememberMe,
                        onCheckedChange = viewModel::onRememberMeChange,
                        colors = CheckboxDefaults.colors(checkedColor = BluePrimary),
                    )
                    Text("Remember me", color = GreyText, style = MaterialTheme.typography.bodyMedium)
                }
                TextButton(onClick = onForgotPassword) {
                    Text("Forgot Password?", color = BluePrimary, fontWeight = FontWeight.SemiBold)
                }
            }

            state.error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(8.dp))
            PrimaryButton(
                text = "Login",
                onClick = viewModel::login,
                loading = state.loading,
                enabled = state.identifier.isNotBlank() && state.password.isNotBlank(),
            )

            // OR divider
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = GreyBorder)
                Text("  OR  ", color = GreyText, style = MaterialTheme.typography.labelMedium)
                HorizontalDivider(modifier = Modifier.weight(1f), color = GreyBorder)
            }
            Spacer(Modifier.height(20.dp))

            OutlinedButton(
                onClick = onRegister,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, BluePrimary),
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, tint = BluePrimary)
                Spacer(Modifier.size(8.dp))
                Text("New Employee? Register Now", color = BluePrimary, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(20.dp))
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("By continuing, you agree to our", color = GreyText, style = MaterialTheme.typography.labelMedium)
                Row {
                    Text("Terms & Conditions", color = BluePrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text(" and ", color = GreyText, style = MaterialTheme.typography.labelMedium)
                    Text("Privacy Policy", color = BluePrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        }
    }
}
