package com.libro.app.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.libro.app.data.local.OfflineBooksManager
import com.libro.app.data.local.UiPreferences

@Composable
fun OfflineBooksTab() {
  val context = LocalContext.current
  val offlineBooks = remember { OfflineBooksManager.listOfflineBooks(context) }
  // Load saved value so it persists across app restarts
  var showHeader by remember { mutableStateOf(UiPreferences.isOfflineHeaderVisible(context)) }

  Column(modifier = Modifier.fillMaxSize()) {
    // A small button to hide/show the top section for a cleaner view if desired
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
      TextButton(onClick = {
        showHeader = !showHeader
        // Save the new value immediately so it is remembered next time
        UiPreferences.setOfflineHeaderVisible(context, showHeader)
      }) { Text(if (showHeader) "Hide top section" else "Show top section") }
    }

    if (showHeader) {
      Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Text(text = "Books you've recently opened", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
    }

    if (offlineBooks.isEmpty()) {
      Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
        EmptyStateCard(title = "No recent books", subtitle = "Books you open will appear here for quick access")
      }
    } else {
      val ctx = context
      LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        gridItems(offlineBooks, key = { it.bookUuid }) { entry ->
          BookGridItem(title = entry.title ?: "Book ${'$'}{entry.bookUuid}", coverUri = entry.coverImgFront, onRead = {
            val intent = com.libro.app.ui.pdf.PdfViewerActivity.createIntent(ctx, entry.uri)
            ctx.startActivity(intent)
          }, onRemove = null)
        }
      }
    }
  }
}
