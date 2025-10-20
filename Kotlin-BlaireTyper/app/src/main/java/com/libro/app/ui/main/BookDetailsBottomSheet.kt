package com.libro.app.ui.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.LaunchedEffect
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Log
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
fun BookDetailsBottomSheet(
  book: HomeBook,
  onReadClick: (String) -> Unit,
  onListenClick: (String) -> Unit,
  onDismiss: () -> Unit
) {
  val density = LocalDensity.current
  val screenHeight = density.run { 800.dp }

  var isAboutExpanded by remember { mutableStateOf(false) }

  // Pre-measure and prepare any derived values off the main thread if needed (no heavy I/O here)
  LaunchedEffect(book.coverImgFront) {
    // Nothing blocking here; we only log for diagnostics to ensure no work happens on main
    Log.d("BookDetailsBottomSheet", "Showing details for: ${book.title}")
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxWidth()
      .height(screenHeight)
      .padding(16.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        Card(
          modifier = Modifier
            .size(120.dp),
          shape = RoundedCornerShape(8.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
          LoadNetworkImage(
            url = book.coverImgFront,
            contentDescription = book.title,
            modifier = Modifier.fillMaxSize(),
            placeholderText = book.title,
            contentScale = ContentScale.Crop
          )
        }

        Column(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = book.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
          )

          if (!book.authorFirstname.isNullOrBlank() || !book.authorLastname.isNullOrBlank()) {
            Text(
              text = "${book.authorFirstname ?: ""} ${book.authorLastname ?: ""}".trim(),
              style = MaterialTheme.typography.bodyLarge,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              if (book.bookUuid != null) {
                Button(
                  onClick = { onReadClick(book.bookUuid) },
                  modifier = Modifier.height(36.dp),
                  shape = RoundedCornerShape(20.dp)
                ) {
                  Text(
                    text = "Read",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
              if (book.hasVoicebook == true && book.bookUuid != null) {
                Button(
                  onClick = { onListenClick(book.bookUuid) },
                  modifier = Modifier.height(36.dp),
                  shape = RoundedCornerShape(20.dp)
                ) {
                  Text(
                    text = "Listen",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                  )
                }
              }
            }
          }
        }
      }
    }

    item { Spacer(modifier = Modifier.height(16.dp)) }

    if (!book.aboutBook.isNullOrBlank()) {
      item {
        Column {
          Text(
            text = "About",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
          )

          Spacer(modifier = Modifier.height(8.dp))

          val aboutText = book.aboutBook
          val shouldTruncate = aboutText.length > 200
          val displayText = if (shouldTruncate && !isAboutExpanded) {
            aboutText.take(200) + "..."
          } else {
            aboutText
          }

          Text(
            text = displayText,
            style = MaterialTheme.typography.bodyMedium,
            lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4
          )

          if (shouldTruncate) {
            Text(
              text = if (isAboutExpanded) "Show less" else "See more",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.clickable { isAboutExpanded = !isAboutExpanded }
            )
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    if (!book.tags.isNullOrBlank()) {
      item {
        Column {
          Text(
            text = "Tags",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
          )

          Spacer(modifier = Modifier.height(8.dp))

          val tagList = book.tags.split(",").map { it.trim() }.filter { it.isNotBlank() }
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            items(tagList) { tag ->
              AssistChip(
                onClick = { },
                label = { Text(tag) }
              )
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(16.dp)) }
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Button(
          onClick = {
            book.bookUuid?.let { onReadClick(it) }
          },
          modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
        ) {
          Text(
            text = "Read",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
          )
        }
        if (book.hasVoicebook == true) {
          Button(
            onClick = {
              book.bookUuid?.let { onListenClick(it) }
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
          ) {
            Text(
              text = "Listen",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.SemiBold
            )
          }
        }
      }
    }
  }
}


