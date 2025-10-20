package com.libro.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.ui.geometry.Offset
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URL
import kotlin.math.min
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest

private object UiSpec {
  val outerHorizontalPadding = 16.dp
  val rowItemSpacing = 12.dp
  val cardCornerRadius = 12.dp
  val imageCornerRadius = 8.dp
  val bookCardWidth = 150.dp
  val bookCardHeight = 225.dp
  val advertCardWidth = 300.dp
}

// Function to extract prominent color from image URL
suspend fun extractProminentColor(imageUrl: String?): Color? {
  if (imageUrl.isNullOrBlank()) return null
  
  return try {
    withContext(Dispatchers.IO) {
      val url = URL(imageUrl)
      val bitmap = BitmapFactory.decodeStream(url.openConnection().getInputStream())
      if (bitmap != null) {
        // Sample pixels from the center of the image
        val width = bitmap.width
        val height = bitmap.height
        val centerX = width / 2
        val centerY = height / 2
        val sampleSize = min(width, height) / 4
        
        var totalR = 0
        var totalG = 0
        var totalB = 0
        var pixelCount = 0
        
        for (x in (centerX - sampleSize/2) until (centerX + sampleSize/2)) {
          for (y in (centerY - sampleSize/2) until (centerY + sampleSize/2)) {
            if (x in 0 until width && y in 0 until height) {
              val pixel = bitmap.getPixel(x, y)
              totalR += android.graphics.Color.red(pixel)
              totalG += android.graphics.Color.green(pixel)
              totalB += android.graphics.Color.blue(pixel)
              pixelCount++
            }
          }
        }
        
        if (pixelCount > 0) {
          val avgR = totalR / pixelCount
          val avgG = totalG / pixelCount
          val avgB = totalB / pixelCount
          Color(avgR, avgG, avgB)
        } else {
          null
        }
      } else {
        null
      }
    }
  } catch (e: Exception) {
    null
  }
}

@Composable
fun RenderGenreChips(genres: List<String>, onClick: (String) -> Unit = {}) {
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(genres) { g ->
      AssistChip(onClick = { onClick(g) }, label = { Text(g) })
    }
  }
}

@Composable
fun HorizontalBookList(books: List<HomeBook>, onBookClick: (HomeBook) -> Unit = {}) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = UiSpec.outerHorizontalPadding - 8.dp),
    horizontalArrangement = Arrangement.spacedBy(UiSpec.rowItemSpacing)
  ) {
    items(books) { book ->
      BookCard(title = book.title, coverUrl = book.coverImgFront, onClick = {
        onBookClick(book)
      })
    }
  }
}

@Composable
fun BookCard(title: String, coverUrl: String?, onClick: () -> Unit = {}) {
  Card(
    modifier = Modifier
      .width(UiSpec.bookCardWidth)
      .height(UiSpec.bookCardHeight)
      .clickable { onClick() },
    colors = CardDefaults.cardColors(
      containerColor = Color.Transparent
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp), // ✅ Remove elevation/shadow
    shape = RoundedCornerShape(UiSpec.cardCornerRadius)
  ) {
    // Remove Column wrapper and let image fill the entire card
    LoadNetworkImage(
      url = coverUrl,
      contentDescription = title,
      modifier = Modifier
        .fillMaxWidth()
        .height(UiSpec.bookCardHeight) // ✅ Fill entire card height
        .clip(RoundedCornerShape(UiSpec.imageCornerRadius)),
      placeholderText = title
    )
  }
}

@Composable
fun AdvertCarousel(items: List<AdvertItem>) {
  LazyRow(
    contentPadding = PaddingValues(horizontal = UiSpec.outerHorizontalPadding - 8.dp),
    horizontalArrangement = Arrangement.spacedBy(UiSpec.rowItemSpacing)
  ) {
    items(items) { ad ->
      AdvertCard(item = ad)
    }
  }
}



