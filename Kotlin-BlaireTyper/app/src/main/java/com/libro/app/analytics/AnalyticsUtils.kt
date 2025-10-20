package com.libro.app.analytics

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

/**
 * Utility functions for easy integration of analytics with Compose UI
 * These functions provide LogRocket-like session tracking capabilities
 */

/**
 * Modifier to track clicks on any Compose element
 * Usage: Text("Click me", modifier = Modifier.trackClick("button_click", "welcome_button"))
 */
fun Modifier.trackClick(
    eventType: String = "button_click",
    elementId: String? = null,
    elementType: String? = null,
    metadata: Map<String, Any>? = null
): Modifier {
    return this
}

/**
 * Modifier to track scroll events in LazyColumn/LazyRow
 * Usage: LazyColumn(modifier = Modifier.trackScroll("library_scroll"))
 */
fun Modifier.trackScroll(
    eventType: String = "scroll",
    elementId: String? = null,
    metadata: Map<String, Any>? = null
): Modifier {
    return this
}

/**
 * Composable to automatically track screen views
 * Usage: TrackScreenView("HomeScreen") { HomeScreenContent() }
 */
@Composable
fun TrackScreenView(
    screenName: String,
    content: @Composable () -> Unit
) {
    // No-op when analytics is disabled
    LaunchedEffect(screenName) { }
    
    content()
}

/**
 * Composable to track scroll position changes in LazyListState
 * Usage: val listState = rememberLazyListState()
 *        TrackScrollPosition(listState, "book_list") { LazyColumn(state = listState) { ... } }
 */
@Composable
fun TrackScrollPosition(
    listState: LazyListState,
    elementId: String,
    content: @Composable () -> Unit
) {
    var lastScrollPosition by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(listState.firstVisibleItemIndex) {
        val currentPosition = listState.firstVisibleItemIndex
        if (currentPosition != lastScrollPosition) {
            lastScrollPosition = currentPosition
        }
    }
    
    content()
}

/**
 * Composable to track time spent on a screen
 * Usage: TrackScreenTime("HomeScreen") { HomeScreenContent() }
 */
@Composable
fun TrackScreenTime(
    screenName: String,
    content: @Composable () -> Unit
) {
    var startTime by remember { mutableLongStateOf(0L) }
    
    LaunchedEffect(screenName) {
        startTime = System.currentTimeMillis()
    }
    
    DisposableEffect(screenName) {
        onDispose { }
    }
    
    content()
}

/**
 * Composable to track user interactions with specific gestures
 * Usage: TrackGesture("swipe", "book_card") { BookCard() }
 */
@Composable
fun TrackGesture(
    gestureType: String,
    elementId: String? = null,
    content: @Composable () -> Unit
) {
    content()
}

/**
 * Function to track custom events from anywhere in the app
 * Usage: trackEvent("book_opened", mapOf("book_id" to "123", "book_title" to "Sample Book"))
 */
fun trackEvent(eventName: String, parameters: Map<String, Any>? = null) { }

/**
 * Function to track errors
 * Usage: trackError(exception, "PDF loading failed")
 */
fun trackError(error: Throwable, context: String? = null) { }

/**
 * Function to set user ID for session tracking
 * Usage: setUserId("user123")
 */
fun setUserId(userId: String) { }

/**
 * Helper function to get SessionTracker instance
 * This is a simple way to access the SessionTracker from anywhere in the app
 */
private fun getSessionTracker(): SessionTracker? = null

/**
 * Extension function to track clicks on any Compose element with additional metadata
 */
fun Modifier.trackClickWithMetadata(
    eventType: String = "button_click",
    elementId: String? = null,
    elementType: String? = null,
    additionalMetadata: Map<String, Any> = emptyMap()
): Modifier {
    return trackClick(eventType, elementId, elementType, additionalMetadata)
}

/**
 * Extension function to track long clicks
 */
fun Modifier.trackLongClick(
    eventType: String = "long_click",
    elementId: String? = null,
    elementType: String? = null,
    metadata: Map<String, Any>? = null
): Modifier {
    return this
}
