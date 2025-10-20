package com.libro.app.ui.main

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.AlertDialog
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.painterResource
import com.libro.app.R
import coil.compose.rememberAsyncImagePainter
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import com.libro.app.common.UiState
import com.libro.app.MainActivity
import com.libro.app.analytics.TrackScreenView
import com.libro.app.analytics.trackClick
import com.libro.app.analytics.trackEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.Dispatchers
import coil.ImageLoader
import coil.request.ImageRequest
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.libro.app.data.local.OfflineBooksManager
import androidx.compose.runtime.DisposableEffect
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import android.util.Log

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: HomeViewModel = hiltViewModel(),
  searchViewModel: SearchViewModel = hiltViewModel(),
  onNavigate: (String) -> Unit = {}
) {
  // Wrap the entire HomeScreen with analytics tracking
  TrackScreenView("HomeScreen") {
    HomeScreenContent(viewModel, searchViewModel, onNavigate)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreenContent(
  viewModel: HomeViewModel = hiltViewModel(),
  searchViewModel: SearchViewModel = hiltViewModel(),
  onNavigate: (String) -> Unit = {}
) {
  val TAG = "HomeScreen"
  val continueState = viewModel.continueReadingState.collectAsStateWithLifecycle()
  val suggestionsState = viewModel.suggestionsState.collectAsStateWithLifecycle()
  val trendingState = viewModel.trendingState.collectAsStateWithLifecycle()
  val genresState = viewModel.genresState.collectAsStateWithLifecycle()
  val advertsState = viewModel.advertsState.collectAsStateWithLifecycle()
  val searchState = searchViewModel.searchState.collectAsStateWithLifecycle()
  
  var showVersionDialog by remember { mutableStateOf(false) }
  val context = LocalContext.current
  var searchQuery by remember { mutableStateOf("") }
  var isSearchExpanded by remember { mutableStateOf(false) }
  val searchFocusRequester = remember { FocusRequester() }

  // Bottom sheet state
  var selectedBook by remember { mutableStateOf<HomeBook?>(null) }
  val bottomSheetState = rememberModalBottomSheetState()
  val coroutineScope = rememberCoroutineScope()

  // Compute offline state and cached offline list in composable scope (not inside LazyListScope)
  val isOffline = run {
    try {
      val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
      val activeNetwork = cm?.activeNetwork
      val caps = activeNetwork?.let { cm.getNetworkCapabilities(it) }
      val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
      val isValidated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
      !(hasInternet && isValidated)
    } catch (_: SecurityException) {
      true
    }
  }
  val anyFailed = listOf(
    continueState.value,
    suggestionsState.value,
    trendingState.value,
    genresState.value,
    advertsState.value
  ).any { it is UiState.Error }
  val offlineBooks = remember { OfflineBooksManager.listOfflineBooks(context) }

  LaunchedEffect(isOffline) {
    if (!isOffline) {
      Log.d(TAG, "Loading home data")
      viewModel.loadAll()
    }
  }

  Scaffold(
    // Remove default system bar paddings to eliminate any empty space at the top
    contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
    topBar = {
      if (isSearchExpanded) {
        TopAppBar(
          modifier = Modifier.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.displayCutout),
          // Prevent extra top padding from status bar insets
          windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
          title = {
            // Use the debounced SearchBar so typing auto-runs search
            SearchBar(
              modifier = Modifier
                .fillMaxWidth()
                .focusRequester(searchFocusRequester),
              isSearching = searchState.value is UiState.Loading,
              query = searchQuery,
              onQueryChange = { newValue ->
                // Update local query; SearchBar's debounce will call onSearch
                searchQuery = newValue
              },
              onSearch = { q ->
                if (q.isNotBlank()) {
                  searchViewModel.searchBooks(q)
                }
              },
              onClear = {
                searchViewModel.clearSearch()
              },
              showClearIcon = false
            )
          },
          actions = {
            IconButton(onClick = {
              // Close search mode and clear current results
              searchQuery = ""
              searchViewModel.clearSearch()
              isSearchExpanded = false
            }) {
              Icon(imageVector = Icons.Filled.Close, contentDescription = "Close search")
            }
          }
        )
        LaunchedEffect(isSearchExpanded) {
          if (isSearchExpanded) {
            // Ask for focus so the keyboard shows
            searchFocusRequester.requestFocus()
          }
        }
      } else {
        TopAppBar(
          modifier = Modifier.windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.displayCutout),
          // Prevent extra top padding from status bar insets
          windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
          title = {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Image(
                painter = painterResource(id = R.drawable.app_icon),
                contentDescription = "App icon",
                modifier = Modifier
                  .size(28.dp)
                  .clickable { showVersionDialog = true }
              )
              IconButton(onClick = { isSearchExpanded = true }) {
                Icon(imageVector = Icons.Filled.Search, contentDescription = "Open search")
              }
            }
          }
        )
      }
    },
    content = { paddingValues ->
    if (isOffline) {
      // Offline-only UI: show grid of offline books, 2 per row, hide all other sections
      Column(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(horizontal = 8.dp)
      ) {
        SectionTitle(text = "Available Offline")
        Spacer(modifier = Modifier.height(8.dp))
        if (offlineBooks.isEmpty()) {
          Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No offline books yet")
          }
        } else {
          LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
          ) {
            items(offlineBooks, key = { it.bookUuid }) { entry ->
              Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                  if (!entry.coverImgFront.isNullOrBlank()) {
                    Image(
                      painter = rememberAsyncImagePainter(entry.coverImgFront),
                      contentDescription = entry.title ?: entry.bookUuid,
                      modifier = Modifier
                        .height(140.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp)),
                      contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.height(8.dp))
                  } else {
                    Box(
                      modifier = Modifier
                        .height(140.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                    )
                    Spacer(Modifier.height(8.dp))
                  }
                  Text(
                    text = entry.title ?: "Book ${entry.bookUuid}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                  )
                  Spacer(Modifier.height(6.dp))
                  Button(
                    onClick = {
                      // Track button click for analytics
                      trackEvent("continue_reading_clicked", mapOf(
                        "book_title" to (entry.title ?: "Unknown"),
                        "book_id" to (entry.bookUuid ?: "unknown"),
                        "position" to "continue_reading_section"
                      ))
                      
                      val intent = com.libro.app.ui.pdf.PdfViewerActivity.createIntent(context, entry.uri)
                      context.startActivity(intent)
                  }, modifier = Modifier.height(36.dp), shape = RoundedCornerShape(20.dp)) {
                    Text("Read")
                  }
                }
              }
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues)
          .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
      // Inline search removed; handled in top app bar
      
      // Offline available books (shown when home sections fail while online)
      if (offlineBooks.isNotEmpty() && (!isOffline && anyFailed)) {
        item { SectionTitle(text = "Available Offline") }
        items(offlineBooks, key = { it.bookUuid }) { entry ->
          Card(modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              if (!entry.coverImgFront.isNullOrBlank()) {
                Image(
                  painter = rememberAsyncImagePainter(entry.coverImgFront),
                  contentDescription = entry.title ?: entry.bookUuid,
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                  contentScale = ContentScale.Crop
                )
              } else {
                Box(
                  modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                )
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = entry.title ?: "Book ${entry.bookUuid}",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.SemiBold,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                  text = "Saved for offline reading",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
                Button(onClick = {
                val intent = com.libro.app.ui.pdf.PdfViewerActivity.createIntent(context, entry.uri)
                context.startActivity(intent)
              }) {
                Text("Read")
              }
            }
          }
        }
        item { Spacer(modifier = Modifier.height(8.dp)) }
      }

      // Search Results and messages
      when (val s = searchState.value) {
        is UiState.Success -> {
          if (s.data.isNotEmpty()) {
            item { SectionTitle(text = "Search Results") }
            items(
              items = s.data,
              key = { it.bookUuid ?: it.title }
            ) { book ->
              SearchResultItem(
                book = book,
                onClick = {
                  Log.d(TAG, "Search result clicked: ${book.title}")
                  selectedBook = book
                  coroutineScope.launch {
                    // Prefetch heavy assets off the main thread to avoid jank
                    withTimeoutOrNull(500) {
                      withContext(Dispatchers.IO) {
                        try {
                          if (!book.coverImgFront.isNullOrBlank()) {
                            val loader = ImageLoader(context)
                            val request = ImageRequest.Builder(context)
                              .data(book.coverImgFront)
                              .build()
                            loader.enqueue(request)
                          }
                        } catch (t: Throwable) {
                          Log.w(TAG, "Prefetch failed: ${t.message}")
                        }
                      }
                    }
                    Log.d(TAG, "Showing bottom sheet for: ${book.title}")
                    bottomSheetState.show()
                  }
                }
              )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }
          } else if (searchQuery.trim().length >= 3) {
            // Friendly empty state when backend returns no books
            item {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Text(
                  text = "No results for \"${searchQuery.trim()}\"",
                  style = MaterialTheme.typography.titleMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                  text = "Try different keywords or check your spelling.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
        }
        is UiState.Error -> {
          // User-friendly message on failures
          item {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Text(
                text = "We couldn't complete your search",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
              )
              Text(
                text = "Please check your connection and try again.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
        else -> {
          // When query is present but too short, guide the user
          if (isSearchExpanded && searchQuery.trim().isNotEmpty() && searchQuery.trim().length < 3) {
            item {
              Text(
                text = "Type at least 3 characters to search",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp)
              )
            }
          }
        }
      }
      
      item { SectionTitle(text = "Genres") }
      item {
        when (val s = genresState.value) {
          is UiState.Loading -> GenresSkeletonRow()
          is UiState.Success -> RenderGenreChips(genres = s.data.map { it.genre }) { genre ->
            // Tapping a genre jumps into search mode and runs a search
            isSearchExpanded = true
            searchQuery = genre
          }
          is UiState.Error -> ErrorText(s.message)
          null -> {}
        }
      }

      item { SectionTitle(text = "Continue Reading") }
      item {
        when (val s = continueState.value) {
          is UiState.Loading -> BooksSkeletonRow()
          is UiState.Success -> HorizontalBookList(books = s.data) { book ->
              book.bookUuid?.let { bookUuid ->
              val intent = com.libro.app.ui.pdf.PdfViewerActivity.createIntentForBookUuid(context, bookUuid)
              context.startActivity(intent)
            }
          }
          is UiState.Error -> ErrorText(s.message)
          null -> {}
        }
      }

      item { SectionTitle(text = "Handpicked For You") }
      item {
        when (val s = suggestionsState.value) {
          is UiState.Loading -> BooksSkeletonRow()
          is UiState.Success -> HorizontalBookList(books = s.data) { book ->
            selectedBook = book
            coroutineScope.launch {
              // Prefetch heavy assets off the main thread to avoid jank
              withTimeoutOrNull(500) {
                withContext(Dispatchers.IO) {
                  try {
                    if (!book.coverImgFront.isNullOrBlank()) {
                      val loader = ImageLoader(context)
                      val request = ImageRequest.Builder(context)
                        .data(book.coverImgFront)
                        .build()
                      loader.enqueue(request)
                    }
                  } catch (t: Throwable) {
                    Log.w(TAG, "Prefetch failed: ${t.message}")
                  }
                }
              }
              bottomSheetState.show()
            }
          }
          is UiState.Error -> ErrorText(s.message)
          null -> {}
        }
      }

      // Advert section should come immediately after Handpicked For You
      item { SectionTitle(text = "Highlights") }
      item {
        when (val s = advertsState.value) {
          is UiState.Loading -> AdvertSkeletonRow()
          is UiState.Success -> AdvertRow(items = s.data)
          is UiState.Error -> ErrorText(s.message)
          null -> {}
        }
      }

      // Trending section removed per requirements
      }
    }
  })

  // Hide the status bar while this screen is visible for an immersive feel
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
      // Restore default behavior when leaving the screen
      if (window != null) {
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.show(WindowInsetsCompat.Type.statusBars())
        WindowCompat.setDecorFitsSystemWindows(window, true)
      }
    }
  }
  
  // ModalBottomSheet for book details
  if (selectedBook != null) {
    // Ensure system bars stay hidden while the sheet is shown
    LaunchedEffect(selectedBook) {
      val window = (context as? Activity)?.window
      if (window != null && selectedBook != null) {
        Log.d(TAG, "BottomSheet visible -> hiding system bars (LaunchedEffect)")
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      }
    }
    // Also re-hide after each composition during the sheet's lifetime to avoid flashes
    androidx.compose.runtime.SideEffect {
      val window = (context as? Activity)?.window
      if (window != null && selectedBook != null) {
        Log.d(TAG, "BottomSheet visible -> hiding system bars (SideEffect)")
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
      }
    }

    ModalBottomSheet(
      onDismissRequest = {
        Log.d(TAG, "BottomSheet onDismissRequest -> hiding system bars again")
        coroutineScope.launch {
          bottomSheetState.hide()
        }
        selectedBook = null
      },
      sheetState = bottomSheetState,
      // Prevent system window insets from pushing content down or revealing status bar
      contentWindowInsets = {
        Log.d(TAG, "ModalBottomSheet contentWindowInsets -> zero insets applied (avoid top padding)")
        androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
      }
    ) {
      selectedBook?.let { book ->
            BookDetailsBottomSheet(
          book = book,
          onReadClick = { bookUuid ->
            val intent = com.libro.app.ui.pdf.PdfViewerActivity.createIntentForBookUuid(context, bookUuid)
            context.startActivity(intent)
            coroutineScope.launch {
              bottomSheetState.hide()
            }
            selectedBook = null
          },
            onListenClick = { bookUuid ->
            onNavigate(com.libro.app.navigation.Screen.VoicebookDetails.route + "/" + bookUuid)
            coroutineScope.launch {
              bottomSheetState.hide()
            }
            selectedBook = null
          },
          onDismiss = {
            coroutineScope.launch {
              bottomSheetState.hide()
            }
            selectedBook = null
          }
        )
      }
    }
  }
  
  // Version info dialog
  val versionInfo = MainActivity.instance?.getAppVersionInfo() ?: "Version: Unknown"
  VersionInfoDialog(
    isVisible = showVersionDialog,
    onDismiss = { showVersionDialog = false },
    versionInfo = versionInfo
  )
}

