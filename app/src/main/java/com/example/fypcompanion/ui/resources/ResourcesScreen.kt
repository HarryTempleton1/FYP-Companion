package com.example.fypcompanion.ui.resources

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fypcompanion.data.Resource
import com.example.fypcompanion.data.ResourceType
import com.example.fypcompanion.util.UrlHelper

private fun openResource(context: Context, resource: Resource) {
    try {
        val uri = Uri.parse(resource.link)
        val intent = Intent(Intent.ACTION_VIEW)
        if (resource.type == ResourceType.FILE) {
            intent.setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } else {
            intent.data = uri
        }
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No app found to open this resource", Toast.LENGTH_SHORT).show()
    } catch (e: SecurityException) {
        Toast.makeText(context, "Access to this file is no longer available", Toast.LENGTH_SHORT).show()
    }
}

private fun displayName(context: Context, uri: Uri): String? =
    context.contentResolver
        .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

@Composable
fun ResourcesScreen(viewModel: ResourceViewModel = viewModel()) {
    val context = LocalContext.current
    val resources by viewModel.resources.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Add resource")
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
                text = "Resources",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
            if (resources.isEmpty()) {
                Text("No resources yet. Tap + to add a link or a file.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(resources, key = { it.id }) { resource ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(resource.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = if (resource.type == ResourceType.LINK) resource.link else "Uploaded file",
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                TextButton(onClick = { openResource(context, resource) }) { Text("Open") }
                                IconButton(onClick = { viewModel.deleteResource(resource) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete resource ${resource.title}")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddResourceDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, link, type ->
                viewModel.addResource(title, link, type)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddResourceDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, link: String, type: ResourceType) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(ResourceType.LINK) }
    var url by remember { mutableStateOf("") }
    var fileUri by remember { mutableStateOf<Uri?>(null) }
    var fileName by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                // Keep read access to the file after the app is closed
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (e: SecurityException) {
                // Some providers do not offer persistable access; the file may need re-adding later
            }
            fileUri = uri
            fileName = displayName(context, uri)
            if (title.isBlank()) title = fileName ?: ""
        }
    }

    val validInput = title.isNotBlank() && when (type) {
        ResourceType.LINK -> UrlHelper.normalise(url) != null
        ResourceType.FILE -> fileUri != null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New resource") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == ResourceType.LINK,
                        onClick = { type = ResourceType.LINK },
                        label = { Text("Link") }
                    )
                    FilterChip(
                        selected = type == ResourceType.FILE,
                        onClick = { type = ResourceType.FILE },
                        label = { Text("File") }
                    )
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true
                )
                if (type == ResourceType.LINK) {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("Link (URL)") },
                        singleLine = true
                    )
                } else {
                    OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }) {
                        Text(fileName?.let { "File: $it" } ?: "Choose file")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = validInput,
                onClick = {
                    val link = if (type == ResourceType.LINK) UrlHelper.normalise(url) else fileUri?.toString()
                    if (link != null) onAdd(title, link, type)
                }
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
