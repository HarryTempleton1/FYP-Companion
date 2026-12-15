package com.example.fypcompanion.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypcompanion.ui.common.formatDate

@Composable
fun DashboardScreen(
    onOpenProfile: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = state.projectTitle ?: "Final Year Project Companion",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp)
        )

        if (state.projectTitle == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Set up your project to see its countdown and progress here.")
                    Button(onClick = onOpenProfile) { Text("Create project profile") }
                }
            }
        }

        state.daysToSubmission?.let { days ->
            Text(
                text = if (days >= 0) "$days days to submission" else "Submission date has passed",
                style = MaterialTheme.typography.titleMedium
            )
        }

        // Overall progress
        Card(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(
                        progress = { state.progressPercent / 100f },
                        modifier = Modifier.size(96.dp),
                        strokeWidth = 10.dp
                    )
                    Text("${state.progressPercent}%", style = MaterialTheme.typography.titleLarge)
                }
                Column {
                    Text("Overall progress", style = MaterialTheme.typography.titleMedium)
                    Text("Based on completed milestones", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Completed and overdue counts
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Completed", style = MaterialTheme.typography.labelLarge)
                    Text(
                        "${state.completedMilestones} / ${state.totalMilestones}",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
            Card(modifier = Modifier.weight(1f)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (state.overdueMilestones > 0) {
                            Icon(
                                Icons.Filled.Warning,
                                contentDescription = "Warning",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                        Text("Overdue", style = MaterialTheme.typography.labelLarge)
                    }
                    Text(
                        "${state.overdueMilestones}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (state.overdueMilestones > 0) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Next milestone
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Next milestone", style = MaterialTheme.typography.labelLarge)
                val next = state.nextMilestone
                if (next == null) {
                    Text("No upcoming milestones", style = MaterialTheme.typography.bodyLarge)
                } else {
                    Text(next.title, style = MaterialTheme.typography.titleMedium)
                    Text("Due ${formatDate(next.dueDate)}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        // Open risks by severity
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Open risks by severity", style = MaterialTheme.typography.labelLarge)
                RiskBarChart(state.highRisks, state.mediumRisks, state.lowRisks)
            }
        }
        Box(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun RiskBarChart(high: Int, medium: Int, low: Int) {
    val max = maxOf(high, medium, low, 1)
    val maxBarHeight = 100.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Open risks: $high high, $medium medium, $low low" },
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        RiskBar("High", high, Color(0xFFB3261E), maxBarHeight * (high.toFloat() / max))
        RiskBar("Medium", medium, Color(0xFF8A5100), maxBarHeight * (medium.toFloat() / max))
        RiskBar("Low", low, Color(0xFF1B6B3A), maxBarHeight * (low.toFloat() / max))
    }
}

@Composable
private fun RiskBar(label: String, count: Int, color: Color, barHeight: Dp) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$count", style = MaterialTheme.typography.labelLarge)
        Box(
            modifier = Modifier
                .width(48.dp)
                .height(maxOf(barHeight, 4.dp))
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}
