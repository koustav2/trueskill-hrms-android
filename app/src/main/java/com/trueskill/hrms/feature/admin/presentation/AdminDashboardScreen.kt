package com.trueskill.hrms.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TravelExplore
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.navigation.Screen
import com.trueskill.hrms.core.ui.theme.BlueDark
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.core.ui.theme.TileBlue
import com.trueskill.hrms.core.ui.theme.TileGreen
import com.trueskill.hrms.core.ui.theme.TileOrange
import com.trueskill.hrms.core.ui.theme.TilePurple
import com.trueskill.hrms.core.ui.theme.TileRed

@Composable
fun AdminDashboardScreen(
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit,
    viewModel: AdminDashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().background(ScreenBg).navigationBarsPadding().verticalScroll(rememberScrollState()),
    ) {
        // ── Brand header ──────────────────────────────
        Box(
            modifier = Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(BluePrimary, BlueDark)))
                .statusBarsPadding()
                .padding(20.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(Icons.Default.Groups, null, tint = Color.White) }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("HR Admin", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("TrueSkill HRMS Console", color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { viewModel.load() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
                IconButton(onClick = { viewModel.logout(onLogout) }) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Overview ──────────────────────────────────
        SectionLabel("Overview")
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard("Pending Docs", state.summary?.pendingDocuments ?: 0, TileOrange, Modifier.weight(1f)) { onNavigate(Screen.AdminEmployees) }
            StatCard("Pending Leaves", state.summary?.pendingLeaves ?: 0, TileBlue, Modifier.weight(1f)) { onNavigate(Screen.AdminLeaves) }
            StatCard("Active Staff", state.summary?.activeEmployees ?: 0, TilePurple, Modifier.weight(1f)) { onNavigate(Screen.AdminEmployees) }
        }

        Spacer(Modifier.height(20.dp))

        // ── Workforce ─────────────────────────────────
        SectionLabel("Workforce")
        Column(Modifier.padding(horizontal = 16.dp)) {
            AdminAction("Employees", "Profiles, documents & attendance log", Icons.Default.Groups, TileBlue) { onNavigate(Screen.AdminEmployees) }
            AdminAction("Document Verification", "Approve / reject employee documents", Icons.Default.Description, TilePurple) { onNavigate(Screen.AdminEmployees) }
        }

        Spacer(Modifier.height(16.dp))

        // ── Approvals ─────────────────────────────────
        SectionLabel("Approvals")
        Column(Modifier.padding(horizontal = 16.dp)) {
            AdminAction("Leave Approvals", "Review pending leave requests", Icons.Default.EventNote, TileOrange) { onNavigate(Screen.AdminLeaves) }
            AdminAction("Tour Approvals", "Review pending tour requests", Icons.Default.TravelExplore, TileBlue) { onNavigate(Screen.AdminTours) }
            AdminAction("Advance Approvals", "Review pending advance requests", Icons.Default.AccountBalanceWallet, TileOrange) { onNavigate(Screen.AdminAdvances) }
        }

        Spacer(Modifier.height(16.dp))

        // ── Operations ────────────────────────────────
        SectionLabel("Operations")
        Column(Modifier.padding(horizontal = 16.dp)) {
            AdminAction("Issue Salary Slip", "Generate a monthly salary slip", Icons.Default.ReceiptLong, TileGreen) { onNavigate(Screen.AdminSalary) }
            AdminAction("Post Notice", "Broadcast an announcement", Icons.Default.Campaign, TileRed) { onNavigate(Screen.AdminPostNotice) }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        color = GreyText,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
    )
}

@Composable
private fun StatCard(label: String, value: Int, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit = {}) {
    Card(modifier = modifier.clickable { onClick() }, colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(14.dp)) {
            Text("$value", color = tint, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text(label, color = GreyText, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun AdminAction(title: String, subtitle: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp).clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(14.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.background(tint.copy(alpha = 0.12f), RoundedCornerShape(12.dp)).padding(10.dp)) {
                Icon(icon, null, tint = tint)
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                Text(title, color = NavyText, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = GreyText, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = GreyText)
        }
    }
}
