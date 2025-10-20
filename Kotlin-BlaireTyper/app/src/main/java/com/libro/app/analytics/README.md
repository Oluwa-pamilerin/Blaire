# Analytics & Session Tracking System

This analytics system provides LogRocket-like session tracking capabilities for the Librobase Android app. It tracks user interactions, screen views, navigation events, and provides comprehensive session replay data.

## Features

- **Session Tracking**: Automatic session start/end tracking with unique session IDs
- **Screen View Tracking**: Automatic tracking of screen navigation and time spent
- **User Interaction Tracking**: Track clicks, taps, scrolls, and other user interactions
- **Navigation Tracking**: Automatic tracking of navigation events and route changes
- **Error Tracking**: Integration with Firebase Crashlytics for error tracking
- **Privacy Controls**: Built-in data masking and privacy protection
- **Firebase Integration**: Seamless integration with Firebase Analytics and Crashlytics

## Quick Start

### 1. Basic Screen Tracking

Wrap your screen with `TrackScreenView` to automatically track screen views:

```kotlin
@Composable
fun MyScreen() {
    TrackScreenView("MyScreen") {
        // Your screen content
        Column {
            Text("Hello World")
        }
    }
}
```

### 2. Track User Interactions

Use the `trackClick` modifier to track button clicks and other interactions:

```kotlin
@Composable
fun MyButton() {
    Button(
        modifier = Modifier.trackClick(
            eventType = "button_click",
            elementId = "my_button",
            elementType = "button",
            metadata = mapOf("button_purpose" to "submit_form")
        ),
        onClick = { /* handle click */ }
    ) {
        Text("Click Me")
    }
}
```

### 3. Track Custom Events

Use the `trackEvent` function to track custom events:

```kotlin
// Track a custom event
trackEvent("book_opened", mapOf(
    "book_id" to "123",
    "book_title" to "Sample Book",
    "source" to "home_screen"
))
```

### 4. Track Errors

Use the `trackError` function to track errors and exceptions:

```kotlin
try {
    // Some operation that might fail
    riskyOperation()
} catch (e: Exception) {
    trackError(e, "Failed to load book content")
}
```

### 5. Set User ID

Identify users for better session tracking:

```kotlin
// Set user ID when user logs in
setUserId("user123")
```

## Advanced Usage

### Screen Time Tracking

Track how long users spend on specific screens:

```kotlin
@Composable
fun MyScreen() {
    TrackScreenTime("MyScreen") {
        // Screen content
    }
}
```

### Scroll Position Tracking

Track scroll events in LazyColumn/LazyRow:

```kotlin
@Composable
fun MyList() {
    val listState = rememberLazyListState()
    
    TrackScrollPosition(listState, "my_list") {
        LazyColumn(state = listState) {
            items(100) { index ->
                Text("Item $index")
            }
        }
    }
}
```

### Navigation Tracking

Navigation tracking is automatically set up in MainActivity. You can also manually track navigation:

```kotlin
// Track navigation events
navController.navigateWithTracking("destination_route")

// Track bottom navigation
trackBottomNavigationClick("home", "library")
```

## Privacy & Data Protection

The system includes built-in privacy controls:

### Automatic Data Masking

Sensitive data is automatically masked:
- Passwords, tokens, keys
- Email addresses
- Phone numbers
- Credit card numbers
- SSNs
- Personal information

### Excluded Screens

Certain screens are automatically excluded from tracking:
- LoginScreen
- RegisterScreen
- PasswordResetScreen
- PaymentScreen
- BillingScreen

### Custom Privacy Configuration

You can customize privacy settings in `PrivacyConfig.kt`:

```kotlin
// Add custom sensitive patterns
private val sensitivePatterns = listOf(
    "password", "token", "secret", // ... existing patterns
    "your_custom_sensitive_field"
)

// Exclude additional screens
private val excludedScreens = setOf(
    "LoginScreen", "RegisterScreen", // ... existing screens
    "YourSensitiveScreen"
)
```

