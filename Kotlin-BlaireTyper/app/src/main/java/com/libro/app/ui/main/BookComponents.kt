package com.libro.app.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import coil.compose.rememberAsyncImagePainter

@Composable
fun BookCoverBox(
  coverUri: Any?,
  contentDescription: String?,
  modifier: Modifier = Modifier,
  cornerRadiusTop: Dp = 12.dp
) {
  Box(modifier = modifier) {
    if (coverUri != null) {
      Image(
        painter = rememberAsyncImagePainter(coverUri),
        contentDescription = contentDescription,
        modifier = Modifier.fillMaxSize(),
        contentScale = ContentScale.Crop
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(topStart = cornerRadiusTop, topEnd = cornerRadiusTop)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = Icons.Default.Add,
          contentDescription = "PDF book",
          modifier = Modifier.size(48.dp),
          tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Gradient overlay for readability
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.3f)),
            startY = 0.6f
          )
        )
    )
  }
}

@Composable
fun BookGridItem(
  title: String,
  coverUri: Any?,
  onRead: () -> Unit,
  onRemove: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  Card(modifier = modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 4.dp), shape = RoundedCornerShape(12.dp)) {
    Column(modifier = Modifier.padding(0.dp)) {
      Box(modifier = Modifier.height(160.dp).fillMaxWidth()) {
        BookCoverBox(coverUri = coverUri, contentDescription = title, modifier = Modifier.fillMaxSize())

        // Menu icon shown top-right only when removal is supported
        if (onRemove != null) {
          val menuExpanded = remember { mutableStateOf(false) }
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopEnd) {
            IconButton(onClick = { menuExpanded.value = true }) {
              Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More")
            }
            DropdownMenu(expanded = menuExpanded.value, onDismissRequest = { menuExpanded.value = false }) {
              DropdownMenuItem(text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                  Spacer(Modifier.width(8.dp))
                  Text("Remove")
                }
              }, onClick = {
                menuExpanded.value = false
                onRemove()
              })
            }
          }
        }
      }

      Column(modifier = Modifier.padding(12.dp)) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold, maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          Button(onClick = onRead, modifier = Modifier.fillMaxWidth().height(36.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)) {
            Text("Read", style = MaterialTheme.typography.labelMedium, fontWeight = androidx.compose.ui.text.font.FontWeight.Medium)
          }
        }
      }
    }
  }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String, modifier: Modifier = Modifier) {
  Card(modifier = modifier.fillMaxWidth().padding(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
    Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
      Box(modifier = Modifier.size(80.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
        Icon(imageVector = Icons.Default.Add, contentDescription = title, modifier = Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
      }
      Spacer(Modifier.height(20.dp))
      Text(text = title, style = MaterialTheme.typography.headlineSmall, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
      Spacer(Modifier.height(8.dp))
      Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
  }
}
