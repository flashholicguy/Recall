package com.sahilos.recall.feature.backup

import android.content.ContentValues
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BackupScreen(viewModel: BackupViewModel = hiltViewModel(), contentPadding: PaddingValues = PaddingValues()) {
    val status by viewModel.status.collectAsState()
    val history by viewModel.autoBackups.collectAsState()
    val trashed by viewModel.trashedBackups.collectAsState()
    val lastAt by viewModel.lastAutoBackupAt.collectAsState()
    val lastFile by viewModel.lastAutoBackupFile.collectAsState()
    val dialog by viewModel.dialog.collectAsState()
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri: Uri? ->
        val bytes = viewModel.getLastBytes() ?: return@rememberLauncherForActivityResult
        if (uri != null) context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
    }
    val importRestoreLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            if (bytes != null) viewModel.onImportAndRestore(bytes)
        }
    }
    val dateFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())

    // FIX 4: Restore popup
    if (dialog != null) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text(if (dialog!!.startsWith("Restoring")) "Restoring..." else "Restore") },
            text = { Text(dialog!!) },
            confirmButton = { TextButton(onClick = { viewModel.dismissDialog() }) { Text("OK") } }
        )
    }

    // FIX 1+3: Fixed header Column + history-only LazyColumn, respects Scaffold padding
    Column(modifier = Modifier.fillMaxSize().padding(contentPadding).padding(16.dp)) {
        Text("Backup Guardian", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("V0.3-D • Auto-backup daily at 2:00 AM • Tap = instant backup", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(status, fontWeight = FontWeight.Medium)
                Text(if (lastAt == 0L) "Last auto-backup: Never" else "Last auto-backup: ${dateFmt.format(Date(lastAt))}", style = MaterialTheme.typography.bodySmall)
                if (lastFile.isNotEmpty()) Text(lastFile, style = MaterialTheme.typography.bodySmall)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
            Button(onClick = { viewModel.onRunAutoBackupNow() }, modifier = Modifier.fillMaxWidth()) { Text("▶  Run Auto-Backup Now") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { viewModel.onCreateBackup() }, modifier = Modifier.weight(1f)) { Text("Create Backup") }
                OutlinedButton(onClick = { exportLauncher.launch("recall-backup.recallbackup") }, modifier = Modifier.weight(1f)) { Text("Export") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { importRestoreLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) { Text("Import & Restore") }
                OutlinedButton(onClick = { viewModel.onVerifyBackup() }, modifier = Modifier.weight(1f)) { Text("Verify") }
            }
            OutlinedButton(onClick = { viewModel.refreshHistory() }, modifier = Modifier.fillMaxWidth()) { Text("↻  Refresh History") }
            Button(onClick = {
                val latest = history.firstOrNull()
                if (latest == null) { Toast.makeText(context, "No auto-backup yet", Toast.LENGTH_SHORT).show() }
                else {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, latest.name)
                        put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Recall")
                    }
                    val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (uri != null) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(java.io.File(latest.path).readBytes()) }
                        Toast.makeText(context, "Saved to Downloads/Recall - survives uninstall", Toast.LENGTH_LONG).show()
                    }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("⬇  Save Latest to Downloads (for phone change)") }
            Text("Local auto-backup = same phone only. Downloads copy = survives uninstall / phone change. Move it to Drive.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text("Auto-Backup History (${history.size} / 5 kept)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
        // ONLY this scrolls
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
            if (history.isEmpty()) {
                item { Text("No auto-backups yet. Tap Run Auto-Backup Now.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(history, key = { it.path }) { file ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(file.name, fontWeight = FontWeight.Medium)
                        Text("${dateFmt.format(Date(file.timestamp))}  •  ${file.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Button(onClick = { viewModel.onRestoreAutoBackup(file) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)) { Text("↩  Restore") }
                            Button(onClick = { viewModel.onDeleteAutoBackup(file) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)) { Text("🗑  Trash") }
                        }
                    }
                }
            }
            if (trashed.isNotEmpty()) {
                item {
                    Text(
                        "Backup Trash (${trashed.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                items(trashed, key = { "trash_${it.path}" }) { file ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(file.name, fontWeight = FontWeight.Medium)
                            Text("${dateFmt.format(Date(file.timestamp))}  •  ${file.sizeBytes / 1024} KB", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(onClick = { viewModel.onRestoreTrashedBackup(file) }, modifier = Modifier.weight(1f)) { Text("Restore") }
                                Button(onClick = { viewModel.onDeleteTrashedBackupPermanently(file) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)) { Text("Delete Forever") }
                            }
                        }
                    }
                }
            }
        }
    }
}
