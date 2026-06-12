package com.trueskill.hrms.feature.tour.presentation

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.DateField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TourScreen(
    onBack: () -> Unit,
    viewModel: TourViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Tour") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = viewModel::toggleForm, containerColor = BluePrimary, contentColor = Color.White) {
                Icon(if (state.showForm) Icons.Default.Close else Icons.Default.Add, null)
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().background(ScreenBg).padding(padding).padding(16.dp)) {
            if (state.showForm) {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("New Tour Request", style = MaterialTheme.typography.titleMedium, color = NavyText)
                        Spacer(Modifier.height(12.dp))
                        AppTextField(state.place, viewModel::onPlace, "Place", "Destination")
                        Spacer(Modifier.height(10.dp))
                        DateField(state.fromDate, viewModel::onFrom, "From *")
                        Spacer(Modifier.height(10.dp))
                        DateField(state.toDate, viewModel::onTo, "To *")
                        Spacer(Modifier.height(10.dp))
                        AppTextField(state.purpose, viewModel::onPurpose, "Purpose", "Reason for travel")
                        state.error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
                        Spacer(Modifier.height(14.dp))
                        val canSubmit = state.place.isNotBlank() && state.fromDate.isNotBlank() && state.toDate.isNotBlank()
                        PrimaryButton("Submit Request", viewModel::submit, loading = state.submitting, enabled = canSubmit)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.tours) { t ->
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(12.dp)) {
                        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(t.place, color = NavyText, fontWeight = FontWeight.Bold)
                                Text("${t.fromDate} → ${t.toDate}", color = GreyText, style = MaterialTheme.typography.bodyMedium)
                                t.purpose?.let { Text(it, color = GreyText, style = MaterialTheme.typography.labelMedium) }
                            }
                            StatusChip(t.status)
                        }
                    }
                }
            }
        }
    }
}
