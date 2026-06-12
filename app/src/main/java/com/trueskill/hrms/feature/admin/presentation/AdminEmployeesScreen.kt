package com.trueskill.hrms.feature.admin.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminEmployeesScreen(
    onBack: () -> Unit,
    onOpenEmployee: (String) -> Unit,
    onOpenAttendance: (String, String) -> Unit,
    viewModel: AdminEmployeesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Employees") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {
            when {
                state.loading -> CircularProgressIndicator(color = BluePrimary, modifier = Modifier.align(Alignment.Center))
                state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                state.employees.isEmpty() -> Text("No employees yet", color = GreyText, modifier = Modifier.align(Alignment.Center))
                else -> LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.employees) { e ->
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { onOpenEmployee(e.id) },
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.fullName ?: e.email, color = NavyText, fontWeight = FontWeight.SemiBold)
                                    Text("${e.employeeCode ?: "—"} • ${e.designation ?: "—"}", color = GreyText, style = MaterialTheme.typography.labelMedium)
                                }
                                StatusChip(e.status)
                                IconButton(onClick = { onOpenAttendance(e.id, e.fullName ?: e.email) }) {
                                    Icon(Icons.Default.EventAvailable, contentDescription = "Attendance log", tint = BluePrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
