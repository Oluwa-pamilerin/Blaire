package com.libro.app.ui.main

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun SectionTitle(text: String) {
  Text(
    text = text,
    style = MaterialTheme.typography.titleLarge
  )
}

@Composable
fun ErrorText(message: String) {
  Text(
    text = message,
    color = MaterialTheme.colorScheme.error,
    style = MaterialTheme.typography.bodyMedium
  )
}


