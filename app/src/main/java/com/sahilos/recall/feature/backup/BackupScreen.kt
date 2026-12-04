package com.sahilos.recall.feature.backup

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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun BackupScreen(viewModel: BackupViewModel = hiltViewModel()) {
    val status by viewModel.status.collectAsState()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Backup Guardian V0.2")
        Text(status)
        Button(onClick = { viewModel.onCreateBackup() }) { Text("Create Backup") }
        Button(onClick = { viewModel.onVerifyBackup() }) { Text("Verify Backup") }
    }
}
