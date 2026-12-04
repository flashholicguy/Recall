package com.sahilos.recall.feature.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
fun BackupScreen(viewModel: BackupViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsState()
    val history by viewModel.autoBackups.collectAsState()
    val lastAt by viewModel.lastAutoBackupAt.collectAsState()
    val lastFile by viewModel.lastAutoBackupFile.collectAsState()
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

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Backup Guardian", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("V0.3-C • Auto-backup protects your data daily", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // Status card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(status, fontWeight = FontWeight.Medium)
                    Text(
                        if (lastAt == 0L) "Last auto-backup: Never"
                        else "Last auto-backup: ${dateFmt.format(Date(lastAt))}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (lastFile.isNotEmpty()) Text(lastFile, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                }
            }
        }
        // Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
            }
        }
        // History header
        item {
            Text("Auto-Backup History (${history.size} / 5 kept)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
            if (history.isEmpty()) Text("No auto-backups yet. Tap Run Auto-Backup Now.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        // History list - now scrolls with whole screen
        items(history) { file ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(file.name, fontWeight = FontWeight.Medium)
                    Text(
                        "${dateFmt.format(Date(file.timestamp))}  •  ${file.sizeBytes / 1024} KB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Button(
                            onClick = { viewModel.onRestoreAutoBackup(file) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer, contentColor = MaterialTheme.colorScheme.onTertiaryContainer)
                        ) { Text("↩  Restore") }
                        Button(
                            onClick = { viewModel.onDeleteAutoBackup(file) },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer)
                        ) { Text("🗑  Delete") }
                    }
                }
            }
        }
        item { Text("Oldest backups auto-deleted after 5. Export to Files for long-term keep.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
    }
}
