package com.libro.app.ui.main

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.libro.app.MainActivity

@Composable
fun VersionInfoDialog(
  isVisible: Boolean,
  onDismiss: () -> Unit,
  versionInfo: String
) {
  if (isVisible) {
    AlertDialog(
      onDismissRequest = onDismiss,
      title = { Text("App Version Information") },
      text = {
        Text(
          text = versionInfo,
          style = MaterialTheme.typography.bodyMedium
        )
      },
      confirmButton = {
        Button(onClick = {
          MainActivity.instance?.forceCheckForUpdate()
          onDismiss()
        }) {
          Text("Check for Updates")
        }
      },
      dismissButton = {
        TextButton(onClick = onDismiss) {
          Text("Close")
        }
      }
    )
  }
}


