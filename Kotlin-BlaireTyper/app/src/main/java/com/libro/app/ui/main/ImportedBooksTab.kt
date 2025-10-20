package com.libro.app.ui.main

import android.Manifest
import android.app.Activity
import android.content.ContentUris
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.util.Log
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.rememberAsyncImagePainter
import com.libro.app.common.UiState
import com.libro.app.data.local.ImportedBooksManager
import com.libro.app.data.local.UiPreferences
import com.libro.app.ui.pdf.PdfViewerActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ImportedBooksTab(openFilePicker: () -> Unit = {}) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var imported by remember { mutableStateOf(ImportedBooksManager.list(context)) }

  // Simple toggle to show/hide the informational header above the book cards
  // Initialized from preferences so it persists across app restarts
  var showHeader by remember { mutableStateOf(UiPreferences.isImportedHeaderVisible(context)) }

  val TAG = "ImportedBooksTab"
  // ensure we only auto-request once per session
  val autoRequested = remember { mutableStateOf(false) }

  // Permission state — consider READ_EXTERNAL_STORAGE OR MANAGE_EXTERNAL_STORAGE (Android R+)
  var hasPermission by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        || (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager())
    )
  }

  val coroutineScope = rememberCoroutineScope()
  var scanning by remember { mutableStateOf(false) }
  var scanProgress by remember { mutableStateOf(0f) }
  var scanMessage by remember { mutableStateOf("") }

  // Multi-document picker for selecting multiple PDFs
  val multiplePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenMultipleDocuments()
  ) { uris: List<@JvmSuppressWildcards Uri>? ->
    if (uris == null || uris.isEmpty()) return@rememberLauncherForActivityResult
    Log.d(TAG, "multiplePicker selected ${uris.size} uris")
    val ctx = context
    coroutineScope.launch {
      scanning = true
      scanProgress = 0f
      scanMessage = "Importing selected PDFs..."
      val total = uris.size
      var processed = 0
      withContext(Dispatchers.IO) {
        uris.forEach { uri ->
          try {
            try { ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION) } catch (_: Exception) {}
            ImportedBooksManager.add(ctx, uri)
          } catch (ex: Exception) {
            Log.e(TAG, "error importing uri=$uri", ex)
          }
          processed++
          val progress = processed.toFloat() / total.toFloat()
          withContext(Dispatchers.Main) {
            scanProgress = progress
            scanMessage = "Importing $processed of $total"
          }
        }
      }
      imported = ImportedBooksManager.list(ctx)
      scanning = false
      scanProgress = 0f
      scanMessage = ""
      Log.d(TAG, "multiplePicker import complete, processed=$processed, imported=${imported.size}")
    }
  }

  // when permission is requested and granted, we want to automatically start scanning
  val shouldScanOnGrant = remember { mutableStateOf(false) }
  val showSettingsDialog = remember { mutableStateOf(false) }
  val autoOpenSafOnEmptyScan = remember { mutableStateOf(false) }
  val safAutoOpened = remember { mutableStateOf(false) }

  fun startScan() {
    Log.d(TAG, "startScan() called")
    coroutineScope.launch {
      scanning = true
      scanProgress = 0f
      scanMessage = "Scanning device..."
      var processed = 0
      var total = 0
      withContext(Dispatchers.IO) {
        try {
          val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.RELATIVE_PATH,
            MediaStore.MediaColumns.DATA
          )
          val selection = "${MediaStore.Files.FileColumns.MIME_TYPE}=?"
          val selectionArgs = arrayOf("application/pdf")
          val sort = "${MediaStore.Files.FileColumns._ID} DESC"
          val query = context.contentResolver.query(
            MediaStore.Files.getContentUri("external"),
            projection,
            selection,
            selectionArgs,
            sort
          )
          val scannedFolders = mutableSetOf<String>()
          query?.use { cursor ->
            total = cursor.count
            val idIdx = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val nameIdx = cursor.getColumnIndex(MediaStore.MediaColumns.DISPLAY_NAME)
            val relIdx = cursor.getColumnIndex(MediaStore.MediaColumns.RELATIVE_PATH)
            val dataIdx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
            while (cursor.moveToNext()) {
              val id = cursor.getLong(idIdx)
              val contentUri = ContentUris.withAppendedId(MediaStore.Files.getContentUri("external"), id)
              val name = if (nameIdx >= 0) cursor.getString(nameIdx) else null
              val relPath = if (relIdx >= 0) cursor.getString(relIdx) else null
              val dataPath = if (dataIdx >= 0) cursor.getString(dataIdx) else null
              val folder = when {
                !relPath.isNullOrBlank() -> relPath
                !dataPath.isNullOrBlank() -> try { java.io.File(dataPath).parent ?: "unknown" } catch (_: Exception) { "unknown" }
                else -> "unknown"
              }
              scannedFolders.add(folder)
              Log.d(TAG, "MediaStore file: uri=$contentUri name=$name relPath=$relPath data=$dataPath parentFolder=$folder")
              try { ImportedBooksManager.add(context, contentUri) } catch (ex: Exception) { Log.e(TAG, "error importing $contentUri", ex) }
              processed++
              if (total > 0) {
                val progress = processed.toFloat() / total.toFloat()
                withContext(Dispatchers.Main) {
                  scanProgress = progress
                  scanMessage = "Scanning $processed of $total"
                }
              }
            }
          }
          Log.d(TAG, "MediaStore scan visited folders: ${scannedFolders.joinToString(separator = ", ")}")
        } catch (ex: Exception) {
          Log.e(TAG, "scan error", ex)
        }
      }
      imported = ImportedBooksManager.list(context)
      scanning = false
      scanProgress = 0f
      scanMessage = ""
      Log.d(TAG, "scan complete, processed=$processed, list size=${imported.size}")
      if (processed == 0 && imported.isEmpty() && !safAutoOpened.value) {
        safAutoOpened.value = true
        autoOpenSafOnEmptyScan.value = true
        Log.d(TAG, "no files found via MediaStore; will auto-open SAF picker")
      }
    }
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    Log.d(TAG, "permission result callback: granted=$granted")
    val managerGranted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()
    hasPermission = granted || managerGranted
    Log.d(TAG, "isExternalStorageManager=$managerGranted")
    if (hasPermission && shouldScanOnGrant.value) {
      Log.d(TAG, "permission granted and shouldScanOnGrant=true — starting scan")
      shouldScanOnGrant.value = false
      startScan()
    }
    if (!hasPermission) {
      val activity = context as? Activity
      if (activity != null) {
        val canShow = ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.READ_EXTERNAL_STORAGE)
        Log.d(TAG, "shouldShowRequestPermissionRationale=$canShow")
        if (!canShow) {
          Log.d(TAG, "Permission permanently denied - prompting to open settings")
          showSettingsDialog.value = true
        }
      }
    }
  }

  // Small button to hide/show the top section
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 8.dp),
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically
  ) {
    TextButton(onClick = {
      showHeader = !showHeader
      UiPreferences.setImportedHeaderVisible(context, showHeader)
    }) {
      Text(if (showHeader) "Hide top section" else "Show top section")
    }
  }

  // Header section with welcome message and actions (wrapped in a visibility toggle)
  if (showHeader) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
    ) {
      Text(
        text = "Discover and organize your PDF books",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(20.dp))

      // Primary action: Scan device (prominent)
      Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
          containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        onClick = {
          Log.d(TAG, "Primary Scan button clicked, hasPermission=$hasPermission")
          if (!hasPermission) {
            shouldScanOnGrant.value = true
            permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
          } else {
            startScan()
          }
        }
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Scan device",
            modifier = Modifier.size(28.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Scan Device for PDFs",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
              text = "Automatically find all PDF books on your device",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Secondary action: Manual import
      OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { openFilePicker() }
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Icon(
            imageVector = Icons.Default.Add,
            contentDescription = "Import PDF",
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary
          )
          Text(
            text = "Import Single PDF",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }

  fun openManageAllFilesSettings() {
    try {
      val uriPkg = Uri.parse("package:${context.packageName}")
      val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, uriPkg).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      context.startActivity(intent)
    } catch (ex: Exception) {
      val uri = Uri.parse("package:${context.packageName}")
      val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
      context.startActivity(intent)
    }
  }

  LaunchedEffect(Unit) {
    // initial load
    imported = ImportedBooksManager.list(context)
  }

  // SAF folder picker launcher
  val treeLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocumentTree()
  ) { treeUri ->
    if (treeUri != null) {
      Log.d(TAG, "folder tree selected: $treeUri")
      try {
        context.contentResolver.takePersistableUriPermission(treeUri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
      } catch (ex: Exception) {
        Log.e(TAG, "failed to take persistable permission", ex)
      }
      coroutineScope.launch {
        scanning = true
        scanProgress = 0f
        scanMessage = "Scanning folder..."
        val pdfs = mutableListOf<DocumentFile>()
        withContext(Dispatchers.IO) {
          try {
            val root = DocumentFile.fromTreeUri(context, treeUri)
            Log.d(TAG, "SAF root document: ${root?.uri}")
            fun collect(d: DocumentFile?) {
              if (d == null) return
              if (d.isDirectory) {
                d.listFiles().forEach { collect(it) }
              } else {
                val name = d.name ?: ""
                if (name.endsWith(".pdf", true) || (d.type != null && d.type == "application/pdf")) {
                  pdfs.add(d)
                }
              }
            }
            collect(root)
            Log.d(TAG, "SAF collected pdfs count=${pdfs.size}")
          } catch (ex: Exception) {
            Log.e(TAG, "error scanning tree (collect)", ex)
          }
        }
        val total = pdfs.size
        var processed = 0
        withContext(Dispatchers.IO) {
          pdfs.forEach { df ->
            try {
              ImportedBooksManager.add(context, df.uri)
            } catch (ex: Exception) {
              Log.e(TAG, "error importing from DocumentFile: ${df.uri}", ex)
            }
            processed++
            val progress = if (total > 0) processed.toFloat() / total.toFloat() else 0f
            withContext(Dispatchers.Main) {
              scanProgress = progress
              scanMessage = "Scanning $processed of $total"
            }
          }
        }
        imported = ImportedBooksManager.list(context)
        scanning = false
        scanProgress = 0f
        scanMessage = ""
        Log.d(TAG, "SAF scan complete, processed=$processed, imported count=${imported.size}")
      }
    }
  }

  LaunchedEffect(autoOpenSafOnEmptyScan.value) {
    if (autoOpenSafOnEmptyScan.value) {
      Log.d(TAG, "auto-opening SAF picker because MediaStore found no PDFs")
      treeLauncher.launch(null)
      autoOpenSafOnEmptyScan.value = false
    }
  }

  LaunchedEffect(Unit) {
    val managerGranted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && Environment.isExternalStorageManager()
    if (managerGranted) {
      Log.d(TAG, "MANAGE_EXTERNAL_STORAGE already granted; skipping runtime request")
      hasPermission = true
      autoRequested.value = true
    } else if (!hasPermission && !autoRequested.value) {
      Log.d(TAG, "auto-requesting storage permission because Imported tab opened")
      autoRequested.value = true
      permissionLauncher.launch(Manifest.permission.READ_EXTERNAL_STORAGE)
    }
  }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        imported = ImportedBooksManager.list(context)
      }
    }
    val lifecycle = lifecycleOwner.lifecycle
    lifecycle.addObserver(observer)
    onDispose { lifecycle.removeObserver(observer) }
  }

  if (imported.isEmpty()) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(24.dp)
      ) {
        if (scanning) {
          Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
              containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally
            ) {
              CircularProgressIndicator(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(Modifier.height(16.dp))
              Text(
                text = scanMessage.ifBlank { "Scanning your device..." },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(Modifier.height(8.dp))
              LinearProgressIndicator(
                progress = scanProgress,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary
              )
              Spacer(Modifier.height(8.dp))
              Text(
                text = "${(scanProgress * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }

        if (showSettingsDialog.value) {
          AlertDialog(
            onDismissRequest = { showSettingsDialog.value = false },
            confirmButton = {
              TextButton(onClick = {
                showSettingsDialog.value = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                  openManageAllFilesSettings()
                } else {
                  val uri = android.net.Uri.parse("package:${context.packageName}")
                  val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                  context.startActivity(intent)
                }
              }) { Text("Open Settings") }
            },
            dismissButton = {
              TextButton(onClick = { showSettingsDialog.value = false }) { Text("Cancel") }
            },
            title = { Text("Permission Required") },
            text = { Text("Storage permission is required to scan for PDFs. Please enable it in app settings to discover your books automatically.") }
          )
        }
      }
    }
  } else {
    LazyVerticalGrid(
      columns = GridCells.Fixed(2),
      modifier = Modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
          val ctx = context
          gridItems(imported, key = { it.uri.toString() }) { entry ->
            BookGridItem(title = entry.displayName, coverUri = entry.coverUri, onRead = {
              val intent = PdfViewerActivity.createIntent(ctx, entry.uri)
              ctx.startActivity(intent)
            }, onRemove = {
              try {
                ImportedBooksManager.remove(ctx, entry.uri)
                imported = ImportedBooksManager.list(ctx)
              } catch (ex: Exception) {
                Log.e(TAG, "error removing imported entry: ${entry.uri}", ex)
              }
            })
          }
    }
  }
}
