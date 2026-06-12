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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.trueskill.hrms.core.ui.theme.StatusApproved
import com.trueskill.hrms.core.ui.theme.StatusRejected
import com.trueskill.hrms.core.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAdvancesScreen(
    onBack: () -> Unit,
    viewModel: AdminAdvancesViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Advance Approvals") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {
            FilterTabs(selected = state.filter, onSelect = viewModel::setFilter)
            Box(Modifier.fillMaxSize()) {
            when {
                state.loading -> CircularProgressIndicator(color = BluePrimary, modifier = Modifier.align(Alignment.Center))
                state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                state.advances.isEmpty() -> Text(
                    when (state.filter) { "APPROVED" -> "No approved advances"; "REJECTED" -> "No rejected advances"; else -> "No pending advance requests" },
                    color = GreyText, modifier = Modifier.align(Alignment.Center),
                )
                else -> LazyColumn(contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.advances) { a ->
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(12.dp)) {
                            Column(Modifier.padding(16.dp)) {
                                Text(a.employeeName, color = NavyText, fontWeight = FontWeight.Bold)
                                Text(a.employeeCode ?: "", color = GreyText, style = MaterialTheme.typography.labelMedium)
                                Spacer(Modifier.height(4.dp))
                                Text("₹ ${"%,.2f".format(a.amount)}", color = NavyText, fontWeight = FontWeight.SemiBold)
                                a.reason?.let { Text("Reason: $it", color = GreyText, style = MaterialTheme.typography.bodyMedium) }
                                if (a.status == "APPLIED") {
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { viewModel.decide(a.id, "APPROVED") },
                                            enabled = !state.working,
                                            colors = ButtonDefaults.buttonColors(containerColor = StatusApproved),
                                            modifier = Modifier.weight(1f),
                                        ) { Text("Approve") }
                                        OutlinedButton(
                                            onClick = { viewModel.decide(a.id, "REJECTED") },
                                            enabled = !state.working,
                                            modifier = Modifier.weight(1f),
                                        ) { Text("Reject", color = StatusRejected) }
                                    }
                                } else {
                                    Spacer(Modifier.height(8.dp))
                                    StatusChip(a.status)
                                }
                            }
                        }
                    }
                }
            }
            }
        }
    }
}

@Composable
private fun FilterTabs(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf("APPLIED" to "Pending", "APPROVED" to "Approved", "REJECTED" to "Rejected")
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        tabs.forEach { (value, label) ->
            val active = value == selected
            Text(
                label,
                color = if (active) Color.White else BluePrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (active) BluePrimary else BluePrimary.copy(alpha = 0.10f))
                    .clickable { onSelect(value) }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
        }
    }
}
