package com.example.fypcompanion.ui.milestones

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
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypcompanion.data.Milestone
import com.example.fypcompanion.reminders.CalendarHelper
import com.example.fypcompanion.util.ProgressCalculator
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

private const val ONE_DAY_MS = 86_400_000L

// The date picker returns midnight UTC, so format in UTC to avoid showing the wrong day.
private fun formatDate(millis: Long): String =
    SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(millis)

@Composable
fun MilestonesScreen(viewModel: MilestoneViewModel = viewModel()) {
    val milestones by viewModel.milestones.collectAsStateWithLifecycle()
    val progress by viewModel.progressPercent.collectAsStateWithLifecycle()
    val overdue by viewModel.overdueCount.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0), // outer Scaffold already handles insets
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add milestone")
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
                text = "Milestones",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            LinearProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "$progress% complete  |  $overdue overdue",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            if (milestones.isEmpty()) {
                Text("No milestones yet. Tap + to add your first one.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(milestones, key = { it.id }) { milestone ->
                        MilestoneRow(
                            milestone = milestone,
                            onToggle = { viewModel.toggleComplete(milestone) },
                            onAddToCalendar = {
                                CalendarHelper.addToCalendar(
                                    context, milestone.title, milestone.description, milestone.dueDate
                                )
                            },
                            onDelete = { viewModel.delete(milestone) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMilestoneDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, description, dueDate ->
                viewModel.addMilestone(title, description, dueDate)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MilestoneRow(
    milestone: Milestone,
    onToggle: () -> Unit,
    onAddToCalendar: () -> Unit,
    onDelete: () -> Unit
) {
    val isOverdue = ProgressCalculator.isOverdue(
        milestone.dueDate, milestone.isComplete, System.currentTimeMillis()
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(checked = milestone.isComplete, onCheckedChange = { onToggle() })
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = milestone.title,
                style = MaterialTheme.typography.titleMedium,
                textDecoration = if (milestone.isComplete) TextDecoration.LineThrough else null
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Overdue is shown with an icon and text as well as colour (accessibility)
                if (isOverdue) {
                    Icon(
                        Icons.Filled.Warning,
                        contentDescription = "Overdue",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
                Text(
                    text = (if (isOverdue) "Overdue: " else "Due: ") + formatDate(milestone.dueDate),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isOverdue) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        IconButton(onClick = onAddToCalendar) {
            Icon(Icons.Filled.DateRange, contentDescription = "Add ${milestone.title} to calendar")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete ${milestone.title}")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddMilestoneDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, description: String, dueDate: Long) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf<Long?>(null) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New milestone") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") }
                )
                OutlinedButton(onClick = { showPicker = true }) {
                    Text(dueDate?.let { "Due: ${formatDate(it)}" } ?: "Pick due date")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && dueDate != null,
                onClick = { onAdd(title, description, dueDate!!) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showPicker) {
        val pickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    // Store the end of the chosen day so a milestone due today is not already overdue
                    dueDate = pickerState.selectedDateMillis?.let { it + ONE_DAY_MS - 1 }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
