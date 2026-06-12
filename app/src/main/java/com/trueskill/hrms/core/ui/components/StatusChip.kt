package com.trueskill.hrms.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.trueskill.hrms.core.ui.theme.StatusApproved
import com.trueskill.hrms.core.ui.theme.StatusInProgress
import com.trueskill.hrms.core.ui.theme.StatusNotDone
import com.trueskill.hrms.core.ui.theme.StatusRejected

/** Colored status pill used across Leaves, Tasks, Attendance. */
@Composable
fun StatusChip(text: String, modifier: Modifier = Modifier) {
    val color = when (text.uppercase()) {
        "APPROVED", "PRESENT", "COMPLETED" -> StatusApproved
        "REJECTED", "ABSENT" -> StatusRejected
        "IN PROGRESS", "IN_PROGRESS", "APPLIED", "PENDING" -> StatusInProgress
        "NOT DONE", "NOT_DONE", "HALF DAY", "HALF_DAY" -> StatusNotDone
        else -> StatusInProgress
    }
    Text(
        text = text.replace('_', ' '),
        color = color,
        style = MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    )
}
