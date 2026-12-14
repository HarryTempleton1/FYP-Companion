package com.example.fypcompanion.ui.profile

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.fypcompanion.ui.common.AppDatePickerDialog
import com.example.fypcompanion.ui.common.formatDate

@Composable
fun ProfileScreen(viewModel: ProfileViewModel = viewModel()) {
    val context = LocalContext.current
    val project by viewModel.project.collectAsStateWithLifecycle()
    val objectives by viewModel.objectives.collectAsStateWithLifecycle()

    // Keyed on project so the form fills in once the saved profile loads from the database
    var title by remember(project) { mutableStateOf(project?.title ?: "") }
    var description by remember(project) { mutableStateOf(project?.description ?: "") }
    var aims by remember(project) { mutableStateOf(project?.aims ?: "") }
    var supervisor by remember(project) { mutableStateOf(project?.supervisorName ?: "") }
    var startDate by remember(project) { mutableStateOf(project?.startDate) }
    var submissionDate by remember(project) { mutableStateOf(project?.submissionDate) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var newObjective by remember { mutableStateOf("") }

    val start = startDate
    val end = submissionDate
    val datesPresent = start != null && end != null
    val datesValid = start != null && end != null && end >= start

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Project profile",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 16.dp)
        )
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Project title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = aims,
            onValueChange = { aims = it },
            label = { Text("Project aims") },
            minLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = supervisor,
            onValueChange = { supervisor = it },
            label = { Text("Supervisor name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { showStartPicker = true }) {
                Text(start?.let { "Start: ${formatDate(it)}" } ?: "Pick start date")
            }
            OutlinedButton(onClick = { showEndPicker = true }) {
                Text(end?.let { "Submission: ${formatDate(it)}" } ?: "Pick submission date")
            }
        }
        if (datesPresent && !datesValid) {
            Text(
                "The submission date must be on or after the start date.",
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            enabled = title.isNotBlank() && datesValid,
            onClick = {
                if (start != null && end != null) {
                    viewModel.saveProject(title, description, aims, supervisor, start, end)
                    Toast.makeText(context, "Project saved", Toast.LENGTH_SHORT).show()
                }
            }
        ) { Text("Save project") }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Text("Objectives", style = MaterialTheme.typography.titleLarge)
        objectives.forEach { objective ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = objective.isAchieved,
                    onCheckedChange = { viewModel.toggleObjective(objective) }
                )
                Text(
                    text = objective.text,
                    modifier = Modifier.weight(1f),
                    textDecoration = if (objective.isAchieved) TextDecoration.LineThrough else null
                )
                IconButton(onClick = { viewModel.deleteObjective(objective) }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete objective ${objective.text}")
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = newObjective,
                onValueChange = { newObjective = it },
                label = { Text("New objective") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            TextButton(
                enabled = newObjective.isNotBlank(),
                onClick = {
                    viewModel.addObjective(newObjective)
                    newObjective = ""
                }
            ) { Text("Add") }
        }
        Text("", modifier = Modifier.padding(bottom = 16.dp))
    }

    if (showStartPicker) {
        AppDatePickerDialog(
            onDismiss = { showStartPicker = false },
            onDateSelected = {
                startDate = it
                showStartPicker = false
            }
        )
    }
    if (showEndPicker) {
        AppDatePickerDialog(
            onDismiss = { showEndPicker = false },
            onDateSelected = {
                submissionDate = it
                showEndPicker = false
            }
        )
    }
}
