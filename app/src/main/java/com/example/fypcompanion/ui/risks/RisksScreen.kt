package com.example.fypcompanion.ui.risks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypcompanion.data.Risk
import com.example.fypcompanion.data.RiskStatus
import com.example.fypcompanion.util.RiskRating
import com.example.fypcompanion.util.Severity
import kotlin.math.roundToInt

@Composable
fun RisksScreen(viewModel: RiskViewModel = viewModel()) {
    val risks by viewModel.risks.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add risk")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = "Risks",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            if (risks.isEmpty()) {
                Text("No risks logged yet. Tap + to add one.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(risks, key = { it.id }) { risk ->
                        RiskCard(
                            risk = risk,
                            onToggle = { viewModel.toggleStatus(risk) },
                            onDelete = { viewModel.deleteRisk(risk) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddRiskDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, likelihood, impact, mitigation ->
                viewModel.addRisk(title, likelihood, impact, mitigation)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun RiskCard(risk: Risk, onToggle: () -> Unit, onDelete: () -> Unit) {
    val severity = RiskRating.severity(RiskRating.score(risk.likelihood, risk.impact))
    // Severity is shown as a text label as well as colour, so it is not colour-only.
    val severityColor = when (severity) {
        Severity.HIGH -> Color(0xFFB3261E)
        Severity.MEDIUM -> Color(0xFF8A5100)
        Severity.LOW -> Color(0xFF1B6B3A)
    }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = risk.title,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete risk ${risk.title}")
                }
            }
            Text(
                text = "${severity.name} (score ${risk.score}) | Likelihood ${risk.likelihood} x Impact ${risk.impact}",
                style = MaterialTheme.typography.labelLarge,
                color = severityColor
            )
            if (risk.mitigation.isNotBlank()) {
                Text(
                    text = "Mitigation: ${risk.mitigation}",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (risk.status == RiskStatus.OPEN) "Status: Open" else "Status: Mitigated",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onToggle) {
                    Text(if (risk.status == RiskStatus.OPEN) "Mark mitigated" else "Reopen")
                }
            }
        }
    }
}

@Composable
private fun AddRiskDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, likelihood: Int, impact: Int, mitigation: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var likelihood by remember { mutableFloatStateOf(3f) }
    var impact by remember { mutableFloatStateOf(3f) }
    var mitigation by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New risk") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Risk") },
                    singleLine = true
                )
                Text("Likelihood: ${likelihood.roundToInt()} (1 = rare, 5 = almost certain)")
                Slider(value = likelihood, onValueChange = { likelihood = it }, valueRange = 1f..5f, steps = 3)
                Text("Impact: ${impact.roundToInt()} (1 = minor, 5 = severe)")
                Slider(value = impact, onValueChange = { impact = it }, valueRange = 1f..5f, steps = 3)
                OutlinedTextField(
                    value = mitigation,
                    onValueChange = { mitigation = it },
                    label = { Text("Mitigation action") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank(),
                onClick = { onAdd(title, likelihood.roundToInt(), impact.roundToInt(), mitigation) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
