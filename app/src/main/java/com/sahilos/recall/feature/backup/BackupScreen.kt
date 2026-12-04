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
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Backup Guardian V0.3-C")
        Text(if (lastAt == 0L) "Last auto-backup: Never" else "Last auto-backup: " + SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(lastAt)) + " • " + lastFile)
        Text(status)
        Button(onClick = { viewModel.onCreateBackup() }) { Text("Create Backup") }
        Button(onClick = { viewModel.onRunAutoBackupNow() }) { Text("Run Auto-Backup Now") }
        Button(onClick = { exportLauncher.launch("recall-backup.recallbackup") }) { Text("Export to Files") }
        Button(onClick = { importRestoreLauncher.launch(arrayOf("*/*")) }) { Text("Import & Restore Backup") }
        Button(onClick = { viewModel.onVerifyBackup() }) { Text("Verify Backup") }
        Button(onClick = { viewModel.refreshHistory() }) { Text("Refresh History") }
        Text("Auto-Backup History (${history.size} / 5 kept)")
        if (history.isEmpty()) {
            Text("No auto-backups yet. They appear daily, or after Create Backup + auto run.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().weight(1f)) {
                items(history) { file ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(file.name)
                            Text(SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(file.timestamp)) + "  •  " + (file.sizeBytes / 1024) + " KB")
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { viewModel.onRestoreAutoBackup(file) }) { Text("Restore") }
                                TextButton(onClick = { viewModel.onDeleteAutoBackup(file) }) { Text("Delete") }
                            }
                        }
                    }
                }
            }
        }
    }
}
