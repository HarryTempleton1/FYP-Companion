package com.example.fypcompanion.ui.meetings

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypcompanion.data.Meeting
import com.example.fypcompanion.ui.common.AppDatePickerDialog
import com.example.fypcompanion.ui.common.formatDate

@Composable
fun MeetingsScreen(viewModel: MeetingViewModel = viewModel()) {
    val meetings by viewModel.meetings.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add meeting")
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
                text = "Supervisor meetings",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            if (meetings.isEmpty()) {
                Text("No meetings recorded yet. Tap + to add one.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(meetings, key = { it.id }) { meeting ->
                        MeetingCard(meeting, viewModel)
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMeetingDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { date, location, summary ->
                viewModel.addMeeting(date, location, summary)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MeetingCard(meeting: Meeting, viewModel: MeetingViewModel) {
    val actionPoints by remember(meeting.id) { viewModel.actionPoints(meeting.id) }
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var showAddAction by remember { mutableStateOf(false) }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatDate(meeting.date),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { viewModel.deleteMeeting(meeting) }) {
                    Icon(
                        Icons.Filled.Delete,
                        contentDescription = "Delete meeting on ${formatDate(meeting.date)}"
                    )
                }
            }
            if (meeting.location.isNotBlank()) {
                Text("Location: ${meeting.location}", style = MaterialTheme.typography.bodyMedium)
            }
            if (meeting.summary.isNotBlank()) {
                Text(meeting.summary, style = MaterialTheme.typography.bodyMedium)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            Text("Action points", style = MaterialTheme.typography.labelLarge)
            actionPoints.forEach { point ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = point.isDone, onCheckedChange = { viewModel.toggleActionPoint(point) })
                    Text(
                        text = point.text,
                        modifier = Modifier.weight(1f),
                        textDecoration = if (point.isDone) TextDecoration.LineThrough else null
                    )
                    IconButton(onClick = { viewModel.deleteActionPoint(point) }) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete action point ${point.text}")
                    }
                }
            }
            TextButton(onClick = { showAddAction = true }) { Text("Add action point") }
        }
    }

    if (showAddAction) {
        AddActionPointDialog(
            onDismiss = { showAddAction = false },
            onAdd = { text ->
                viewModel.addActionPoint(meeting.id, text)
                showAddAction = false
            }
        )
    }
}

@Composable
private fun AddMeetingDialog(
    onDismiss: () -> Unit,
    onAdd: (date: Long, location: String, summary: String) -> Unit
) {
    var date by remember { mutableStateOf<Long?>(null) }
    var location by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New meeting") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showPicker = true }) {
                    Text(date?.let { "Date: ${formatDate(it)}" } ?: "Pick meeting date")
                }
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (optional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Summary / feedback") }
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = date != null,
                onClick = { onAdd(date!!, location, summary) }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )

    if (showPicker) {
        AppDatePickerDialog(
            onDismiss = { showPicker = false },
            onDateSelected = {
                date = it
                showPicker = false
            }
        )
    }
}

@Composable
private fun AddActionPointDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New action point") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("What needs doing?") }
            )
        },
        confirmButton = {
            TextButton(enabled = text.isNotBlank(), onClick = { onAdd(text) }) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
