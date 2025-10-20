package com.libro.app.ui.main

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items as listItems
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.Manifest
import android.content.ContentUris
import android.content.pm.PackageManager
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import android.util.Log
import android.app.Activity
import android.provider.Settings
import androidx.core.app.ActivityCompat
import android.os.Build
import android.os.Environment
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import com.libro.app.common.UiState
import com.libro.app.data.local.OfflineBooksManager
import com.libro.app.data.local.ImportedBooksManager
import com.libro.app.ui.pdf.PdfViewerActivity
import androidx.compose.runtime.DisposableEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout

@Composable
fun LibraryBooksScreen(viewModel: LibraryBooksViewModel = hiltViewModel()) {
  val state by viewModel.state.collectAsState()
  val context = LocalContext.current

  LaunchedEffect(Unit) {
    viewModel.load()
  }

  // Hide status bar on this screen as well (in case other screens restore it)
  val activity = (context as? Activity)
  DisposableEffect(Unit) {
    val window = activity?.window
    if (window != null) {
      WindowCompat.setDecorFitsSystemWindows(window, false)
      val controller = WindowInsetsControllerCompat(window, window.decorView)
      controller.systemBarsBehavior =
        WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      controller.hide(WindowInsetsCompat.Type.statusBars())
    }
    onDispose {
      // No-op; global behavior is managed by MainActivity
    }
  }

  val filePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.StartActivityForResult()
  ) { result ->
    if (result.resultCode == android.app.Activity.RESULT_OK) {
      val uri = result.data?.data
      uri?.let {
        // Save to imported list
        ImportedBooksManager.add(context, it)
        val intent = PdfViewerActivity.createIntent(context, it)
        context.startActivity(intent)
      }
    }
  }

  // ...existing code...

  fun openFilePicker() {
    val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
      type = "application/pdf"
      addCategory(Intent.CATEGORY_OPENABLE)
    }
    filePickerLauncher.launch(Intent.createChooser(intent, "Select PDF file"))
  }

  when (val s = state) {
    is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
    is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(s.message) }
    is UiState.Success -> {
      var selectedTab by remember { mutableStateOf(0) }
      val tabs = listOf("Imported From Phone", "Available Offline")

      Column(modifier = Modifier
        .fillMaxSize()
        // Keep content clear of display cutouts (camera notch)
        .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.displayCutout)) {
        // Import button shown on Imported tab only
        TabRow(selectedTabIndex = selectedTab) {
          tabs.forEachIndexed { index, title ->
            Tab(
              selected = selectedTab == index,
              onClick = { selectedTab = index },
              text = { Text(title) }
            )
          }
        }

        when (selectedTab) {
          0 -> ImportedBooksTab(openFilePicker = { openFilePicker() })
          else -> OfflineBooksTab()
        }
      }
    }
    null -> {}
  }
}
