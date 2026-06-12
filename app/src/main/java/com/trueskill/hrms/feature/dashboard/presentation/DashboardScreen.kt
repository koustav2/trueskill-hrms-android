package com.trueskill.hrms.feature.dashboard.presentation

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.TravelExplore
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.navigation.Screen
import com.trueskill.hrms.core.ui.components.QuickActionTile
import com.trueskill.hrms.core.ui.components.StatusChip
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

private data class QuickAction(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val tint: Color, val screen: Screen)

@Composable
fun DashboardScreen(
    onNavigate: (Screen) -> Unit,
    onLogout: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val actions = listOf(
        QuickAction("My Profile", Icons.Default.Person, TileBlue, Screen.Profile),
        QuickAction("Attendance", Icons.Default.AccessTime, TileGreen, Screen.Attendance),
        QuickAction("Leave Management", Icons.Default.EventNote, TileOrange, Screen.Leave),
        QuickAction("Salary Slip", Icons.Default.ReceiptLong, TilePurple, Screen.SalarySlip),
        QuickAction("My Tasks", Icons.Default.TaskAlt, TileBlue, Screen.Tasks),
        QuickAction("My Tour", Icons.Default.TravelExplore, TileBlue, Screen.Tour),
        QuickAction("Advance", Icons.Default.AccountBalanceWallet, TileOrange, Screen.Advance),
        QuickAction("Documents", Icons.Default.Folder, TilePurple, Screen.Documents),
        QuickAction("Notices", Icons.Default.Campaign, TileRed, Screen.Notices),
        QuickAction("Change Password", Icons.Default.Lock, TileOrange, Screen.ChangePassword),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBg)
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        // Greeting header with brand gradient
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(BluePrimary, BlueDark)))
                .statusBarsPadding()
                .padding(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text("Good Morning, 👋", color = Color.White.copy(alpha = 0.9f))
                    Text(state.greetingName, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    val sub = listOfNotNull(state.employeeCode.takeIf { it.isNotBlank() }, state.designation.takeIf { it.isNotBlank() }).joinToString(" • ")
                    if (sub.isNotBlank()) Text(sub, color = Color.White.copy(alpha = 0.9f), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("\"Stay productive, Stay positive!\"", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                }
                IconButton(onClick = { viewModel.refresh() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                }
                IconButton(onClick = { viewModel.logout(onLogout) }) {
                    Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.White)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Quick action grid
        SectionCard {
            val rows = actions.chunked(5)
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    row.forEach { a ->
                        QuickActionTile(a.label, a.icon, a.tint, onClick = { onNavigate(a.screen) }, modifier = Modifier.weight(1f))
                    }
                    repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Today's attendance → tap opens Attendance
        SectionCard(onClick = { onNavigate(Screen.Attendance) }) {
            SectionHeader("Today's Attendance", showViewAll = true)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                AttendanceStat("Check-in", state.checkInTime)
                AttendanceStat("Check-out", state.checkOutTime)
            }
        }

        Spacer(Modifier.height(16.dp))

        // Leave balance → tap opens Leave
        SectionCard(onClick = { onNavigate(Screen.Leave) }) {
            SectionHeader("Leave Balance", showViewAll = true)
            Spacer(Modifier.height(8.dp))
            if (state.leaveBalance.isEmpty()) {
                Text("Allocated once your profile is activated by HR.", color = GreyText, style = MaterialTheme.typography.bodyMedium)
            } else {
                state.leaveBalance.forEach { lb ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(lb.label, color = NavyText)
                        Text("${lb.remaining} / ${lb.total} Days", color = GreyText)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // My tasks → tap opens Tasks
        SectionCard(onClick = { onNavigate(Screen.Tasks) }) {
            SectionHeader("My Tasks", showViewAll = true)
            Spacer(Modifier.height(8.dp))
            if (state.tasks.isEmpty()) {
                Text("No tasks yet. Tap to add one.", color = GreyText, style = MaterialTheme.typography.bodyMedium)
            } else {
                state.tasks.forEach { t ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(t.title, color = NavyText, fontWeight = FontWeight.SemiBold)
                            Text("${t.date} • ${t.priority}", color = GreyText, style = MaterialTheme.typography.labelMedium)
                        }
                        StatusChip(t.status)
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun SectionCard(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val base = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    Card(
        modifier = if (onClick != null) base.clickable { onClick() } else base,
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(Modifier.padding(16.dp)) { content() }
    }
}

/** Section heading with an optional "View all ›" affordance. */
@Composable
private fun SectionHeader(title: String, showViewAll: Boolean = false) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = NavyText)
        if (showViewAll) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("View all", color = BluePrimary, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BluePrimary)
            }
        }
    }
}

@Composable
private fun AttendanceStat(label: String, value: String) {
    Column {
        Text(label, color = GreyText, style = MaterialTheme.typography.labelMedium)
        Text(value, color = BluePrimary, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
