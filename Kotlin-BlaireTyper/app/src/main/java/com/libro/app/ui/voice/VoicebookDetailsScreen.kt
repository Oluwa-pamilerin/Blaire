package com.libro.app.ui.voice

import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.libro.app.ui.main.HomeBook
import com.libro.app.data.model.Episode
import com.libro.app.services.AudioService
import com.libro.app.ui.main.VoiceBookViewModel
import androidx.compose.runtime.DisposableEffect
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout

// Helper to start service foreground on O+ or background on older
private fun startServiceCompat(context: android.content.Context, intent: android.content.Intent) {
    if (android.os.Build.VERSION.SDK_INT >= 26) {
        context.startForegroundService(intent)
    } else {
        context.startService(intent)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoicebookDetailsScreen(
    bookUuid: String,
    onBack: () -> Unit,
    viewModel: VoiceBookViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    
    // Debug UI state changes
    LaunchedEffect(uiState.selectedEpisode) {
        android.util.Log.d("VoicebookDetailsScreen", "UI State changed - selectedEpisode: ${uiState.selectedEpisode?.playlistNumber}")
    }
    
    // Request permissions for Android 13+ and 14+
    val requestNotifications = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    val requestMediaPlayback = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    
    LaunchedEffect(Unit) {
        // Request POST_NOTIFICATIONS for Android 13+
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotifications.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        
        // Request FOREGROUND_SERVICE_MEDIA_PLAYBACK for Android 14+
        if (android.os.Build.VERSION.SDK_INT >= 34) {
            val granted = androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestMediaPlayback.launch(android.Manifest.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK)
            }
        }
        
        // Fetch episodes directly for the provided book UUID
        viewModel.loadEpisodes(bookUuid)
    }
    
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val showSheet = uiState.selectedEpisode != null

    if (showSheet && uiState.selectedEpisode != null) {
        ModalBottomSheet(
            onDismissRequest = { viewModel.deselectEpisode() },
            sheetState = sheetState,
            dragHandle = {}
        ) {
            // Full-height content
            Box(modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .padding(16.dp)) {
                AudioPlayerCard(
                    episode = uiState.selectedEpisode!!,
                    audioUrl = uiState.selectedEpisode!!.audioUrl
                )
            }
        }
    }

    // Hide status bar on this screen as well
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
        onDispose { }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // Keep content below the cutout safely
            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.displayCutout)
            .padding(16.dp)
    ) {
        // Header with back button
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            IconButton(onClick = onBack) {
                Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
            Text(
                text = "Voicebook Details",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            
            uiState.error != null -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = uiState.error ?: "Unknown error",
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
            
            uiState.episodes.isNotEmpty() -> {
                val displayBook = uiState.selectedBook ?: com.libro.app.ui.main.HomeBook(
                    bookUuid = bookUuid,
                    title = "Voicebook",
                    coverImgFront = null,
                    aboutBook = null,
                    authorFirstname = null,
                    authorLastname = null,
                    rating = null,
                    tags = null,
                    hasVoicebook = true,
                    format = null
                )
                EpisodePlayerContent(
                    book = displayBook,
                    episodes = uiState.episodes,
                    selectedEpisode = uiState.selectedEpisode,
                    onEpisodeSelected = viewModel::selectEpisode,
                    onBackPressed = viewModel::clearSelection
                )
            }
            
            else -> {
                Text(
                    text = "Loading voicebook details...",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun EpisodePlayerContent(
    book: HomeBook,
    episodes: List<Episode>,
    selectedEpisode: Episode?,
    onEpisodeSelected: (Episode) -> Unit,
    onBackPressed: () -> Unit
) {
    Column {
        // Book header
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (book.coverImgFront != null) {
                    AsyncImage(
                        model = book.coverImgFront,
                        contentDescription = book.title,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "No cover",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = book.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${episodes.size} episodes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Episodes list
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(episodes) { episode ->
                EpisodeCard(
                    episode = episode,
                    isSelected = episode == selectedEpisode,
                    onClick = { onEpisodeSelected(episode) }
                )
            }
        }
        
        // Player UI moved to a modal bottom sheet; keep list visible beneath.
    }
}

@Composable
fun EpisodeCard(
    episode: Episode,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { 
                android.util.Log.d("EpisodeCard", "Episode ${episode.playlistNumber} clicked - URL: ${episode.audioUrl}")
                onClick() 
            },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer 
                           else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = episode.playlistNumber.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer 
                       else MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .background(
                        color = if (isSelected) MaterialTheme.colorScheme.primary 
                               else MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Episode ${episode.playlistNumber}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Pages ${episode.pagesConverted}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            
            if (episode.isListened) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Listened",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AudioPlayerCard(
    episode: Episode,
    audioUrl: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Now Playing: Episode ${episode.playlistNumber}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Pages ${episode.pagesConverted}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Use the existing audio player component
            AudioPlayer(url = audioUrl)
        }
    }
}

@Composable
fun AudioPlayer(url: String) {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableStateOf(0) }
    var positionMs by remember { mutableStateOf(0) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var bufferedPercent by remember { mutableStateOf(0) }
    var isUserSeeking by remember { mutableStateOf(false) }
    var userSeekPosition by remember { mutableStateOf(0f) }

    // Service binding
    var audioService by remember { mutableStateOf<AudioService?>(null) }
    val connection = remember {
        object : android.content.ServiceConnection {
            override fun onServiceConnected(name: android.content.ComponentName?, service: IBinder?) {
                val binder = service as? AudioService.LocalBinder
                audioService = binder?.getService()
            }
            override fun onServiceDisconnected(name: android.content.ComponentName?) {
                audioService = null
            }
        }
    }

    DisposableEffect(Unit) {
        val intent = Intent(context, AudioService::class.java)
        context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        onDispose {
            try { context.unbindService(connection) } catch (_: Exception) {}
        }
    }

    // Auto-play when URL changes
    LaunchedEffect(url) {
        val svc = audioService
        if (svc != null && url.isNotEmpty()) {
            // Stop any current playback
            svc.stopSelfSafely()
            // Start new playback
            startServiceCompat(
                context,
                Intent(context, AudioService::class.java)
                    .setAction(AudioService.ACTION_PLAY)
                    .putExtra(AudioService.EXTRA_URL, url)
            )
            svc.play(url)
        }
    }

    // Poll progress and buffering from service
    LaunchedEffect(audioService) {
        while (true) {
            val svc = audioService
            if (svc != null) {
                isPrepared = svc.getIsPrepared()
                isPlaying = svc.getIsPlaying()
                bufferedPercent = svc.getBufferedPercent()
                durationMs = svc.getDuration()
                if (!isUserSeeking) positionMs = svc.getCurrentPosition()
            }
            kotlinx.coroutines.delay(250)
        }
    }

    fun formatMs(ms: Int): String {
        val totalSec = (ms / 1000).coerceAtLeast(0)
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format("%d:%02d", m, s)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        error?.let { Text("$it", color = Color.Red) }

        // Show loading state and how much is loaded
        if (!isPrepared) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Preparing...")
                Text("${bufferedPercent}%")
            }
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(), 
                progress = { bufferedPercent / 100f }
            )
        } else if (!isPlaying && bufferedPercent in 0..99) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Buffered")
                Text("${bufferedPercent}%")
            }
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(), 
                progress = { bufferedPercent / 100f }
            )
        }

        val sliderValue = if (isUserSeeking) userSeekPosition else positionMs.toFloat()
        Slider(
            value = sliderValue,
            onValueChange = { v ->
                isUserSeeking = true
                userSeekPosition = v
            },
            valueRange = 0f..durationMs.toFloat(),
            enabled = isPrepared,
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatMs(sliderValue.toInt()))
            Text("-" + formatMs((durationMs - sliderValue.toInt()).coerceAtLeast(0)))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = {
                val svc = audioService ?: return@Button
                val newPos = (svc.getCurrentPosition() - 15_000).coerceAtLeast(0)
                svc.seekTo(newPos)
                positionMs = newPos
            }, enabled = isPrepared) { Text("-15s") }

            if (!isPlaying) {
                Button(onClick = {
                    val svc = audioService ?: return@Button
                    context.startForegroundService(
                        Intent(context, AudioService::class.java)
                            .setAction(AudioService.ACTION_PLAY)
                            .putExtra(AudioService.EXTRA_URL, url)
                    )
                    svc.play(url)
                    if (isUserSeeking) {
                        svc.seekTo(userSeekPosition.toInt())
                        isUserSeeking = false
                    }
                }, enabled = true) { Text("Play") }
            } else {
                Button(onClick = {
                    audioService?.pause()
                    context.startService(Intent(context, AudioService::class.java).setAction(AudioService.ACTION_PAUSE))
                }, enabled = isPrepared) { Text("Pause") }
            }

            Button(onClick = {
                val svc = audioService ?: return@Button
                val newPos = (svc.getCurrentPosition() + 30_000).coerceAtMost(durationMs)
                svc.seekTo(newPos)
                positionMs = newPos
            }, enabled = isPrepared) { Text("+30s") }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(onClick = {
                val svc = audioService ?: return@Button
                svc.seekTo(0)
                if (!isPlaying && isPrepared) {
                    startServiceCompat(
                        context,
                        Intent(context, AudioService::class.java)
                            .setAction(AudioService.ACTION_PLAY)
                            .putExtra(AudioService.EXTRA_URL, url)
                    )
                    svc.play(url)
                }
            }, enabled = isPrepared) { Text("Restart") }

            Button(onClick = {
                audioService?.stopSelfSafely()
                context.startService(Intent(context, AudioService::class.java).setAction(AudioService.ACTION_STOP))
                isUserSeeking = false
                userSeekPosition = 0f
            }, enabled = true) { Text("Stop") }
        }
    }
}

