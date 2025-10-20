package com.libro.app.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

@Composable
fun shimmerAlpha(): Float {
  val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
  val alpha by transition.animateFloat(
    initialValue = 0.3f,
    targetValue = 0.7f,
    animationSpec = infiniteRepeatable(animation = tween(durationMillis = 900), repeatMode = RepeatMode.Reverse),
    label = "skeleton_alpha"
  )
  return alpha
}

@Composable
fun shimmerBrush(): Brush {
  val transition = rememberInfiniteTransition(label = "skeleton_shimmer_brush")
  val shiftX by transition.animateFloat(
    initialValue = 0f,
    targetValue = 400f,
    animationSpec = infiniteRepeatable(animation = tween(durationMillis = 1400), repeatMode = RepeatMode.Restart),
    label = "skeleton_shiftX"
  )
  val base = MaterialTheme.colorScheme.surfaceVariant
  val colors = listOf(
    base.copy(alpha = 0.6f),
    base.copy(alpha = 0.85f),
    base.copy(alpha = 0.6f)
  )
  return Brush.linearGradient(
    colors = colors,
    start = Offset(shiftX, 0f),
    end = Offset(shiftX + 200f, 0f)
  )
}

@Composable
fun GenresSkeletonRow() {
  val alpha = shimmerAlpha()
  LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
    items(8) {
      Box(
        modifier = Modifier
          .height(36.dp)
          .padding(vertical = 4.dp)
          .background(shimmerBrush(), RoundedCornerShape(18.dp))
          .alpha(alpha)
          .padding(horizontal = 40.dp)
      )
    }
  }
}

@Composable
fun BooksSkeletonRow() {
  val alpha = shimmerAlpha()
  LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    items(6) {
      Column(
        modifier = Modifier.width(120.dp)
      ) {
        Box(
          modifier = Modifier
            .height(170.dp)
            .fillMaxWidth()
            .background(shimmerBrush(), RoundedCornerShape(12.dp))
            .alpha(alpha)
        )
        Box(
          modifier = Modifier
            .padding(top = 8.dp)
            .height(14.dp)
            .fillMaxWidth(0.9f)
            .background(shimmerBrush(), RoundedCornerShape(6.dp))
            .alpha(alpha)
        )
        Box(
          modifier = Modifier
            .padding(top = 6.dp)
            .height(12.dp)
            .fillMaxWidth(0.6f)
            .background(shimmerBrush(), RoundedCornerShape(6.dp))
            .alpha(alpha)
        )
      }
    }
  }
}


