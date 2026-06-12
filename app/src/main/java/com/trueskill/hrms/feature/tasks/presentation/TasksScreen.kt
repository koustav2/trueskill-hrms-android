package com.trueskill.hrms.feature.tasks.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.trueskill.hrms.core.ui.components.AppTextField
import com.trueskill.hrms.core.ui.components.PrimaryButton
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.feature.tasks.domain.Task

private val STATUS_OPTIONS = listOf(
    "NOT_DONE" to "To-Do",
    "IN_PROGRESS" to "In Progress",
    "COMPLETED" to "Completed",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(
    onBack: () -> Unit,
    viewModel: TasksViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Tasks") },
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
        Column(Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {

            // ── Create form ──────────────────────────────
            if (state.showForm) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("New Task", style = MaterialTheme.typography.titleMedium, color = NavyText)
                        Spacer(Modifier.height(10.dp))
                        AppTextField(state.title, viewModel::onTitle, "Title", "What needs doing?")
                        Spacer(Modifier.height(10.dp))
                        com.trueskill.hrms.core.ui.components.DateField(state.dueDate, viewModel::onDueDate, "Due Date")
                        Spacer(Modifier.height(10.dp))
                        Text("Priority", style = MaterialTheme.typography.labelLarge, color = NavyText)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("LOW", "MEDIUM", "HIGH").forEach { p ->
                                val sel = state.priority == p
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (sel) BluePrimary else BlueLight)
                                        .clickable { viewModel.onPriority(p) }
                                        .padding(horizontal = 14.dp, vertical = 6.dp),
                                ) { Text(p, color = if (sel) Color.White else BluePrimary, style = MaterialTheme.typography.labelMedium) }
                            }
                        }
                        state.formError?.let { Spacer(Modifier.height(8.dp)); Text(it, color = MaterialTheme.colorScheme.error) }
                        Spacer(Modifier.height(14.dp))
                        PrimaryButton("Add Task", viewModel::submit, loading = state.submitting)
                    }
                }
            }

            // ── Status filter section ────────────────────
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskFilter.entries.forEach { f ->
                    val selected = state.filter == f
                    val count = f.status?.let { state.counts[it] ?: 0 } ?: state.tasks.size
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (selected) BluePrimary else SurfaceWhite)
                            .clickable { viewModel.onFilter(f) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    ) {
                        Text(
                            "${f.label} ($count)",
                            color = if (selected) Color.White else GreyText,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            style = MaterialTheme.typography.labelMedium,
                        )
                    }
                }
            }

            // ── Task list ────────────────────────────────
            Box(Modifier.fillMaxSize()) {
                when {
                    state.loading -> CircularProgressIndicator(color = BluePrimary, modifier = Modifier.align(Alignment.Center))
                    state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                    state.visibleTasks.isEmpty() -> Text("No ${state.filter.label.lowercase()} tasks", color = GreyText, modifier = Modifier.align(Alignment.Center))
                    else -> LazyColumn(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.visibleTasks, key = { it.id }) { t ->
                            TaskCard(
                                task = t,
                                updating = state.updatingId == t.id,
                                onSetStatus = { status -> viewModel.setStatus(t.id, status) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TaskCard(task: Task, updating: Boolean, onSetStatus: (String) -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(task.title, color = NavyText, fontWeight = FontWeight.SemiBold)
                Text(
                    listOfNotNull(task.dueDate?.takeIf { it.isNotBlank() }, task.priority).joinToString("  •  "),
                    color = GreyText,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            // Explicit status picker (tap to choose exact status).
            Box {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(enabled = !updating) { menuOpen = true },
                ) {
                    if (updating) {
                        CircularProgressIndicator(color = BluePrimary, strokeWidth = 2.dp, modifier = Modifier.height(18.dp))
                    } else {
                        StatusChip(task.status)
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Change status", tint = GreyText)
                    }
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    STATUS_OPTIONS.forEach { (value, label) ->
                        DropdownMenuItem(
                            text = { Text(label, fontWeight = if (value == task.status) FontWeight.Bold else FontWeight.Normal) },
                            onClick = { menuOpen = false; if (value != task.status) onSetStatus(value) },
                        )
                    }
                }
            }
        }
    }
}