@Composable
fun AdvertCard(item: AdvertItem) {
  val shape = RoundedCornerShape(14.dp)
  var prominentColor by remember { mutableStateOf<Color?>(null) }
  
  // Extract prominent color from profile image
  LaunchedEffect(item.profileImage) {
    prominentColor = extractProminentColor(item.profileImage)
  }
  
  Card(
    shape = shape,
    colors = CardDefaults.cardColors(),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier
      .width(UiSpec.advertCardWidth)
      .padding(12.dp)) {
      // Header visuals similar to web adverts: wide cover with solid color background
      Box(modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(shape)
        .background(
          color = prominentColor ?: MaterialTheme.colorScheme.surfaceVariant
        )) {
        // Profile image overlay in the center
        if (!item.profileImage.isNullOrBlank()) {
          LoadNetworkImage(
            url = item.profileImage,
            contentDescription = null,
            modifier = Modifier
              .align(Alignment.Center)
              .size(80.dp)
              .clip(CircleShape)
              .border(3.dp, Color.White, CircleShape),
            contentScale = ContentScale.Crop,
            placeholderText = ""
          )
        }
      }

      Text(
        text = item.title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(top = 10.dp)
      )

      if (item.description.isNotBlank()) {
        Text(
          text = item.description,
          style = MaterialTheme.typography.bodyMedium,
          maxLines = 3,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.padding(top = 4.dp)
        )
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(top = 8.dp)
      ) {
        val badge = when (item.type.lowercase()) {
          "author" -> "Author of the Week"
          "book" -> "Book of the Week"
          else -> "Sponsored"
        }
        Box(
          modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
          Text(text = badge, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSecondaryContainer)
        }
        Spacer(modifier = Modifier.width(8.dp))
      }
    }
  }
}
@Composable
fun LoadNetworkImage(
  url: String?,
  contentDescription: String?,
  modifier: Modifier,
  placeholderText: String,
  contentScale: ContentScale = ContentScale.Crop
) {
  if (!url.isNullOrBlank()) {
    val context = LocalContext.current
    val request = remember(url) {
      ImageRequest.Builder(context)
        .data(url)
        .crossfade(true)
        .build()
    }
    val painter = rememberAsyncImagePainter(model = request)

    Box(modifier = modifier) {
      // Background placeholder that shows while image is loading
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(UiSpec.imageCornerRadius)
          ),
        contentAlignment = Alignment.Center
      ) {
        if (placeholderText.isNotBlank()) {
          Text(
            text = placeholderText,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }

      // Actual image
      androidx.compose.foundation.Image(
        painter = painter,
        contentDescription = contentDescription,
        contentScale = contentScale,
        modifier = Modifier.matchParentSize()
      )
    }
  } else {
    // Fallback when no URL is provided
    Box(
      modifier = modifier.background(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(UiSpec.imageCornerRadius)
      ),
      contentAlignment = Alignment.Center
    ) {
      if (placeholderText.isNotBlank()) {
        Text(
          text = placeholderText,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

// Skeleton Components are provided in Skeletons.kt (shimmerAlpha, shimmerBrush)

@Composable
fun AdvertSkeletonCard() {
  val alpha = shimmerAlpha()
  val shape = RoundedCornerShape(14.dp)
  
  Card(
    shape = shape,
    colors = CardDefaults.cardColors(),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier
      .width(UiSpec.advertCardWidth)
      .padding(12.dp)) {
      
      // Header skeleton - matches the cover area
      Box(modifier = Modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .clip(shape)
        .background(shimmerBrush(), shape)
        .alpha(alpha)) {
        
        // Center circle skeleton for profile image
        Box(modifier = Modifier
          .align(Alignment.Center)
          .size(80.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surface)
          .alpha(alpha * 0.7f))
      }

      // Title skeleton
      Box(
        modifier = Modifier
          .padding(top = 10.dp)
          .height(20.dp)
          .fillMaxWidth(0.8f)
          .clip(RoundedCornerShape(4.dp))
          .background(shimmerBrush(), RoundedCornerShape(4.dp))
          .alpha(alpha)
      )

      // Description skeleton - 3 lines
      repeat(3) { index ->
        Box(
          modifier = Modifier
            .padding(top = if (index == 0) 4.dp else 2.dp)
            .height(14.dp)
            .fillMaxWidth(if (index == 2) 0.6f else 1f)
            .clip(RoundedCornerShape(4.dp))
            .background(shimmerBrush(), RoundedCornerShape(4.dp))
            .alpha(alpha)
        )
      }

      // Badge skeleton
      Box(
        modifier = Modifier
          .padding(top = 8.dp)
          .height(28.dp)
          .width(120.dp)
          .clip(RoundedCornerShape(24.dp))
          .background(shimmerBrush(), RoundedCornerShape(24.dp))
          .alpha(alpha)
      )
    }
  }
}

@Composable
fun AdvertSkeletonRow() {
  LazyRow(
    contentPadding = PaddingValues(horizontal = UiSpec.outerHorizontalPadding - 8.dp),
    horizontalArrangement = Arrangement.spacedBy(UiSpec.rowItemSpacing)
  ) {
    items(3) {
      AdvertSkeletonCard()
    }
  }
}