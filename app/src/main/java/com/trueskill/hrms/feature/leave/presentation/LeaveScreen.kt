package com.trueskill.hrms.feature.leave.presentation

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.DateField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.feature.leave.domain.model.LeaveTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaveScreen(
    onBack: () -> Unit,
    viewModel: LeaveViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Leaves") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::refresh) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::toggleForm, containerColor = BluePrimary, contentColor = Color.White) {
                Icon(if (state.showForm) Icons.Default.Close else Icons.Default.Add, null)
            }
        },
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {

            if (state.balances.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.balances.forEach { b ->
                        Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = BlueLight), shape = RoundedCornerShape(10.dp)) {
                            Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(b.type, color = BluePrimary, fontWeight = FontWeight.Bold)
                                Text("${b.remaining}/${b.total}", color = NavyText, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (state.showForm) {
                Card(Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Apply for Leave", style = MaterialTheme.typography.titleMedium, color = NavyText)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("CL", "SL", "PL", "ML").forEach { type ->
                                val selected = state.formType == type
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (selected) BluePrimary else BlueLight)
                                        .clickable { viewModel.onType(type) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                ) { Text(type, color = if (selected) Color.White else BluePrimary) }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        DateField(state.startDate, viewModel::onStart, "Start Date")
                        Spacer(Modifier.height(10.dp))
                        DateField(state.endDate, viewModel::onEnd, "End Date")
                        Spacer(Modifier.height(10.dp))
                        AppTextField(state.remarks, viewModel::onRemarks, "Remarks", "Reason")
                        state.formError?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton("Submit", viewModel::submit, loading = state.submitting)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LeaveTab.entries.forEach { tab ->
                    val selected = tab == state.selectedTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) BlueLight else SurfaceWhite)
                            .clickable { viewModel.onTabSelected(tab) }
                            .padding(horizontal = 18.dp, vertical = 8.dp),
                    ) {
                        Text(
                            tab.label,
                            color = if (selected) BluePrimary else GreyText,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    }
                }
            }

            when {
                state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = BluePrimary) }
                state.error != null -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(24.dp))
                }
                state.leaves.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    Text("No ${state.selectedTab.label.lowercase()} leaves", color = GreyText)
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.leaves) { leave ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            border = BorderStroke(1.dp, Color(0xFFEDEFF4)),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Text(leave.type, fontWeight = FontWeight.Bold, color = NavyText)
                                Spacer(Modifier.height(4.dp))
                                Text("${leave.startDate} - ${leave.endDate}", color = GreyText, style = MaterialTheme.typography.bodyMedium)
                                leave.remarks?.let {
                                    Spacer(Modifier.height(4.dp))
                                    Text("Remarks: $it", color = GreyText, style = MaterialTheme.typography.bodyMedium)
                                }
                                Spacer(Modifier.height(8.dp))
                                StatusChip(leave.status)
                            }
                        }
                    }
                }
            }
        }
    }
}
