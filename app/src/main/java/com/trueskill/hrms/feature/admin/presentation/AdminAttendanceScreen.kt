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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.trueskill.hrms.BuildConfig
import com.trueskill.hrms.core.ui.components.StatusChip
import com.trueskill.hrms.core.ui.theme.BlueLight
import com.trueskill.hrms.core.ui.theme.BluePrimary
import com.trueskill.hrms.core.ui.theme.GreyText
import com.trueskill.hrms.core.ui.theme.NavyText
import com.trueskill.hrms.core.ui.theme.ScreenBg
import com.trueskill.hrms.core.ui.theme.SurfaceWhite
import com.trueskill.hrms.feature.admin.domain.AdminAttendance
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAttendanceScreen(
    onBack: () -> Unit,
    viewModel: AdminAttendanceViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val origin = com.trueskill.hrms.core.network.SERVER_ORIGIN
    var pickerOpen by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Attendance Log", style = MaterialTheme.typography.titleMedium)
                        if (state.employeeName.isNotBlank()) {
                            Text(state.employeeName, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                        }
                    }
                },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = { IconButton(onClick = viewModel::load) { Icon(Icons.Default.Refresh, "Refresh") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BluePrimary, titleContentColor = Color.White, navigationIconContentColor = Color.White, actionIconContentColor = Color.White),
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().background(ScreenBg).padding(padding)) {

            // ── Date filter bar ──────────────────────────
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    label = state.selectedDate ?: "All dates",
                    selected = state.selectedDate != null,
                    onClick = { pickerOpen = true },
                )
                if (state.selectedDate != null) {
                    FilterChip(label = "Clear", selected = false, leading = Icons.Default.Close) { viewModel.onDateSelected(null) }
                }
            }

            Box(Modifier.fillMaxSize()) {
                when {
                    state.loading -> CircularProgressIndicator(color = BluePrimary, modifier = Modifier.align(Alignment.Center))
                    state.error != null -> Text(state.error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(24.dp))
                    state.records.isEmpty() -> Text(
                        if (state.selectedDate != null) "No attendance on ${state.selectedDate}" else "No attendance records yet",
                        color = GreyText,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> LazyColumn(
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(state.records, key = { it.id }) { rec -> AttendanceCard(rec, origin) }
                    }
                }
            }
        }
    }

    if (pickerOpen) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { pickerOpen = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { viewModel.onDateSelected(millisToYmd(it)) }
                    pickerOpen = false
                }) { Text("OK", color = BluePrimary) }
            },
            dismissButton = { TextButton(onClick = { pickerOpen = false }) { Text("Cancel", color = GreyText) } },
        ) { DatePicker(state = pickerState) }
    }
}

private fun millisToYmd(millis: Long): String {
    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    fmt.timeZone = TimeZone.getTimeZone("UTC")
    return fmt.format(Date(millis))
}

@Composable
private fun FilterChip(
    label: String,
    selected: Boolean,
    leading: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) BluePrimary else SurfaceWhite)
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            leading ?: Icons.Default.CalendarMonth,
            contentDescription = null,
            tint = if (selected) Color.White else BluePrimary,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.size(6.dp))
        Text(label, color = if (selected) Color.White else GreyText, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AttendanceCard(rec: AdminAttendance, origin: String) {
    val selfieFull = rec.selfieUrl?.let { origin + it }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceWhite), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(rec.date, color = NavyText, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                rec.status?.let { StatusChip(it) }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.Top) {
                // Selfie captured at check-in.
                Box(
                    Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)).background(BlueLight),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selfieFull != null) {
                        AsyncImage(
                            model = selfieFull,
                            contentDescription = "Check-in selfie",
                            modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(Icons.Default.Person, null, tint = BluePrimary, modifier = Modifier.size(28.dp))
                    }
                }
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Stamp("Check-in", rec.checkIn, rec.checkInAddress)
                    Spacer(Modifier.height(8.dp))
                    Stamp("Check-out", rec.checkOut, rec.checkOutAddress)
                }
            }
        }
    }
}

@Composable
private fun Stamp(label: String, time: String?, address: String?) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$label: ", color = GreyText, style = MaterialTheme.typography.labelMedium)
            Text(
                time?.take(16)?.replace("T", " ") ?: "—",
                color = if (time != null) NavyText else GreyText,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.labelMedium,
            )
        }
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                if (address != null) Icons.Default.LocationOn else Icons.Default.LocationOff,
                contentDescription = null,
                tint = if (address != null) BluePrimary else GreyText,
                modifier = Modifier.size(15.dp),
            )
            Text(
                address ?: "Location not captured",
                color = GreyText,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}
