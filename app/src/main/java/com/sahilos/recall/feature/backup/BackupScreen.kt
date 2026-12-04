package com.sahilos.recall.feature.backup

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun BackupScreen(viewModel: BackupViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsState()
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
        Text("Backup Guardian V0.2")
        Text(status)
        Button(onClick = { viewModel.onCreateBackup() }) { Text("Create Backup") }
        Button(onClick = { viewModel.onTestAutoBackup() }) { Text("TEST Auto-Backup") }
        Button(onClick = { exportLauncher.launch("recall-backup.recallbackup") }) { Text("Export to Files") }
        Button(onClick = { importRestoreLauncher.launch(arrayOf("*/*")) }) { Text("Import & Restore Backup") }
        Button(onClick = { viewModel.onVerifyBackup() }) { Text("Verify Backup") }
    }
}