## Firebase Integration

The system automatically integrates with Firebase:

### Analytics Events

All events are sent to Firebase Analytics with the following structure:
- `session_start`: When a new session begins
- `session_end`: When a session ends
- `screen_view`: When user navigates to a screen
- `user_interaction`: When user interacts with UI elements
- `custom_event_name`: For custom events

### Crashlytics Integration

Errors are automatically logged to Firebase Crashlytics with session context.

## Data Structure

### SessionEvent

```kotlin
data class SessionEvent(
    val eventType: String,        // Type of event (click, scroll, etc.)
    val timestamp: Long,          // Unix timestamp
    val screenName: String,       // Current screen
    val elementId: String?,       // UI element ID
    val elementType: String?,     // Element type (Button, TextField, etc.)
    val coordinates: Coordinates?, // X,Y coordinates
    val metadata: Map<String, Any>?, // Additional data
    val sessionId: String         // Session identifier
)
```

### UserSession

```kotlin
data class UserSession(
    val sessionId: String,
    val userId: String?,
    val startTime: Long,
    val endTime: Long?,
    val events: List<SessionEvent>,
    val deviceInfo: DeviceInfo,
    val appVersion: String
)
```

## Best Practices

### 1. Use Descriptive Event Names

```kotlin
// Good
trackEvent("book_added_to_library", mapOf("book_id" to "123"))

// Avoid
trackEvent("click", mapOf("id" to "123"))
```

### 2. Include Relevant Metadata

```kotlin
trackEvent("search_performed", mapOf(
    "query" to searchQuery,
    "results_count" to results.size,
    "search_duration_ms" to searchDuration
))
```

### 3. Be Mindful of Privacy

```kotlin
// Good - no sensitive data
trackEvent("user_action", mapOf(
    "action_type" to "button_click",
    "screen" to "home"
))

// Avoid - contains sensitive data
trackEvent("user_action", mapOf(
    "email" to userEmail,  // This will be masked
    "password" to password // This will be excluded
))
```

### 4. Use Consistent Naming

```kotlin
// Use consistent naming patterns
trackEvent("screen_viewed", ...)
trackEvent("button_clicked", ...)
trackEvent("form_submitted", ...)
```

## Troubleshooting

### Events Not Appearing

1. Check that Firebase is properly configured
2. Verify that the SessionTracker is initialized
3. Check logs for privacy exclusions
4. Ensure network connectivity

### Privacy Issues

1. Review `PrivacyConfig.kt` settings
2. Check that sensitive screens are properly excluded
3. Verify data masking is working correctly

### Performance Issues

1. The system limits events per session (1000 by default)
2. Events are processed asynchronously
3. Old events are automatically removed to prevent memory issues

## Configuration

### Session Timeout

Default session timeout is 30 minutes. You can modify this in `SessionTracker.kt`:

```kotlin
private const val SESSION_TIMEOUT_MS = 30 * 60 * 1000L // 30 minutes
```

### Maximum Events Per Session

Default is 1000 events per session:

```kotlin
private const val MAX_EVENTS_PER_SESSION = 1000
```

## Setup Required

1. **Environment Configuration:**
   - Copy `app/src/main/assets/config.properties.template` to `app/src/main/assets/config.properties`
   - Fill in your Firebase project details and other configuration values
   - See `ENVIRONMENT_SETUP.md` for detailed setup instructions

2. **Firebase Setup:**
   - Create a Firebase project
   - Add your app to the project
   - Download `google-services.json` and place it in the `app/` directory
   - Enable Analytics and Crashlytics in Firebase Console

3. **Build the Project:**
   - The Firebase plugins will automatically configure the project
   - All dependencies are already added

## Example Implementation

See `AnalyticsDemoScreen.kt` for a complete example of how to use all the analytics features.

## Support

For questions or issues with the analytics system, check the logs for detailed information about what's being tracked and any privacy exclusions.