@Composable
fun FullScreenAudioPlayer(
    book: HomeBook,
    episode: Episode,
    onClose: () -> Unit
) {
    android.util.Log.d("FullScreenAudioPlayer", "Component initialized for Episode ${episode.playlistNumber}, URL: ${episode.audioUrl}")
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    var durationMs by remember { mutableStateOf(0) }
    var positionMs by remember { mutableStateOf(0) }
    var isPrepared by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var bufferedPercent by remember { mutableStateOf(0) }
    var isUserSeeking by remember { mutableStateOf(false) }
    var userSeekPosition by remember { mutableStateOf(0f) }
    var playbackSpeed by remember { mutableStateOf(1.0f) }
    var isUserRequestedPlay by remember { mutableStateOf(false) }
    var pendingAutoPlayUrl by remember { mutableStateOf<String?>(null) }

    // Service binding
    var audioService by remember { mutableStateOf<AudioService?>(null) }
    val connection = remember {
        object : android.content.ServiceConnection {
            override fun onServiceConnected(name: android.content.ComponentName?, service: IBinder?) {
                android.util.Log.d("AudioPlayer", "Service connected")
                val binder = service as? AudioService.LocalBinder
                audioService = binder?.getService()
                android.util.Log.d("AudioPlayer", "AudioService obtained: ${audioService != null}")
            }
            override fun onServiceDisconnected(name: android.content.ComponentName?) {
                android.util.Log.d("AudioPlayer", "Service disconnected")
                audioService = null
            }
        }
    }

    DisposableEffect(Unit) {
        android.util.Log.d("FullScreenAudioPlayer", "Binding to AudioService")
        val intent = Intent(context, AudioService::class.java)
        val bound = context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
        android.util.Log.d("FullScreenAudioPlayer", "Service binding result: $bound")
        onDispose {
            android.util.Log.d("FullScreenAudioPlayer", "Unbinding from AudioService")
            try { context.unbindService(connection) } catch (_: Exception) {}
        }
    }

    // Auto-play when episode changes (queue if service isn't ready yet)
    LaunchedEffect(episode.audioUrl) {
        android.util.Log.d("AudioPlayer", "LaunchedEffect triggered for episode URL: ${episode.audioUrl}")
        isUserRequestedPlay = true // show spinner immediately
        pendingAutoPlayUrl = episode.audioUrl
        val svc = audioService
        if (svc != null && !pendingAutoPlayUrl.isNullOrEmpty()) {
            android.util.Log.d("AudioPlayer", "Auto-play NOW - service ready, URL: ${pendingAutoPlayUrl}")
            // Stop any current playback
            svc.stopSelfSafely()
            // Start new playback
            startServiceCompat(
                context,
                Intent(context, AudioService::class.java)
                    .setAction(AudioService.ACTION_PLAY)
                    .putExtra(AudioService.EXTRA_URL, pendingAutoPlayUrl)
            )
            svc.play(pendingAutoPlayUrl!!)
            android.util.Log.d("AudioPlayer", "Auto-play command sent (episode change)")
        } else {
            android.util.Log.d("AudioPlayer", "Auto-play QUEUED - waiting for service. svcReady=${svc!=null}, urlEmpty=${pendingAutoPlayUrl.isNullOrEmpty()}")
        }
    }

    // If service becomes available later, trigger any queued auto-play
    LaunchedEffect(audioService, pendingAutoPlayUrl) {
        val svc = audioService
        if (svc != null && !pendingAutoPlayUrl.isNullOrEmpty()) {
            android.util.Log.d("AudioPlayer", "Auto-play NOW (service connected) - URL: ${pendingAutoPlayUrl}")
            // Stop any current playback
            svc.stopSelfSafely()
            // Start new playback
            startServiceCompat(
                context,
                Intent(context, AudioService::class.java)
                    .setAction(AudioService.ACTION_PLAY)
                    .putExtra(AudioService.EXTRA_URL, pendingAutoPlayUrl)
            )
            svc.play(pendingAutoPlayUrl!!)
            android.util.Log.d("AudioPlayer", "Auto-play command sent (service connect)")
        }
    }

    // Poll progress and buffering from service
    LaunchedEffect(audioService) {
        while (true) {
            val svc = audioService
            if (svc != null) {
                val wasPrepared = isPrepared
                val wasPlaying = isPlaying
                val wasUserRequestedPlay = isUserRequestedPlay
                
                isPrepared = svc.getIsPrepared()
                isPlaying = svc.getIsPlaying()
                bufferedPercent = svc.getBufferedPercent()
                durationMs = svc.getDuration()
                if (!isUserSeeking) positionMs = svc.getCurrentPosition()
                
                // Debug logs
                if (wasPrepared != isPrepared || wasPlaying != isPlaying || wasUserRequestedPlay != isUserRequestedPlay) {
                    android.util.Log.d("AudioPlayer", "State changed - Prepared: $wasPrepared->$isPrepared, Playing: $wasPlaying->$isPlaying, UserRequested: $wasUserRequestedPlay->$isUserRequestedPlay")
                }
                
                // Reset loading state when audio is prepared (regardless of playing state for resume)
                if (isPrepared && isUserRequestedPlay) {
                    android.util.Log.d("AudioPlayer", "Resetting loading state - audio is prepared")
                    isUserRequestedPlay = false
                }
            }
            kotlinx.coroutines.delay(250)
        }
    }

    fun formatMs(ms: Int): String {
        val totalSec = (ms / 1000).coerceAtLeast(0)
        val m = totalSec / 60
        val s = totalSec % 60
        return String.format("%02d:%02d", m, s)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A237E)) // Dark blue background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header with back button and title
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
                Text(
                    text = book.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Book content text with synced auto-scroll
            val textScrollState = rememberScrollState()
            LaunchedEffect(positionMs, durationMs) {
                // Avoid divide by zero and wait until some layout happened so maxValue is meaningful
                if (durationMs > 0 && textScrollState.maxValue > 0) {
                    val ratio = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
                    val target = (textScrollState.maxValue * ratio).toInt()
                    android.util.Log.d("AudioPlayer", "Auto-scroll: pos=${positionMs}/${durationMs}, max=${textScrollState.maxValue}, target=${target}")
                    try {
                        textScrollState.animateScrollTo(target)
                    } catch (_: Exception) {
                        // ignore transient animation cancellation
                    }
                } else {
                    android.util.Log.d("AudioPlayer", "Auto-scroll skipped: duration=${durationMs}, max=${textScrollState.maxValue}")
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .verticalScroll(textScrollState)
            ) {
                Text(
                    text = episode.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    lineHeight = 24.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Page indicator
            Text(
                text = "Page ~ ${episode.playlistNumber}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Progress bar
            val sliderValue = if (isUserSeeking) userSeekPosition else positionMs.toFloat()
            
            if (isUserRequestedPlay && !isPrepared) {
                // Show loading indicator when audio is loading
                LaunchedEffect(Unit) {
                    android.util.Log.d("AudioPlayer", "Showing loading indicator - isUserRequestedPlay=$isUserRequestedPlay, isPrepared=$isPrepared")
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Loading audio...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            } else {
                Slider(
                    value = sliderValue,
                    onValueChange = { v ->
                        isUserSeeking = true
                        userSeekPosition = v
                    },
                    onValueChangeFinished = {
                        audioService?.seekTo(userSeekPosition.toInt())
                        isUserSeeking = false
                    },
                    valueRange = 0f..durationMs.toFloat(),
                    enabled = isPrepared,
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color.White,
                        inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                    )
                )
            }

            // Time display
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatMs(sliderValue.toInt()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                Text(
                    text = formatMs(durationMs),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Previous episode
                IconButton(onClick = { /* TODO: Previous episode */ }) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Previous",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }

                // Rewind 5s
                IconButton(onClick = {
                    val svc = audioService ?: return@IconButton
                    val newPos = (svc.getCurrentPosition() - 5_000).coerceAtLeast(0)
                    svc.seekTo(newPos)
                    positionMs = newPos
                }) {
                    Text(
                        text = "-5",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                // Play/Pause button
                FloatingActionButton(
                    onClick = {
                        val svc = audioService ?: return@FloatingActionButton
                        android.util.Log.d("AudioPlayer", "Play/Pause clicked - Current state: isPlaying=$isPlaying, isPrepared=$isPrepared, isUserRequestedPlay=$isUserRequestedPlay")
                        
                        if (isPlaying) {
                            android.util.Log.d("AudioPlayer", "Pausing audio")
                            svc.pause()
                            context.startService(Intent(context, AudioService::class.java).setAction(AudioService.ACTION_PAUSE))
                        } else {
                            android.util.Log.d("AudioPlayer", "Starting/resuming audio - URL: ${episode.audioUrl}")
                            isUserRequestedPlay = true
                            
                            if (isPrepared) {
                                // Audio is already prepared, just resume
                                android.util.Log.d("AudioPlayer", "Audio is prepared, calling resume()")
                                svc.resume()
                            } else {
                                // Audio needs to be loaded, use play()
                                android.util.Log.d("AudioPlayer", "Audio not prepared, calling play()")
                                startServiceCompat(
                                    context,
                                    Intent(context, AudioService::class.java)
                                        .setAction(AudioService.ACTION_PLAY)
                                        .putExtra(AudioService.EXTRA_URL, episode.audioUrl)
                                )
                                svc.play(episode.audioUrl)
                            }
                            android.util.Log.d("AudioPlayer", "Play/resume command sent, isUserRequestedPlay set to true")
                        }
                    },
                    modifier = Modifier.size(64.dp),
                    containerColor = Color.White,
                    contentColor = Color(0xFF1A237E)
                ) {
                    if (isUserRequestedPlay && !isPlaying) {
                        // Show loading spinner when user requested play but audio isn't playing yet
                        LaunchedEffect(Unit) {
                            android.util.Log.d("AudioPlayer", "Showing play button spinner - isUserRequestedPlay=$isUserRequestedPlay, isPlaying=$isPlaying")
                        }
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = Color(0xFF1A237E),
                            strokeWidth = 3.dp
                        )
                    } else {
                        LaunchedEffect(Unit) {
                            android.util.Log.d("AudioPlayer", "Showing play/pause icon - isUserRequestedPlay=$isUserRequestedPlay, isPlaying=$isPlaying")
                        }
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "Pause" else "Play",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                // Fast forward 5s
                IconButton(onClick = {
                    val svc = audioService ?: return@IconButton
                    val newPos = (svc.getCurrentPosition() + 5_000).coerceAtMost(durationMs)
                    svc.seekTo(newPos)
                    positionMs = newPos
                }) {
                    Text(
                        text = "+5",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }

                // Next episode
                IconButton(onClick = { /* TODO: Next episode */ }) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Next",
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Volume
                IconButton(onClick = { /* TODO: Volume control */ }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "Volume",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Cast/Mini player
                IconButton(onClick = { /* TODO: Cast/Mini player */ }) {
                    Icon(
                        imageVector = Icons.Default.Cast,
                        contentDescription = "Cast",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Bookmarks/Notes
                IconButton(onClick = { /* TODO: Bookmarks */ }) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmarks",
                        tint = Color.White.copy(alpha = 0.7f)
                    )
                }

                // Playback speed
                TextButton(onClick = { 
                    playbackSpeed = when (playbackSpeed) {
                        1.0f -> 1.25f
                        1.25f -> 1.5f
                        1.5f -> 2.0f
                        else -> 1.0f
                    }
                }) {
                    Text(
                        text = "${playbackSpeed}x",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}


